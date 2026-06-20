package handler;

import server.Request;
import server.Response;
import service.UserService;

import java.util.List;
import java.util.Map;

public class UserHandler {

    private UserService userService;

    public UserHandler() {
        this.userService = new UserService();
    }

    public void getAllUsers(Request req, Response res) {
        try {
            String role = req.getQueryParam("role");
            List<Map<String, Object>> usersData = userService.getAllUsers(role);

            res.sendSuccess(usersData);

        } catch (Exception e) {
            res.sendError(500, "Terjadi kesalahan pada server: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void createUser(Request req, Response res) {
        try {
            Map<String, Object> body = req.getJSON();
            Map<String, Object> createdUser = userService.createUser(body);

            res.sendCreated(createdUser);

        }
        catch (IllegalArgumentException e) {
            res.sendError(400, e.getMessage());
                
        }
        catch (RuntimeException e) {
            if (e.getMessage().toLowerCase().contains("unique constraint failed")) {
                res.sendError(400, "Pendaftaran gagal: Email sudah terdaftar.");
            }
            else {
                res.sendError(500, "Kesalahan database: " + e.getMessage());
            }
                
        }
        catch (Exception e) {
            res.sendError(500, "Internal Server Error: " + e.getMessage());
        }
    }
}