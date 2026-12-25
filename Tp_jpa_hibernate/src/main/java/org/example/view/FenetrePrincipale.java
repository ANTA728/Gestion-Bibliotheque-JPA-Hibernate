package org.example.view;

import javax.swing.*;
import java.awt.*;

public class FenetrePrincipale extends JFrame {

    private JPanel contenu;
    private CardLayout cardLayout;

    public FenetrePrincipale() {

        setTitle("Gestion de bibliothèque");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Couleurs
        Color bleu = new Color(25, 45, 75);
        Color fond = new Color(245, 247, 250);

        // Barre latérale
        JPanel sidebar = new JPanel();
        sidebar.setBackground(bleu);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setLayout(new GridLayout(8, 1, 5, 10));
        sidebar.setBorder(
                BorderFactory.createEmptyBorder(25, 15, 25, 15)
        );

        JLabel logo = new JLabel("  MA BIBLIOTHÈQUE");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 17));

        sidebar.add(logo);

        ajouterBouton(sidebar, "Tableau de bord", "ACCUEIL");
        ajouterBouton(sidebar, "Gestion des livres", "LIVRES");
        ajouterBouton(sidebar, "Gestion des auteurs", "AUTEURS");
        ajouterBouton(sidebar, "Gestion des lecteurs", "LECTEURS");
        ajouterBouton(sidebar, "Gestion des emprunts", "EMPRUNTS");
        ajouterBouton(sidebar, "Rapport des retards", "RETARDS");

        JButton quitter = new JButton("Quitter");
        quitter.addActionListener(e -> System.exit(0));
        sidebar.add(quitter);

        // Zone centrale
        cardLayout = new CardLayout();
        contenu = new JPanel(cardLayout);
        contenu.setBackground(fond);

        ajouterPage("ACCUEIL", "Bienvenue dans votre bibliothèque");
        contenu.add(new LivrePanel(), "LIVRES");
        contenu.add(new AuteurPanel(), "AUTEURS");
        contenu.add(new LecteurPanel(), "LECTEURS");
        contenu.add(new EmpruntPanel(), "EMPRUNTS");
        contenu.add(new RapportRetardsPanel(), "RETARDS");

        add(sidebar, BorderLayout.WEST);
        add(contenu, BorderLayout.CENTER);

        cardLayout.show(contenu, "ACCUEIL");

        setVisible(true);
    }

    private void ajouterBouton(
            JPanel panel, String texte, String page
    ) {
        JButton bouton = new JButton(texte);

        bouton.setFocusPainted(false);
        bouton.setHorizontalAlignment(SwingConstants.LEFT);
        bouton.setBackground(new Color(40, 65, 100));
        bouton.setForeground(Color.WHITE);
        bouton.setFont(new Font("Arial", Font.PLAIN, 14));

        bouton.addActionListener(e ->
                cardLayout.show(contenu, page)
        );

        panel.add(bouton);
    }

    private void ajouterPage(String nom, String titre) {

        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(new Color(245, 247, 250));
        page.setBorder(
                BorderFactory.createEmptyBorder(40, 40, 40, 40)
        );

        JLabel label = new JLabel(titre);
        label.setFont(new Font("Arial", Font.BOLD, 26));

        page.add(label, BorderLayout.NORTH);

        contenu.add(page, nom);
    }
}

