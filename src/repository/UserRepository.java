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
import model.User;

//Author: Ager

public class UserRepository {
    private User resultSetToUser(ResultSet rs) throws SQLException{
        return new User(
            rs.getString("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("role")
        );
    }
    /**
     * Mengambil kumpulan baris data dari tabel users pada database berdasarkan filter kondisi yang diberikan.
     * @param conditions sebuah Map untuk filter data berdasarkan nilai kolom (e.g., "role=organizer").
     * @return sebuah List dari User dan atribut lengkapnya.
     * @throws SQLException jika terjadi kesalahan dengan basis data.
     */
    public List<User> findAll(Map<String, String> conditions) {
        List<User> res = new ArrayList<>();
        List<String> values = new ArrayList<>();

        String query = "SELECT * FROM users WHERE ";

        StringJoiner whereStmt = new StringJoiner(" AND ");
        for (Map.Entry<String, String> entry : conditions.entrySet()){
            whereStmt.add(entry.getKey() + " = ?");
            values.add(entry.getValue());
        }
        query += whereStmt.toString() + ";";

        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(query)) {
            
            for (int i = 1; i <= values.size(); i++){
                ps.setString(i, values.get(i - 1));
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    res.add(resultSetToUser(rs));
                }
            }
            return res;
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    /**
     * Mengambil kumpulan baris data dari tabel users pada database secara lengkap.
     * @return sebuah List dari User dan atribut lengkapnya.
     * @throws SQLException jika terjadi kesalahan dengan basis data.
     */
    public List<User> findAll() {
        List<User> res = new ArrayList<>();
        String query = "SELECT * FROM users;";
        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(query)) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    res.add(resultSetToUser(rs));
                }
            }
            return res;
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    /**
     * Mengambil baris data dari tabel users pada database berdasarkan id.
     * @param id sebuah String yang mewakili id user.
     * @return instance User dan atribut lengkapnya.
     * @throws SQLException jika terjadi kesalahan dengan basis data.
     */
    public User findById(String id) {
        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE id = ?")) {

            ps.setString(1, id);
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return resultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
        return null;
    }

    /**
     * Menyimpan sebuah baris data User ke tabel users pada database.
     * @param User instance dari User yang akan disimpan datanya.
     * @throws SQLException jika terjadi kesalahan dengan basis data.
     */
    public void save(User user) {
        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users (id, name, email, phone, role) VALUES (?, ?, ?, ?, ?)"
            )) {
             
            ps.setString(1, user.getId());
            ps.setString(2, user.getName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPhone());
            ps.setString(5, user.getRole());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    /**
     * Memperbarui kolom - kolom pada baris data users dari database berdasarkan id.
     * @param id sebuah String yang mewakili id user.
     * @param fields sebuah Map yang berisi kolom - kolom yang akan diperbarui.
     * @throws SQLException jika terjadi kesalahan dengan basis data.
     */
    public void updateColumn(String id, Map<String, String> fields) {
        String query = "UPDATE users SET ";
        List<String> values = new ArrayList<>();
        StringJoiner columnsStmt = new StringJoiner(", ");
        if (fields.isEmpty()){
            return;
        }
        for (Map.Entry<String, String> entry : fields.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (value == null || value.trim().isEmpty()) {
                continue; 
            }
            columnsStmt.add(key + " = ?");
            values.add(value);
        }

        if (columnsStmt.length() == 0) {
            return;
        }
        query += columnsStmt.toString() + " WHERE id = ?;";

        try (Connection conn = DatabaseManager.getConnection();
            PreparedStatement ps = conn.prepareStatement(query)) {

            for (int i = 1; i <= values.size(); i++) {
                ps.setString(i, values.get(i - 1));       
            }
            ps.setString(values.size() + 1, id);
            
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}