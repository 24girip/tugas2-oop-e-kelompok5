package handler;

import server.Request;
import server.Response;
import service.VenueService;
import exception.*;

import java.util.List;
import java.util.Map;

//Author: Ager

public class VenueHandler{
	private VenueService venueService;
	public VenueHandler(){
		this.venueService = new VenueService();
	}

	public void getAllVenues(Request req, Response res){
		try {
			List<Map<String, Object>> venuesData = venueService.getAllVenues();
			res.sendSuccess(venuesData);
		} catch (IllegalArgumentException e) {
			res.sendError(400, e.getMessage());
			e.printStackTrace();
		} catch (Exception e){
			res.sendError(500, "Error tak terduga di server: " + e.getMessage());
			e.printStackTrace();
		}
	}
	public void getVenueById(Request req, Response res){
		try {
			String id = req.getPathParam("id");

			Map<String, Object> venueData = venueService.getVenueDetail(id);
			res.sendSuccess(venueData);
		} catch (ResourceNotFoundException e){
			res.sendError(404, e.getMessage());
			e.printStackTrace();
		} catch (IllegalArgumentException e){
			res.sendError(400, e.getMessage());
			e.printStackTrace();
		} catch (Exception e){
			res.sendError(500, "Error tak terduga di server: " + e.getMessage());
			e.printStackTrace();
		}
	}
	public void createVenue(Request req, Response res){
		try {
			Map<String, Object> body = req.getJSON();

			Map<String, Object> createdVenue = venueService.createVenue(body);
			res.sendCreated(createdVenue);
		} catch (IllegalArgumentException e){
			res.sendError(400, e.getMessage());
			e.printStackTrace();
		} catch (Exception e){
			res.sendError(500, "Error tak terduga di server: " + e.getMessage());
			e.printStackTrace();
		}
	}
	public void updateVenue(Request req, Response res){
		try {
			String id = req.getPathParam("id");
			Map<String, Object> body = req.getJSON();
			Map<String, Object> updatedVenue = venueService.updateVenue(id, body);
			res.sendSuccess(updatedVenue);
		} catch (ResourceNotFoundException e){
			res.sendError(404, e.getMessage());
			e.printStackTrace();
		} catch (IllegalArgumentException e){
			res.sendError(400, e.getMessage());
			e.printStackTrace();
		} catch (Exception e){
			res.sendError(500, "Error tak terduga di server: " + e.getMessage());
			e.printStackTrace();
		}
	}
}