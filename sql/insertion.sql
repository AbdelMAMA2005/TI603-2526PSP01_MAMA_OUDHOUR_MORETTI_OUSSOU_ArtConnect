USE ArtConnect;


INSERT INTO User (username, email, password_hash, role) VALUES
('jean_dupont', 'j.dupont@email.com', 'artist123', 'ARTIST'),
('marie_curie', 'm.curie@art.fr', 'artist123', 'ARTIST'),
('artist_demo', 'artist@efrei.com', 'artist123', 'ARTIST'), -- L'artiste pour la démo de base
('lucie_aubrac', 'l.aubrac@design.com', 'artist123', 'ARTIST'),
('marc_chagall', 'marc.cj@peinture.fr', 'artist123', 'ARTIST'),
('elena_rossi', 'e.rossi@galerie.it', 'artist123', 'ARTIST'),
('youssef_mansour', 'y.mansour@art.com', 'artist123', 'ARTIST'),
('sophie_martin', 's.martin@lyon-art.fr', 'artist123', 'ARTIST'),
('thomas_heurtel', 't.heurtel@cachan.fr', 'artist123', 'ARTIST'),
('amelie_poulain', 'a.poulain@montmartre.fr', 'artist123', 'ARTIST'),

('admin', 'admin@efrei.com', 'admin123', 'ADMIN'),
('member', 'member@efrei.com', 'member123', 'MEMBER');

INSERT INTO Gallery (name, localisation, rating) VALUES
('Art & Lumière', 'Lyon', 4.5),
('Espace Cachan', 'Cachan', 4.2),
('Le Port des Arts', 'Bordeaux', 3.9),
('Marseille Création', 'Marseille', 4.7),
('Galerie du Sud', 'Nice', 4.3);


INSERT INTO Artist (name, city, email, birthYear, id_user, bio) VALUES

('Jean Dupont', 'Paris', 'j.dupont@email.com', 1985,
 (SELECT id_user FROM User WHERE email='j.dupont@email.com'),
 'Artiste peintre parisien spécialisé dans les paysages urbains.'),

('Marie Curie (Artiste)', 'Lyon', 'm.curie@art.fr', 1992,
 (SELECT id_user FROM User WHERE email='m.curie@art.fr'),
 'Artiste contemporaine lyonnaise mêlant peinture et illustration.'),

('Artist Demo', 'Cachan', 'artist@efrei.com', 2005,
 (SELECT id_user FROM User WHERE email='artist@efrei.com'),
 'Jeune artiste spécialisé en art numérique et design génératif.'),

('Lucie Aubrac', 'Bordeaux', 'l.aubrac@design.com', 1978,
 (SELECT id_user FROM User WHERE email='l.aubrac@design.com'),
 'Sculptrice reconnue pour ses installations contemporaines.'),

('Marc Chagall Jr', 'Paris', 'marc.cj@peinture.fr', 1998,
 (SELECT id_user FROM User WHERE email='marc.cj@peinture.fr'),
 'Peintre inspiré par l’expressionnisme et le surréalisme.'),

('Elena Rossi', 'Marseille', 'e.rossi@galerie.it', 1990,
 (SELECT id_user FROM User WHERE email='e.rossi@galerie.it'),
 'Photographe italienne spécialisée dans les portraits urbains.'),

('Youssef Mansour', 'Paris', 'y.mansour@art.com', 1982,
 (SELECT id_user FROM User WHERE email='y.mansour@art.com'),
 'Photographe explorant les contrastes sociaux et culturels.'),

('Sophie Martin', 'Lyon', 's.martin@lyon-art.fr', 1995,
 (SELECT id_user FROM User WHERE email='s.martin@lyon-art.fr'),
 'Illustratrice inspirée par la culture pop et contemporaine.'),

('Thomas Heurtel', 'Cachan', 't.heurtel@cachan.fr', 2001,
 (SELECT id_user FROM User WHERE email='t.heurtel@cachan.fr'),
 'Artiste conceptuel spécialisé dans les installations.'),

