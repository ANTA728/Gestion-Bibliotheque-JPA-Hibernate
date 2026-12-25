package org.example.view;

import org.example.model.Auteur;
import org.example.service.AuteurService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AuteurPanel extends JPanel {

    private final AuteurService auteurService = new AuteurService();

    private JTextField txtNom;
    private JTextField txtPrenom;

    private JTable tableau;
    private DefaultTableModel modele;

    private Long auteurSelectionne = null;

    public AuteurPanel() {

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titre = new JLabel("GESTION DES AUTEURS");
        titre.setFont(new Font("Arial", Font.BOLD, 24));
        add(titre, BorderLayout.NORTH);

        // Formulaire
        JPanel formulaire = new JPanel(new GridLayout(3, 2, 10, 10));
        formulaire.setBorder(
                BorderFactory.createTitledBorder("Informations de l'auteur")
        );

        txtNom = new JTextField();
        txtPrenom = new JTextField();

        formulaire.add(new JLabel("Nom :"));
        formulaire.add(txtNom);

        formulaire.add(new JLabel("Prénom :"));
        formulaire.add(txtPrenom);

        JButton btnAjouter = new JButton("Ajouter");
        JButton btnModifier = new JButton("Modifier");

        formulaire.add(btnAjouter);
        formulaire.add(btnModifier);

        // Tableau
        modele = new DefaultTableModel(
                new String[]{"ID", "Nom", "Prénom"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableau = new JTable(modele);
        JScrollPane scrollPane = new JScrollPane(tableau);

        // Boutons du bas
        JButton btnSupprimer = new JButton("Supprimer");
        JButton btnActualiser = new JButton("Actualiser");

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        boutons.add(btnActualiser);
        boutons.add(btnSupprimer);

        // Organisation
        JPanel centre = new JPanel(new BorderLayout(10, 10));
        centre.add(formulaire, BorderLayout.NORTH);
        centre.add(scrollPane, BorderLayout.CENTER);

        add(centre, BorderLayout.CENTER);
        add(boutons, BorderLayout.SOUTH);

        // Actions
        btnAjouter.addActionListener(e -> ajouterAuteur());
        btnModifier.addActionListener(e -> modifierAuteur());
        btnSupprimer.addActionListener(e -> supprimerAuteur());
        btnActualiser.addActionListener(e -> chargerAuteurs());

        tableau.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                remplirFormulaire();
            }
        });

        chargerAuteurs();
    }

    // Afficher les auteurs
    private void chargerAuteurs() {
        try {
            modele.setRowCount(0);

            List<Auteur> auteurs = auteurService.afficherAuteurs();

            for (Auteur auteur : auteurs) {
                modele.addRow(new Object[]{
                        auteur.getId(),
                        auteur.getNom(),
                        auteur.getPrenom()
                });
            }

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Ajouter un auteur
    private void ajouterAuteur() {
        try {
            Auteur auteur = new Auteur();

            auteur.setNom(txtNom.getText().trim());
            auteur.setPrenom(txtPrenom.getText().trim());

            auteurService.ajouterAuteur(auteur);

            JOptionPane.showMessageDialog(
                    this, "Auteur ajouté avec succès !"
            );

            viderFormulaire();
            chargerAuteurs();

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Modifier un auteur
    private void modifierAuteur() {
        try {
            if (auteurSelectionne == null) {
                throw new IllegalArgumentException(
                        "Sélectionnez un auteur dans le tableau."
                );
            }

            Auteur auteur = new Auteur();

            auteur.setId(auteurSelectionne);
            auteur.setNom(txtNom.getText().trim());
            auteur.setPrenom(txtPrenom.getText().trim());

            auteurService.modifierAuteur(auteur);

            JOptionPane.showMessageDialog(
                    this, "Auteur modifié avec succès !"
            );

            viderFormulaire();
            chargerAuteurs();

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Supprimer un auteur
    private void supprimerAuteur() {
        try {
            if (auteurSelectionne == null) {
                throw new IllegalArgumentException(
                        "Sélectionnez un auteur à supprimer."
                );
            }

            int confirmation = JOptionPane.showConfirmDialog(
                    this,
                    "Voulez-vous vraiment supprimer cet auteur ?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmation == JOptionPane.YES_OPTION) {

                auteurService.supprimerAuteur(auteurSelectionne);

                JOptionPane.showMessageDialog(
                        this, "Auteur supprimé avec succès !"
                );

                viderFormulaire();
                chargerAuteurs();
            }

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Remplir le formulaire après sélection
    private void remplirFormulaire() {
        int ligne = tableau.getSelectedRow();

        if (ligne < 0) {
            return;
        }

        auteurSelectionne = Long.parseLong(
                modele.getValueAt(ligne, 0).toString()
        );

        txtNom.setText(modele.getValueAt(ligne, 1).toString());
        txtPrenom.setText(modele.getValueAt(ligne, 2).toString());
    }

    // Vider le formulaire
    private void viderFormulaire() {
        txtNom.setText("");
        txtPrenom.setText("");
        auteurSelectionne = null;
        tableau.clearSelection();
    }

    // Afficher les erreurs
    private void afficherErreur(Exception ex) {
        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE
        );
    }
}

