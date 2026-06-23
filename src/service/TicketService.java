package service;

import repository.TicketRepository;
import model.Ticket;
import exception.*;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;

public class TicketService {
    private final TicketRepository ticketRepository = new TicketRepository();

    public List<Map<String, Object>> getAllTickets(Map<String, String> queryParams) {
        Map<String, String> filters = new HashMap<>();

        if (queryParams != null) {
            for (Map.Entry<String, String> entry : queryParams.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue();

                if ("eventId".equals(key) || "userId".equals(key) || "status".equals(key)) {
                    if (value != null && !value.trim().isEmpty()) {
                        filters.put(key, value.trim());
                    }
                }
            }
        }

        List<Ticket> tickets = ticketRepository.findAll(filters);

        List<Map<String, Object>> resultList = new ArrayList<>();

        for (Ticket ticket : tickets) {
            Map<String, Object> ticketMap = new HashMap<>();
            ticketMap.put("id", ticket.getId());
            ticketMap.put("eventId", ticket.getEventId());
            ticketMap.put("userId", ticket.getUserId());
            ticketMap.put("category", ticket.getCategory());
            ticketMap.put("quantity", ticket.getQuantity());
            ticketMap.put("unitPrice", ticket.getUnitPrice());
            ticketMap.put("totalPrice", ticket.getTotalPrice());
            ticketMap.put("purchaseDate", ticket.getPurchaseDate());
            ticketMap.put("status", ticket.getStatus());
            ticketMap.put("refundAmount", ticket.getRefundAmount());

            resultList.add(ticketMap);
        }

        return resultList;
    }

    public Map<String, Object> getTicketById(String id) {
        Ticket ticket = ticketRepository.findById(id);
        if (ticket == null) {
            throw new EventNotFoundException("Tiket dengan ID " + id + " tidak ditemukan!");
        }

        Map<String, Object> ticketMap = new HashMap<>();
        ticketMap.put("id", ticket.getId());
        ticketMap.put("eventId", ticket.getEventId());
        ticketMap.put("userId", ticket.getUserId());
        ticketMap.put("category", ticket.getCategory());
        ticketMap.put("quantity", ticket.getQuantity());
        ticketMap.put("unitPrice", ticket.getUnitPrice());
        ticketMap.put("totalPrice", ticket.getTotalPrice());
        ticketMap.put("purchaseDate", ticket.getPurchaseDate());
        ticketMap.put("status", ticket.getStatus());
        ticketMap.put("refundAmount", ticket.getRefundAmount());

        return ticketMap;
    }

    public Map<String, Object> buyTicket(Map<String, Object> data) {
        String id = (String) data.get("id");
        String eventId = (String) data.get("eventId");
        String userId = (String) data.get("userId");
        String category = (String) data.get("category");
        int quantity = (int) data.get("quantity");
        double unitPrice = (double) data.get("unitPrice");
        double totalPrice = unitPrice * quantity;
        String purchaseDate = (String) data.get("purchaseDate");
        String status = "active";
        double refundAmount = 0.0;

        if (quantity > 100) {
            throw new TicketSoldOutException("Pembelian gagal! Sisa tiket tidak mencukupi permintaan Anda.");
        }

        Ticket newTicket = new Ticket(id, eventId, userId, category, quantity, unitPrice, totalPrice, purchaseDate, status, refundAmount);

        ticketRepository.save(newTicket);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Tiket berhasil dibeli!");
        response.put("ticket", newTicket);

        return response;
    }

    public Map<String, Object> refundTicket(String id) {
        Ticket ticket = ticketRepository.findById(id);
        if (ticket == null) {
            throw new EventNotFoundException("Proses refund gagal! Tiket tidak ditemukan.");
        }

        if ("refunded".equalsIgnoreCase(ticket.getStatus())) {
            throw new RefundNotAllowedException("Maaf, tiket ini sudah pernah di-refund sebelumnya.");
        }

        double refundAmount = ticket.getTotalPrice();

        ticketRepository.updateRefund(id, refundAmount);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Refund berhasil diproses.");
        response.put("refundAmount", refundAmount);

        return response;
    }

    public Map<String, Object> getSalesReport(String id) {
        double[] summary = ticketRepository.getOrganizerSummary(id);

        Map<String, Object> response = new HashMap<>();
        response.put("organizerId", id);
        response.put("totalEvents", (int) summary[0]);
        response.put("totalRevenue", summary[1]);

        return response;
    }
}