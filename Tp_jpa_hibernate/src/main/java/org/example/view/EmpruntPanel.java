
package org.example.view;

import org.example.model.Emprunt;
import org.example.model.Lecteur;
import org.example.model.Livre;
import org.example.model.StatutEmprunt;
import org.example.service.EmpruntService;
import org.example.service.LecteurService;
import org.example.service.LivreService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class EmpruntPanel extends JPanel {

    private final EmpruntService empruntService = new EmpruntService();
    private final LivreService livreService = new LivreService();
    private final LecteurService lecteurService = new LecteurService();

    private JComboBox<Livre> cmbLivre;
    private JComboBox<Lecteur> cmbLecteur;

    private JTextField txtNom;
    private JTextField txtDateEmprunt;
    private JTextField txtDateRetour;

    private JTable tableau;
    private DefaultTableModel modele;

    private Long empruntSelectionne = null;

    public EmpruntPanel() {

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Titre
        JLabel titre = new JLabel("GESTION DES EMPRUNTS");
        titre.setFont(new Font("Arial", Font.BOLD, 24));
        add(titre, BorderLayout.NORTH);

        // Formulaire
        JPanel formulaire = new JPanel(new GridLayout(5, 2, 10, 10));
        formulaire.setBorder(
                BorderFactory.createTitledBorder("Informations de l'emprunt")
        );

        cmbLivre = new JComboBox<>();
        cmbLecteur = new JComboBox<>();

        txtNom = new JTextField();
        txtNom.setEditable(false);

        txtDateEmprunt = new JTextField(LocalDate.now().toString());

        txtDateRetour = new JTextField(
                LocalDate.now().plusDays(14).toString()
        );

        formulaire.add(new JLabel("Livre disponible :"));
        formulaire.add(cmbLivre);

        formulaire.add(new JLabel("Lecteur :"));
        formulaire.add(cmbLecteur);

        formulaire.add(new JLabel("Nom de l'emprunteur :"));
        formulaire.add(txtNom);

        formulaire.add(new JLabel("Date d'emprunt (AAAA-MM-JJ) :"));
        formulaire.add(txtDateEmprunt);

        formulaire.add(new JLabel("Date de retour prévue (AAAA-MM-JJ) :"));
        formulaire.add(txtDateRetour);

        // Boutons du formulaire
        JButton btnAjouter = new JButton("Enregistrer emprunt");
        JButton btnModifier = new JButton("Modifier");

        JPanel actionsFormulaire = new JPanel(
                new GridLayout(1, 2, 10, 10)
        );

        actionsFormulaire.add(btnAjouter);
        actionsFormulaire.add(btnModifier);

        // Partie supérieure : formulaire + boutons
        JPanel haut = new JPanel(new BorderLayout(10, 10));
        haut.add(formulaire, BorderLayout.CENTER);
        haut.add(actionsFormulaire, BorderLayout.SOUTH);

        // Tableau des emprunts
        modele = new DefaultTableModel(
                new String[]{
                        "ID",
                        "Livre",
                        "ID lecteur",
                        "Emprunteur",
                        "Date emprunt",
                        "Retour prévu",
                        "Retour effectif",
                        "Statut"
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

        JScrollPane scrollPane = new JScrollPane(tableau);

        // Boutons du bas
        JButton btnRetour = new JButton("Enregistrer retour");
        JButton btnSupprimer = new JButton("Supprimer");
        JButton btnActualiser = new JButton("Actualiser");

        JPanel boutonsBas = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        boutonsBas.add(btnActualiser);
        boutonsBas.add(btnRetour);
        boutonsBas.add(btnSupprimer);

        // Organisation générale
        JPanel centre = new JPanel(new BorderLayout(10, 10));

        centre.add(haut, BorderLayout.NORTH);
        centre.add(scrollPane, BorderLayout.CENTER);

        add(centre, BorderLayout.CENTER);
        add(boutonsBas, BorderLayout.SOUTH);

        // Actions des boutons
        btnAjouter.addActionListener(e -> ajouterEmprunt());
        btnModifier.addActionListener(e -> modifierEmprunt());
        btnRetour.addActionListener(e -> enregistrerRetour());
        btnSupprimer.addActionListener(e -> supprimerEmprunt());
        btnActualiser.addActionListener(e -> chargerEmprunts());

        // Changement du lecteur sélectionné
        cmbLecteur.addActionListener(e -> {
            if (empruntSelectionne == null) {
                actualiserNomLecteur();
            }
        });

        // Sélection d'une ligne du tableau
        tableau.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                remplirFormulaire();
            }
        });

        // Chargement initial
        chargerLecteurs();
        chargerLivres();
        chargerEmprunts();
    }

    // Charger les lecteurs
    private void chargerLecteurs() {
        try {
            cmbLecteur.removeAllItems();

            List<Lecteur> lecteurs = lecteurService.afficherLecteurs();

            for (Lecteur lecteur : lecteurs) {
                cmbLecteur.addItem(lecteur);
            }

            // Afficher l'identifiant et le nom du lecteur
            cmbLecteur.setRenderer(new DefaultListCellRenderer() {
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

                    if (value instanceof Lecteur lecteur) {
                        setText(
                                "ID : " + lecteur.getId()
                                        + " - "
                                        + lecteur.getPrenom()
                                        + " "
                                        + lecteur.getNom()
                        );
                    }

                    return this;
                }
            });

            actualiserNomLecteur();

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Charger uniquement les livres disponibles
    private void chargerLivres() {
        try {
            cmbLivre.removeAllItems();

            List<Livre> livres =
                    livreService.rechercherMulticritere(
                            null, null, null, null, true
                    );

            for (Livre livre : livres) {
                cmbLivre.addItem(livre);
            }

            cmbLivre.setRenderer(new DefaultListCellRenderer() {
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

                    if (value instanceof Livre livre) {
                        setText(
                                livre.getTitre() + " - " + livre.getIsbn()
                        );
                    }

                    return this;
                }
            });

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Actualiser le nom de l'emprunteur
    private void actualiserNomLecteur() {
        Lecteur lecteur = (Lecteur) cmbLecteur.getSelectedItem();

        if (lecteur != null && empruntSelectionne == null) {
            txtNom.setText(
                    lecteur.getPrenom() + " " + lecteur.getNom()
            );
        }
    }

    // Afficher tous les emprunts
    private void chargerEmprunts() {
        try {
            modele.setRowCount(0);

            List<Emprunt> emprunts = empruntService.afficherEmprunts();

            for (Emprunt emprunt : emprunts) {

                Long lecteurId = null;

                if (emprunt.getLecteur() != null) {
                    lecteurId = emprunt.getLecteur().getId();
                }

                modele.addRow(new Object[]{
                        emprunt.getId(),
                        emprunt.getLivre().getTitre(),
                        lecteurId,
                        emprunt.getNomEmprunteur(),
                        emprunt.getDateEmprunt(),
                        emprunt.getDateRetourPrevue(),
                        emprunt.getDateRetourEffective(),
                        emprunt.getStatut()
                });
            }

            chargerLivres();

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Enregistrer un emprunt
    private void ajouterEmprunt() {
        try {
            Livre livre = (Livre) cmbLivre.getSelectedItem();
            Lecteur lecteur = (Lecteur) cmbLecteur.getSelectedItem();

            if (livre == null) {
                throw new IllegalArgumentException(
                        "Aucun livre disponible."
                );
            }

            if (lecteur == null) {
                throw new IllegalArgumentException(
                        "Veuillez sélectionner un lecteur."
                );
            }

            LocalDate dateEmprunt =
                    LocalDate.parse(txtDateEmprunt.getText().trim());

            LocalDate dateRetour =
                    LocalDate.parse(txtDateRetour.getText().trim());

            if (dateRetour.isBefore(dateEmprunt)) {
                throw new IllegalArgumentException(
                        "La date de retour doit être après la date d'emprunt."
                );
            }

            Emprunt emprunt = new Emprunt();

            emprunt.setNomEmprunteur(
                    lecteur.getPrenom() + " " + lecteur.getNom()
            );

            emprunt.setDateEmprunt(dateEmprunt);
            emprunt.setDateRetourPrevue(dateRetour);
            emprunt.setStatut(StatutEmprunt.EN_COURS);

            empruntService.enregistrerEmprunt(
                    emprunt,
                    livre.getId(),
                    lecteur.getId()
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Emprunt enregistré avec succès !"
            );

            viderFormulaire();
            chargerEmprunts();

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Modifier un emprunt
    private void modifierEmprunt() {
        try {
            if (empruntSelectionne == null) {
                throw new IllegalArgumentException(
                        "Sélectionnez un emprunt dans le tableau."
                );
            }

            LocalDate nouvelleDate = LocalDate.parse(
                    txtDateRetour.getText().trim()
            );

            empruntService.modifierEmprunt(
                    empruntSelectionne,
                    txtNom.getText().trim(),
                    nouvelleDate
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Emprunt modifié avec succès !"
            );

            viderFormulaire();
            chargerEmprunts();

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Enregistrer le retour d'un livre
    private void enregistrerRetour() {
        try {
            if (empruntSelectionne == null) {
                throw new IllegalArgumentException(
                        "Sélectionnez un emprunt."
                );
            }

            int confirmation = JOptionPane.showConfirmDialog(
                    this,
                    "Confirmer le retour de ce livre ?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmation == JOptionPane.YES_OPTION) {

                empruntService.enregistrerRetour(empruntSelectionne);

                JOptionPane.showMessageDialog(
                        this,
                        "Retour enregistré avec succès !"
                );

                viderFormulaire();
                chargerEmprunts();
            }

        } catch (Exception ex) {
            afficherErreur(ex);
        }
    }

    // Supprimer un emprunt retourné
    private void supprimerEmprunt() {
        try {
            if (empruntSelectionne == null) {
                throw new IllegalArgumentException(
                        "Sélectionnez un emprunt."
                );
            }

            int confirmation = JOptionPane.showConfirmDialog(
                    this,
                    "Voulez-vous vraiment supprimer cet emprunt ?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmation == JOptionPane.YES_OPTION) {

                empruntService.supprimerEmprunt(empruntSelectionne);

                JOptionPane.showMessageDialog(
                        this,
                        "Emprunt supprimé avec succès !"
                );

                viderFormulaire();
                chargerEmprunts();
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

        empruntSelectionne = Long.parseLong(
                modele.getValueAt(ligne, 0).toString()
        );

        txtNom.setText(
                modele.getValueAt(ligne, 3).toString()
        );

        txtDateEmprunt.setText(
                modele.getValueAt(ligne, 4).toString()
        );

        txtDateRetour.setText(
                modele.getValueAt(ligne, 5).toString()
        );

        cmbLivre.setEnabled(false);
        cmbLecteur.setEnabled(false);

        try {
            Emprunt emprunt =
                    empruntService.rechercherEmprunt(empruntSelectionne);

            if (emprunt != null && emprunt.getLecteur() != null) {

                Long lecteurId = emprunt.getLecteur().getId();

                for (int i = 0; i < cmbLecteur.getItemCount(); i++) {

                    Lecteur lecteur = cmbLecteur.getItemAt(i);

                    if (lecteur.getId().equals(lecteurId)) {
                        cmbLecteur.setSelectedIndex(i);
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
        empruntSelectionne = null;

        txtDateEmprunt.setText(LocalDate.now().toString());

        txtDateRetour.setText(
                LocalDate.now().plusDays(14).toString()
        );

        tableau.clearSelection();

        cmbLivre.setEnabled(true);
        cmbLecteur.setEnabled(true);

        if (cmbLivre.getItemCount() > 0) {
            cmbLivre.setSelectedIndex(0);
        }

        if (cmbLecteur.getItemCount() > 0) {
            cmbLecteur.setSelectedIndex(0);
        }

        actualiserNomLecteur();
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
