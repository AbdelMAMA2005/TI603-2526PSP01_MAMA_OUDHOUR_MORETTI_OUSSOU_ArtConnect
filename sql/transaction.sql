-- SCÉNARIO 1 : Inscription atomique à plusieurs événements
DELIMITER //

CREATE PROCEDURE scenario_inscription_groupee(
    IN p_id_artist INT,
    IN p_id_workshop1 INT,
    IN p_id_workshop2 INT
)
BEGIN
    -- Gestionnaire d'erreur : annule tout en cas de problème
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SELECT 'Erreur lors de l''inscription groupée. Opération annulée.' AS Message;
    END;

    START TRANSACTION;

    -- Inscription au premier workshop (via une table de participation imaginaire ou une action métier)
    -- Ici, nous simulons l'affectation de l'artiste à des entités liées
    INSERT INTO Regroupe (id_community, id_artist) 
    SELECT id_community, p_id_artist FROM Community WHERE id_community = p_id_workshop1;

    INSERT INTO Regroupe (id_community, id_artist) 
    SELECT id_community, p_id_artist FROM Community WHERE id_community = p_id_workshop2;

    COMMIT;
    SELECT 'Artiste inscrit avec succès aux événements.' AS Message;
END; //

DELIMITER ;

-- SCÉNARIO 2 : Achat d’une œuvre avec verrouillage

DELIMITER //
CREATE PROCEDURE scenario_achat_oeuvre(
    IN p_id_artwork INT
)
BEGIN
    DECLARE v_status VARCHAR(50);
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SELECT 'Échec de l''achat : problème technique.' AS Message;
    END;

    START TRANSACTION;
    -- Vérification de la disponibilité avec verrouillage (FOR UPDATE)
    SELECT status INTO v_status 
    FROM Artwork 
    WHERE id_artwork = p_id_artwork 
    FOR UPDATE;
    IF v_status = 'Disponible' THEN
        -- Mise à jour du statut
        UPDATE Artwork 
        SET status = 'Vendu' 
        WHERE id_artwork = p_id_artwork;
        -- (Optionnel) Ici vous pourriez insérer dans une table 'Ventes'
        COMMIT;
        SELECT 'Achat confirmé !' AS Message;
    ELSE
        ROLLBACK;
        SELECT 'Erreur : L''œuvre n''est plus disponible.' AS Message;
    END IF;
END; //

DELIMITER ;

-- SCÉNARIO 3 : Création d’exposition collective et inscription
DELIMITER //

CREATE PROCEDURE scenario_creation_expo_collective(
    IN p_title VARCHAR(255),
    IN p_theme VARCHAR(255),
    IN p_date DATE,
    IN p_id_gallery INT,
    IN p_id_artist INT,
    IN p_artwork_name VARCHAR(255)
)
BEGIN
    DECLARE v_new_expo_id INT;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SELECT 'Erreur : Impossible de créer l''exposition collective.' AS Message;
    END;
    START TRANSACTION;
    -- 1. Création de l'exposition
        INSERT INTO Exhibition (title, theme, startDate, id_gallery)
    VALUES (p_title, p_theme, p_date, p_id_gallery);
    SET v_new_expo_id = LAST_INSERT_ID();
    -- 2. Création automatique de l'œuvre associée
    INSERT INTO Artwork (title, type, status, id_artist, id_exhibition)
    VALUES (p_artwork_name, 'Peinture', 'Exposé', p_id_artist, v_new_expo_id);

    -- 3. Note : Pas de table audit selon vos instructions précédentes, 
    -- mais l'action est atomique ici.
    COMMIT;
    SELECT 'Exposition et œuvres créées avec succès.' AS Message;
END; //

DELIMITER ;

-- SCÉNARIO 4 : Transfert atomique d’une œuvre

DELIMITER //
CREATE PROCEDURE scenario_transfert_oeuvre(
    IN p_id_artwork INT,
    IN p_id_target_exhibition INT
)
BEGIN
    DECLARE v_exists INT;
    DECLARE v_status VARCHAR(50);
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SELECT 'Erreur lors du transfert.' AS Message;
    END;
    START TRANSACTION;
    -- 1. Vérifier l'existence et le statut de l'œuvre (Verrouillage)
    SELECT status INTO v_status 
    FROM Artwork 
    WHERE id_artwork = p_id_artwork 
    FOR UPDATE;
    -- 2. Vérifier si l'exposition de destination existe
    SELECT COUNT(*) INTO v_exists 
    FROM Exhibition 
    WHERE id_exhibition = p_id_target_exhibition;
    IF v_status != 'Vendu' AND v_exists > 0 THEN
        -- 3. Effectuer le transfert
        UPDATE Artwork 
        SET id_exhibition = p_id_target_exhibition 
        WHERE id_artwork = p_id_artwork;
        COMMIT;
        SELECT 'Transfert réussi.' AS Message;
    ELSE
        ROLLBACK;
        SELECT 'Transfert annulé : Œuvre vendue ou exposition inexistante.' AS Message;
    END IF;
END; //
DELIMITER ;
