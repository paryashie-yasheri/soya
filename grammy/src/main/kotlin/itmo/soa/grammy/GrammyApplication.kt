package itmo.soa.grammy

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
class GrammyApplication

fun main(args: Array<String>) {
    runApplication<GrammyApplication>(*args)
}
