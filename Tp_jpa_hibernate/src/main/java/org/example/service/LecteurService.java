
package org.example.service;

import org.example.DAO.GenericDao;
import org.example.DAO.GenericDaoImpl;
import org.example.model.Lecteur;

import java.util.List;

public class LecteurService {

    private final GenericDao<Lecteur, Long> lecteurDao =
            new GenericDaoImpl<>(Lecteur.class);

    // Ajouter un lecteur
    public void ajouterLecteur(Lecteur lecteur) {

        if (lecteur == null) {
            throw new IllegalArgumentException("Lecteur invalide.");
        }

        if (lecteur.getNom() == null || lecteur.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }

        if (lecteur.getPrenom() == null || lecteur.getPrenom().isBlank()) {
            throw new IllegalArgumentException("Le prénom est obligatoire.");
        }

        if (lecteur.getEmail() == null || lecteur.getEmail().isBlank()) {
            throw new IllegalArgumentException("L'adresse email est obligatoire.");
        }

        lecteurDao.save(lecteur);
    }

    // Afficher tous les lecteurs
    public List<Lecteur> afficherLecteurs() {
        return lecteurDao.findAll();
    }

    // Rechercher un lecteur
    public Lecteur rechercherLecteur(Long id) {
        return lecteurDao.findById(id);
    }

    // Modifier un lecteur
    public Lecteur modifierLecteur(Lecteur lecteur) {

        if (lecteur == null || lecteur.getId() == null) {
            throw new IllegalArgumentException("Identifiant invalide.");
        }

        if (lecteur.getNom() == null || lecteur.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }

        if (lecteur.getPrenom() == null || lecteur.getPrenom().isBlank()) {
            throw new IllegalArgumentException("Le prénom est obligatoire.");
        }

        if (lecteur.getEmail() == null || lecteur.getEmail().isBlank()) {
            throw new IllegalArgumentException("L'adresse email est obligatoire.");
        }

        Lecteur existant = lecteurDao.findById(lecteur.getId());

        if (existant == null) {
            throw new IllegalArgumentException("Lecteur introuvable.");
        }

        return lecteurDao.update(lecteur);
    }

    // Supprimer un lecteur
    public void supprimerLecteur(Long id) {

        Lecteur lecteur = lecteurDao.findById(id);

        if (lecteur == null) {
            throw new IllegalArgumentException("Lecteur introuvable.");
        }

        lecteurDao.delete(id);
    }
}

