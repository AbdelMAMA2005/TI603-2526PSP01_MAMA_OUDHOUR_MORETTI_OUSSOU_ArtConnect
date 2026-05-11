-- Database Setup Script for ArtConnect Pro
-- Target: MySQL 8.0+

CREATE DATABASE IF NOT EXISTS ArtConnect;
USE ArtConnect;

-- 1. Gallery Table
CREATE TABLE IF NOT EXISTS Gallery (
    id_gallery INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    localisation VARCHAR(255),
    rating FLOAT CHECK (rating >= 0 AND rating <= 5)
);

-- 2. Artist Table
CREATE TABLE IF NOT EXISTS Artist (
    id_artist INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    city VARCHAR(255),
    email VARCHAR(255),
    birthYear INT,
    is_active BOOLEAN DEFAULT TRUE,
    CONSTRAINT chk_email CHECK (email LIKE '%@%')
);

-- 2b. Discipline Table
CREATE TABLE IF NOT EXISTS Discipline (
    id_discipline INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- 2c. Artist_Discipline (junction table N:N)
CREATE TABLE IF NOT EXISTS Artist_Discipline (
    id_artist INT NOT NULL,
    id_discipline INT NOT NULL,
    PRIMARY KEY (id_artist, id_discipline),
    FOREIGN KEY (id_artist) REFERENCES Artist(id_artist) ON DELETE CASCADE,
    FOREIGN KEY (id_discipline) REFERENCES Discipline(id_discipline) ON DELETE CASCADE
);

-- 3. Exhibition Table
CREATE TABLE IF NOT EXISTS Exhibition (
    id_exhibition INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    theme VARCHAR(255),
    startDate DATE,
    id_gallery INT,
    FOREIGN KEY (id_gallery) REFERENCES Gallery(id_gallery) ON DELETE SET NULL
);

-- 4. Artwork Table
CREATE TABLE IF NOT EXISTS Artwork (
    id_artwork INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    type VARCHAR(100),
    price DECIMAL(10, 2) CHECK (price >= 0),
    status VARCHAR(50) DEFAULT 'FOR_SALE', -- FOR_SALE, SOLD, EXHIBITED
    id_artist INT,
    id_exhibition INT,
    FOREIGN KEY (id_artist) REFERENCES Artist(id_artist) ON DELETE CASCADE,
    FOREIGN KEY (id_exhibition) REFERENCES Exhibition(id_exhibition) ON DELETE SET NULL
);

-- 5. Workshop Table
CREATE TABLE IF NOT EXISTS Workshop (
    id_workshop INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    instructor VARCHAR(255),
    date_ DATETIME,
    price DECIMAL(10, 2) CHECK (price >= 0),
    level VARCHAR(100),
    id_gallery INT,
    FOREIGN KEY (id_gallery) REFERENCES Gallery(id_gallery) ON DELETE CASCADE
);

-- 6. Community Member Table
CREATE TABLE IF NOT EXISTS Community (
    id_community INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    city VARCHAR(255),
    email VARCHAR(255) CHECK (email LIKE '%@%')
);

-- 7. Regroupe (junction table N:N)
CREATE TABLE IF NOT EXISTS Regroupe (
    id_artist INT NOT NULL,
    id_community INT NOT NULL,
    PRIMARY KEY (id_artist, id_community),
    FOREIGN KEY (id_artist) REFERENCES Artist(id_artist) ON DELETE CASCADE,
    FOREIGN KEY (id_community) REFERENCES Community(id_community) ON DELETE CASCADE
);

-- 8. Activity Log Table
CREATE TABLE IF NOT EXISTS ActivityLog (
    id_log INT AUTO_INCREMENT PRIMARY KEY,
    entity_type VARCHAR(50),
    entity_id INT,
    action VARCHAR(255),
    action_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------
-- TRIGGERS
-- ---------------------------------------------------------

DELIMITER //

-- Trigger to log artwork status changes
CREATE TRIGGER after_artwork_update
AFTER UPDATE ON Artwork
FOR EACH ROW
BEGIN
    IF OLD.status <> NEW.status THEN
        INSERT INTO ActivityLog (entity_type, entity_id, action)
        VALUES ('Artwork', NEW.id_artwork, CONCAT('Status changed from ', OLD.status, ' to ', NEW.status));
    END IF;
END //

-- Trigger to validate artist birth year
CREATE TRIGGER before_artist_insert
BEFORE INSERT ON Artist
FOR EACH ROW
BEGIN
    IF NEW.birthYear > YEAR(CURDATE()) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Birth year cannot be in the future';
    END IF;
END //

DELIMITER ;

-- ---------------------------------------------------------
-- PROCEDURES
-- ---------------------------------------------------------

DELIMITER //

-- Procedure to sell an artwork
CREATE PROCEDURE sp_SellArtwork(IN p_artwork_id INT)
BEGIN
    UPDATE Artwork SET status = 'SOLD' WHERE id_artwork = p_artwork_id;
END //

-- Procedure to get artist statistics
CREATE PROCEDURE sp_GetArtistStats(IN p_artist_id INT, OUT p_artwork_count INT, OUT p_total_value DECIMAL(10,2))
BEGIN
    SELECT COUNT(*), SUM(price) 
    INTO p_artwork_count, p_total_value
    FROM Artwork 
    WHERE id_artist = p_artist_id;
END //

DELIMITER ;

