package service;

import repository.UserRepository;
import model.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class UserService {
    
    private UserRepository userRepository;

    public UserService() {
        this.userRepository = new UserRepository();
    }

    public List<Map<String, Object>> getAllUsers(Map<String, String> filters) {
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

    public Map<String, Object> createUser(Map<String, Object> requestBody) {
        if (requestBody == null) {
            throw new IllegalArgumentException("Request body harus berformat JSON");
        }

        String name = (String) requestBody.get("name");
        String email = (String) requestBody.get("email");
        String phone = (String) requestBody.get("phone");
        String role = (String) requestBody.get("role");

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Field 'name' wajib diisi");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Field 'email' wajib diisi");
        }

        if (role == null || role.trim().isEmpty()) {
            role = "buyer";
        }

        String id = "USR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        User newUser = new User(id, name, email, phone, role);
        userRepository.save(newUser);

        Map<String, Object> responseData = new java.util.HashMap<>();
        responseData.put("id", newUser.getId());
        responseData.put("name", newUser.getName());
        responseData.put("email", newUser.getEmail());
        responseData.put("phone", newUser.getPhone());
        responseData.put("role", newUser.getRole());

        return responseData;
    }
}