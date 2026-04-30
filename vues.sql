USE ArtConnect;

-- Vue pour l'onglet Discover (Mélange des Expos et Ateliers)
CREATE OR REPLACE VIEW View_Discover AS
SELECT 
    id_exhibition AS ID, 
    title AS Title, 
    theme AS Theme, 
    (SELECT name FROM Gallery WHERE id_gallery = Exhibition.id_gallery) AS Gallery,
    'Exhibition' AS Category, 
    CAST(startDate AS DATETIME) AS EventDate
FROM Exhibition
UNION ALL
SELECT 
    id_workshop AS ID, 
    title AS Title, 
    level AS Theme, 
    (SELECT name FROM Gallery WHERE id_gallery = Workshop.id_gallery) AS Gallery,
    'Workshop' AS Category, 
    date_ AS EventDate
FROM Workshop;

-- Vue pour l'onglet Artworks
CREATE OR REPLACE VIEW View_Artworks_Tab AS
SELECT 
    id_artwork, 
    title AS Artwork_Name, 
    type AS Type, 
    price AS Price, 
    status AS Status, 
    id_artist
FROM Artwork;

-- Vue pour l'onglet Exhibitions
CREATE OR REPLACE VIEW View_Exhibition_Details AS
SELECT 
    id_exhibition, 
    title AS Title, 
    theme AS Theme, 
    startDate AS Start_Date, 
    id_gallery
FROM Exhibition;
