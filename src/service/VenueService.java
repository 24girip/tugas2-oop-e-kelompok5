package handler;

import server.Request;
import server.Response;
import service.VenueService;
import exception.*;

import java.util.List;
import java.util.Map;


public class VenueService{
	private VenueService venueService;
	public VenueService(){
		this.venueService = new VenueService();
	}

	public void getAllVenues(Request req, Response res){
		try {
			System.out.println("Test!");
			List<Map<String, Object>> venuesData = venueService.getAllVenues();
			res.sendSuccess(venuesData);
		} catch (Exception e){
			res.sendError(500, "Internal Server Error: " + e.getMessage());
		}
	}
	public void getVenueById(Request req, Response res){
		try {
			String id = req.getPathParam("id");
			System.out.println(id);

			Map<String, Object> venueData = venueService.getVenueDetail(id);
			res.sendSuccess(venueData);
		} catch (Exception e){
			res.sendError(500, "Internal Server Error: " + e.getMessage());
		}
	}
	public void createVenue(Request req, Response res){
		try {
			Map<String, Object> body = req.getJSON();
			for (var entry : body.entrySet()) {
			    System.out.println(entry.getKey() + " -> " + entry.getValue());
			}

			Map<String, Object> createdVenue = venueService.createVenue(body);
			res.sendCreated(createdVenue);

		} catch (Exception e){
			res.sendError(500, "Internal Server Error: " + e.getMessage());
		}
	}
	public void updateVenue(Request req, Response res){
		try {
			String id = req.getPathParam("id");
			Map<String, Object> body = req.getJSON();
			System.out.println(id);
			for (var entry : body.entrySet()) {
			  System.out.println(entry.getKey() + " -> " + entry.getValue());
			}

			Map<String, Object> updatedVenue = venueService.updateVenue(id, body);
			res.sendSuccess(updatedVenue);
		} catch (Exception e){
			res.sendError(500, "Internal Server Error: " + e.getMessage());
		}
	}
}