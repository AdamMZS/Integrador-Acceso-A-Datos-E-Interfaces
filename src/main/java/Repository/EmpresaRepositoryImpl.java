package Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import model.Empresa;
import java.util.List;
import java.util.Optional;

public class EmpresaRepositoryImpl implements EmpresaRepository {

    private final EntityManagerFactory emf;

    public EmpresaRepositoryImpl(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public Empresa save(Empresa empresa) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            if (empresa.getId() == null) {
                em.persist(empresa);
            } else {
                empresa = em.merge(empresa);
            }
            em.getTransaction().commit();
            return empresa;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Empresa> findById(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            return Optional.ofNullable(em.find(Empresa.class, id));
        } finally {
            em.close();
        }
    }

    @Override
    public List<Empresa> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery("SELECT e FROM Empresa e ORDER BY e.nombre ASC", Empresa.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public void delete(Empresa empresa) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Empresa gestionada = em.contains(empresa) ? empresa : em.merge(empresa);
            em.remove(gestionada);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Empresa> findByNombre(String nombre) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                            "SELECT e FROM Empresa e WHERE LOWER(e.nombre) = LOWER(:nombre)", Empresa.class)
                    .setParameter("nombre", nombre.trim())
                    .getResultStream()
                    .findFirst();
        } finally {
            em.close();
        }
    }
}