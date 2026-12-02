# Управление сервисами на Helios

Скрипт `~/soa/svc` принимает имя каталога сервиса и команду. В каталоге лежат JAR и `service.conf` с именами файлов и настройками Java. У каждого экземпляра свой каталог.

Команда `ssh helios '~/soa/svc ps'` выводит имена и PID всех запущенных экземпляров под управлением `svc`.

```sh
ssh helios '~/soa/svc discovery start'
ssh helios '~/soa/svc discovery status'
ssh helios '~/soa/svc discovery logs'
ssh helios '~/soa/svc discovery stop'
ssh helios '~/soa/svc discovery restart'
```

`status` проверяет процесс Java. Готовность Eureka принимать запросы можно проверить через `ssh helios 'fetch -qo - http://127.0.0.1:18761/eureka/apps'`. В команде `logs` сочетание Ctrl+C завершает просмотр лога.

## Установка из корня проекта

```sh
ssh helios 'mkdir -p ~/soa/discovery'
scp deploy/helios/svc helios:soa/svc
scp discovery-server/helios/service.conf helios:soa/discovery/service.conf
ssh helios 'chmod 700 ~/soa/svc'
```

Для первого развёртывания или обновления версии собери и загрузи JAR. Временное имя позволяет сначала закончить передачу и только потом переключить версию.

```sh
./gradlew --configure-on-demand :discovery-server:bootJar &&
scp discovery-server/build/libs/discovery-server.jar helios:soa/discovery/discovery-server.jar.new &&
ssh helios 'cd ~/soa/discovery && mv discovery-server.jar.new discovery-server.jar && ~/soa/svc discovery restart'
```

Если Helios завершил процесс, JAR и конфигурация остаются в домашнем каталоге. Для запуска той же версии достаточно команды `start`.

## Config Server

При первом развёртывании собери JAR и положи рядом с ним конфигурацию запуска и каталог настроек сервисов.

```sh
./gradlew --configure-on-demand :config-service:bootJar &&
ssh helios 'umask 077; mkdir -p ~/soa/config-service/config-repo' &&
scp config-service/helios/service.conf helios:soa/config-service/ &&
scp config-service/config-repo/music-bands-service.yml helios:soa/config-service/config-repo/ &&
scp config-service/build/libs/config-service.jar helios:soa/config-service/config-service.jar.new &&
ssh helios 'cd ~/soa/config-service && mv config-service.jar.new config-service.jar && ~/soa/svc discovery start && ~/soa/svc config-service restart'
```

Для обычного запуска используй `ssh helios '~/soa/svc discovery start && ~/soa/svc config-service start'`. Состояние, журнал и остановка доступны через `svc config-service status`, `logs` и `stop` соответственно (скрипт на сервере лежит в `~/soa/svc`).

```sh
ssh helios 'fetch -qo - http://127.0.0.1:18888/music-bands-service/default'
ssh helios 'fetch -qo - http://127.0.0.1:18761/eureka/apps/CONFIG-SERVICE'
```

Первый запрос показывает свойства из `~/soa/config-service/config-repo/music-bands-service.yml`, второй — зарегистрированный в Eureka адрес Config Server.
