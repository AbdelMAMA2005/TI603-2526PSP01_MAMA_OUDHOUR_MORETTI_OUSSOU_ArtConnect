DROP DATABASE IF EXISTS ArtConnect;
CREATE DATABASE ArtConnect;
USE ArtConnect;

-- ========================
-- 0. USER
-- ========================
CREATE TABLE User (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'ARTIST', 'MEMBER') DEFAULT 'MEMBER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL,
    is_active BOOLEAN DEFAULT TRUE,
    CONSTRAINT chk_email_user CHECK (email LIKE '%@%')
);

-- ========================
-- 1. GALLERY
-- ========================
CREATE TABLE Gallery (
    id_gallery INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    localisation VARCHAR(255),
    rating FLOAT CHECK (rating >= 0 AND rating <= 5)
);

-- ========================
-- 2. ARTIST (LIÉ À USER)
-- ========================
CREATE TABLE Artist (
    id_artist INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    city VARCHAR(255),
    email VARCHAR(255),
    bio TEXT,
    birthYear INT,
    is_active BOOLEAN DEFAULT TRUE,

    id_user INT NOT NULL UNIQUE,

    CONSTRAINT chk_email CHECK (email LIKE '%@%'),

    FOREIGN KEY (id_user)
        REFERENCES User(id_user)
        ON DELETE CASCADE
);

-- ========================
--  TRIGGER : VÉRIFIER ROLE = ARTIST
-- ========================

DELIMITER $$

CREATE TRIGGER check_user_role_before_insert_artist
BEFORE INSERT ON Artist
FOR EACH ROW
BEGIN
    DECLARE user_role VARCHAR(20);

    -- récupérer le rôle du user
    SELECT role INTO user_role
    FROM User
    WHERE id_user = NEW.id_user;

    -- vérifier qu'il existe
    IF user_role IS NULL THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Erreur : User inexistant.';
    END IF;

    -- vérifier que c'est bien un ARTIST
    IF user_role != 'ARTIST' THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Erreur : Le user doit être de rôle ARTIST.';
    END IF;
END$$

-- ========================
-- TRIGGER UPDATE
-- ========================
CREATE TRIGGER check_user_role_before_update_artist
BEFORE UPDATE ON Artist
FOR EACH ROW
BEGIN
    DECLARE user_role VARCHAR(20);

    SELECT role INTO user_role
    FROM User
    WHERE id_user = NEW.id_user;

    IF user_role != 'ARTIST' THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Erreur : Le user doit être de rôle ARTIST.';
    END IF;
END$$

DELIMITER ;



-- ========================
-- 2b. DISCIPLINE
-- ========================
CREATE TABLE IF NOT EXISTS Discipline (
    id_discipline INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- ========================
-- 2c. ARTIST_DISCIPLINE
-- ========================
CREATE TABLE IF NOT EXISTS Artist_Discipline (
    id_artist INT NOT NULL,
    id_discipline INT NOT NULL,
    PRIMARY KEY (id_artist, id_discipline),
    FOREIGN KEY (id_artist) REFERENCES Artist(id_artist) ON DELETE CASCADE,
    FOREIGN KEY (id_discipline) REFERENCES Discipline(id_discipline) ON DELETE CASCADE
);

-- ========================
-- 3. EXHIBITION
-- ========================
CREATE TABLE IF NOT EXISTS Exhibition (
    id_exhibition INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    theme VARCHAR(255),
    startDate DATE,
    id_gallery INT,
    FOREIGN KEY (id_gallery) REFERENCES Gallery(id_gallery) ON DELETE SET NULL
);

-- ========================
-- 4. ARTWORK
-- ========================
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

-- ========================
-- 5. WORKSHOP
-- ========================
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

-- ========================
-- 6. COMMUNITY
-- ========================
CREATE TABLE IF NOT EXISTS Community (
    id_community INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    city VARCHAR(255),
    email VARCHAR(255),
    id_user INT UNIQUE,
    
    CONSTRAINT chk_email_comm CHECK (email LIKE '%@%'),
    FOREIGN KEY (id_user) REFERENCES User(id_user) ON DELETE SET NULL
);

-- ========================
-- 7. REGROUPE
-- ========================
CREATE TABLE IF NOT EXISTS Regroupe (
    id_artist INT NOT NULL,
    id_community INT NOT NULL,
    PRIMARY KEY (id_artist, id_community),
    FOREIGN KEY (id_artist) REFERENCES Artist(id_artist) ON DELETE CASCADE,
    FOREIGN KEY (id_community) REFERENCES Community(id_community) ON DELETE CASCADE
);

-- ========================
-- 8. ACTIVITY LOG
-- ========================
CREATE TABLE IF NOT EXISTS ActivityLog (
    id_log INT AUTO_INCREMENT PRIMARY KEY,
    entity_type VARCHAR(50),
    entity_id INT,
    action VARCHAR(255),
    action_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ========================
-- 9. LOGIN HISTORY (OPTIONNEL)
-- ========================
CREATE TABLE IF NOT EXISTS LoginHistory (
    id_login INT AUTO_INCREMENT PRIMARY KEY,
    id_user INT,
    login_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(50),
    FOREIGN KEY (id_user) REFERENCES User(id_user) ON DELETE CASCADE
);