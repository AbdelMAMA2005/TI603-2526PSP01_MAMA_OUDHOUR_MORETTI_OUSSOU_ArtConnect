package com.project.artconnect.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.project.artconnect.dao.ArtistDao;
import com.project.artconnect.model.Artist;
import com.project.artconnect.model.Discipline;
import com.project.artconnect.util.ConnectionManager;

/**
 * JDBC implementation for ArtistDao.
 * Maps the Artist table (setup.sql) to Artist model objects.
 * Also manages the Discipline and Artist_Discipline tables for discipline support.
 *
 * Table: Artist (id_artist, name, city, email, birthYear, is_active)
 * Object identity is determined by `name` (OOP-first, no id in model).
 */
public class JdbcArtistDao implements ArtistDao {

    /**
     * Fetches all artists from the database.
     */
    @Override
    public List<Artist> findAll() {
        List<Artist> artists = new ArrayList<>();
        String query = "SELECT id_artist, name, bio, city, email, birthYear, is_active FROM Artist";

        try (Connection conn = ConnectionManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                artists.add(mapResultSetToArtist(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all artists: " + e.getMessage());
            e.printStackTrace();
        }

        return artists;
    }

    /**
     * Saves a new artist to the database.
     */

@Override
public void save(Artist artist) {

    if (artist == null) {
        throw new IllegalArgumentException("L'artiste ne peut pas être null.");
    }

    String email = artist.getContactEmail();
    if (email == null || email.isBlank() || !email.contains("@")) {
        throw new IllegalArgumentException("Email artiste invalide.");
    }

    Integer userId = resolveArtistUserId(email);
    if (userId == null) {
        throw new IllegalArgumentException("Impossible de résoudre ou créer l'utilisateur ARTIST pour : " + email);
    }

    String query = "INSERT INTO Artist (name, bio, city, email, birthYear, is_active, id_user) "
                 + "VALUES (?, ?, ?, ?, ?, ?, ?)";

    try (Connection conn = ConnectionManager.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(query)) {

        pstmt.setString(1, artist.getName());
        pstmt.setString(2, artist.getBio());
        pstmt.setString(3, artist.getCity());
        pstmt.setString(4, email);

        if (artist.getBirthYear() != null) {
            pstmt.setInt(5, artist.getBirthYear());
        } else {
            pstmt.setNull(5, java.sql.Types.INTEGER);
        }

        pstmt.setBoolean(6, artist.isActive());
        pstmt.setInt(7, userId);

        pstmt.executeUpdate();
        System.out.println("✓ Artiste '" + artist.getName() + "' créé avec succès (email: " + email + ")");

    } catch (SQLException e) {
        throw new RuntimeException("Erreur SQL lors de l'enregistrement de l'artiste : " + e.getMessage(), e);
    }
}


    /**
     * Updates an existing artist in the database.
     * Identifies the artist by name (natural key in the OOP model).
     * Search is case-insensitive and trims whitespace.
     */
    @Override
    public void update(Artist artist) {
        String query = "UPDATE Artist SET bio = ?, city = ?, email = ?, birthYear = ?, is_active = ? WHERE LOWER(TRIM(name)) = LOWER(?)";

        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, artist.getBio());
            pstmt.setString(2, artist.getCity());
            pstmt.setString(3, artist.getContactEmail() != null ? artist.getContactEmail().trim() : null);
            if (artist.getBirthYear() != null) {
                pstmt.setInt(4, artist.getBirthYear());
            } else {
                pstmt.setNull(4, java.sql.Types.INTEGER);
            }
            pstmt.setBoolean(5, artist.isActive());
            pstmt.setString(6, artist.getName().trim());

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("✓ Artist '" + artist.getName() + "' updated successfully.");
            } else {
                System.out.println("✗ No artist found with name: " + artist.getName());
            }
        } catch (SQLException e) {
            System.err.println("Error updating artist: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Deletes an artist by name.
     * Search is case-insensitive and trims whitespace.
     */
    @Override
    public void delete(String artistName) {
        String query = "DELETE FROM Artist WHERE LOWER(TRIM(name)) = LOWER(?)";

        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, artistName.trim());
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✓ Artist '" + artistName + "' deleted successfully.");
            } else {
                System.out.println("✗ No artist found with name: " + artistName);
            }
        } catch (SQLException e) {
            System.err.println("Error deleting artist: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Finds all artists from a specific city.
     */
    @Override
    public List<Artist> findByCity(String city) {
        List<Artist> artists = new ArrayList<>();
        String query = "SELECT id_artist, name, bio, city, email, birthYear, is_active FROM Artist WHERE city = ?";

        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, city);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    artists.add(mapResultSetToArtist(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding artists by city: " + e.getMessage());
            e.printStackTrace();
        }

        return artists;
    }

    /**
     * Helper: maps a ResultSet row to an Artist object and loads its disciplines.
     * The id_artist column is read internally for relational mapping
     * but is NOT exposed on the model (OOP-first design).
     */
    private Artist mapResultSetToArtist(ResultSet rs) throws SQLException {
        Artist artist = new Artist();
        int idArtist = rs.getInt("id_artist");
        artist.setName(rs.getString("name"));
        artist.setBio(rs.getString("bio"));
        artist.setCity(rs.getString("city"));
        artist.setContactEmail(rs.getString("email"));
        int birthYear = rs.getInt("birthYear");
        if (!rs.wasNull()) {
            artist.setBirthYear(birthYear);
        }
        artist.setActive(rs.getBoolean("is_active"));
        // Load disciplines from the join table
        artist.setDisciplines(loadDisciplinesForArtist(idArtist));
        return artist;
    }

    /**
     * Loads the disciplines linked to an artist via Artist_Discipline.
     */
    private List<Discipline> loadDisciplinesForArtist(int idArtist) {
        List<Discipline> disciplines = new ArrayList<>();
        String query = "SELECT d.name FROM Discipline d "
                + "JOIN Artist_Discipline ad ON d.id_discipline = ad.id_discipline "
                + "WHERE ad.id_artist = ?";
        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, idArtist);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    disciplines.add(new Discipline(rs.getString("name")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading disciplines for artist id=" + idArtist + ": " + e.getMessage());
        }
        return disciplines;
    }

    private Integer resolveArtistUserId(String email) {
        String query = "SELECT id_user, role FROM User WHERE LOWER(TRIM(email)) = LOWER(?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, email.trim());

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {
                    String role = rs.getString("role");
                    
                    if (role == null || !role.equalsIgnoreCase("ARTIST")) {
                        // User trouvé mais mauvais rôle
                        throw new IllegalArgumentException(
                            "Un utilisateur existe avec cet email mais le rôle est '" + role + 
                            "' au lieu de 'ARTIST'. Email : " + email
                        );
                    }
                    
                    int userId = rs.getInt("id_user");
                    System.out.println("✓ Utilisateur ARTIST existant trouvé : id=" + userId + ", email=" + email);
                    return userId;
                }
                
                // User n'existe pas -> on le crée automatiquement
                return createArtistUser(conn, email);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erreur SQL lors de la résolution du user ARTIST : " + e.getMessage(), e);
        }
    }

    /**
     * Creates a new user with ARTIST role in the database.
     */
    private Integer createArtistUser(Connection conn, String email) throws SQLException {
        // Génération d'un username basé sur l'email
        String username = email.split("@")[0]; // exemple: "pierre" from "pierre@email.com"
        
        // Vérifier que le username n'existe pas déjà
        String checkUsernameQuery = "SELECT COUNT(*) as count FROM User WHERE username = ?";
        try (PreparedStatement checkStmt = conn.prepareStatement(checkUsernameQuery)) {
            checkStmt.setString(1, username);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt("count") > 0) {
                    username = username + "_" + System.currentTimeMillis();
                }
            }
        }

