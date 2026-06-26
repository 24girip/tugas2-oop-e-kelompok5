package service;

import repository.EventRepository;
import repository.UserRepository;
import repository.VenueRepository;

import model.Event;
import model.Concert;
import model.Seminar;
import model.SportMatch;
import model.Refundable;
import model.User;
import model.Venue;

import exception.EventNotFoundException;
import exception.ResourceNotFoundException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


//author: Kafka

public class EventService {

    private EventRepository eventRepository;
    private UserRepository userRepository;
    private VenueRepository venueRepository;

    private static List<String> SEMINAR_CATEGORIES = List.of("general");
    private static List<String> SPORT_MATCH_CATEGORIES = List.of("tribune", "vip", "vvip");
    private static List<String> CONCERT = List.of("vip", "regular", "festival");

    private static List<String> ALLOWED_FILTER_COLUMNS = List.of("type", "dateFrom");
    private static List<String> UPDATABLE_COLUMNS = List.of("name", "date", "basePrice");
    private static List<String> CREATION_COLUMNS = List.of("type", "name", "venueId", "organizerId", "date", "basePrice", "capacity");

    /**
     * Konstruktor untuk membuat instance EventService.
     * Menginisialisasi repositori yang dibutuhkan (EventRepository, UserRepository, VenueRepository).
     */
    public EventService() {
        this.eventRepository = new EventRepository();
        this.userRepository = new UserRepository();
        this.venueRepository = new VenueRepository();
    }

