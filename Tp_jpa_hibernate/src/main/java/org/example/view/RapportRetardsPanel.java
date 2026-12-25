
package org.example.view;

import org.example.model.Emprunt;
import org.example.service.EmpruntService;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RapportRetardsPanel extends JPanel {

    private final EmpruntService empruntService = new EmpruntService();

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{
                    "ID emprunt",
                    "ID lecteur",
                    "Lecteur",
                    "Livre",
                    "Date emprunt",
                    "Retour prévu"
            }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tableau = new JTable(modele);

    public RapportRetardsPanel() {

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titre = new JLabel("Rapport des retards");
        titre.setFont(new Font("Arial", Font.BOLD, 22));

        JButton actualiser = new JButton("Actualiser");
        JButton exporter = new JButton("Exporter en PDF");

        JPanel haut = new JPanel(new BorderLayout());
        haut.add(titre, BorderLayout.WEST);

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        boutons.add(actualiser);
        boutons.add(exporter);

        haut.add(boutons, BorderLayout.EAST);

        tableau.setRowHeight(28);
        tableau.setAutoCreateRowSorter(true);

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(tableau), BorderLayout.CENTER);

        actualiser.addActionListener(e -> chargerRetards());
        exporter.addActionListener(e -> exporterPDF());

        chargerRetards();
    }

    private void chargerRetards() {

        modele.setRowCount(0);

        try {
            List<Emprunt> retards =
                    empruntService.genererRapportRetards();

            DateTimeFormatter format =
                    DateTimeFormatter.ofPattern("dd/MM/yyyy");

            for (Emprunt emprunt : retards) {

                String lecteur = emprunt.getLecteur().getPrenom()
                        + " " + emprunt.getLecteur().getNom();

                String livre = emprunt.getLivre().getTitre();

                modele.addRow(new Object[]{
                        emprunt.getId(),
                        emprunt.getLecteur().getId(),
                        lecteur,
                        livre,
                        emprunt.getDateEmprunt() != null
                                ? emprunt.getDateEmprunt().format(format) : "",
                        emprunt.getDateRetourPrevue() != null
                                ? emprunt.getDateRetourPrevue().format(format) : ""
                });
            }

            if (retards.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Aucun emprunt en retard.",
                        "Rapport des retards",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Erreur lors du chargement : " + ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void exporterPDF() {

        if (modele.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Aucun retard à exporter."
            );
            return;
        }

        JFileChooser choixFichier = new JFileChooser();
        choixFichier.setSelectedFile(
                new java.io.File("rapport_retards.pdf")
        );

        if (choixFichier.showSaveDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        String chemin = choixFichier.getSelectedFile().getAbsolutePath();

        if (!chemin.toLowerCase().endsWith(".pdf")) {
            chemin += ".pdf";
        }

        Document document = new Document();

        try {
            PdfWriter.getInstance(
                    document,
                    new FileOutputStream(chemin)
            );

            document.open();

            document.add(new Paragraph("RAPPORT DES EMPRUNTS EN RETARD"));
            document.add(new Paragraph(" "));

            document.add(new Paragraph(
                    "Nombre total de retards : " + modele.getRowCount()
            ));

            document.add(new Paragraph(" "));

            PdfPTable pdfTable = new PdfPTable(6);
            pdfTable.setWidthPercentage(100);

            String[] colonnes = {
                    "ID emprunt",
                    "ID lecteur",
                    "Lecteur",
                    "Livre",
                    "Date emprunt",
                    "Retour prévu"
            };

            for (String colonne : colonnes) {
                pdfTable.addCell(colonne);
            }

            for (int i = 0; i < modele.getRowCount(); i++) {
                for (int j = 0; j < modele.getColumnCount(); j++) {
                    Object valeur = modele.getValueAt(i, j);
                    pdfTable.addCell(valeur == null ? "" : valeur.toString());
                }
            }

            document.add(pdfTable);
            document.close();

            JOptionPane.showMessageDialog(
                    this,
                    "Rapport PDF créé avec succès !"
            );

        } catch (Exception ex) {

            if (document.isOpen()) {
                document.close();
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Erreur lors de l'export PDF : " + ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}

