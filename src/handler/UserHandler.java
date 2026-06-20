package handler;

import server.Request;
import server.Response;
import service.UserService;
import exception.*;

import java.util.List;
import java.util.Map;

public class UserHandler {

    private UserService userService;

    public UserHandler() {
        this.userService = new UserService();
    }

    public void getAllUsers(Request req, Response res) {
        try {
            Map<String, String> filters = req.getQueryParams();
            List<Map<String, Object>> usersData = userService.getAllUsers(filters);

            res.sendSuccess(usersData);

        } catch (Exception e) {
            res.sendError(500, "Terjadi kesalahan pada server: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void getUserById(Request req, Response res){
        String id = req.getPathParam("id");
        try {
            Map<String, Object> usersData = userService.getUserDetail(id);

            res.sendSuccess(usersData);

        } catch (UserNotFoundException e){
            res.sendError(404, "User dengan id " + id + " tidak ditemukan.");
            e.printStackTrace();

        } catch (Exception e){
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

    public void updateUser(Request req, Response res){
        try {
            String id = req.getPathParam("id");
            Map<String, Object> body = req.getJSON();

            Map<String, Object> updatedUser = userService.updateUser(id, body);
            res.sendSuccess(updatedUser);

        } catch (Exception e){
            res.sendError(500, "Internal Server Error: " + e.getMessage());
        }
    }
}