('Amélie Poulain', 'Paris', 'a.poulain@montmartre.fr', 1991,
 (SELECT id_user FROM User WHERE email='a.poulain@montmartre.fr'),
 'Peintre inspirée par la vie parisienne et Montmartre.');
INSERT INTO Discipline (name) VALUES
('Peinture'),
('Sculpture'),
('Photographie'),
('Art Numérique'),
('Illustration'),
('Dessin'),
('Installation'),
('Gravure');

INSERT INTO Artist_Discipline (id_artist, id_discipline) VALUES
(1, 1), (1, 6),
(2, 1), (2, 5),
(3, 4),
(4, 2), (4, 7),
(5, 1),
(6, 3),
(7, 3),
(8, 1), (8, 5),
(9, 7),
(10, 1), (10, 6);

INSERT INTO Community (name, city, email) VALUES
('Collectif du 94', 'Cachan', 'contact@94art.fr'),
('Cercle Parisien', 'Paris', 'info@cercle-art.paris'),
('Lyon Fine Arts', 'Lyon', 'admin@lyon-finearts.com'),
('Artistes de l’Ouest', 'Bordeaux', 'asso@art-ouest.fr'),
('Créateurs du Sud', 'Marseille', 'contact@sud-arts.fr');

INSERT INTO Exhibition (title, theme, startDate, id_gallery) VALUES
('Renaissance Revival', 'Classique', '2026-05-15', 1),
('Sculpting the Soul', 'Sculpture moderne', '2026-06-01', 2),
('L’Âme du Métal', 'Industriel', '2026-07-20', 3),
('Couleurs du Sud', 'Peinture vive', '2026-05-10', 5),
('Digital Dreams', 'Art numérique', '2026-08-12', 4),
('Visions Urbaines', 'Street Art', '2026-09-05', 1);

INSERT INTO Workshop (title, instructor, date_, price, level, id_gallery) VALUES
('Initiation Aquarelle', 'Jean Dupont', '2026-05-20 10:00:00', 45.0, 'Débutant', 1),
('Sculpture sur Argile', 'Marie Curie (Artiste)', '2026-06-10 14:00:00', 60.0, 'Intermédiaire', 2),
('Photographie Urbaine', 'Elena Rossi', '2026-07-05 09:30:00', 55.0, 'Expert', 5),
('Design Génératif', 'Abdel Mama', '2026-08-01 16:00:00', 75.0, 'Avancé', 3),
('Peinture à l’huile', 'Marc Chagall Jr', '2026-05-25 11:00:00', 50.0, 'Débutant', 1);

INSERT INTO Artwork (title, type, price, status, id_artist, id_exhibition) VALUES
('Le Penseur Moderne', 'Sculpture', 1200.0, 'EXHIBITED', 1, 1),
('Nuit Étoilée sur Seine', 'Peinture', 850.0, 'SOLD', 2, 1),
('Data Vision', 'Art Numérique', 500.0, 'EXHIBITED', 3, 3),
('Fer Forgé', 'Sculpture', 2100.0, 'EXHIBITED', 4, 3),
('Reflet d’Azur', 'Photographie', 300.0, 'FOR_SALE', 6, 4),
('Symphonie Grise', 'Peinture', 950.0, 'EXHIBITED', 5, 1),
('L’Inconnu de Paris', 'Photographie', 150.0, 'EXHIBITED', 7, 6),
('Abstraction Lyonnaise', 'Peinture', 1100.0, 'EXHIBITED', 8, 2),
('Structure 94', 'Installation', 3000.0, 'EXHIBITED', 9, 3),
('Le Rêve de Montmartre', 'Peinture', 420.0, 'FOR_SALE', 10, 6);

INSERT INTO Regroupe (id_artist, id_community) VALUES
(3, 1),
(9, 1),
(1, 2),
(5, 2),
(2, 3),
(8, 3),
(4, 4),
(6, 5);