        String insertQuery = "INSERT INTO User (username, email, password_hash, role, is_active) VALUES (?, ?, ?, 'ARTIST', TRUE)";
        try (PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {
            pstmt.setString(1, username);
            pstmt.setString(2, email);
            pstmt.setString(3, "default_hash"); // Hash par défaut

            pstmt.executeUpdate();
            
            // Récupérer l'ID du user créé
            String lastIdQuery = "SELECT LAST_INSERT_ID() as id";
            try (PreparedStatement lastIdStmt = conn.prepareStatement(lastIdQuery);
                 ResultSet rs = lastIdStmt.executeQuery()) {
                if (rs.next()) {
                    int userId = rs.getInt("id");
                    System.out.println("✓ Nouvel utilisateur ARTIST créé automatiquement : id=" + userId + ", username=" + username + ", email=" + email);
                    return userId;
                }
            }
        }

        throw new RuntimeException("Impossible de créer l'utilisateur ARTIST");
    }

    /**
     * Returns all distinct disciplines stored in the Discipline table.
     * Used to populate the filter ComboBox in the UI.
     */
    @Override
    public List<Discipline> getAllDisciplines() {
        List<Discipline> disciplines = new ArrayList<>();
        String query = "SELECT name FROM Discipline ORDER BY name";
        try (Connection conn = ConnectionManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                disciplines.add(new Discipline(rs.getString("name")));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching disciplines: " + e.getMessage());
            e.printStackTrace();
        }
        return disciplines;
    }

