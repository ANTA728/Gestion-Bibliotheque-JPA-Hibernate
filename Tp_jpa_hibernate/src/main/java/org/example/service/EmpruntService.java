
package org.example.service;

import org.example.Config.JPAConfig;
import org.example.model.Emprunt;
import org.example.model.Livre;
import org.example.model.Lecteur;
import org.example.model.StatutEmprunt;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.time.LocalDate;
import java.util.List;

public class EmpruntService {

    // Enregistrer un emprunt
    public void enregistrerEmprunt(
            Emprunt emprunt,
            Long livreId,
            Long lecteurId
    ) {

        EntityManager em = JPAConfig.getEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();

            Livre livre = em.find(Livre.class, livreId);
            Lecteur lecteur = em.find(Lecteur.class, lecteurId);

            if (livre == null) {
                throw new RuntimeException("Livre introuvable !");
            }

            if (lecteur == null) {
                throw new RuntimeException("Lecteur introuvable !");
            }

            if (!livre.isDisponible()) {
                throw new RuntimeException("Ce livre est déjà emprunté !");
            }

            if (emprunt.getDateEmprunt() == null
                    || emprunt.getDateRetourPrevue() == null
                    || emprunt.getDateRetourPrevue()
                    .isBefore(emprunt.getDateEmprunt())) {

                throw new RuntimeException(
                        "Les dates de l'emprunt sont invalides !"
                );
            }

            if (emprunt.getNomEmprunteur() == null
                    || emprunt.getNomEmprunteur().isBlank()) {

                throw new RuntimeException(
                        "Le nom de l'emprunteur est obligatoire !"
                );
            }

            if (emprunt.getDateEmprunt().isAfter(LocalDate.now())) {
                throw new RuntimeException(
                        "La date d'emprunt ne peut pas être dans le futur !"
                );
            }

            // Associer le livre et le lecteur
            emprunt.setLivre(livre);
            emprunt.setLecteur(lecteur);

            emprunt.setDateRetourEffective(null);
            emprunt.setStatut(StatutEmprunt.EN_COURS);

            // Rendre le livre indisponible
            livre.setDisponible(false);

            em.persist(emprunt);

            transaction.commit();

            System.out.println("Emprunt enregistré avec succès !");

        } catch (Exception e) {

            if (transaction.isActive()) {
                transaction.rollback();
            }

            throw new RuntimeException(
                    "Erreur lors de l'enregistrement : " + e.getMessage(), e
            );

        } finally {
            em.close();
        }
    }

    // Enregistrer un retour
    public void enregistrerRetour(Long empruntId) {

        EntityManager em = JPAConfig.getEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();

            Emprunt emprunt = em.find(Emprunt.class, empruntId);

            if (emprunt == null) {
                throw new RuntimeException("Emprunt introuvable !");
            }

            if (emprunt.getStatut() == StatutEmprunt.RETOURNE) {
                throw new RuntimeException(
                        "Ce livre a déjà été retourné !"
                );
            }

            LocalDate dateRetour = LocalDate.now();

            if (dateRetour.isBefore(emprunt.getDateEmprunt())) {
                throw new RuntimeException("Date de retour invalide !");
            }

            emprunt.setDateRetourEffective(dateRetour);
            emprunt.setStatut(StatutEmprunt.RETOURNE);

            Livre livre = emprunt.getLivre();
            livre.setDisponible(true);

            transaction.commit();

            System.out.println("Retour enregistré avec succès !");

        } catch (Exception e) {

            if (transaction.isActive()) {
                transaction.rollback();
            }

            throw new RuntimeException(
                    "Erreur lors du retour : " + e.getMessage(), e
            );

        } finally {
            em.close();
        }
    }

    // Afficher tous les emprunts
    public List<Emprunt> afficherEmprunts() {

        EntityManager em = JPAConfig.getEntityManager();

        try {
            return em.createQuery(
                    "SELECT e FROM Emprunt e " +
                            "JOIN FETCH e.livre " +
                            "JOIN FETCH e.lecteur",
                    Emprunt.class
            ).getResultList();

        } finally {
            em.close();
        }
    }

    // Afficher les emprunts en cours
    public List<Emprunt> afficherEmpruntsEnCours() {

        EntityManager em = JPAConfig.getEntityManager();

        try {
            return em.createQuery(
                            "SELECT e FROM Emprunt e " +
                                    "JOIN FETCH e.livre " +
                                    "JOIN FETCH e.lecteur " +
                                    "WHERE e.statut = :statut",
                            Emprunt.class
                    )
                    .setParameter("statut", StatutEmprunt.EN_COURS)
                    .getResultList();

        } finally {
            em.close();
        }
    }

    // Afficher les emprunts en retard
    public List<Emprunt> afficherEmpruntsEnRetard() {

        EntityManager em = JPAConfig.getEntityManager();

        try {
            return em.createQuery(
                            "SELECT e FROM Emprunt e " +
                                    "JOIN FETCH e.livre " +
                                    "JOIN FETCH e.lecteur " +
                                    "WHERE e.statut <> :statut " +
                                    "AND e.dateRetourPrevue < :date",
                            Emprunt.class
                    )
                    .setParameter("statut", StatutEmprunt.RETOURNE)
                    .setParameter("date", LocalDate.now())
                    .getResultList();

        } finally {
            em.close();
        }
    }

    // Générer le rapport des retards
    public List<Emprunt> genererRapportRetards() {

        EntityManager em = JPAConfig.getEntityManager();

        try {
            return em.createQuery(
                            "SELECT e FROM Emprunt e " +
                                    "JOIN FETCH e.livre " +
                                    "JOIN FETCH e.lecteur " +
                                    "WHERE e.statut = :statut",
                            Emprunt.class
                    )
                    .setParameter("statut", StatutEmprunt.EN_RETARD)
                    .getResultList();

        } finally {
            em.close();
        }
    }

    // Modifier un emprunt
    public void modifierEmprunt(
            Long id,
            String nomEmprunteur,
            LocalDate nouvelleDateRetour
    ) {

        EntityManager em = JPAConfig.getEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();

            Emprunt emprunt = em.find(Emprunt.class, id);

            if (emprunt == null) {
                throw new RuntimeException("Emprunt introuvable !");
            }

            if (emprunt.getStatut() == StatutEmprunt.RETOURNE) {
                throw new RuntimeException(
                        "Impossible de modifier un emprunt déjà retourné."
                );
            }

            if (nomEmprunteur == null || nomEmprunteur.isBlank()) {
                throw new RuntimeException("Le nom est obligatoire !");
            }

            if (nouvelleDateRetour == null
                    || nouvelleDateRetour.isBefore(emprunt.getDateEmprunt())) {

                throw new RuntimeException("Date de retour invalide !");
            }

            emprunt.setNomEmprunteur(nomEmprunteur);
            emprunt.setDateRetourPrevue(nouvelleDateRetour);

            // Actualiser le statut
            if (nouvelleDateRetour.isBefore(LocalDate.now())) {
                emprunt.setStatut(StatutEmprunt.EN_RETARD);
            } else {
                emprunt.setStatut(StatutEmprunt.EN_COURS);
            }

            transaction.commit();

            System.out.println("Emprunt modifié avec succès !");

        } catch (Exception e) {

            if (transaction.isActive()) {
                transaction.rollback();
            }

            throw new RuntimeException(
                    "Erreur lors de la modification : " + e.getMessage(), e
            );

        } finally {
            em.close();
        }
    }

    // Supprimer un emprunt retourné
    public void supprimerEmprunt(Long id) {

        EntityManager em = JPAConfig.getEntityManager();
        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();

            Emprunt emprunt = em.find(Emprunt.class, id);

            if (emprunt == null) {
                throw new RuntimeException("Emprunt introuvable !");
            }

            if (emprunt.getStatut() != StatutEmprunt.RETOURNE) {
                throw new RuntimeException(
                        "Impossible de supprimer un emprunt non retourné."
                );
            }

            em.remove(emprunt);

            transaction.commit();

            System.out.println("Emprunt supprimé avec succès !");

        } catch (Exception e) {

            if (transaction.isActive()) {
                transaction.rollback();
            }

            throw new RuntimeException(
                    "Erreur lors de la suppression : " + e.getMessage(), e
            );

        } finally {
            em.close();
        }
    }

    // Rechercher un emprunt par ID
    public Emprunt rechercherEmprunt(Long id) {

        EntityManager em = JPAConfig.getEntityManager();

        try {
            return em.createQuery(
                            "SELECT e FROM Emprunt e " +
                                    "JOIN FETCH e.livre " +
                                    "JOIN FETCH e.lecteur " +
                                    "WHERE e.id = :id",
                            Emprunt.class
                    )
                    .setParameter("id", id)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

        } finally {
            em.close();
        }
    }
}
