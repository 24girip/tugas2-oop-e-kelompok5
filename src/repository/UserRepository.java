package repository;

import database.DatabaseManager;
import model.User;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import java.util.List;
import java.util.ArrayList;

public class UserRepository {
    public List<User> findAll(String roleFilter){

        List<User> res = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection()) {
            PreparedStatement ps = conn.prepareStatement(
                (roleFilter != null && !roleFilter.isEmpty())
                ? "SELECT * FROM users WHERE role = ?"
                : "SELECT * FROM users"
            );
            if (roleFilter != null && !roleFilter.isEmpty()){
                ps.setString(1, roleFilter);                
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
        } catch (SQLException e){
            throw new RuntimeException(e.getMessage());
        }
    }
    public User findById(String id){
        try (Connection conn = DatabaseManager.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE id = ?");

            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("role"),
                    rs.getString("created_at")
                );
            }
        } catch (SQLException e){
            throw new RuntimeException(e.getMessage());
        }
        return null;
    }
    public void save(User user) {
        try (Connection conn = DatabaseManager.getConnection()) {
            PreparedStatement ps = conn.prepareStatement((
                "INSERT INTO users (id, name, email, phone, role) "
                +"VALUES (?, ?, ?, ?, ?)"
            ));
            ps.setString(1, user.getId());
            ps.setString(2, user.getName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getRole());

            ps.executeUpdate();

        } catch (SQLException e){
            throw new RuntimeException(e.getMessage());
        }

    }
    public void update(User user){
        try (Connection conn = DatabaseManager.getConnection()) {
            PreparedStatement ps = conn.prepareStatement((
                "UPDATE users SET "
                +"name = ?, email = ?, phone = ?, role = ? "
                +"WHERE id = ?"
            ));
            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getId());

            ps.executeUpdate();
        } catch (SQLException e){
            throw new RuntimeException(e.getMessage());
        }
    }
}