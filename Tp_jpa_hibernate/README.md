# Gestion d'une bibliothèque avec JPA et Hibernate

## 1. Présentation du projet

Ce projet consiste à développer une application Java de gestion d'une bibliothèque en utilisant JPA et Hibernate pour assurer la persistance des données dans une base de données MySQL.

L'application permet de gérer les auteurs, les livres, les lecteurs et les emprunts à travers une interface graphique développée avec Java Swing.

## 2. Technologies utilisées

- Java 27
- Maven
- JPA (Jakarta Persistence)
- Hibernate 7.1.10
- MySQL
- Lombok
- Java Swing
- IntelliJ IDEA

## 3. Structure du projet

```text
JPA_HIBERNATE/
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   └── org/example/
        │       ├── Config/
        │       ├── DAO/
        │       ├── model/
        │       ├── repository/
        │       ├── service/
        │       ├── view/
        │       └── Main.java
        └── resources/
            └── META-INF/
                └── persistence.xml
```

## 4. Configuration de la base de données

**Nom de la base de données :** `bibliotheque_db`

**URL de connexion :**

```text
jdbc:mysql://localhost:3306/bibliotheque_db?useSSL=false&serverTimezone=UTC
```

Les informations de connexion à MySQL sont configurées dans le fichier `persistence.xml`.

## 5. Entités et relations

Le projet contient quatre entités :

- **Auteur :** représente les auteurs des livres.
- **Livre :** représente les ouvrages enregistrés dans la bibliothèque.
- **Lecteur :** représente les personnes qui empruntent les livres.
- **Emprunt :** représente les emprunts effectués par les lecteurs.

### Relations entre les entités

- Un auteur peut avoir plusieurs livres (`OneToMany`).
- Chaque livre est associé à un seul auteur (`ManyToOne`).
- Un livre peut avoir plusieurs emprunts au cours du temps (`OneToMany`).
- Chaque emprunt concerne un seul livre (`ManyToOne`).
- Un lecteur peut effectuer plusieurs emprunts (`OneToMany`).
- Chaque emprunt est associé à un seul lecteur (`ManyToOne`).

## 6. Fonctionnalités de l'application

### Gestion des auteurs
- Ajouter un auteur.
- Afficher la liste des auteurs.
- Rechercher un auteur.
- Modifier un auteur.
- Supprimer un auteur.

### Gestion des livres
- Ajouter un livre.
- Afficher la liste des livres.
- Rechercher un livre par identifiant ou par titre.
- Effectuer une recherche multicritère.
- Modifier un livre.
- Supprimer un livre.
- Consulter la disponibilité des livres.

### Gestion des lecteurs
- Ajouter et gérer les lecteurs.
- Afficher la liste des lecteurs.
- Sélectionner un lecteur lors de l'enregistrement d'un emprunt.

### Gestion des emprunts
- Enregistrer un emprunt.
- Refuser l'emprunt d'un livre indisponible.
- Afficher tous les emprunts.
- Afficher les emprunts en cours.
- Afficher les emprunts en retard.
- Enregistrer le retour d'un livre.
- Modifier et supprimer un emprunt selon les règles métier.

### Rapport des retards
- Afficher la liste des emprunts en retard.
- Consulter les informations du livre et du lecteur concernés.
- Exporter le rapport des retards au format PDF.

## 7. Règles de gestion

- Un livre doit obligatoirement avoir un titre, un ISBN et un auteur.
- L'ISBN doit être unique.
- Un emprunt doit référencer un livre et un lecteur existants.
- Un livre indisponible ne peut pas être emprunté.
- Un même livre ne peut pas faire l'objet de deux emprunts simultanément en cours.
- Un livre devient indisponible après l'enregistrement d'un emprunt.
- Un livre redevient disponible après son retour.
- La date de retour prévue doit être postérieure ou égale à la date d'emprunt.
- La date de retour effective ne peut pas précéder la date d'emprunt.
- Un emprunt retourné ne peut plus être modifié.
- Un emprunt ne peut être supprimé que lorsqu'il est retourné.
- L'enregistrement de l'emprunt et la mise à jour de la disponibilité du livre sont effectués dans une même transaction.

## 8. Optimisation des requêtes : problème N+1

Le problème N+1 apparaît lorsqu'une requête récupère une liste d'entités, puis déclenche des requêtes supplémentaires pour charger leurs associations.

### Expérience réalisée

Pour cette expérience, nous avons enregistré au moins 10 livres répartis entre plusieurs auteurs.

### Affichage naïf

```java
SELECT l FROM Livre l
```

Cette requête JPQL récupère les livres.

Avec `FetchType.LAZY`, les auteurs sont chargés séparément lorsqu'ils sont consultés.

Lors de notre premier test, Hibernate a exécuté :
- 1 requête pour récupérer les livres.
- 2 requêtes supplémentaires pour charger les deux auteurs distincts.

**Résultat : 3 requêtes SQL au total.**

### Correction avec JOIN FETCH

```java
SELECT l FROM Livre l JOIN FETCH l.auteur
```

Cette requête JPQL permet de récupérer les livres et leurs auteurs dans une seule requête SQL avec une jointure.

### Résultat après optimisation

- Avant optimisation : 3 requêtes SQL.
- Après optimisation : 1 requête SQL.

**Conclusion :** l'utilisation de `JOIN FETCH` permet de réduire le nombre de requêtes SQL et d'améliorer les performances lors de l'affichage des livres avec leurs auteurs.

## 9. Installation et exécution

### Prérequis

- Installer le JDK.
- Installer IntelliJ IDEA.
- Installer MySQL.
- Disposer de Maven.

### Étapes d'installation

1. Créer la base de données `bibliotheque_db` dans MySQL.
2. Exécuter le script SQL fourni avec le projet si nécessaire.
3. Configurer les informations de connexion dans `persistence.xml`.
4. Ouvrir le projet dans IntelliJ IDEA.
5. Charger les dépendances Maven.
6. Exécuter la classe `Main.java`.
7. L'application affiche l'interface graphique de gestion de la bibliothèque.

## 10. Conclusion

Ce projet nous a permis de mettre en pratique les concepts fondamentaux de JPA et Hibernate.

Nous avons appris à créer des entités, à gérer les relations entre elles, à utiliser un DAO générique et à séparer les responsabilités grâce aux services.

Nous avons également mis en œuvre les règles métier liées aux emprunts, les transactions et l'optimisation des requêtes avec `JOIN FETCH` afin de limiter le problème N+1.

Enfin, la réalisation de cette application nous a permis de concevoir une interface graphique fonctionnelle pour faciliter la gestion des auteurs, des livres, des lecteurs et des emprunts.