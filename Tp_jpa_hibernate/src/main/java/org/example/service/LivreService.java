package org.example.service;
import jakarta.persistence.EntityManager;
import org.example.Config.JPAConfig;
import org.example.DAO.GenericDao;
import org.example.DAO.GenericDaoImpl;
import org.example.model.Livre;
import org.example.model.Auteur;

import java.util.List;

public class LivreService {

    private final GenericDao<Livre, Long> livreDao =
            new GenericDaoImpl<>(Livre.class);

    private final GenericDao<Auteur, Long> auteurDao =
            new GenericDaoImpl<>(Auteur.class);

    public void ajouterLivre(Livre livre) {

        if (livre == null) {
            throw new IllegalArgumentException("Livre invalide");
        }

        if (livre.getTitre() == null || livre.getTitre().isBlank()) {
            throw new IllegalArgumentException("Le titre est obligatoire");
        }

        if (livre.getIsbn() == null || livre.getIsbn().isBlank()) {
            throw new IllegalArgumentException("L'ISBN est obligatoire");
        }

        if (livre.getAuteur() == null || livre.getAuteur().getId() == null) {
            throw new IllegalArgumentException("Un auteur est obligatoire");
        }

        Auteur auteur = auteurDao.findById(livre.getAuteur().getId());

        if (auteur == null) {
            throw new IllegalArgumentException("Cet auteur n'existe pas");
        }

        livre.setAuteur(auteur);

        livreDao.save(livre);
    }

    public Livre rechercherLivre(Long id) {
        return livreDao.findById(id);
    }

    public List<Livre> afficherLivres() {

        EntityManager em = JPAConfig.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT l FROM Livre l JOIN FETCH l.auteur",
                    Livre.class
            ).getResultList();

        } finally {
            em.close();
        }
    }



    public void testerAffichageNaif() {

        EntityManager em = JPAConfig.getEntityManager();

        try {
            List<Livre> livres = em.createQuery(
                    "SELECT l FROM Livre l",
                    Livre.class
            ).getResultList();

            for (Livre livre : livres) {
                System.out.println("Titre : " + livre.getTitre());
                System.out.println("Auteur : " + livre.getAuteur().getNom());
            }

        } finally {
            em.close();
        }
    }


    // Modifier un livre
    public Livre modifierLivre(Livre livre) {

        if (livre == null || livre.getId() == null) {
            throw new IllegalArgumentException("Livre invalide");
        }

        if (livre.getTitre() == null || livre.getTitre().isBlank()) {
            throw new IllegalArgumentException("Le titre est obligatoire");
        }

        if (livre.getIsbn() == null || livre.getIsbn().isBlank()) {
            throw new IllegalArgumentException("L'ISBN est obligatoire");
        }

        Livre existant = livreDao.findById(livre.getId());

        if (existant == null) {
            throw new IllegalArgumentException("Livre introuvable");
        }

        if (livre.getAuteur() == null || livre.getAuteur().getId() == null) {
            throw new IllegalArgumentException("Un auteur est obligatoire");
        }

        Auteur auteur = auteurDao.findById(livre.getAuteur().getId());

        if (auteur == null) {
            throw new IllegalArgumentException("Auteur introuvable");
        }

        livre.setAuteur(auteur);

        return livreDao.update(livre);
    }

    // Supprimer un livre
    public void supprimerLivre(Long id) {

        Livre livre = livreDao.findById(id);

        if (livre == null) {
            throw new IllegalArgumentException("Livre introuvable");
        }

        livreDao.delete(id);
    }

    // Rechercher un livre par titre (bonus)
    public List<Livre> rechercherParTitre(String titre) {

        if (titre == null || titre.isBlank()) {
            throw new IllegalArgumentException("Le titre est obligatoire");
        }

        return livreDao.findAll()
                .stream()
                .filter(l -> l.getTitre().toLowerCase()
                        .contains(titre.toLowerCase()))
                .toList();
    }


    public void testerAffichageOptimise() {

        EntityManager em = JPAConfig.getEntityManager();

        try {
            List<Livre> livres = em.createQuery(
                    "SELECT l FROM Livre l JOIN FETCH l.auteur",
                    Livre.class
            ).getResultList();

            for (Livre livre : livres) {
                System.out.println("Titre : " + livre.getTitre());
                System.out.println("Auteur : " + livre.getAuteur().getNom());
            }

        } finally {
            em.close();
        }
    }

    public List<Livre> rechercherMulticritere(
            String titre,
            String isbn,
            String nomAuteur,
            Integer annee,
            Boolean disponible) {

        EntityManager em = JPAConfig.getEntityManager();

        try {
            String jpql = """
            SELECT l FROM Livre l
            JOIN FETCH l.auteur a
            WHERE (:titre IS NULL OR LOWER(l.titre)
                   LIKE LOWER(CONCAT('%', :titre, '%')))
            AND (:isbn IS NULL OR l.isbn = :isbn)
            AND (:nomAuteur IS NULL OR LOWER(a.nom)
                   LIKE LOWER(CONCAT('%', :nomAuteur, '%')))
            AND (:annee IS NULL OR l.annee = :annee)
            AND (:disponible IS NULL OR l.disponible = :disponible)
        """;

            return em.createQuery(jpql, Livre.class)
                    .setParameter("titre", titre)
                    .setParameter("isbn", isbn)
                    .setParameter("nomAuteur", nomAuteur)
                    .setParameter("annee", annee)
                    .setParameter("disponible", disponible)
                    .getResultList();

        } finally {
            em.close();
        }
    }

    public List<Auteur> afficherAuteurs() {
        return auteurDao.findAll();
    }

}
