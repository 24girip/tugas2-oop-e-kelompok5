package service;

import repository.UserRepository;
import repository.TicketRepository;

import model.User;
import exception.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//Author: Ager

public class UserService {

    private boolean isColumnInList(String column, List<String> list){
        column = column.trim();
        if (column == null || column.isEmpty()) {
            return false;
        }
        return list.contains(column);
    }
    
    private UserRepository userRepository;
    private TicketRepository ticketRepository;

    // COLOMN AVALIABLE
    private static List<String> AVAILABLE_COLUMNS      = List.of("id", "name", "email", "phone", "role", "created_at");
    private static List<String> UPDATABLE_COLUMNS      = List.of("name", "email", "phone", "role");
    private static List<String> ALLOWED_FILTER_COLUMNS = List.of("role");

    public UserService() {
        this.userRepository = new UserRepository();
        this.ticketRepository = new TicketRepository();
    }

    /**
     * Mengambil semua data User berdasarkan query parameters melalui repository.
     * @param queryParams sebuah Map yang berisi key dan value dari query parameter. 
     * (e.g., role -> organizer, role -> user)
     * @return sebuah List of Map yang berupa kumpulan data User yang berhasil diambil.
     * @throws IllegalArgumentException jika parameter tidak valid, parameter tidak diizinkan
     * atau value dari parameter kosong.
     */
    public List<Map<String, Object>> getAllUsers(Map<String, String> queryParams) {
        Map<String, String> conditions = new HashMap<>();
        List<User> users;

        for (Map.Entry<String, String> entry : queryParams.entrySet()) {
            String key = entry.getKey().trim();
            String value = entry.getValue().trim();

            if (!isColumnInList(key, AVAILABLE_COLUMNS)) {
                throw new IllegalArgumentException("Parameter '" + key + "' tidak dikenali.");
            }
            if (!isColumnInList(key, ALLOWED_FILTER_COLUMNS)) {
                throw new IllegalArgumentException("Parameter '" + key + "' tidak diizinkan.");
            }
            if (value == null || value.isEmpty()) {
                throw new IllegalArgumentException("Value dari parameter '" + key + "' kosong.");
            }
            conditions.put(key, value);
        }
        users = conditions.isEmpty() ? userRepository.findAll() : userRepository.findAll(conditions);

        List<Map<String, Object>> responseList = new ArrayList<>();
        for (User user : users) {
            Map<String, Object> userMap = new LinkedHashMap<>();
            userMap.put("id", user.getId());
            userMap.put("name", user.getName());
            userMap.put("email", user.getEmail());
            userMap.put("phone", user.getPhone());
            userMap.put("role", user.getRole());
            
            responseList.add(userMap);
        }
        return responseList;
    }

    /**
     * Mengambil data User spesifik berdasarkan id melalui repository.
     * @param id sebuah String id yang mewakili User.
     * @return sebuah Map yang berisikan data User.
     * @throws ResourceNotFoundException jika User dengan id yang diberikan tidak ditemukan.
     */
    public Map<String, Object> getUserDetail(String id) {
        User user = userRepository.findById(id);
        if (user == null) {
            throw new ResourceNotFoundException("User dengan id '" + id + "' tidak ditemukan.");
        }

        Map<String, Object> response = new LinkedHashMap<>();
        Map<String, Object> summary = new LinkedHashMap<>();
        double[] summaryValues = user.getRole().equals("buyer")
                                 ? ticketRepository.getBuyerSummary(user.getId())
                                 : ticketRepository.getOrganizerSummary(user.getId());

        summary.put(user.getRole().equals("buyer") ? "totalTicketsPurchased" : "totalEventsCreated", (int)summaryValues[0]);
        summary.put(user.getRole().equals("buyer") ? "totalSpending" : "totalRevenue", summaryValues[1]);

        response.put("id", user.getId());
        response.put("name", user.getName());
        response.put("email", user.getEmail());
        response.put("phone", user.getPhone());
        response.put("role", user.getRole());
        response.put("summary", summary);

        return response;
    }

    /**
     * Memvalidasi requestBody untuk membuat User, lalu menginstruksikannya ke repository.
     * @param requestBody sebuah Map yang berisi data User yang akan dibuat.
     * @return data User yang telah berhasil dibuat.
     * @throws IllegalArgumentException jika requestBody kosong, field penting, seperti: 'name', 'email',
     * tidak diberikan, atau jika role bukan berupa 'buyer' atau 'organizer'
     */ 
    public Map<String, Object> createUser(Map<String, Object> requestBody) {
        if (requestBody == null || requestBody.isEmpty()) {
            throw new IllegalArgumentException("Request body harus berformat JSON dan tidak boleh kosong.");
        }

        String name = (String) requestBody.get("name");
        String email = (String) requestBody.get("email");
        String phone = (String) requestBody.get("phone");
        String role = (String) requestBody.get("role");

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Field 'name' tidak boleh kosong.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Field 'email' tidak boleh kosong.");
        }

        if (role == null || role.trim().isEmpty()) {
            role = "buyer";
        }
        else {
            role = role.trim();
            
            if (!role.equals("buyer") && !role.equals("organizer")){
                throw new IllegalArgumentException("Field 'role' harus berupa 'buyer' atau 'organizer'.");
            }
        }
        String id = UniformIdGenerator.generateId("USR-");

        User newUser = new User(id, name, email, phone, role);
        userRepository.save(newUser);

        return getUserDetail(id);
    }

    /**
     * Memvalidasi requestBody untuk update kolom data tertentu pada User, lalu menginstruksikannya ke repository.
     * @param id sebuah String id yang mewakili User.
     * @param requestBody sebuah Map yang berisi field atau kolom data yang ingin di-update
     * pada User yang diwakili id.
     * @throws IllegalArgumentException jika requestBody kosong, mencoba update pada field data yang sensitif, 
     * tidak valid, atau kosong.
     * @throws ResourceNotFoundException jika User dengan id yang diberikan tidak ditemukan.
     */
    public Map<String, Object> updateUser(String id, Map<String, Object> requestBody) {
        if (requestBody == null || requestBody.isEmpty()) {
            throw new IllegalArgumentException("Request body harus berformat JSON dan tidak boleh kosong.");
        }
        
        User existingUser = userRepository.findById(id);
        if (existingUser == null) {
            throw new ResourceNotFoundException("User dengan id '" + id + "' tidak ditemukan.");
        }

        Map<String, String> fields = new LinkedHashMap<>();

        for (Map.Entry<String, Object> field : requestBody.entrySet()) {
            String key = field.getKey();
            Object valueObj = field.getValue();

            if (valueObj == null) {
                 throw new IllegalArgumentException("Field '" + key + "' tidak boleh kosong."); 
            }
            
            String value = (String) valueObj;

            if (value.trim().isEmpty()) {
                throw new IllegalArgumentException("Field '" + key + "' tidak boleh kosong."); 
            }
            if (!isColumnInList(key, AVAILABLE_COLUMNS)) {
                throw new IllegalArgumentException("Field '" + key + "' tidak valid.");
            }
            if (!isColumnInList(key, UPDATABLE_COLUMNS)) {
                throw new IllegalArgumentException("Tidak diizinkan memperbarui field '" + key + "'.");
            }

            fields.put(key, value.trim());
        }

        userRepository.updateColumn(id, fields);

        return getUserDetail(id);
    }
}