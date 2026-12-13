package main;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class mainPruebaPersistence {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("candidaturasPU");
        EntityManager em = emf.createEntityManager();
        System.out.println("Conectado y tablas creadas/actualizadas.");
        em.close();
        emf.close();
    }
}