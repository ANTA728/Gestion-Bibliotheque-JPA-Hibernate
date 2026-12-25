
package org.example.view;

import org.example.model.Lecteur;
import org.example.service.LecteurService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class LecteurPanel extends JPanel {

    private final LecteurService lecteurService = new LecteurService();

    private JTextField txtNom;
    private JTextField txtPrenom;
    private JTextField txtEmail;

    private JTable tableau;
    private DefaultTableModel modele;

    private Long lecteurSelectionne = null;

    public LecteurPanel() {

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titre = new JLabel("GESTION DES LECTEURS");
        titre.setFont(new Font("Arial", Font.BOLD, 24));
        add(titre, BorderLayout.NORTH);

        // Formulaire
        JPanel formulaire = new JPanel(new GridLayout(4, 2, 10, 10));
        formulaire.setBorder(
                BorderFactory.createTitledBorder("Informations du lecteur")
        );

        txtNom = new JTextField();
        txtPrenom = new JTextField();
        txtEmail = new JTextField();

        formulaire.add(new JLabel("Nom :"));
        formulaire.add(txtNom);

        formulaire.add(new JLabel("Prénom :"));
        formulaire.add(txtPrenom);

        formulaire.add(new JLabel("Email :"));
        formulaire.add(txtEmail);

        JButton btnAjouter = new JButton("Ajouter");
        JButton btnModifier = new JButton("Modifier");

        formulaire.add(btnAjouter);
        formulaire.add(btnModifier);

        // Tableau
        modele = new DefaultTableModel(
                new String[]{"ID", "Nom", "Prénom", "Email"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableau = new JTable(modele);
        JScrollPane scrollPane = new JScrollPane(tableau);

        JButton btnSupprimer = new JButton("Supprimer");
        JButton btnActualiser = new JButton("Actualiser");

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        boutons.add(btnActualiser);
        boutons.add(btnSupprimer);

        JPanel centre = new JPanel(new BorderLayout(10, 10));
        centre.add(formulaire, BorderLayout.NORTH);
        centre.add(scrollPane, BorderLayout.CENTER);

        add(centre, BorderLayout.CENTER);
        add(boutons, BorderLayout.SOUTH);

        // Actions
        btnAjouter.addActionListener(e -> ajouterLecteur());
        btnModifier.addActionListener(e -> modifierLecteur());
        btnSupprimer.addActionListener(e -> supprimerLecteur());
        btnActualiser.addActionListener(e -> chargerLecteurs());

        tableau.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                remplirFormulaire();
            }
        });

        chargerLecteurs();
    }

    // Afficher les lecteurs
    private void chargerLecteurs() {
        try {
            modele.setRowCount(0);

            List<Lecteur> lecteurs = lecteurService.afficherLecteurs();

            for (Lecteur lecteur : lecteurs) {
                modele.addRow(new Object[]{
                        lecteur.getId(),
                        lecteur.getNom(),
                        lecteur.getPrenom(),
                        lecteur.getEmail()
                });
            }

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Ajouter un lecteur
    private void ajouterLecteur() {
        try {
            Lecteur lecteur = new Lecteur();

            lecteur.setNom(txtNom.getText().trim());
            lecteur.setPrenom(txtPrenom.getText().trim());
            lecteur.setEmail(txtEmail.getText().trim());

            lecteurService.ajouterLecteur(lecteur);

            JOptionPane.showMessageDialog(
                    this, "Lecteur ajouté avec succès !"
            );

            viderFormulaire();
            chargerLecteurs();

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Modifier un lecteur
    private void modifierLecteur() {
        try {
            if (lecteurSelectionne == null) {
                throw new IllegalArgumentException(
                        "Sélectionnez un lecteur dans le tableau."
                );
            }

            Lecteur lecteur = new Lecteur();

            lecteur.setId(lecteurSelectionne);
            lecteur.setNom(txtNom.getText().trim());
            lecteur.setPrenom(txtPrenom.getText().trim());
            lecteur.setEmail(txtEmail.getText().trim());

            lecteurService.modifierLecteur(lecteur);

            JOptionPane.showMessageDialog(
                    this, "Lecteur modifié avec succès !"
            );

            viderFormulaire();
            chargerLecteurs();

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Supprimer un lecteur
    private void supprimerLecteur() {
        try {
            if (lecteurSelectionne == null) {
                throw new IllegalArgumentException(
                        "Sélectionnez un lecteur à supprimer."
                );
            }

            int confirmation = JOptionPane.showConfirmDialog(
                    this,
                    "Voulez-vous vraiment supprimer ce lecteur ?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmation == JOptionPane.YES_OPTION) {

                lecteurService.supprimerLecteur(lecteurSelectionne);

                JOptionPane.showMessageDialog(
                        this, "Lecteur supprimé avec succès !"
                );

                viderFormulaire();
                chargerLecteurs();
            }

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Remplir le formulaire
    private void remplirFormulaire() {
        int ligne = tableau.getSelectedRow();

        if (ligne < 0) {
            return;
        }

        lecteurSelectionne = Long.parseLong(
                modele.getValueAt(ligne, 0).toString()
        );

        txtNom.setText(modele.getValueAt(ligne, 1).toString());
        txtPrenom.setText(modele.getValueAt(ligne, 2).toString());
        txtEmail.setText(modele.getValueAt(ligne, 3).toString());
    }

    // Vider le formulaire
    private void viderFormulaire() {
        txtNom.setText("");
        txtPrenom.setText("");
        txtEmail.setText("");

        lecteurSelectionne = null;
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

