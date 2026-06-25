package handler;

import server.Request;
import server.Response;
import service.TicketService;
import exception.*;

import java.util.List;
import java.util.Map;

//Author: Ager

public class TicketHandler {
	private TicketService ticketService;

	public TicketHandler(){
		this.ticketService = new TicketService();
	}
	public void getAllTickets(Request req, Response res){
		try {
			Map<String, String> queryParams = req.getQueryParams();
			List<Map<String, Object>> ticketsData = ticketService.getAllTickets(queryParams);
			res.sendSuccess(ticketsData);
		} catch (IllegalArgumentException e){
			res.sendError(400, e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			res.sendError(500, "Error tak terduga di server: " + e.getMessage());
			e.printStackTrace();
		}
	}
	public void getTicketById(Request req, Response res){
		try {
			String id = req.getPathParam("id");
			Map<String, Object> ticketData = ticketService.getTicketById(id);
			res.sendSuccess(ticketData);
		} catch (EventNotFoundException e){
			res.sendError(404, e.getMessage());
			e.printStackTrace();
		} catch (IllegalArgumentException e){
			res.sendError(400, e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			res.sendError(500, "Error tak terduga di server: " + e.getMessage());
			e.printStackTrace();
		}
	}
	public void purchaseTicket(Request req, Response res){
		try {
			Map<String, Object> body = req.getJSON();
			Map<String, Object> purchasedTicket = ticketService.purchaseTicket(body);
			res.sendCreated(purchasedTicket);
		} catch (TicketSoldOutException e){
			res.sendError(400, e.getMessage());
			e.printStackTrace();
		} catch (ResourceNotFoundException e){
			res.sendError(404, e.getMessage());
			e.printStackTrace();
		} catch (IllegalArgumentException e){
			res.sendError(400, e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			res.sendError(500, "Error tak terduga di server: " + e.getMessage());
			e.printStackTrace();
		}
	}
	public void refundTicket(Request req, Response res){
		try {
			String id = req.getPathParam("id");

			Map<String, Object> refundedTicket = ticketService.refundTicket(id);
			res.sendSuccess(refundedTicket);
		} catch (RefundNotAllowedException e){
			res.sendError(400, e.getMessage());
			e.printStackTrace();
		} catch (EventNotFoundException e){
			res.sendError(404, e.getMessage());
			e.printStackTrace();
		} catch (ResourceNotFoundException e){
			res.sendError(404, e.getMessage());
			e.printStackTrace();
		} catch (IllegalArgumentException e){
			res.sendError(400, e.getMessage());
			e.printStackTrace();
		} catch (Exception e) {
			res.sendError(500, "Error tak terduga di server: " + e.getMessage());
			e.printStackTrace();
		}
	}
}