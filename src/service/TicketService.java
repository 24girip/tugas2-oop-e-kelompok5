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

// Author : Prananda

/**
 * Service class yang bertanggung jawab untuk mengelola seluruh logika bisnis
 * terkait transaksi tiket, termasuk pencarian, pembelian, dan pengembalian dana (refund).
 * Class ini berinteraksi langsung dengan TicketRepository, EventRepository, dan UserRepository.
 * @version 1.0
 */
public class TicketService {

    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    /**
     * Daftar nama kolom/key yang diizinkan untuk melakukan filter pencarian tiket.
     */
    private static final List<String> ALLOWED_FILTER_COLUMNS = List.of("eventId", "userId", "status");

    /**
     * Constructor untuk menginisialisasi seluruh repository pendukung TicketService.
     */
    public TicketService() {
        this.ticketRepository = new TicketRepository();
        this.eventRepository = new EventRepository();
        this.userRepository = new UserRepository();
    }

    /**
     * Mengambil semua data tiket yang terdaftar berdasarkan query parameter/filter tertentu.
     * Validasi dilakukan untuk memastikan hanya key yang diizinkan yang dapat diproses.
     * @param queryParams Map berisi kriteria filter (eventId, userId, atau status).
     * @return List dari Map yang berisi detail data tiket yang sudah diformat.
     * @throws IllegalArgumentException Jika parameter tidak dikenali atau nilai parameter kosong.
     */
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
            Event event = eventRepository.findById(ticket.getEventId());
            User user = userRepository.findById(ticket.getUserId());

            Map<String, Object> ticketMap = new LinkedHashMap<>();
            ticketMap.put("id", ticket.getId());

            if (event != null) {
                ticketMap.put("event", event.getName());
            } else {
                ticketMap.put("event", ticket.getEventId());
            }

            if (user != null) {
                ticketMap.put("buyer", user.getName());
            } else {
                ticketMap.put("buyer", ticket.getUserId());
            }

            ticketMap.put("category", ticket.getCategory());
            ticketMap.put("quantity", ticket.getQuantity());
            ticketMap.put("totalPrice", ticket.getTotalPrice());
            ticketMap.put("status", ticket.getStatus());

            if ("refunded".equalsIgnoreCase(ticket.getStatus())) {
                ticketMap.put("refundAmount", ticket.getRefundAmount());
            }

            responseList.add(ticketMap);
        }

        return responseList;
    }

    /**
     * Mencari detail informasi tiket berdasarkan ID unik tiket.
     * @param id ID unik tiket yang dicari.
     * @return Map berisi data detail tiket beserta relasi event dan pembelinya.
     * @throws ResourceNotFoundException Jika tiket dengan ID tersebut tidak ditemukan di database.
     */
    public Map<String, Object> getTicketById(String id) {
        Ticket ticket = ticketRepository.findById(id);
        if (ticket == null) {
            throw new ResourceNotFoundException("Tiket dengan id '" + id + "' tidak ditemukan.");
        }
        return mapTicketToDetail(ticket, null, null);
    }

    /**
     * Memproses transaksi pembelian tiket baru dengan melakukan serangkaian validasi aturan bisnis
     * seperti pengecekan eksistensi user/event, tanggal kadaluarsa event, kecocokan kategori,
     * dan sisa kapasitas kuota tiket.
     * @param requestBody Map berformat JSON dari HTTP request yang berisi eventId, userId, category, dan quantity.
     * @return Map berisi detail informasi tiket yang sukses dibeli.
     * @throws IllegalArgumentException Jika request body kosong, field wajib tidak diisi, quantity bernilai negatif/nol,
     * atau mencoba membeli tiket untuk event yang sudah lampau.
     * @throws ResourceNotFoundException Jika user terkait tidak terdaftar di sistem.
     * @throws EventNotFoundException Jika event terkait tidak ditemukan di sistem.
     * @throws TicketSoldOutException Jika jumlah tiket yang diminta melebihi sisa kapasitas kuota kategori event.
     */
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
        eventRepository.incrementFilled(newTicket.getEventId(), newTicket.getCategory(), newTicket.getQuantity());

        return mapTicketToDetail(newTicket, event, user);
    }

    /**
     * Memproses pengembalian dana (refund) tiket berdasarkan aturan polimorfisme event.
     * Hanya event yang mengimplementasikan interface {@link model.Refundable} yang dapat diproses refund-nya.
     * Besar nominal refund dikalkulasi secara dinamis berdasarkan sisa hari menuju pelaksanaan event.
     * @param id ID unik tiket yang ingin di-refund.
     * @return Map berisi ringkasan data transaksi refund yang berhasil, termasuk persentase dan nominal uang kembali.
     * @throws ResourceNotFoundException Jika tiket dengan ID tersebut tidak ditemukan.
     * @throws RefundNotAllowedException Jika tiket sudah berstatus 'refunded', jenis event tidak mendukung fitur refund,
     * atau masa tenggang waktu pengajuan refund sudah habis (0%).
     * @throws EventNotFoundException Jika data event yang terikat dengan tiket tersebut tidak ditemukan.
     */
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
        eventRepository.decrementFilled(ticket.getEventId(), ticket.getCategory(), ticket.getQuantity());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", ticket.getId());
        response.put("event", event.getName());
        response.put("totalPaid", ticket.getTotalPrice());
        response.put("refundPercentage", refundPercentage);
        response.put("refundAmount", refundAmount);
        response.put("status", "refunded");

        return response;
    }

    /**
     * Helper method internal untuk melakukan mapping (transformasi) dari entity {@link model.Ticket}
     * ke bentuk struktur {@link java.util.Map} agar siap dikonversi menjadi format response JSON di layer Handler.
     * @param ticket Objek entity Ticket asli dari database.
     * @param eventOpt Objek Event opsional (jika sudah di-load sebelumnya) untuk efisiensi performa query.
     * @param userOpt Objek User opsional (jika sudah di-load sebelumnya) untuk efisiensi performa query.
     * @return Map berisi representasi detail data tiket terformat.
     */
    private Map<String, Object> mapTicketToDetail(Ticket ticket, Event eventOpt, User userOpt) {
        Event event = (eventOpt != null) ? eventOpt : eventRepository.findById(ticket.getEventId());
        User user = (userOpt != null) ? userOpt : userRepository.findById(ticket.getUserId());

        Map<String, Object> ticketMap = new LinkedHashMap<>();
        ticketMap.put("id", ticket.getId());

        if (event != null) {
            Map<String, String> eventMap = new LinkedHashMap<>(); 
            eventMap.put("id", event.getId());
            eventMap.put("name", event.getName());
            eventMap.put("type", event.getType());
            eventMap.put("date", event.getDate());
            ticketMap.put("event", eventMap);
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