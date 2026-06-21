package service;

import repository.UserRepository;
import model.User;
import exception.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

//Author: ager, ...

/*TO-DO: gabungkan data user detail by id dengan total summary tiket/event.
*/

public class UserService {

    private boolean isUpdatableColumn(String column) {
        if (column == null || column.trim().isEmpty()) {
            return false;
        }
        List<String> updatable = List.of("name", "email", "phone", "role");
        return updatable.contains(column.trim());
    }

    private boolean isValidColumn(String column) {
        if (column == null || column.trim().isEmpty()) {
            return false;
        }
        List<String> valid = List.of("id", "name", "email", "phone", "role", "created_at");
        return valid.contains(column.trim());
    }
    
    private UserRepository userRepository;

    public UserService() {
        this.userRepository = new UserRepository();
    }

    public List<Map<String, Object>> getAllUsers(Map<String, String> filters) {
        
        // validasi kolom filters
        if (filters != null && !filters.isEmpty()) {
            for (Map.Entry<String, String> entry : filters.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue();
                    
                if (value == null || value.trim().isEmpty()) {
                    throw new IllegalArgumentException("Filter data '" + key + "' tidak boleh kosong."); 
                }
                if (!isValidColumn(key)) {
                    throw new IllegalArgumentException("Filter data '" + key + "' tidak valid.");
                }
            }
        }

        List<User> users = userRepository.findAll(filters);
        List<Map<String, Object>> responseList = new ArrayList<>();
        
        for (User user : users) {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("name", user.getName());
            userMap.put("email", user.getEmail());
            userMap.put("phone", user.getPhone());
            userMap.put("role", user.getRole());
            userMap.put("created_at", user.getCreatedAt());
            
            responseList.add(userMap);
        }
        
        return responseList;
    }

    public Map<String, Object> getUserDetail(String id) {
        User user = userRepository.findById(id);

        if (user == null) {
            throw new UserNotFoundException("User dengan id '" + id + "' tidak ditemukan.");
        }

        Map<String, Object> response = new HashMap<>();

        response.put("id", user.getId());
        response.put("name", user.getName());
        response.put("email", user.getEmail());
        response.put("phone", user.getPhone());
        response.put("role", user.getRole());
        response.put("created_at", user.getCreatedAt());

        return response;
    }

    public Map<String, Object> createUser(Map<String, Object> requestBody) {
        if (requestBody == null || requestBody.isEmpty()) {
            throw new IllegalArgumentException("Request body harus berformat JSON.");
        }

        String name = (String) requestBody.get("name");
        String email = (String) requestBody.get("email");
        String phone = (String) requestBody.get("phone");
        String role = (String) requestBody.get("role");

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Field 'name' wajib diisi.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Field 'email' wajib diisi.");
        }

        if (role == null || role.trim().isEmpty()) {
            role = "buyer";
        }

        String id = "USR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        User newUser = new User(id, name, email, phone, role);
        userRepository.save(newUser);

        return getUserDetail(id);
    }

    public Map<String, Object> updateUser(String id, Map<String, Object> requestBody) {
        if (requestBody == null || requestBody.isEmpty()) {
            throw new IllegalArgumentException("Request body harus berformat JSON dan tidak boleh kosong.");
        }
        
        User existingUser = userRepository.findById(id);
        if (existingUser == null) {
            throw new UserNotFoundException("User dengan id '" + id + "' tidak ditemukan.");
        }

        Map<String, String> fields = new HashMap<>();

        for (Map.Entry<String, Object> field : requestBody.entrySet()) {
            String key = field.getKey();
            Object valueObj = field.getValue();

            if (valueObj == null) {
                 throw new IllegalArgumentException("Kolom data '" + key + "' tidak boleh null."); 
            }
            
            String value = String.valueOf(valueObj);

            if (value.trim().isEmpty()) {
                throw new IllegalArgumentException("Kolom data '" + key + "' tidak boleh kosong."); 
            }
            if (!isValidColumn(key)) {
                throw new IllegalArgumentException("Kolom data '" + key + "' tidak valid.");
            }
            if (!isUpdatableColumn(key)) {
                throw new IllegalArgumentException("Tidak diizinkan memperbarui kolom data '" + key + "'.");
            }

            fields.put(key, value.trim());
        }

        userRepository.updateColumn(id, fields);

        return getUserDetail(id);
    }
}