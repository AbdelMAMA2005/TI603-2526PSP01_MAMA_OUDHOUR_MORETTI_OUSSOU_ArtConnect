package com.project.artconnect.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.project.artconnect.dao.DisciplineDao;
import com.project.artconnect.model.Discipline;
import com.project.artconnect.util.ConnectionManager;

public class JdbcDisciplineDao implements DisciplineDao {

    @Override
    public List<Discipline> findAll() {
        List<Discipline> disciplines = new ArrayList<>();
        String query = "SELECT name FROM Discipline";

        try (Connection conn = ConnectionManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                disciplines.add(new Discipline(rs.getString("name")));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching disciplines: " + e.getMessage());
        }
        return disciplines;
    }

    @Override
    public void save(Discipline discipline) {
        String query = "INSERT INTO Discipline (name) VALUES (?)";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, discipline.getName());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error saving discipline: " + e.getMessage());
        }
    }

    @Override
    public void delete(String name) {
        String query = "DELETE FROM Discipline WHERE name = ?";

        try (Connection conn = ConnectionManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, name);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting discipline: " + e.getMessage());
        }
    }
}