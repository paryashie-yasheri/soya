package itmo.soa.grammy.repository

import itmo.soa.grammy.model.NominationEntity
import itmo.soa.grammy.model.SingleEntity
import jakarta.persistence.EntityManager
import jakarta.persistence.PersistenceContext
import org.springframework.stereotype.Repository

@Repository
class JpaGrammyRepository : GrammyRepository {
    @PersistenceContext
    private lateinit var entityManager: EntityManager

    override fun saveSingle(single: SingleEntity) {
        entityManager.persist(single)
    }

    override fun saveNomination(nomination: NominationEntity) {
        entityManager.persist(nomination)
    }
}
