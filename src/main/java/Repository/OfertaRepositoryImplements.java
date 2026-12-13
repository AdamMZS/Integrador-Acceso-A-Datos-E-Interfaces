package Repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;
import model.EstadoCandidatura;
import model.Oferta;

import java.util.List;
import java.util.Optional;

public class OfertaRepositoryImplements implements OfertaRepository {

    private final EntityManagerFactory emf;

    public OfertaRepositoryImplements(EntityManagerFactory emf) {
        this.emf = emf;
    }

    @Override
    public Oferta save(Oferta oferta) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            if (oferta.getId() == null) {
                em.persist(oferta);
            } else {
                oferta = em.merge(oferta);
            }
            em.getTransaction().commit();
            return oferta;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Optional<Oferta> findById(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            List<Oferta> resultados = em.createQuery(
                    "SELECT DISTINCT o FROM Oferta o " +
                            "LEFT JOIN FETCH o.empresa " +
                            "LEFT JOIN FETCH o.entrevistas " +
                            "LEFT JOIN FETCH o.notas " +
                            "WHERE o.id = :id",
                    Oferta.class
            ).setParameter("id", id).getResultList();

            return resultados.stream().findFirst();
        } finally {
            em.close();
        }
    }

    @Override
    public List<Oferta> findAll() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT o FROM Oferta o JOIN FETCH o.empresa ORDER BY o.fechaPostulacion DESC",
                    Oferta.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public void deleteById(Long id) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Oferta oferta = em.find(Oferta.class, id);
            if (oferta != null) {
                em.remove(oferta);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
    @Override
    public void delete(Oferta oferta) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            Oferta gestionada = em.contains(oferta) ? oferta : em.merge(oferta);
            em.remove(gestionada);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
    @Override
    public List<Oferta> filtrar(String nombreEmpresa, EstadoCandidatura estado, Double salarioMinimo) {
        EntityManager em = emf.createEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT o FROM Oferta o JOIN FETCH o.empresa WHERE 1=1");

            if (nombreEmpresa != null && !nombreEmpresa.isBlank()) {
                jpql.append(" AND LOWER(o.empresa.nombre) LIKE LOWER(:empresa)");
            }
            if (estado != null) {
                jpql.append(" AND o.estado = :estado");
            }
            if (salarioMinimo != null) {
                jpql.append(" AND o.salario >= :salarioMinimo");
            }
            jpql.append(" ORDER BY o.fechaPostulacion DESC");

            TypedQuery<Oferta> query = em.createQuery(jpql.toString(), Oferta.class);

            if (nombreEmpresa != null && !nombreEmpresa.isBlank()) {
                query.setParameter("empresa", "%" + nombreEmpresa.trim() + "%");
            }
            if (estado != null) {
                query.setParameter("estado", estado);
            }
            if (salarioMinimo != null) {
                query.setParameter("salarioMinimo", salarioMinimo);
            }

            return query.getResultList();
        } finally {
            em.close();
        }
    }

    // Estadística 1 (HU-14): Número de ofertas por empresa
    @Override
    public List<Object[]> contarOfertasPorEmpresa() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT o.empresa.nombre, COUNT(o) FROM Oferta o GROUP BY o.empresa.nombre ORDER BY COUNT(o) DESC",
                    Object[].class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    // Estadística 2 (HU-14): Ofertas por estado (para calcular % de éxito en el servicio)
    @Override
    public List<Object[]> contarOfertasPorEstado() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT o.estado, COUNT(o) FROM Oferta o GROUP BY o.estado",
                    Object[].class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    // Estadística 3 (HU-14): Ofertas agrupadas por año y mes de postulación
    @Override
    public List<Object[]> contarOfertasPorMes() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                    "SELECT YEAR(o.fechaPostulacion), MONTH(o.fechaPostulacion), COUNT(o) " +
                            "FROM Oferta o " +
                            "GROUP BY YEAR(o.fechaPostulacion), MONTH(o.fechaPostulacion) " +
                            "ORDER BY YEAR(o.fechaPostulacion) ASC, MONTH(o.fechaPostulacion) ASC",
                    Object[].class
            ).getResultList();
        } finally {
            em.close();
        }
    }
}