package com.project.artconnect.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.project.artconnect.dao.ExhibitionDao;
import com.project.artconnect.model.Exhibition;
import com.project.artconnect.model.Gallery;
import com.project.artconnect.util.ConnectionManager;

/**
 * JDBC implementation for ExhibitionDao.
 * Maps the Exhibition table (setup.sql) to Exhibition model objects,
 * including the linked Gallery via JOIN.
 *
 * Table: Exhibition (id_exhibition, title, theme, startDate, id_gallery)
 * Joined with: Gallery (id_gallery, name, localisation, rating)
 *
 * OOP-first: id_exhibition and id_gallery are used only inside this DAO.
 */
public class JdbcExhibitionDao implements ExhibitionDao {

    /**
     * Fetches all exhibitions from the database, including their linked Gallery.
     */
    @Override
    public List<Exhibition> findAll() {
        List<Exhibition> exhibitions = new ArrayList<>();
        String query =
            "SELECT e.id_exhibition, e.title, e.startDate, e.theme, " +
            "g.id_gallery, g.name, g.localisation, g.rating " +
            "FROM Exhibition e " +
            "JOIN Gallery g ON e.id_gallery = g.id_gallery";

        try (Connection conn = ConnectionManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                exhibitions.add(mapResultSetToExhibition(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all exhibitions: " + e.getMessage());
            e.printStackTrace();
        }

        return exhibitions;
    }

    /**
     * Saves a new exhibition to the database.
     * Resolves id_gallery internally by matching the gallery name.
     */
    @Override
    public void save(Exhibition exhibition) {
        if (exhibition.getGallery() == null) {
            System.err.println("Cannot save exhibition without a gallery.");
            return;
        }

        Integer galleryId = findGalleryIdByName(exhibition.getGallery().getName());
        if (galleryId == null) {
            System.err.println("Gallery not found in DB: " + exhibition.getGallery().getName());
            return;
        }

        String insertQuery =
            "INSERT INTO Exhibition (id_gallery, title, theme, startDate) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(insertQuery)) {

            pstmt.setInt(1, galleryId);
            pstmt.setString(2, exhibition.getTitle());
            pstmt.setString(3, exhibition.getTheme());
            if (exhibition.getStartDate() != null) {
                pstmt.setDate(4, java.sql.Date.valueOf(exhibition.getStartDate()));
            } else {
                pstmt.setNull(4, java.sql.Types.DATE);
            }

            pstmt.executeUpdate();
            System.out.println("Exhibition '" + exhibition.getTitle() + "' saved successfully.");
        } catch (SQLException e) {
            System.err.println("Error saving exhibition: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Updates an existing exhibition (matched by title – natural key in the model).
     */
    @Override
    public void update(Exhibition exhibition) {
        String query = "UPDATE Exhibition SET theme = ?, startDate = ? WHERE title = ?";

        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, exhibition.getTheme());
            if (exhibition.getStartDate() != null) {
                pstmt.setDate(2, java.sql.Date.valueOf(exhibition.getStartDate()));
            } else {
                pstmt.setNull(2, java.sql.Types.DATE);
            }
            pstmt.setString(3, exhibition.getTitle());

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Exhibition '" + exhibition.getTitle() + "' updated successfully.");
            } else {
                System.out.println("No exhibition found with title: " + exhibition.getTitle());
            }
        } catch (SQLException e) {
            System.err.println("Error updating exhibition: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Deletes an exhibition by title (natural key in the model).
     */
    @Override
    public void delete(String title) {
        String query = "DELETE FROM Exhibition WHERE title = ?";

        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, title);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Exhibition '" + title + "' deleted successfully.");
            } else {
                System.out.println("No exhibition found with title: " + title);
            }
        } catch (SQLException e) {
            System.err.println("Error deleting exhibition: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Internal helper: resolves id_gallery from gallery name.
     * IDs stay inside the DAO layer – never exposed on the model.
     */
    private Integer findGalleryIdByName(String name) {
        String query = "SELECT id_gallery FROM Gallery WHERE name = ?";
        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, name);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_gallery");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error resolving gallery id for name '" + name + "': " + e.getMessage());
        }
        return null;
    }

    /**
     * Maps a ResultSet row to an Exhibition with its embedded Gallery.
     */
    private Exhibition mapResultSetToExhibition(ResultSet rs) throws SQLException {
        Exhibition exhibition = new Exhibition();
        exhibition.setTitle(rs.getString("title"));
        exhibition.setTheme(rs.getString("theme"));

        // Map startDate (DATE → LocalDate)
        java.sql.Date sqlDate = rs.getDate("startDate");
        if (sqlDate != null) {
            exhibition.setStartDate(sqlDate.toLocalDate());
        }

        // Reconstruct Gallery object from the joined columns
        Gallery gallery = new Gallery();
        gallery.setName(rs.getString("name"));
        gallery.setAddress(rs.getString("localisation")); // localisation → address
        gallery.setRating(rs.getDouble("rating"));
        exhibition.setGallery(gallery);

        return exhibition;
    }
}
