package com.project.artconnect.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.project.artconnect.dao.CommunityMemberDao;
import com.project.artconnect.model.CommunityMember;
import com.project.artconnect.util.ConnectionManager;

/**
 * JDBC implementation for CommunityMemberDao.
 * Maps the Community table (setup.sql) to CommunityMember model objects.
 *
 * Table: Community (id_community, name, city, email)
 * OOP-first: id_community is used internally only; the model has no id field.
 */
public class JdbcCommunityMemberDao implements CommunityMemberDao {

    /**
     * Finds a community member by its internal database ID.
     */
    @Override
    public Optional<CommunityMember> findById(Long id) {
        String query = "SELECT id_community, name, city, email FROM Community WHERE id_community = ?";

        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToMember(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding community member by id: " + e.getMessage());
            e.printStackTrace();
        }

        return Optional.empty();
    }

    /**
     * Fetches all community members from the database.
     */
    @Override
    public List<CommunityMember> findAll() {
        List<CommunityMember> members = new ArrayList<>();
        String query = "SELECT id_community, name, city, email FROM Community";

        try (Connection conn = ConnectionManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                members.add(mapResultSetToMember(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all community members: " + e.getMessage());
            e.printStackTrace();
        }

        return members;
    }

    @Override
    public void save(CommunityMember member) {
        String query = "INSERT INTO Community (name, city, email) VALUES (?, ?, ?)";
        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, member.getName());
            pstmt.setString(2, member.getCity());
            pstmt.setString(3, member.getEmail());
            pstmt.executeUpdate();
            System.out.println("Community member '" + member.getName() + "' saved successfully.");
        } catch (SQLException e) {
            System.err.println("Error saving community member: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void update(CommunityMember member) {
        String query = "UPDATE Community SET name = ?, city = ? WHERE email = ?";
        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, member.getName());
            pstmt.setString(2, member.getCity());
            pstmt.setString(3, member.getEmail());
            pstmt.executeUpdate();
            System.out.println("Community member with email '" + member.getEmail() + "' updated successfully.");
        } catch (SQLException e) {
            System.err.println("Error updating community member: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void delete(String email) {
        String query = "DELETE FROM Community WHERE email = ?";
        try (Connection conn = ConnectionManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, email);
            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Community member with email '" + email + "' deleted successfully.");
            } else {
                System.out.println("No community member found with email: " + email);
            }
        } catch (SQLException e) {
            System.err.println("Error deleting community member: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Maps a ResultSet row to a CommunityMember object.
     */
    private CommunityMember mapResultSetToMember(ResultSet rs) throws SQLException {
        CommunityMember member = new CommunityMember();
        member.setName(rs.getString("name"));
        member.setEmail(rs.getString("email"));
        member.setCity(rs.getString("city"));
        return member;
    }
}
