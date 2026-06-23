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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class EventService {

    private EventRepository eventRepository;
    private UserRepository userRepository;
    private VenueRepository venueRepository;

    public EventService() {
        this.eventRepository = new EventRepository();
        this.userRepository = new UserRepository();
        this.venueRepository = new VenueRepository();
    }

    public List<Map<String, Object>> getAllEvents(String type, String dateFrom) {
        Map<String, String> filters = new HashMap<>();
        if (type != null && !type.trim().isEmpty()) {
            filters.put("type", type.trim());
        }
        if (dateFrom != null && !dateFrom.trim().isEmpty()) {
            filters.put("dateFrom", dateFrom.trim());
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

<<<<<<< Updated upstream
        // Kalkulasi sisa kapasitas dan daftar harga via Polymorphism
=======
>>>>>>> Stashed changes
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

<<<<<<< Updated upstream
        // Menambahkan properti refund jika object mengimplementasi interface Refundable
        if (event instanceof Refundable) {
            response.put("refundable", true);
            // hardcode informasi spesifik subclass sesuai dengan business rule dari read.md
=======
        if (event instanceof Refundable) {
            response.put("refundable", true);
>>>>>>> Stashed changes
            if (event instanceof Concert) {
                response.put("refundPolicy", "100% if >14 days, 50% if 7-14 days, 0% if <7 days");
            } else if (event instanceof Seminar) {
                response.put("refundPolicy", "100% if >1 days, 0% if <=1 days");
            }
        }

        return response;
    }

    public Map<String, Object> createEvent(Map<String, Object> data) {
        String type = (String) data.get("type");
        String name = (String) data.get("name");
        String venueId = (String) data.get("venueId");
        String organizerId = (String) data.get("organizerId");
        String date = (String) data.get("date");
        
<<<<<<< Updated upstream
        // Handling tipe numerik aman (int/double) dari parsing JSON
=======
>>>>>>> Stashed changes
        Number basePriceNum = (Number) data.get("basePrice");
        double basePrice = basePriceNum != null ? basePriceNum.doubleValue() : 0.0;

        @SuppressWarnings("unchecked")
        Map<String, Object> rawCapacity = (Map<String, Object>) data.get("capacity");

<<<<<<< Updated upstream
        // Validasi organizer
=======
>>>>>>> Stashed changes
        User organizer = userRepository.findById(organizerId);
        if (organizer == null || !"organizer".equals(organizer.getRole())) {
            throw new IllegalArgumentException("Organizer tidak valid atau user bukan organizer.");
        }

<<<<<<< Updated upstream
        // Validasi venue & total capacity
=======
>>>>>>> Stashed changes
        Venue venue = venueRepository.findById(venueId);
        if (venue == null) {
            throw new ResourceNotFoundException("Venue tidak ditemukan.");
        }

        Map<String, Integer> capacityMap = new LinkedHashMap<>();
        int totalEventCapacity = 0;
        
        if (rawCapacity != null) {
            for (Map.Entry<String, Object> entry : rawCapacity.entrySet()) {
                int capValue = ((Number) entry.getValue()).intValue();
                capacityMap.put(entry.getKey(), capValue);
                totalEventCapacity += capValue;
            }
        }

        if (totalEventCapacity > venue.getMaxCapacity()) {
            throw new IllegalArgumentException("Total kapasitas event (" + totalEventCapacity + ") melebihi kapasitas maksimum venue (" + venue.getMaxCapacity() + ").");
        }

<<<<<<< Updated upstream
        // Validasi tidak ada jadwal bentrok di venue & tanggal yang sama
=======
>>>>>>> Stashed changes
        if (eventRepository.existsByVenueAndDate(venueId, date, null)) {
            throw new IllegalArgumentException("Sudah ada event lain di venue yang sama pada tanggal tersebut.");
        }

        String id = "EVT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Event newEvent;

<<<<<<< Updated upstream
        // Instansiasi subclass berdasarkan tipe
=======
>>>>>>> Stashed changes
        switch (type != null ? type.toLowerCase() : "") {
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

        eventRepository.save(newEvent, capacityMap);

        return getEventDetail(id);
    }

    public Map<String, Object> updateEvent(String id, Map<String, Object> data) {
        Event existingEvent = eventRepository.findById(id);
        if (existingEvent == null) {
            throw new EventNotFoundException("Event dengan id '" + id + "' tidak ditemukan.");
        }

        String name = (String) data.get("name");
        String date = (String) data.get("date");
        Number basePriceNum = (Number) data.get("basePrice");

        if (name != null && !name.trim().isEmpty()) {
            existingEvent.setName(name);
        }
        
        if (basePriceNum != null) {
            existingEvent.setBasePrice(basePriceNum.doubleValue());
        }

        if (date != null && !date.trim().isEmpty()) {
<<<<<<< Updated upstream
            // Jika tanggal diubah, pastikan tidak bentrok di jadwal venue yang sama (kecuali dengan dirinya sendiri)
=======
>>>>>>> Stashed changes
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

    public List<Map<String, Object>> getPriceSummary() {
<<<<<<< Updated upstream
        // Fetch seluruh data event untuk polimorfisme
=======
>>>>>>> Stashed changes
        List<Event> events = eventRepository.findAll(null);
        List<Map<String, Object>> summaryList = new ArrayList<>();

        for (Event event : events) {
            Map<String, Object> eventData = new LinkedHashMap<>();
            eventData.put("id", event.getId());
            eventData.put("name", event.getName());
            eventData.put("type", event.getType());

            Map<String, Double> prices = new LinkedHashMap<>();
            Map<String, Map<String, Integer>> capacities = eventRepository.findCapacities(event.getId());

<<<<<<< Updated upstream
            // Polymorphism: Pemanggilan calculateTicketPrice() memanfaatkan late binding
=======
>>>>>>> Stashed changes
            for (String category : capacities.keySet()) {
                prices.put(category, event.calculateTicketPrice(category));
            }

            eventData.put("prices", prices);
            summaryList.add(eventData);
        }

        return summaryList;
    }
}