    /**
     * Returns artists linked to the given discipline name via Artist_Discipline.
     * Falls back to findAll() when disciplineName is null or blank.
     */
    @Override
    public List<Artist> findByDiscipline(String disciplineName) {
        if (disciplineName == null || disciplineName.isBlank()) {
            return findAll();
        }
        List<Artist> artists = new ArrayList<>();
        String query = "SELECT a.id_artist, a.name, a.bio, a.city, a.email, a.birthYear, a.is_active "
                + "FROM Artist a "
                + "JOIN Artist_Discipline ad ON a.id_artist = ad.id_artist "
                + "JOIN Discipline d ON ad.id_discipline = d.id_discipline "
                + "WHERE d.name = ?";
        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, disciplineName);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    artists.add(mapResultSetToArtist(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding artists by discipline: " + e.getMessage());
            e.printStackTrace();
        }
        return artists;
    }

    /**
     * Replaces all discipline associations for an artist (delete + re-insert).
     * Looks up discipline id by name; skips unknown discipline names.
     * Artist search is case-insensitive and trims whitespace.
     */
    @Override
    public void saveDisciplines(Artist artist) {
        // Step 1: resolve id_artist by name (case-insensitive, trim whitespace)
        String selectId = "SELECT id_artist FROM Artist WHERE LOWER(TRIM(name)) = LOWER(?)";
        int idArtist = -1;
        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement ps = conn.prepareStatement(selectId)) {
            ps.setString(1, artist.getName().trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    idArtist = rs.getInt("id_artist");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error resolving artist id for discipline save: " + e.getMessage());
            return;
        }
        if (idArtist == -1) {
            System.err.println("✗ saveDisciplines: artist '" + artist.getName() + "' not found in DB.");
            return;
        }

        final int finalId = idArtist;
        // Step 2: delete existing associations
        String deleteLinks = "DELETE FROM Artist_Discipline WHERE id_artist = ?";
        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement ps = conn.prepareStatement(deleteLinks)) {
            ps.setInt(1, finalId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error clearing disciplines for artist: " + e.getMessage());
            return;
        }

        // Step 3: insert new associations
        String insertLink = "INSERT IGNORE INTO Artist_Discipline (id_artist, id_discipline) "
                + "SELECT ?, id_discipline FROM Discipline WHERE name = ?";
        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement ps = conn.prepareStatement(insertLink)) {
            for (Discipline d : artist.getDisciplines()) {
                ps.setInt(1, finalId);
                ps.setString(2, d.getName());
                ps.addBatch();
            }
            ps.executeBatch();
            System.out.println("✓ Disciplines saved for artist '" + artist.getName() + "'.");
        } catch (SQLException e) {
            System.err.println("Error saving disciplines: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
