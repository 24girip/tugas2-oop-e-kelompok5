package handler;

import server.Request;
import server.Response;
// import service.TicketService;
import exception.*;

import java.util.List;
import java.util.Map;

//Author: ager, ...

// CEPAT BUAT SERVICE!!!!

public class TicketHandler {
	// private TicketService ticketService;

	// public TicketHandler(){
	// 	this.ticketService = new TicketService();
	// }
	public void getAllTickets(Request req, Response res){
		try {
			Map<String, String> queryParams = req.getQueryParams();
			for (var entry : queryParams.entrySet()) {
			    System.out.println(entry.getKey() + " -> " + entry.getValue());
			}
			// List<Map<String, Object>> ticketsData = {ticketService};
			// res.sendSuccess(ticketsData);
		} catch (Exception e) {
			res.sendError(500, "Internal Server Error: " + e.getMessage());
		}
	}
	public void getTicketById(Request req, Response res){
		try {
			String id = req.getPathParam("id");
			System.out.println(id);
			// Map<String, Object> ticketData = {ticketService};
			// res.sendSuccess(ticketData);
		} catch (Exception e) {
			res.sendError(500, "Internal Server Error: " + e.getMessage());
		}
	}
	public void purchaseTicket(Request req, Response res){
		try {
			Map<String, Object> body = req.getJSON();
			// Map<String, Object> purchasedTicket = {ticketService};
			// res.sendCreated(purchasedTicket);
		} catch (Exception e) {
			res.sendError(500, "Internal Server Error: " + e.getMessage());
		}
	}
	public void refundTicket(Request req, Response res){
		try {
			String id = req.getPathParam("id");
			System.out.println(id);

			// Map<String, Object> refundedTicket = {ticketService};
			// res.sendSuccess(refundedTicket);
		} catch (Exception e) {
			res.sendError(500, "Internal Server Error: " + e.getMessage());
		}
	}
}