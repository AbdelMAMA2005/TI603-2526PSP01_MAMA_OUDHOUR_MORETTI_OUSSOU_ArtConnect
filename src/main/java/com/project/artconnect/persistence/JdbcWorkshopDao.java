package com.project.artconnect.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.project.artconnect.dao.WorkshopDao;
import com.project.artconnect.model.Artist;
import com.project.artconnect.model.Workshop;
import com.project.artconnect.util.ConnectionManager;

/**
 * JDBC implementation for WorkshopDao.
 * Maps the Workshop table (setup.sql) to Workshop model objects.
 *
 * Table: Workshop (id_workshop, title, instructor, date_, price, level, id_gallery)
 *
 * Note: the setup.sql schema stores `instructor` as a VARCHAR (the artist's name),
 * not as a foreign key to Artist. The DAO reconstructs a lightweight Artist object
 * from that name so the service/UI layer always works with objects (OOP-first).
 */
public class JdbcWorkshopDao implements WorkshopDao {

    /**
     * Finds a workshop by its internal database ID.
     */
    @Override
    public Optional<Workshop> findById(Long id) {
        String query =
            "SELECT id_workshop, title, instructor, date_, price, level " +
            "FROM Workshop WHERE id_workshop = ?";

        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToWorkshop(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding workshop by id: " + e.getMessage());
            e.printStackTrace();
        }

        return Optional.empty();
    }

    /**
     * Fetches all workshops from the database.
     */
    @Override
    public List<Workshop> findAll() {
        List<Workshop> workshops = new ArrayList<>();
        String query =
            "SELECT id_workshop, title, instructor, date_, price, level " +
            "FROM Workshop";

        try (Connection conn = ConnectionManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                workshops.add(mapResultSetToWorkshop(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all workshops: " + e.getMessage());
            e.printStackTrace();
        }

        return workshops;
    }

    @Override
    public void save(Workshop workshop) {
        String query = "INSERT INTO Workshop (title, instructor, date_, price, level) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, workshop.getTitle());
            pstmt.setString(2, workshop.getInstructor() != null ? workshop.getInstructor().getName() : null);
            pstmt.setTimestamp(3, workshop.getDate() != null ? Timestamp.valueOf(workshop.getDate()) : null);
            pstmt.setDouble(4, workshop.getPrice());
            pstmt.setString(5, workshop.getLevel());
            pstmt.executeUpdate();
            System.out.println("Workshop '" + workshop.getTitle() + "' saved successfully.");
        } catch (SQLException e) {
            System.err.println("Error saving workshop: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void update(Workshop workshop) {
        String query = "UPDATE Workshop SET instructor = ?, date_ = ?, price = ?, level = ? WHERE title = ?";
        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, workshop.getInstructor() != null ? workshop.getInstructor().getName() : null);
            pstmt.setTimestamp(2, workshop.getDate() != null ? Timestamp.valueOf(workshop.getDate()) : null);
            pstmt.setDouble(3, workshop.getPrice());
            pstmt.setString(4, workshop.getLevel());
            pstmt.setString(5, workshop.getTitle());
            pstmt.executeUpdate();
            System.out.println("Workshop '" + workshop.getTitle() + "' updated successfully.");
        } catch (SQLException e) {
            System.err.println("Error updating workshop: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void delete(String title) {
        String query = "DELETE FROM Workshop WHERE title = ?";
        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, title);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Workshop '" + title + "' deleted successfully.");
            } else {
                System.out.println("No workshop found with title: " + title);
            }
        } catch (SQLException e) {
            System.err.println("Error deleting workshop: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Maps a ResultSet row to a Workshop.
     * The `instructor` VARCHAR column is wrapped in a minimal Artist object
     * so that the rest of the application can treat it uniformly as an object.
     */
    private Workshop mapResultSetToWorkshop(ResultSet rs) throws SQLException {
        Workshop workshop = new Workshop();
        workshop.setTitle(rs.getString("title"));
        workshop.setPrice(rs.getDouble("price"));
        workshop.setLevel(rs.getString("level"));

        // Map date_ (DATETIME → LocalDateTime)
        Timestamp ts = rs.getTimestamp("date_");
        if (ts != null) {
            workshop.setDate(ts.toLocalDateTime());
        }

        // Reconstruct a minimal Artist from the instructor name stored in the DB
        String instructorName = rs.getString("instructor");
        if (instructorName != null) {
            Artist instructor = new Artist();
            instructor.setName(instructorName);
            workshop.setInstructor(instructor);
        }

        return workshop;
    }
}
