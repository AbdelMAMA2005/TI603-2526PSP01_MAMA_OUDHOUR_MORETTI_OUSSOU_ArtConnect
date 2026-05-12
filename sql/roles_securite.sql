DROP ROLE IF EXISTS 'role_admin';
DROP ROLE IF EXISTS 'role_app_user';

-- Création des rôles
CREATE ROLE 'role_admin';
CREATE ROLE 'role_app_user'; 

-- Droits de l'administrateur
GRANT ALL PRIVILEGES ON ArtConnect.* TO 'role_admin'; 

-- Droits de l'utilisateur application (lecture limitée)
GRANT SELECT ON ArtConnect.View_Discover TO 'role_app_user';
GRANT SELECT ON ArtConnect.View_Artworks_Tab TO 'role_app_user'; 
GRANT SELECT ON ArtConnect.View_Exhibition_Details TO 'role_app_user'; 
GRANT SELECT ON ArtConnect.Artist TO 'role_app_user'; 
