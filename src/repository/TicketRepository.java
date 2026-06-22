package repository;

import database.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;
import model.Ticket;


public class TicketRepository {

    private Ticket resultSetToTicket(ResultSet rs) throws SQLException {
        return new Ticket(
            rs.getString("id"),
            rs.getString("event_id"),
            rs.getString("user_id"),
            rs.getString("category"),
            rs.getInt("quantity"),
            rs.getDouble("unit_price"),
            rs.getDouble("total_price"),
            rs.getString("purchase_date"),
            rs.getString("status"),
            rs.getDouble("refund_amount")
        );
    }


    public List<Ticket> findAll(Map<String, String> filters) {
        List<Ticket> res = new ArrayList<>();
        String query = "SELECT * FROM tickets";
        List<String> values = new ArrayList<>();

        if (filters != null && !filters.isEmpty()) {
            StringJoiner where = new StringJoiner(" AND ");

            String eventId = filters.get("eventId");
            String userId  = filters.get("userId");
            String status  = filters.get("status");

            if (eventId != null && !eventId.trim().isEmpty()) {
                where.add("event_id = ?");
                values.add(eventId.trim());
            }
            if (userId != null && !userId.trim().isEmpty()) {
                where.add("user_id = ?");
                values.add(userId.trim());
            }
            if (status != null && !status.trim().isEmpty()) {
                where.add("status = ?");
                values.add(status.trim());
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
                    res.add(resultSetToTicket(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        return res;
    }


    public Ticket findById(String id) {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT * FROM tickets WHERE id = ?")) {

            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return resultSetToTicket(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        return null;
    }

 
    public void save(Ticket ticket) {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "INSERT INTO tickets (id, event_id, user_id, category, quantity, " +
                 "unit_price, total_price, purchase_date, status, refund_amount) " +
                 "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {

            ps.setString(1, ticket.getId());
            ps.setString(2, ticket.getEventId());
            ps.setString(3, ticket.getUserId());
            ps.setString(4, ticket.getCategory());
            ps.setInt(5, ticket.getQuantity());
            ps.setDouble(6, ticket.getUnitPrice());
            ps.setDouble(7, ticket.getTotalPrice());
            ps.setString(8, ticket.getPurchaseDate());
            ps.setString(9, ticket.getStatus());
            ps.setDouble(10, ticket.getRefundAmount());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }


    public void updateRefund(String id, double refundAmount) {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "UPDATE tickets SET status = 'refunded', refund_amount = ? WHERE id = ?")) {

            ps.setDouble(1, refundAmount);
            ps.setString(2, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }


    public double[] getBuyerSummary(String userId) {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT COALESCE(SUM(quantity), 0) AS total_qty, " +
                 "COALESCE(SUM(total_price), 0) AS total_spending " +
                 "FROM tickets WHERE user_id = ? AND status = 'active'")) {

            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new double[]{
                        rs.getDouble("total_qty"),
                        rs.getDouble("total_spending")
                    };
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        return new double[]{0, 0};
    }


    public double[] getOrganizerSummary(String organizerId) {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT " +
                 "  (SELECT COUNT(*) FROM events WHERE organizer_id = ?) AS total_events, " +
                 "  COALESCE(SUM(t.total_price), 0) AS total_revenue " +
                 "FROM tickets t " +
                 "JOIN events e ON t.event_id = e.id " +
                 "WHERE e.organizer_id = ? AND t.status = 'active'")) {

            ps.setString(1, organizerId);
            ps.setString(2, organizerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new double[]{
                        rs.getDouble("total_events"),
                        rs.getDouble("total_revenue")
                    };
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        return new double[]{0, 0};
    }


    public List<Ticket> findByEventId(String eventId) {
        List<Ticket> res = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT * FROM tickets WHERE event_id = ? AND status = 'active'")) {

            ps.setString(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    res.add(resultSetToTicket(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        return res;
    }
}