package handler;

import server.Request;
import server.Response;
// import service.EventService;
import exception.*;

import java.util.List;
import java.util.Map;

/*TO-DO: Error Handling & Link to Services 
(this, TicketHandler, dan Venue Handler)*/

public class EventHandler {
	// private EventService eventService;
	// public EventHandler(){
	// 	this.eventService = new EventService();
	// }
	public void getAllEvents(Request req, Response res){
		try{
			Map<String, String> queryParams = req.getQueryParams();
			for (var entry : queryParams.entrySet()) {
				// Debug
				System.out.println(entry.getKey() + "---" + entry.getValue());
			}
			// Koresponden di Service layer nanti parameter argumenya (Map<String, String> queryParams)

			// List<Map<String, Object>> eventsData = {eventService};
			// res.sendSuccess(eventsData);
		} catch(Exception e) {
			res.sendError(500, "Internal Server Error: " + e.getMessage());
		}
	}
	public void getEventById(Request req, Response res){
		try{
			String id = req.getPathParam("id");
			System.out.println("id -> " + id);
			// Koresponden di Service layer nanti parameter argumenya (String id)

			// Map<String, Object> eventData = {eventService};
			// res.sendSuccess(eventData);
		} catch(Exception e) {
			res.sendError(500, "Internal Server Error: " + e.getMessage());
		}
	}
	public void createEvent(Request req, Response res){
		try{
			Map<String, Object> body = req.getJSON();
			for (var entry : body.entrySet()) {
				// Debug
				System.out.println(entry.getKey() + " ::: " + entry.getValue());
			}
			// Koresponden di Service layer nanti parameter argumenya (Map<String, Object> body)

			// Map<String, Object> createdEvent = {eventService};
			// res.sendCreated(createdEvent);
			
		} catch(Exception e) {
			res.sendError(500, "Internal Server Error: " + e.getMessage());
		}
	}
	public void updateEvent(Request req, Response res){
		String id = req.getPathParam("id");
		try{
			Map<String, Object> body = req.getJSON();
			for (var entry : body.entrySet()) {
				// Debug
				System.out.println(entry.getKey() + " ::: " + entry.getValue());
			}
			// Koresponden di Service layer nanti parameter argumenya (String id)

			// Map<String, Object> updatedEvent = {eventService};
			// res.sendSuccess(updatedEvent);
			
		} catch(Exception e) {
			res.sendError(500, "Internal Server Error: " + e.getMessage());
		}
	}
	public void getPriceSummary(Request req, Response res){
		try {
			System.out.println("Test!");
			// List<Map<String, Object>> priceSummaryData = {eventService};
			// res.sendSuccess(priceSummaryData);

			// Koresponden di Service layer nanti parameter argumenya gak ada
			
		} catch(Exception e) {
			res.sendError(500, "Internal Server Error: " + e.getMessage());
		}
	}
	public void getSales(Request req, Response res){
		String eventId = req.getQueryParam("eventId");
		try{
			System.out.println(eventId);
			// List<Map<String, Object>> salesData = {eventService};
			// res.sendSuccess(salesData);

			// Koresponden di Service layer nanti parameter argumenya (String eventId)
			
		} catch(Exception e) {
			res.sendError(500, "Internal Server Error: " + e.getMessage());
		}
	}
}