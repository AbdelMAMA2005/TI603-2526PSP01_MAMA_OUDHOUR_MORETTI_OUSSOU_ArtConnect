package com.project.artconnect.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.project.artconnect.dao.ArtworkDao;
import com.project.artconnect.model.Artist;
import com.project.artconnect.model.Artwork;
import com.project.artconnect.model.Discipline;
import com.project.artconnect.util.ConnectionManager;

/**
 * JDBC implementation for ArtworkDao.
 * Maps the Artwork table (setup.sql) to Artwork model objects,
 * including the linked Artist via JOIN.
 *
 * Table: Artwork (id_artwork, title, type, price, status, id_artist, id_exhibition)
 * Joined with: Artist (id_artist, name, city, email, birthYear, is_active)
 *
 * OOP-first: the model has no id fields. The database id is used internally
 * only to resolve foreign-key relationships.
 */
public class JdbcArtworkDao implements ArtworkDao {

    /**
     * Fetches all artworks from the database, including their linked Artist.
     */
    @Override
    public List<Artwork> findAll() {
        List<Artwork> artworks = new ArrayList<>();
        String query =
            "SELECT aw.id_artwork, aw.title, aw.type, aw.price, aw.status, " +
            "ar.id_artist, ar.name, ar.city, ar.email, ar.birthYear, ar.is_active, " +
            "d.name as discipline_name " +
            "FROM Artwork aw " +
            "JOIN Artist ar ON aw.id_artist = ar.id_artist " +
            "LEFT JOIN Discipline d ON aw.type = d.name";

        try (Connection conn = ConnectionManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                artworks.add(mapResultSetToArtwork(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all artworks: " + e.getMessage());
            e.printStackTrace();
        }

        return artworks;
    }

    /**
     * Saves a new artwork to the database.
     * Resolves the artist's id_artist internally by matching the artist name.
     */
    @Override
    public void save(Artwork artwork) {
        if (artwork.getArtist() == null) {
            throw new IllegalArgumentException("Impossible d'enregistrer l'œuvre sans artiste. Sélectionnez un artiste.");
        }

        Integer artistId = findArtistId(artwork.getArtist());
        if (artistId == null) {
            throw new IllegalArgumentException("Artiste introuvable en base : " + artwork.getArtist().getName());
        }

        String insertQuery =
            "INSERT INTO Artwork (id_artist, title, type, price, status) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {

            pstmt.setInt(1, artistId);
            pstmt.setString(2, artwork.getTitle());
            pstmt.setString(3, artwork.getType());
            pstmt.setDouble(4, artwork.getPrice());
            pstmt.setString(5, artwork.getStatus() != null
                    ? artwork.getStatus().name()
                    : Artwork.Status.FOR_SALE.name());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erreur SQL lors de l'enregistrement de l'œuvre : " + e.getMessage(), e);
        }
    }

    /**
     * Updates an existing artwork (matched by title – natural key in the model).
     */
    @Override
    public void update(Artwork artwork) {
        String query = "UPDATE Artwork SET type = ?, price = ?, status = ? WHERE title = ?";

        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, artwork.getType());
            pstmt.setDouble(2, artwork.getPrice());
            pstmt.setString(3, artwork.getStatus() != null
                    ? artwork.getStatus().name()
                    : Artwork.Status.FOR_SALE.name());
            pstmt.setString(4, artwork.getTitle());

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Artwork '" + artwork.getTitle() + "' updated successfully.");
            } else {
                System.out.println("No artwork found with title: " + artwork.getTitle());
            }
        } catch (SQLException e) {
            System.err.println("Error updating artwork: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Deletes an artwork by title (natural key in the model).
     */
    @Override
    public void delete(String title) {
        String query = "DELETE FROM Artwork WHERE title = ?";

        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, title);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Artwork '" + title + "' deleted successfully.");
            } else {
                System.out.println("No artwork found with title: " + title);
            }
        } catch (SQLException e) {
            System.err.println("Error deleting artwork: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Finds all artworks by a specific artist name.
     */
    @Override
    public List<Artwork> findByArtistName(String artistName) {
        List<Artwork> artworks = new ArrayList<>();
        String query =
            "SELECT aw.id_artwork, aw.title, aw.type, aw.price, aw.status, " +
            "ar.id_artist, ar.name, ar.city, ar.email, ar.birthYear, ar.is_active, " +
            "d.name as discipline_name " +
            "FROM Artwork aw " +
            "JOIN Artist ar ON aw.id_artist = ar.id_artist " +
            "LEFT JOIN Discipline d ON aw.type = d.name " +
            "WHERE ar.name = ?";

        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, artistName);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    artworks.add(mapResultSetToArtwork(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding artworks by artist: " + e.getMessage());
            e.printStackTrace();
        }

        return artworks;
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Internal helper: resolves id_artist from artist name.
     * IDs stay inside the DAO layer – never exposed on the model.
     */
    private Integer findArtistId(Artist artist) {
        String name = artist.getName();
        String email = artist.getContactEmail();
        String queryByName = "SELECT id_artist FROM Artist WHERE name = ?";

        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(queryByName)) {

            pstmt.setString(1, name);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_artist");
                }
            }

            if (email != null && !email.isBlank()) {
                String queryByEmail = "SELECT id_artist FROM Artist WHERE email = ?";
                try (PreparedStatement pstmtEmail = conn.prepareStatement(queryByEmail)) {
                    pstmtEmail.setString(1, email);
                    try (ResultSet rsEmail = pstmtEmail.executeQuery()) {
                        if (rsEmail.next()) {
                            return rsEmail.getInt("id_artist");
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erreur SQL lors de la résolution de l'artiste : " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Maps a ResultSet row to an Artwork with its embedded Artist.
     */
    private Artwork mapResultSetToArtwork(ResultSet rs) throws SQLException {
        Artwork artwork = new Artwork();
        artwork.setTitle(rs.getString("title"));
        artwork.setType(rs.getString("type"));
        artwork.setPrice(rs.getDouble("price"));

        // Map status enum – values stored as FOR_SALE / SOLD / EXHIBITED
        String statusStr = rs.getString("status");
        if (statusStr != null) {
            try {
                artwork.setStatus(Artwork.Status.valueOf(statusStr.toUpperCase()));
            } catch (IllegalArgumentException e) {
                artwork.setStatus(Artwork.Status.FOR_SALE);
            }
        }

        // Reconstruct Artist object from the joined columns
        Artist artist = new Artist();
        artist.setName(rs.getString("name"));
        artist.setCity(rs.getString("city"));
        artist.setContactEmail(rs.getString("email"));
        int birthYear = rs.getInt("birthYear");
        if (!rs.wasNull()) {
            artist.setBirthYear(birthYear);
        }
        artist.setActive(rs.getBoolean("is_active"));
        artwork.setArtist(artist);

        // Set discipline if available
        String disciplineName = rs.getString("discipline_name");
        if (disciplineName != null) {
            artwork.setDiscipline(new Discipline(disciplineName));
        }

        return artwork;
    }
}
