package main;

import Repository.EmpresaRepository;
import Repository.EmpresaRepositoryImpl;
import Repository.OfertaRepository;
import Repository.OfertaRepositoryImplements;
import Services.OfertaService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import model.Oferta;

public class mainPruebaPersistence {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("candidaturasPU");
        EntityManager em = emf.createEntityManager();
        System.out.println("Conectado y tablas creadas/actualizadas.");
        em.close();
        emf.close();
        emf = Persistence.createEntityManagerFactory("candidaturasPU");
        try {
            OfertaRepository ofertaRepo = new OfertaRepositoryImplements(emf); // o el nombre exacto de tu impl
            EmpresaRepository empresaRepo = new EmpresaRepositoryImpl(emf);

            OfertaService ofertaService = new OfertaService(ofertaRepo, empresaRepo);

            Oferta creada = ofertaService.guardarOferta(
                    "Oferta",
                    "e",
                    null,
                    null,
                    null,
                    null,
                    null,
                    null
            );

            System.out.println("Oferta guardada con ID: " + creada.getId());
        } finally {
            emf.close();
        }    }
}