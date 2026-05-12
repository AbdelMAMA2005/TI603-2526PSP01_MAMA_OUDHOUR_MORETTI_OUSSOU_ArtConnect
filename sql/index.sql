USE ArtConnect;

-- Optimisation onglet Artworks
CREATE INDEX idx_artwork_type_status ON Artwork(type, status); 

-- Optimisation onglet Discover et Exhibition
CREATE INDEX idx_exhibition_date ON Exhibition(startDate);
CREATE INDEX idx_workshop_date ON Workshop(date_); 

-- Optimisation recherche Artistes
CREATE INDEX idx_artist_name ON Artist(name); 
CREATE INDEX idx_artist_city ON Artist(city); 

-- Optimisation classement Galeries
CREATE INDEX idx_gallery_rating ON Gallery(rating); 

-- Optimisation relations communautés
CREATE INDEX idx_regroupe_artist ON Regroupe(id_artist); 
CREATE INDEX idx_regroupe_community ON Regroupe(id_community); 