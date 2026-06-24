package repository;

import database.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import model.Concert;
import model.Event;
import model.Seminar;
import model.SportMatch;


public class EventRepository {


    private Event resultSetToEvent(ResultSet rs) throws SQLException {
        String type = rs.getString("type");
        String id   = rs.getString("id");
        String name = rs.getString("name");
        String venueId       = rs.getString("venue_id");
        String organizerId   = rs.getString("organizer_id");
        String date          = rs.getString("date");
        double basePrice     = rs.getDouble("base_price");

        switch (type) {
            case "concert":
                return new Concert(id, name, venueId, organizerId, date, basePrice);
            case "seminar":
                return new Seminar(id, name, venueId, organizerId, date, basePrice);
            case "sport_match":
                return new SportMatch(id, name, venueId, organizerId, date, basePrice);
            default:
                throw new RuntimeException("Unknown event type: " + type);
        }
    }

    public List<Event> findAll(Map<String, String> filters) {
        List<Event> res = new ArrayList<>();
        String query = "SELECT * FROM events";
        List<String> values = new ArrayList<>();

        if (filters != null && !filters.isEmpty()) {
            StringJoiner where = new StringJoiner(" AND ");

            String type     = filters.get("type");
            String dateFrom = filters.get("dateFrom");

            if (type != null && !type.trim().isEmpty()) {
                where.add("type = ?");
                values.add(type.trim());
            }
            if (dateFrom != null && !dateFrom.trim().isEmpty()) {
                where.add("date >= ?");
                values.add(dateFrom.trim());
            }

            if (where.length() > 0) {
                query += " WHERE " + where.toString();
            }
        }
        query += ";";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            for (int i = 1; i <= values.size(); i++) {
                ps.setString(i, values.get(i - 1));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    res.add(resultSetToEvent(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        return res;
    }

    public Event findById(String id) {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT * FROM events WHERE id = ?")) {

            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return resultSetToEvent(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        return null;
    }


    public void save(Event event, Map<String, Integer> capacity) {
        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO events (id, type, name, venue_id, organizer_id, date, base_price) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)")) {

                    ps.setString(1, event.getId());
                    ps.setString(2, event.getType());
                    ps.setString(3, event.getName());
                    ps.setString(4, event.getVenueId());
                    ps.setString(5, event.getOrganizerId());
                    ps.setString(6, event.getDate());
                    ps.setDouble(7, event.getBasePrice());
                    ps.executeUpdate();
                }

                if (capacity != null && !capacity.isEmpty()) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO capacities (event_id, category, total, filled) VALUES (?, ?, ?, 0)")) {

                        for (Map.Entry<String, Integer> entry : capacity.entrySet()) {
                            ps.setString(1, event.getId());
                            ps.setString(2, entry.getKey());
                            ps.setInt(3, entry.getValue());
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }


    public void update(Event event) {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE events SET name = ?, date = ?, base_price = ? WHERE id = ?")) {

            ps.setString(1, event.getName());
            ps.setString(2, event.getDate());
            ps.setDouble(3, event.getBasePrice());
            ps.setString(4, event.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }


    public Map<String, Map<String, Integer>> findCapacities(String eventId) {
        Map<String, Map<String, Integer>> result = new LinkedHashMap<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT category, total, filled FROM capacities WHERE event_id = ?")) {

            ps.setString(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Integer> cap = new LinkedHashMap<>();
                    cap.put("total", rs.getInt("total"));
                    cap.put("filled", rs.getInt("filled"));
                    result.put(rs.getString("category"), cap);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        return result;
    }
    public int getRemainingCapacity(String eventId, String category) {
        String query = "SELECT (total - filled) AS remaining FROM capacities WHERE event_id = ? AND category = ?";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
             
            ps.setString(1, eventId);
            ps.setString(2, category);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("remaining");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        
        return 0;
    }
    public void incrementFilled(String eventId, String category, int amount) {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE capacities SET filled = filled + ? WHERE event_id = ? AND category = ?")) {

            ps.setInt(1, amount);
            ps.setString(2, eventId);
            ps.setString(3, category);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

 
    public void decrementFilled(String eventId, String category, int amount) {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE capacities SET filled = filled - ? WHERE event_id = ? AND category = ?")) {

            ps.setInt(1, amount);
            ps.setString(2, eventId);
            ps.setString(3, category);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

 
    public boolean existsByVenueAndDate(String venueId, String date, String excludeEventId) {
        String query = "SELECT COUNT(*) FROM events WHERE venue_id = ? AND date = ?";
        List<String> params = new ArrayList<>();
        params.add(venueId);
        params.add(date);

        if (excludeEventId != null) {
            query += " AND id != ?";
            params.add(excludeEventId);
        }

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            for (int i = 1; i <= params.size(); i++) {
                ps.setString(i, params.get(i - 1));
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        return false;
    }
}