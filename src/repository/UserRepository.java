package repository;

import database.DatabaseManager;
import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Map;
import java.util.List;
import java.util.StringJoiner;
import java.util.Set;

public class UserRepository {
    private boolean isValidColumnName(String columnName) {
        return Set.of("id", "name", "email", "phone", "role", "created_at").contains(columnName);
    }
    
    public List<User> findAll(Map<String, String> filters) {
        List<User> res = new ArrayList<>();
        
        String query = "SELECT * FROM users";
        List<String> queryParams = new ArrayList<>();

        if (!filters.isEmpty()) {
            StringJoiner whereClause = new StringJoiner(" AND ");
            
            filters.forEach((key, value) -> {
                if (isValidColumnName(key)) { 
                    whereClause.add(key + " = ?");
                    queryParams.add(value);
                } else {
                    throw new IllegalArgumentException("Invalid column name: " + key);
                }
            });
            
            query += " WHERE " + whereClause.toString();
        }
        query += ";";
     
        try (Connection conn = DatabaseManager.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(query);

            for (int i = 0; i < queryParams.size(); i++) {
                ps.setString(i + 1, queryParams.get(i)); 
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String id = rs.getString("id");
                String name = rs.getString("name");
                String email = rs.getString("email");
                String phone = rs.getString("phone");
                String role = rs.getString("role");
                String created_at = rs.getString("created_at");

                res.add(new User(id, name, email, phone, role, created_at));
            }
            return res;
        }
        catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
    public void save(User user) {
        String query = "INSERT INTO users (id, name, email, phone, role) VALUES (?, ?, ?, ?, ?)";
            
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, user.getId());
            ps.setString(2, user.getName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getRole());
                
            ps.executeUpdate();
                
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
}