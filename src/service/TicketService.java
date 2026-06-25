package service;

import repository.TicketRepository;
import repository.EventRepository;
import repository.UserRepository;
import model.Ticket;
import model.Event;
import model.Refundable;
import model.User;
import exception.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TicketService {

    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    private static final List<String> ALLOWED_FILTER_COLUMNS = List.of("eventId", "userId", "status");

    public TicketService() {
        this.ticketRepository = new TicketRepository();
        this.eventRepository = new EventRepository();
        this.userRepository = new UserRepository();
    }

    public List<Map<String, Object>> getAllTickets(Map<String, String> queryParams) {
        Map<String, String> conditions = new HashMap<>();

        if (queryParams != null) {
            for (Map.Entry<String, String> entry : queryParams.entrySet()) {
                String key = entry.getKey().trim();
                String value = entry.getValue().trim();

                if (!GlobalUtility.isInList(key, ALLOWED_FILTER_COLUMNS)) {
                    throw new IllegalArgumentException("Parameter '" + key + "' tidak diizinkan atau tidak dikenali.");
                }
                if (value == null || value.isEmpty()) {
                    throw new IllegalArgumentException("Value dari parameter '" + key + "' kosong.");
                }
                conditions.put(key, value);
            }
        }

        List<Ticket> tickets = ticketRepository.findAll(conditions);
        List<Map<String, Object>> responseList = new ArrayList<>();

        for (Ticket ticket : tickets) {
            responseList.add(mapTicketToDetail(ticket, null, null));
        }

        return responseList;
    }

    public Map<String, Object> getTicketById(String id) {
        Ticket ticket = ticketRepository.findById(id);
        if (ticket == null) {
            throw new ResourceNotFoundException("Tiket dengan id '" + id + "' tidak ditemukan.");
        }
        return mapTicketToDetail(ticket, null, null);
    }

    public Map<String, Object> purchaseTicket(Map<String, Object> requestBody) {
        if (requestBody == null || requestBody.isEmpty()) {
            throw new IllegalArgumentException("Request body harus berformat JSON dan tidak boleh kosong.");
        }

        String eventId = GlobalUtility.extractString(requestBody, "eventId");
        String userId = GlobalUtility.extractString(requestBody, "userId");
        String category = GlobalUtility.extractString(requestBody, "category");
        Object quantityObj = requestBody.get("quantity");

        if (eventId == null) {
            throw new IllegalArgumentException("Field 'eventId' tidak boleh kosong.");
        }

        if (userId == null) {
            throw new IllegalArgumentException("Field 'userId' tidak boleh kosong.");
        }

        if (category == null) {
            throw new IllegalArgumentException("Field 'category' tidak boleh kosong.");
        }

        if (quantityObj == null || String.valueOf(quantityObj).trim().isEmpty()) {
            throw new IllegalArgumentException("Field 'quantity' tidak boleh kosong.");
        }

        int quantity = Integer.parseInt(String.valueOf(quantityObj).trim());

        if (quantity <= 0) {
            throw new IllegalArgumentException("Field 'quantity' harus lebih dari 0.");
        }

        User user = userRepository.findById(userId);
        if (user == null) {
            throw new ResourceNotFoundException("User dengan id '" + userId + "' tidak ditemukan.");
        }

        Event event = eventRepository.findById(eventId);
        if (event == null) {
            throw new EventNotFoundException("Event dengan id '" + eventId + "' tidak ditemukan.");
        }

        LocalDate purchaseDate = LocalDate.now();
        LocalDate eventDate = LocalDate.parse(event.getDate());

        if (purchaseDate.isAfter(eventDate)) {
            throw new IllegalArgumentException("Tidak dapat membeli tiket untuk event yang sudah berlalu.");
        }

        if (!GlobalUtility.isInList(category, event.getCategories())) {
            throw new IllegalArgumentException("Event ini tidak memiliki kategori tiket '" + category + "'.");
        }

        int remaining = eventRepository.getRemainingCapacity(eventId, category);
        if (quantity > remaining) {
            throw new TicketSoldOutException("Kapasitas untuk kategori ini sudah habis.");
        }

        double unitPrice = event.calculateTicketPrice(category);
        double totalPrice = unitPrice * quantity;

        String newId = GlobalUtility.generateId("TKT-");
        String status = "active";
        double refundAmount = 0.0;

        Ticket newTicket = new Ticket(newId, eventId, userId, category, quantity, unitPrice, totalPrice, purchaseDate.toString(), status, refundAmount);
        ticketRepository.save(newTicket);

        return mapTicketToDetail(newTicket, event, user);
    }

    public Map<String, Object> refundTicket(String id) {
        Ticket ticket = ticketRepository.findById(id);
        if (ticket == null) {
            throw new ResourceNotFoundException("Tiket dengan id '" + id + "' tidak ditemukan.");
        }

        if ("refunded".equalsIgnoreCase(ticket.getStatus())) {
            throw new RefundNotAllowedException("Tiket ini sudah pernah di-refund sebelumnya.");
        }

        Event event = eventRepository.findById(ticket.getEventId());
        if (event == null) {
            throw new EventNotFoundException("Event terkait tiket ini tidak ditemukan.");
        }

        if (!(event instanceof Refundable)) {
            throw new RefundNotAllowedException(event.getClass().getSimpleName() + " events do not support refunds");
        }

        LocalDate eventDate = LocalDate.parse(event.getDate());
        LocalDate today = LocalDate.now();
        int daysBeforeEvent = (int) ChronoUnit.DAYS.between(today, eventDate);

        Refundable refundableEvent = (Refundable) event;
        double refundPercentage = refundableEvent.calculateRefund(daysBeforeEvent);

        if (refundPercentage <= 0.0) {
            throw new RefundNotAllowedException("Masa berlaku refund untuk event ini sudah habis (0% refund).");
        }

        double refundAmount = ticket.getTotalPrice() * (refundPercentage / 100.0);

        ticketRepository.updateRefund(id, refundAmount);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", ticket.getId());
        response.put("event", event.getName());
        response.put("totalPaid", ticket.getTotalPrice());
        response.put("refundPercentage", refundPercentage);
        response.put("refundAmount", refundAmount);
        response.put("status", "refunded");

        return response;
    }

    private Map<String, Object> mapTicketToDetail(Ticket ticket, Event eventOpt, User userOpt) {
        Event event = (eventOpt != null) ? eventOpt : eventRepository.findById(ticket.getEventId());
        User user = (userOpt != null) ? userOpt : userRepository.findById(ticket.getUserId());

        Map<String, Object> ticketMap = new LinkedHashMap<>();
        ticketMap.put("id", ticket.getId());

        if (event != null) {
            ticketMap.put("event", event.getName());
            ticketMap.put("eventType", event.getType());
        } else {
            ticketMap.put("event", ticket.getEventId());
        }

        if (user != null) {
            Map<String, String> buyerMap = new LinkedHashMap<>();
            buyerMap.put("id", user.getId());
            buyerMap.put("name", user.getName());
            ticketMap.put("buyer", buyerMap);
        } else {
            ticketMap.put("buyer", ticket.getUserId());
        }

        ticketMap.put("category", ticket.getCategory());
        ticketMap.put("quantity", ticket.getQuantity());
        ticketMap.put("unitPrice", ticket.getUnitPrice());
        ticketMap.put("totalPrice", ticket.getTotalPrice());
        ticketMap.put("purchaseDate", ticket.getPurchaseDate());
        ticketMap.put("status", ticket.getStatus());
        
        if ("refunded".equalsIgnoreCase(ticket.getStatus())) {
            ticketMap.put("refundAmount", ticket.getRefundAmount());
        }

        return ticketMap;
    }
}