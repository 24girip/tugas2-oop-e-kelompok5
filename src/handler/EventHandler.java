package handler;

import server.Request;
import server.Response;
import service.EventService;
import exception.*;

import java.util.List;
import java.util.Map;

//Author: Ager

public class EventHandler {
	private EventService eventService;
	public EventHandler(){
		this.eventService = new EventService();
	}
	public void getAllEvents(Request req, Response res){
		try{
			Map<String, String> queryParams = req.getQueryParams();

			List<Map<String, Object>> eventsData = eventService.getAllEvents(queryParams);
			res.sendSuccess(eventsData);
		} catch(Exception e) {
			res.sendError(500, "Error tak terduga di server: " + e.getMessage());
			e.printStackTrace();
		}
	}
	public void getEventById(Request req, Response res){
		try{
			String id = req.getPathParam("id");
			Map<String, Object> eventData = eventService.getEventDetail(id);
			res.sendSuccess(eventData);
		} catch (EventNotFoundException e){
			res.sendError(404, e.getMessage());
			e.printStackTrace();
		} catch(Exception e) {
			res.sendError(500, "Error tak terduga di server: " + e.getMessage());
			e.printStackTrace();
		}
	}
	public void createEvent(Request req, Response res){
		try{
			Map<String, Object> body = req.getJSON();

			Map<String, Object> createdEvent = eventService.createEvent(body);
			res.sendCreated(createdEvent);
			
		} catch(ResourceNotFoundException e){
			res.sendError(404, e.getMessage());
			e.printStackTrace();
		} catch(IllegalArgumentException e){
			res.sendError(400, e.getMessage());
			e.printStackTrace();

		} catch(Exception e) {
			res.sendError(500, "Error tak terduga di server: " + e.getMessage());
			e.printStackTrace();
		}
	}
	public void updateEvent(Request req, Response res){
		String id = req.getPathParam("id");
		try{
			Map<String, Object> body = req.getJSON();

			Map<String, Object> updatedEvent = eventService.updateEvent(id, body);
			res.sendSuccess(updatedEvent);
		} catch(EventNotFoundException e){
			res.sendError(404, e.getMessage());
			e.printStackTrace();
		} catch(IllegalArgumentException e){
			res.sendError(400, e.getMessage());
			e.printStackTrace();
		} catch(Exception e) {
			res.sendError(500, "Error tak terduga di server: " + e.getMessage());
			e.printStackTrace();
		}
	}
	public void getPriceSummary(Request req, Response res){
		try {
			List<Map<String, Object>> priceSummaryData = eventService.getPriceSummary();
			res.sendSuccess(priceSummaryData);
			
		} catch(Exception e) {
			res.sendError(500, "Error tak terduga di server: " + e.getMessage());
			e.printStackTrace();
		}
	}
	public void getSales(Request req, Response res){
		String eventId = req.getQueryParam("eventId");
		try{
			Map<String, Object> salesData = eventService.getSalesReport(eventId);
			res.sendSuccess(salesData);
		} catch (EventNotFoundException e) {
			res.sendError(404, e.getMessage());
			e.printStackTrace();
		} catch(IllegalArgumentException e){
			res.sendError(400, e.getMessage());
			e.printStackTrace();
		} catch(Exception e) {
			res.sendError(500, "Error tak terduga di server: " + e.getMessage());
			e.printStackTrace();
		}
	}
}