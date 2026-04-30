-- Database Setup Script for ArtConnect Pro
-- Target: MySQL 8.0+

CREATE DATABASE IF NOT EXISTS ArtConnect;
USE ArtConnect;

-- 1. Gallery Table
CREATE TABLE IF NOT EXISTS Gallery (
    id_gallery INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    localisation VARCHAR(255),
    rating FLOAT
);

-- 2. Artist Table
CREATE TABLE IF NOT EXISTS Artist (
    id_artist INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    city VARCHAR(255),
    email VARCHAR(255),
    birthYear INT,
    is_active BOOLEAN DEFAULT TRUE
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
    title VARCHAR(255) NOT NULL, -- Fixed typo from 'tite'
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
    price DECIMAL(10, 2),
    status VARCHAR(50), -- FOR_SALE, SOLD, EXHIBITED
    id_artist INT,
    id_exhibition INT,
    FOREIGN KEY (id_artist) REFERENCES Artist(id_artist) ON DELETE CASCADE,
    FOREIGN KEY (id_exhibition) REFERENCES Exhibition(id_exhibition) ON DELETE SET NULL
);

-- 5. Workshop Table
CREATE TABLE IF NOT EXISTS Workshop (
    id_workshop INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    instructor VARCHAR(255), -- Name of the instructor (Artist name)
    date_ DATETIME,
    price DECIMAL(10, 2),
    level VARCHAR(100),
    id_gallery INT,
    FOREIGN KEY (id_gallery) REFERENCES Gallery(id_gallery) ON DELETE CASCADE
);

-- 6. Community Member Table
CREATE TABLE IF NOT EXISTS Community (
    id_community INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    city VARCHAR(255),
    email VARCHAR(255)
);

-- Sample Data
INSERT INTO Gallery (name, localisation, rating) VALUES 
('Lumina Art Space', 'Paris, France', 4.8),
('Urban Canvas Gallery', 'Berlin, Germany', 4.5);

INSERT INTO Artist (name, city, email, birthYear) VALUES 
('Vincent van Gogh', 'Auvers-sur-Oise', 'vincent@art.com', 1853),
('Claude Monet', 'Giverny', 'claude@art.com', 1840);

INSERT INTO Discipline (name) VALUES
('Painting'),
('Sculpture'),
('Photography'),
('Digital Art'),
('Music'),
('Drawing'),
('Ceramics'),
('Illustration');

-- Van Gogh → Painting, Drawing
INSERT INTO Artist_Discipline (id_artist, id_discipline) VALUES (1, 1), (1, 6);
-- Monet → Painting
INSERT INTO Artist_Discipline (id_artist, id_discipline) VALUES (2, 1);

INSERT INTO Artwork (title, type, price, status, id_artist) VALUES 
('Starry Night', 'Painting', 1000000.00, 'EXHIBITED', 1),
('Water Lilies', 'Painting', 2000000.00, 'FOR_SALE', 2);
