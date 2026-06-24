package handler;

import server.Request;
import server.Response;
import service.UserService;
import exception.*;

import java.util.List;
import java.util.Map;

//Author: Ager

public class UserHandler {

    private UserService userService;

    public UserHandler() {
        this.userService = new UserService(); 
    }

    public void getAllUsers(Request req, Response res) {
        try {
            Map<String, String> queryParams = req.getQueryParams();
            List<Map<String, Object>> usersData = userService.getAllUsers(queryParams);
            res.sendSuccess(usersData);
        } catch (IllegalArgumentException e) {
            res.sendError(400, e.getMessage());
            e.printStackTrace();

        } catch (Exception e) {
            res.sendError(500, "Error tak terduga di server: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void getUserById(Request req, Response res){
        String id = req.getPathParam("id");        
        try {
            Map<String, Object> usersData = userService.getUserDetail(id);

            res.sendSuccess(usersData);
        } catch (IllegalArgumentException e) {
            res.sendError(400, e.getMessage());
            e.printStackTrace();

        } catch (ResourceNotFoundException e){
            res.sendError(404, e.getMessage());
            e.printStackTrace();

        } catch (Exception e){
            res.sendError(500, "Error tak terduga di server: " + e.getMessage());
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
            e.printStackTrace();
        }
        catch (RuntimeException e) {
            if (e.getMessage().toLowerCase().contains("unique constraint failed") && e.getMessage().toLowerCase().contains("users.email")) {
                res.sendError(400, "Pendaftaran gagal: Email sudah terdaftar.");
                e.printStackTrace();
            }
            else {
                res.sendError(500, "Kesalahan database. Coba lagi nanti: " + e.getMessage());
                e.printStackTrace();
            }
                
        }
        catch (Exception e) {
            res.sendError(500, "Error tak terduga di server: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void updateUser(Request req, Response res){
        String id = req.getPathParam("id");
        try {        
            Map<String, Object> body = req.getJSON();

            Map<String, Object> updatedUser = userService.updateUser(id, body);
            res.sendSuccess(updatedUser);
        } catch (IllegalArgumentException e) {
            res.sendError(400, e.getMessage());
            e.printStackTrace();
        } catch (ResourceNotFoundException e){
            res.sendError(404, e.getMessage());
            e.printStackTrace();
        } catch (Exception e){
            res.sendError(500, "Error tak terduga di server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}