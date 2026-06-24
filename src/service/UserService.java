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
    
    private UserRepository userRepository;
    private TicketRepository ticketRepository;

    // COLOMN AVALIABLE
    private static final List<String> AVAILABLE_COLUMNS      = List.of("id", "name", "email", "phone", "role", "created_at");
    private static final List<String> UPDATABLE_COLUMNS      = List.of("name", "email", "phone", "role");
    private static final List<String> ALLOWED_FILTER_COLUMNS = List.of("role");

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
            String value = entry.getValue();

            if (!GlobalUtility.isInList(key, AVAILABLE_COLUMNS)) {
                throw new IllegalArgumentException("Parameter '" + key + "' tidak dikenali.");
            }
            if (!GlobalUtility.isInList(key, ALLOWED_FILTER_COLUMNS)) {
                throw new IllegalArgumentException("Parameter '" + key + "' tidak diizinkan.");
            }
            if (value == null || value.isEmpty()) {
                throw new IllegalArgumentException("Value dari parameter '" + key + "' kosong.");
            }
            conditions.put(key, value.trim());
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
        for (String key : requestBody.keySet()) {
            if (!GlobalUtility.isInList(key.trim(), UPDATABLE_COLUMNS)) {
                throw new IllegalArgumentException("Field '" + key + "' bukan merupakan kolom data yang valid.");
            }
        }
        String name = GlobalUtility.extractString(requestBody, "name");
        String email = GlobalUtility.extractString(requestBody, "email");
        String phone = GlobalUtility.extractString(requestBody, "phone");
        String role = GlobalUtility.extractString(requestBody, "role");

        if (name == null) {
            throw new IllegalArgumentException("Field 'name' tidak boleh kosong.");
        }
        if (email == null) {
            throw new IllegalArgumentException("Field 'email' tidak boleh kosong.");
        }

        if (role == null) {
            role = "buyer";
        } else if (!role.equals("buyer") && !role.equals("organizer")) {
            throw new IllegalArgumentException("Field 'role' harus berupa 'buyer' atau 'organizer'.");
        }

        String id = GlobalUtility.generateId("USR-");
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

        Map<String, String> fields = new HashMap<>();

        for (Map.Entry<String, Object> field : requestBody.entrySet()) {
            String key = field.getKey().trim();

            if (!GlobalUtility.isInList(key, AVAILABLE_COLUMNS)) {
                throw new IllegalArgumentException("Field '" + key + "' bukan merupakan kolom data yang valid.");
            }
            if (!GlobalUtility.isInList(key, UPDATABLE_COLUMNS)) {
                throw new IllegalArgumentException("Tidak diizinkan memperbarui field '" + key + "'.");
            }

            String value = GlobalUtility.extractString(requestBody, key);

            if (value == null) {
                 throw new IllegalArgumentException("Field '" + key + "' tidak boleh kosong."); 
            }
            fields.put(key, value);
        }

        userRepository.updateColumn(id, fields);

        return getUserDetail(id);
    }
}