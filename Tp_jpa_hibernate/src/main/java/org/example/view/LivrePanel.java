
package org.example.view;

import org.example.model.Livre;
import org.example.model.Auteur;
import org.example.service.LivreService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class LivrePanel extends JPanel {

    private final LivreService livreService = new LivreService();

    private JTextField txtTitre;
    private JTextField txtIsbn;
    private JTextField txtAnnee;
    private JTextField txtRecherche;

    private JComboBox<Auteur> cmbAuteur;

    private JTable tableau;
    private DefaultTableModel modele;

    private Long livreSelectionne = null;

    public LivrePanel() {

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Titre
        JLabel titre = new JLabel("GESTION DES LIVRES");
        titre.setFont(new Font("Arial", Font.BOLD, 24));

        add(titre, BorderLayout.NORTH);

        // Formulaire
        JPanel formulaire = new JPanel(new GridLayout(4, 2, 10, 10));

        formulaire.setBorder(
                BorderFactory.createTitledBorder("Informations du livre")
        );

        txtTitre = new JTextField();
        txtIsbn = new JTextField();
        txtAnnee = new JTextField();

        cmbAuteur = new JComboBox<>();

        formulaire.add(new JLabel("Titre :"));
        formulaire.add(txtTitre);

        formulaire.add(new JLabel("ISBN :"));
        formulaire.add(txtIsbn);

        formulaire.add(new JLabel("Année :"));
        formulaire.add(txtAnnee);

        formulaire.add(new JLabel("Auteur :"));
        formulaire.add(cmbAuteur);

        // Boutons Ajouter et Modifier
        JButton btnAjouter = new JButton("Ajouter");
        JButton btnModifier = new JButton("Modifier");

        JPanel actionsFormulaire = new JPanel(
                new GridLayout(1, 2, 10, 10)
        );

        actionsFormulaire.add(btnAjouter);
        actionsFormulaire.add(btnModifier);

        // Partie formulaire + boutons
        JPanel hautFormulaire = new JPanel(new BorderLayout(10, 10));

        hautFormulaire.add(formulaire, BorderLayout.CENTER);
        hautFormulaire.add(actionsFormulaire, BorderLayout.SOUTH);

        // Recherche
        JPanel recherche = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        txtRecherche = new JTextField(20);

        JButton btnRechercher = new JButton("Rechercher");
        JButton btnActualiser = new JButton("Actualiser");

        recherche.setBorder(
                BorderFactory.createTitledBorder("Recherche de livres")
        );

        recherche.add(new JLabel("Rechercher par titre :"));
        recherche.add(txtRecherche);
        recherche.add(btnRechercher);
        recherche.add(btnActualiser);

        // Tableau
        modele = new DefaultTableModel(
                new String[]{
                        "ID",
                        "Titre",
                        "ISBN",
                        "Année",
                        "Auteur",
                        "Disponibilité"
                },
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableau = new JTable(modele);
        tableau.setRowHeight(25);

        tableau.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(tableau);

        // Bouton Supprimer
        JButton btnSupprimer = new JButton("Supprimer");

        JPanel bas = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        bas.add(btnSupprimer);

        // Organisation générale
        JPanel partieSuperieure = new JPanel(
                new BorderLayout(10, 10)
        );

        partieSuperieure.add(hautFormulaire, BorderLayout.NORTH);
        partieSuperieure.add(recherche, BorderLayout.SOUTH);

        JPanel centre = new JPanel(
                new BorderLayout(10, 10)
        );

        centre.add(partieSuperieure, BorderLayout.NORTH);
        centre.add(scrollPane, BorderLayout.CENTER);

        add(centre, BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);

        // Actions des boutons
        btnAjouter.addActionListener(e -> ajouterLivre());

        btnModifier.addActionListener(e -> modifierLivre());

        btnSupprimer.addActionListener(e -> supprimerLivre());

        btnRechercher.addActionListener(e -> rechercherLivre());

        btnActualiser.addActionListener(e -> {
            txtRecherche.setText("");
            chargerLivres();
        });

        // Sélection d'un livre dans le tableau
        tableau.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {
                remplirFormulaire();
            }

        });

        // Chargement initial
        chargerAuteurs();
        chargerLivres();
    }

    // Charger les auteurs
    private void chargerAuteurs() {

        try {

            cmbAuteur.removeAllItems();

            List<Auteur> auteurs = livreService.afficherAuteurs();

            for (Auteur auteur : auteurs) {
                cmbAuteur.addItem(auteur);
            }

            cmbAuteur.setRenderer(new DefaultListCellRenderer() {

                @Override
                public Component getListCellRendererComponent(
                        JList<?> list,
                        Object value,
                        int index,
                        boolean isSelected,
                        boolean cellHasFocus
                ) {

                    super.getListCellRendererComponent(
                            list, value, index, isSelected, cellHasFocus
                    );

                    if (value instanceof Auteur auteur) {

                        setText(
                                auteur.getPrenom() + " " + auteur.getNom()
                        );

                    }

                    return this;
                }
            });

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Charger tous les livres
    private void chargerLivres() {

        try {

            modele.setRowCount(0);

            List<Livre> livres = livreService.rechercherMulticritere(
                    null, null, null, null, null
            );

            afficherDansTableau(livres);

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Afficher les livres dans le tableau
    private void afficherDansTableau(List<Livre> livres) {

        modele.setRowCount(0);

        for (Livre livre : livres) {

            String nomAuteur = "";

            if (livre.getAuteur() != null) {
                nomAuteur = livre.getAuteur().getPrenom()
                        + " "
                        + livre.getAuteur().getNom();
            }

            modele.addRow(new Object[]{
                    livre.getId(),
                    livre.getTitre(),
                    livre.getIsbn(),
                    livre.getAnnee(),
                    nomAuteur,
                    livre.isDisponible() ? "Disponible" : "Emprunté"
            });
        }
    }

    // Ajouter un livre
    private void ajouterLivre() {

        try {

            Auteur auteur = (Auteur) cmbAuteur.getSelectedItem();

            if (txtTitre.getText().trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Veuillez saisir le titre du livre."
                );
            }

            if (txtIsbn.getText().trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Veuillez saisir l'ISBN du livre."
                );
            }

            if (auteur == null) {
                throw new IllegalArgumentException(
                        "Veuillez sélectionner un auteur."
                );
            }

            Livre livre = new Livre();

            livre.setTitre(txtTitre.getText().trim());
            livre.setIsbn(txtIsbn.getText().trim());

            livre.setAnnee(
                    Integer.parseInt(txtAnnee.getText().trim())
            );

            livre.setAuteur(auteur);
            livre.setDisponible(true);

            livreService.ajouterLivre(livre);

            JOptionPane.showMessageDialog(
                    this,
                    "Livre ajouté avec succès !"
            );

            viderFormulaire();
            chargerLivres();

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Modifier un livre
    private void modifierLivre() {

        try {

            if (livreSelectionne == null) {
                throw new IllegalArgumentException(
                        "Sélectionnez un livre dans le tableau."
                );
            }

            Auteur auteur = (Auteur) cmbAuteur.getSelectedItem();

            if (auteur == null) {
                throw new IllegalArgumentException(
                        "Veuillez sélectionner un auteur."
                );
            }

            Livre ancien = livreService.rechercherLivre(livreSelectionne);

            if (ancien == null) {
                throw new IllegalArgumentException(
                        "Livre introuvable."
                );
            }

            Livre livre = new Livre();

            livre.setId(livreSelectionne);

            livre.setTitre(txtTitre.getText().trim());
            livre.setIsbn(txtIsbn.getText().trim());

            livre.setAnnee(
                    Integer.parseInt(txtAnnee.getText().trim())
            );

            livre.setAuteur(auteur);

            // Conserver la disponibilité actuelle
            livre.setDisponible(ancien.isDisponible());

            livreService.modifierLivre(livre);

            JOptionPane.showMessageDialog(
                    this,
                    "Livre modifié avec succès !"
            );

            viderFormulaire();
            chargerLivres();

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Supprimer un livre
    private void supprimerLivre() {

        try {

            if (livreSelectionne == null) {
                throw new IllegalArgumentException(
                        "Sélectionnez un livre à supprimer."
                );
            }

            int confirmation = JOptionPane.showConfirmDialog(
                    this,
                    "Voulez-vous vraiment supprimer ce livre ?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmation == JOptionPane.YES_OPTION) {

                livreService.supprimerLivre(livreSelectionne);

                JOptionPane.showMessageDialog(
                        this,
                        "Livre supprimé avec succès !"
                );

                viderFormulaire();
                chargerLivres();
            }

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Rechercher un livre par titre
    private void rechercherLivre() {

        try {

            String titre = txtRecherche.getText().trim();

            if (titre.isEmpty()) {
                chargerLivres();
                return;
            }

            List<Livre> livres = livreService.rechercherMulticritere(
                    titre, null, null, null, null
            );

            afficherDansTableau(livres);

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

        livreSelectionne = Long.parseLong(
                modele.getValueAt(ligne, 0).toString()
        );

        txtTitre.setText(
                modele.getValueAt(ligne, 1).toString()
        );

        txtIsbn.setText(
                modele.getValueAt(ligne, 2).toString()
        );

        txtAnnee.setText(
                modele.getValueAt(ligne, 3).toString()
        );

        try {

            Livre livre = livreService.rechercherLivre(livreSelectionne);

            if (livre != null && livre.getAuteur() != null) {

                Long auteurId = livre.getAuteur().getId();

                for (int i = 0; i < cmbAuteur.getItemCount(); i++) {

                    Auteur auteur = cmbAuteur.getItemAt(i);

                    if (auteur.getId().equals(auteurId)) {
                        cmbAuteur.setSelectedIndex(i);
                        break;
                    }
                }
            }

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Vider le formulaire
    private void viderFormulaire() {

        txtTitre.setText("");
        txtIsbn.setText("");
        txtAnnee.setText("");

        livreSelectionne = null;

        tableau.clearSelection();

        if (cmbAuteur.getItemCount() > 0) {
            cmbAuteur.setSelectedIndex(0);
        }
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
