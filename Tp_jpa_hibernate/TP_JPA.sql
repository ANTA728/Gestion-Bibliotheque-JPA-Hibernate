USE bibliotheque_db;
SELECT * FROM auteurs;
SELECT * FROM livres;
SELECT * FROM emprunts;

SELECT COUNT(*) AS nombre_livres FROM livres;

SELECT COUNT(DISTINCT auteur_id) AS nombre_auteurs
FROM livres;

SELECT titre, auteur_id FROM livres;

SELECT COUNT(*) FROM livres;
SELECT COUNT(DISTINCT auteur_id) FROM livres;


-- Ajouter des auteurs de démonstration
INSERT INTO auteurs (nom, prenom)
VALUES
('Anta', 'Lo'),
('DIOP', 'ASSANE'),
('Mbengue', 'Aminata'),
('Sarr', 'Mariama');


INSERT INTO livres (titre, isbn, annee, disponible, auteur_id)
VALUES
('Une si longue lettre', '9782264051101', 1979, TRUE, 1),
('Le baobab fou', '9782264051102', 1982, TRUE, 1),
('Un chant ecarlate', '9782264051103', 1981, TRUE, 1),
('L etranger', '9782264051104', 1942, TRUE, 2),
('La peste', '9782264051105', 1947, TRUE, 2),
('Les bouts de bois de Dieu', '9782264051106', 1960, TRUE, 4),
('Xala', '9782264051107', 1973, TRUE, 4),
('Le mandat', '9782264051108', 1966, TRUE, 4),
('Une vie de boy', '9782264051109', 1956, TRUE, 5),
('Le pauvre Christ de Bomba', '9782264051110', 1956, TRUE, 5);


SELECT
    l.id,
    l.titre,
    l.isbn,
    l.annee,
    l.disponible,
    a.nom,
    a.prenom
FROM livres l
JOIN auteurs a ON l.auteur_id = a.id;
