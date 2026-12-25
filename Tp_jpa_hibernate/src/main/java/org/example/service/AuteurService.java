package org.example.service;
import jakarta.persistence.EntityManager;
import org.example.Config.JPAConfig;
import org.example.DAO.GenericDao;
import org.example.DAO.GenericDaoImpl;
import org.example.model.Auteur;

import java.util.List;

public class AuteurService {

    private final GenericDao<Auteur, Long> auteurDao =
            new GenericDaoImpl<>(Auteur.class);

    public void ajouterAuteur(Auteur auteur) {

        if (auteur == null) {
            throw new IllegalArgumentException("Auteur invalide");
        }

        if (auteur.getNom() == null || auteur.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }

        if (auteur.getPrenom() == null || auteur.getPrenom().isBlank()) {
            throw new IllegalArgumentException("Le prénom est obligatoire");
        }

        auteurDao.save(auteur);
    }

    public Auteur rechercherAuteur(Long id) {
        return auteurDao.findById(id);
    }

    public List<Auteur> afficherAuteurs() {
        return auteurDao.findAll();
    }


    public Auteur modifierAuteur(Auteur auteur) {

        if (auteur == null || auteur.getId() == null) {
            throw new IllegalArgumentException("Identifiant invalide");
        }

        if (auteur.getNom() == null || auteur.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }

        if (auteur.getPrenom() == null || auteur.getPrenom().isBlank()) {
            throw new IllegalArgumentException("Le prénom est obligatoire");
        }

        Auteur existant = auteurDao.findById(auteur.getId());

        if (existant == null) {
            throw new IllegalArgumentException("Auteur introuvable");
        }

        return auteurDao.update(auteur);
    }


    public void supprimerAuteur(Long id) {

        Auteur auteur = auteurDao.findById(id);

        if (auteur == null) {
            throw new RuntimeException("Auteur introuvable !");
        }

        if (possedeDesLivres(id)) {
            throw new RuntimeException(
                    "Impossible de supprimer cet auteur : il possède des livres."
            );
        }

        auteurDao.delete(id);

        System.out.println("Auteur supprimé avec succès !");
    }

    public boolean possedeDesLivres(Long auteurId) {
        EntityManager em = JPAConfig.getEntityManager();

        try {
            Long nombre = em.createQuery(
                            "SELECT COUNT(l) FROM Livre l WHERE l.auteur.id = :id",
                            Long.class
                    ).setParameter("id", auteurId)
                    .getSingleResult();

            return nombre > 0;

        } finally {
            em.close();
        }
    }
}

