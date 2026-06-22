package repository;

import database.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Venue;


public class VenueRepository {

    private Venue resultSetToVenue(ResultSet rs) throws SQLException {
        return new Venue(
            rs.getString("id"),
            rs.getString("name"),
            rs.getString("address"),
            rs.getInt("max_capacity")
        );
    }

    public List<Venue> findAll() {
        List<Venue> res = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM venues;")) {

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    res.add(resultSetToVenue(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        return res;
    }

    public Venue findById(String id) {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM venues WHERE id = ?")) {

            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return resultSetToVenue(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        return null;
    }

    public void save(Venue venue) {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO venues (id, name, address, max_capacity) VALUES (?, ?, ?, ?)")) {

            ps.setString(1, venue.getId());
            ps.setString(2, venue.getName());
            ps.setString(3, venue.getAddress());
            ps.setInt(4, venue.getMaxCapacity());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    public void update(Venue venue) {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE venues SET name = ?, address = ?, max_capacity = ? WHERE id = ?")) {

            ps.setString(1, venue.getName());
            ps.setString(2, venue.getAddress());
            ps.setInt(3, venue.getMaxCapacity());
            ps.setString(4, venue.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}