    /**
     * Mengambil daftar semua event dengan opsi filter berdasarkan parameter pencarian.
     * @param queryParams sebuah Map yang berisi parameter query (type, dateFrom) untuk menyaring data.
     * @return sebuah List of Map, di mana setiap Map merepresentasikan ringkasan detail dari sebuah acara.
     * @throws IllegalArgumentException jika parameter pencarian tidak valid, tidak diizinkan, atau memiliki nilai kosong.
     */
    public List<Map<String, Object>> getAllEvents(Map<String, String> queryParams) {
        Map<String, String> filters = new HashMap<>();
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
                filters.put(key, value);
            }
        }

        List<Event> events = eventRepository.findAll(filters);
        List<Map<String, Object>> responseList = new ArrayList<>();

        for (Event event : events) {
            Map<String, Object> eventMap = new LinkedHashMap<>();
            eventMap.put("id", event.getId());
            eventMap.put("type", event.getType());
            eventMap.put("name", event.getName());
            eventMap.put("venueId", event.getVenueId());
            eventMap.put("organizerId", event.getOrganizerId());
            eventMap.put("date", event.getDate());
            eventMap.put("basePrice", event.getBasePrice());
            
            responseList.add(eventMap);
        }

        return responseList;
    }

    /**
     * Mengambil detail lengkap dari sebuah acara secara spesifik berdasarkan ID.
     * Menggabungkan data dari venue, organizer, kalkulasi harga tiket, kapasitas tersisa, dan kebijakan pengembalian dana.
     * @param id String ID dari event yang ingin dicari.
     * @return sebuah Map berisi informasi komprehensif terkait acara tersebut.
     * @throws EventNotFoundException jika acara dengan ID yang diberikan tidak ditemukan di database.
     */
    public Map<String, Object> getEventDetail(String id) {
        Event event = eventRepository.findById(id);
        if (event == null) {
            throw new EventNotFoundException("Event dengan id '" + id + "' tidak ditemukan.");
        }

        Venue venue = venueRepository.findById(event.getVenueId());
        User organizer = userRepository.findById(event.getOrganizerId());

        Map<String, Object> venueData = new LinkedHashMap<>();
        if (venue != null) {
            venueData.put("id", venue.getId());
            venueData.put("name", venue.getName());
        }

        Map<String, Object> organizerData = new LinkedHashMap<>();
        if (organizer != null) {
            organizerData.put("id", organizer.getId());
            organizerData.put("name", organizer.getName());
        }

        Map<String, Map<String, Integer>> capacities = eventRepository.findCapacities(id);
        Map<String, Integer> remainingCapacity = new LinkedHashMap<>();
        Map<String, Double> priceList = new LinkedHashMap<>();

        for (Map.Entry<String, Map<String, Integer>> entry : capacities.entrySet()) {
            String category = entry.getKey();
            int total = entry.getValue().get("total");
            int filled = entry.getValue().get("filled");
            
            remainingCapacity.put(category, total - filled);
            priceList.put(category, event.calculateTicketPrice(category));
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", event.getId());
        response.put("type", event.getType());
        response.put("name", event.getName());
        response.put("venue", venueData);
        response.put("organizer", organizerData);
        response.put("date", event.getDate());
        response.put("basePrice", event.getBasePrice());
        response.put("priceList", priceList);
        response.put("remainingCapacity", remainingCapacity);

        if (event instanceof Refundable) {
            response.put("refundable", true);
            if (event instanceof Concert) {
                response.put("refundPolicy", "100% if >14 days, 50% if 7-14 days, 0% if <7 days");
            } else if (event instanceof Seminar) {
                response.put("refundPolicy", "100% if >1 days, 0% if <=1 days");
            }
        }

        return response;
    }

    /**
     * Memvalidasi masukan dan membuat event baru berserta kapasitas tiketnya ke dalam database.
     * @param data sebuah Map berformat JSON yang merepresentasikan data masukan untuk event baru.
     * @return sebuah Map berisi detail lengkap event yang baru saja berhasil dibuat.
     * @throws IllegalArgumentException jika format request tidak valid, ada field yang kosong, harga/kapasitas bukan angka, jadwal venue bentrok, atau user tidak memiliki akses.
     * @throws ResourceNotFoundException jika venue yang dituju tidak ditemukan.
     */
    public Map<String, Object> createEvent(Map<String, Object> data) {
        if (data == null || data.isEmpty()) {
            throw new IllegalArgumentException("Request body harus berformat JSON dan tidak boleh kosong.");
        }
        for (String key : data.keySet()) {
            if (!GlobalUtility.isInList(key.trim(), CREATION_COLUMNS)) {
                throw new IllegalArgumentException("Field '" + key + "' bukan merupakan kolom data yang valid.");
            }
        }
        String type = GlobalUtility.extractString(data, "type");
        String name = GlobalUtility.extractString(data, "name");
        String venueId = GlobalUtility.extractString(data, "venueId");
        String organizerId = GlobalUtility.extractString(data, "organizerId");
        String date = GlobalUtility.extractString(data, "date");

        if (type == null) {
            throw new IllegalArgumentException("Field 'type' tidak boleh kosong.");
        }
        if (name == null) {
            throw new IllegalArgumentException("Field 'name' tidak boleh kosong.");
        }
        if (venueId == null) {
            throw new IllegalArgumentException("Field 'venueId' tidak boleh kosong.");
        }
        if (organizerId == null) {
            throw new IllegalArgumentException("Field 'organizerId' tidak boleh kosong.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Field 'date' tidak boleh kosong.");
        }

        try {
            LocalDate eventDate = LocalDate.parse(date);
            if (eventDate.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Tanggal event tidak boleh sebelum hari ini.");
            }
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tanggal tidak valid. Gunakan format YYYY-MM-DD.");
        }

        Object basePriceObj = data.get("basePrice");
        if (basePriceObj == null || String.valueOf(basePriceObj).trim().isEmpty()) {
            throw new IllegalArgumentException("Field 'basePrice' tidak boleh kosong.");
        }

        double basePrice;
        try {
            basePrice = Double.parseDouble(String.valueOf(basePriceObj).trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Field 'basePrice' harus berupa angka yang valid.");
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> rawCapacity = (Map<String, Object>) data.get("capacity");

        User organizer = userRepository.findById(organizerId);
        if (organizer == null || !"organizer".equals(organizer.getRole())) {
            throw new IllegalArgumentException("Organizer tidak valid atau user bukan organizer.");
        }

        Venue venue = venueRepository.findById(venueId);
        if (venue == null) {
            throw new ResourceNotFoundException("Venue tidak ditemukan.");
        }

        if (eventRepository.existsByVenueAndDate(venueId, date, null)) {
            throw new IllegalArgumentException("Sudah ada event lain di venue yang sama pada tanggal tersebut.");
        }

        String id = GlobalUtility.generateId("EVT-");
        Event newEvent;

        switch (type.toLowerCase()) {
            case "concert":
                newEvent = new Concert(id, name, venueId, organizerId, date, basePrice);
                break;
            case "seminar":
                newEvent = new Seminar(id, name, venueId, organizerId, date, basePrice);
                break;
            case "sport_match":
                newEvent = new SportMatch(id, name, venueId, organizerId, date, basePrice);
                break;
            default:
                throw new IllegalArgumentException("Tipe event tidak valid: " + type);
        }

        Map<String, Integer> capacityMap = new LinkedHashMap<>();
        int totalEventCapacity = 0;

        if (rawCapacity != null) {
            for (Map.Entry<String, Object> entry : rawCapacity.entrySet()) {
                if (!GlobalUtility.isInList(entry.getKey(), newEvent.getCategories())) {
                    throw new IllegalArgumentException("Event dengan tipe ini tidak mendukung kategori '" + entry.getKey() + "'. Kategori didukung: " + newEvent.getCategories().toString());
                }

                Object capValueObj = entry.getValue();
                if (capValueObj == null || String.valueOf(capValueObj).trim().isEmpty()) {
                    throw new IllegalArgumentException("Kapasitas untuk kategori '" + entry.getKey() + "' tidak boleh kosong.");
                }

                int capValue;
                try {
                    capValue = Integer.parseInt(String.valueOf(capValueObj).trim());
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Kapasitas untuk kategori '" + entry.getKey() + "' harus berupa angka yang valid.");
                }

                capacityMap.put(entry.getKey(), capValue);
                totalEventCapacity += capValue;
            }
        }
        if (totalEventCapacity < 10){
            throw new IllegalArgumentException("Minimal kapasitas event adalah 10.");
        }

        if (totalEventCapacity > venue.getMaxCapacity()) {
            throw new IllegalArgumentException("Total kapasitas event (" + totalEventCapacity + ") melebihi kapasitas maksimum venue (" + venue.getMaxCapacity() + ").");
        }

        eventRepository.save(newEvent, capacityMap);

        return getEventDetail(id);
    }

    /**
     * Memperbarui detail dari acara yang sudah ada, misalnya nama, harga dasar, tanggal.
     * @param id String ID dari event yang akan diperbarui.
     * @param data sebuah Map berformat JSON yang memuat field-field data yang ingin diubah.
     * @return sebuah Map berisi detail lengkap event setelah diperbarui.
     * @throws IllegalArgumentException jika format request tidak valid, kolom diubah dilarang, field kosong, harga bukan angka, atau ada bentrokan venue karena pergantian tanggal.
     * @throws EventNotFoundException jika acara dengan ID yang diberikan tidak ditemukan.
     */
    public Map<String, Object> updateEvent(String id, Map<String, Object> data) {
        if (data == null || data.isEmpty()) {
            throw new IllegalArgumentException("Request body harus berformat JSON dan tidak boleh kosong.");
        }

        Event existingEvent = eventRepository.findById(id);
        if (existingEvent == null) {
            throw new EventNotFoundException("Event dengan id '" + id + "' tidak ditemukan.");
        }

        for (String key : data.keySet()) {
            if (!GlobalUtility.isInList(key.trim(), UPDATABLE_COLUMNS)) {
                throw new IllegalArgumentException("Field '" + key + "' bukan merupakan kolom data yang valid.");
            }
        }

        if (data.containsKey("name")) {
            String name = GlobalUtility.extractString(data, "name");
            if (name == null) {
                throw new IllegalArgumentException("Field 'name' tidak boleh kosong.");
            }
            existingEvent.setName(name);
        }

        if (data.containsKey("basePrice")) {
            Object basePriceObj = data.get("basePrice");
            if (basePriceObj == null || String.valueOf(basePriceObj).trim().isEmpty()) {
                throw new IllegalArgumentException("Field 'basePrice' tidak boleh kosong.");
            }
            try {
                existingEvent.setBasePrice(Double.parseDouble(String.valueOf(basePriceObj).trim()));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Field 'basePrice' harus berupa angka yang valid.");
            }
        }

        if (data.containsKey("date")) {
            String date = GlobalUtility.extractString(data, "date");
            if (date == null) {
                throw new IllegalArgumentException("Field 'date' tidak boleh kosong.");
            }
            
            if (!date.equals(existingEvent.getDate())) {
                if (eventRepository.existsByVenueAndDate(existingEvent.getVenueId(), date, id)) {
                    throw new IllegalArgumentException("Sudah ada event lain di venue yang sama pada tanggal tersebut.");
                }
            }
            existingEvent.setDate(date);
        }

        eventRepository.update(existingEvent);

        return getEventDetail(id);
    }

    /**
     * Menghasilkan ringkasan harga tiket untuk seluruh kategori dari semua acara yang terdaftar di database.
     * @return sebuah List of Map yang mencantumkan ID event, nama, tipe, dan harga per kategori tiket yang telah dihitung.
     */
    public List<Map<String, Object>> getPriceSummary() {
        List<Event> events = eventRepository.findAll(null);
        List<Map<String, Object>> summaryList = new ArrayList<>();

        for (Event event : events) {
            Map<String, Object> eventData = new LinkedHashMap<>();
            eventData.put("id", event.getId());
            eventData.put("name", event.getName());
            eventData.put("type", event.getType()); 

            Map<String, Double> prices = new LinkedHashMap<>();
            Map<String, Map<String, Integer>> capacities = eventRepository.findCapacities(event.getId());

            for (String category : capacities.keySet()) {
                prices.put(category, event.calculateTicketPrice(category));
            }

            eventData.put("prices", prices);
            summaryList.add(eventData);
        }

        return summaryList;
    }

    /**
     * Menghasilkan laporan penjualan tiket dari suatu event tertentu.
     * Mengalkulasi jumlah tiket terjual serta total pendapatan untuk setiap kategori tiket.
     * @param eventId String ID acara yang ingin dilihat laporannya.
     * @return sebuah Map berisi rincian nama acara, jumlah tiket terjual, dan nominal pendapatan per kategori.
     * @throws IllegalArgumentException jika parameter eventId tidak diberikan kosong/null.
     * @throws EventNotFoundException jika acara dengan ID tersebut tidak ditemukan.
     */
    public Map<String, Object> getSalesReport(String eventId) {
        if (eventId == null || eventId.trim().isEmpty()) {
            throw new IllegalArgumentException("Id Event tidak diberikan.");
        }

        Event existingEvent = eventRepository.findById(eventId);
        if (existingEvent == null) {
            throw new EventNotFoundException("Event dengan id '" + eventId + "' tidak ditemukan.");
        }

        Map<String, Object> details = new LinkedHashMap<>();
        details.put("id", existingEvent.getId());
        details.put("name", existingEvent.getName());
        details.put("type", existingEvent.getType());

        Map<String, Map<String, Integer>> caps = eventRepository.findCapacities(eventId); 
        
        Map<String, Integer> ticketSoldPerCategory = new LinkedHashMap<>();
        Map<String, Double> revenuePerCategory = new LinkedHashMap<>();
        if (caps != null) {
            for (Map.Entry<String, Map<String, Integer>> entry : caps.entrySet()) {
                String category = entry.getKey();
                Map<String, Integer> categoryDetails = entry.getValue();
                int ticketsSold = (categoryDetails != null && categoryDetails.get("filled") != null) 
                                  ? categoryDetails.get("filled") 
                                  : 0;

                double ticketPrice = existingEvent.calculateTicketPrice(category);
                
                ticketSoldPerCategory.put(category, ticketsSold);
                revenuePerCategory.put(category, ticketsSold * ticketPrice);
            }
        }

        details.put("ticketsSold", ticketSoldPerCategory);
        details.put("revenuePerCategory", revenuePerCategory);

        return details;
    }
}