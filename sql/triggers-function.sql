USE ArtConnect;

DELIMITER //

-- DÉCLENCHEURS DE COHÉRENCE DES DATES


-- Empêche d'ajouter une exposition dont la date de début est antérieure à aujourd'hui 
CREATE TRIGGER check_exhibition_date BEFORE INSERT ON Exhibition
FOR EACH ROW
BEGIN
    IF NEW.startDate < CURDATE() THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Erreur : La date de début ne peut pas être dans le passé.';
    END IF;
END; //

-- Empêche de modifier une exposition pour lui donner une date de début passée
CREATE TRIGGER check_exhibition_date_update BEFORE UPDATE ON Exhibition
FOR EACH ROW
BEGIN
    IF NEW.startDate < CURDATE() THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Erreur : Impossible de modifier vers une date passée.';
    END IF;
END; //

-- Empêche d'ajouter un workshop dont la date est déjà dépassée 
CREATE TRIGGER check_workshop_date BEFORE INSERT ON Workshop
FOR EACH ROW
BEGIN
    IF NEW.date_ < CURDATE() THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Erreur : La date du workshop est déjà passée.';
    END IF;
END; //

-- Empêche de modifier un workshop pour lui donner une date passée 
CREATE TRIGGER check_workshop_date_update BEFORE UPDATE ON Workshop
FOR EACH ROW
BEGIN
    IF NEW.date_ < CURDATE() THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Erreur : Impossible de déplacer le workshop à une date passée.';
    END IF;
END; //

-- FONCTIONS ET PROCÉDURES

-- Procédure : crée une exposition puis ajoute automatiquement une œuvre associée [cite: 286]
CREATE PROCEDURE create_exhibition_with_artist(
    IN p_title VARCHAR(255),
    IN p_theme VARCHAR(255),
    IN p_start_date DATE,
    IN p_id_gallery INT,
    IN p_id_artist INT,
    IN p_artwork_title VARCHAR(255)
)
BEGIN
    DECLARE v_exhibition_id INT;
    START TRANSACTION;
    
    -- Insertion de l'exposition
        INSERT INTO Exhibition (title, theme, startDate, id_gallery)
    VALUES (p_title, p_theme, p_start_date, p_id_gallery);
    
    SET v_exhibition_id = LAST_INSERT_ID();
    
    -- Ajout automatique de l'œuvre associée pour l'artiste
    INSERT INTO Artwork (title, id_artist, id_exhibition, status)
    VALUES (p_artwork_title, p_id_artist, v_exhibition_id, 'Exposé');
    
    COMMIT;
END; //

-- Fonction : retourne le nombre d'œuvres (artistes participants) d'une exposition
CREATE FUNCTION get_participants_count(p_exhibition_id INT) 
RETURNS INT
DETERMINISTIC
BEGIN
    DECLARE v_count INT;
    SELECT COUNT(*) INTO v_count FROM Artwork WHERE id_exhibition = p_exhibition_id;
    RETURN v_count;
END; //

-- Fonction : artistes des communautés dans la même ville que la galerie du workshop
CREATE FUNCTION get_workshop_participants(p_workshop_id INT) 
RETURNS INT
DETERMINISTIC
BEGIN
    DECLARE v_count INT;
    SELECT COUNT(DISTINCT r.id_artist) INTO v_count
    FROM Workshop w
    JOIN Gallery g ON w.id_gallery = g.id_gallery
    JOIN Community c ON g.localisation = c.city
    JOIN Regroupe r ON c.id_community = r.id_community
    WHERE w.id_workshop = p_workshop_id;
    RETURN v_count;
END; //

DELIMITER ;