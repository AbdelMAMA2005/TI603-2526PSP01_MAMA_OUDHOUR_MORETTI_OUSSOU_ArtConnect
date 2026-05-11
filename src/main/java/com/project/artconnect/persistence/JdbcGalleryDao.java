package com.project.artconnect.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.project.artconnect.dao.GalleryDao;
import com.project.artconnect.model.Gallery;
import com.project.artconnect.util.ConnectionManager;

/**
 * JDBC implementation for GalleryDao.
 * Maps the Gallery table (setup.sql) to Gallery model objects.
 *
 * Table: Gallery (id_gallery, name, localisation, rating)
 * OOP-first: the model uses name as natural key; id stays internal.
 */
public class JdbcGalleryDao implements GalleryDao {

    /**
     * Finds a gallery by its internal database ID.
     * Used internally by other DAOs for relational mapping.
     */
    @Override
    public Optional<Gallery> findById(Long id) {
        String query = "SELECT id_gallery, name, localisation, rating FROM Gallery WHERE id_gallery = ?";

        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToGallery(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding gallery by id: " + e.getMessage());
            e.printStackTrace();
        }

        return Optional.empty();
    }

    /**
     * Fetches all galleries from the database.
     */
    @Override
    public List<Gallery> findAll() {
        List<Gallery> galleries = new ArrayList<>();
        String query = "SELECT id_gallery, name, localisation, rating FROM Gallery";

        try (Connection conn = ConnectionManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                galleries.add(mapResultSetToGallery(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all galleries: " + e.getMessage());
            e.printStackTrace();
        }

        return galleries;
    }

    @Override
    public void save(Gallery gallery) {
        String query = "INSERT INTO Gallery (name, localisation, rating) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, gallery.getName());
            pstmt.setString(2, gallery.getAddress());
            pstmt.setDouble(3, gallery.getRating());
            pstmt.executeUpdate();
            System.out.println("Gallery '" + gallery.getName() + "' saved successfully.");
        } catch (SQLException e) {
            System.err.println("Error saving gallery: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void update(Gallery gallery) {
        String query = "UPDATE Gallery SET localisation = ?, rating = ? WHERE name = ?";
        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, gallery.getAddress());
            pstmt.setDouble(2, gallery.getRating());
            pstmt.setString(3, gallery.getName());
            pstmt.executeUpdate();
            System.out.println("Gallery '" + gallery.getName() + "' updated successfully.");
        } catch (SQLException e) {
            System.err.println("Error updating gallery: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void delete(String name) {
        String query = "DELETE FROM Gallery WHERE name = ?";
        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, name);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Gallery '" + name + "' deleted successfully.");
            } else {
                System.out.println("No gallery found with name: " + name);
            }
        } catch (SQLException e) {
            System.err.println("Error deleting gallery: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Helper: maps a ResultSet row to a Gallery object.
     * localisation → address (semantic mapping between DB and model).
     */
    private Gallery mapResultSetToGallery(ResultSet rs) throws SQLException {
        Gallery gallery = new Gallery();
        gallery.setName(rs.getString("name"));
        // DB column is 'localisation', model field is 'address'
        gallery.setAddress(rs.getString("localisation"));
        gallery.setRating(rs.getDouble("rating"));
        return gallery;
    }
}
