package service;

import repository.VenueRepository;
import repository.EventRepository;
import model.Venue;
import model.Event;
import exception.*;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;

public class VenueService {

    private final VenueRepository venueRepository;
    private final EventRepository eventRepository;

    public VenueService() {
        this.venueRepository = new VenueRepository();
        this.eventRepository = new EventRepository();
    }

    public List<Map<String, Object>> getAllVenues() {
        List<Venue> venues = venueRepository.findAll();
        List<Map<String, Object>> venueList = new ArrayList<>();
        
        for (Venue venue : venues) {
            Map<String, Object> venueData = new HashMap<>();
            venueData.put("id", venue.getId());
            venueData.put("name", venue.getName());
            venueData.put("address", venue.getAddress());
            venueData.put("maxCapacity", venue.getMaxCapacity());
            venueList.add(venueData);
        }
        return venueList;
    }

    public Map<String, Object> getVenueDetail(String id) {
        Venue venue = venueRepository.findById(id.trim());
        if (venue == null) {
            throw new ResourceNotFoundException("Venue dengan id '" + id + "'tidak ditemukan.");
        }

        List<Event> allEvents = eventRepository.findAll(null);
        List<Map<String, Object>> eventList = new ArrayList<>();

        if (allEvents != null) {
            for (Event event : allEvents) {
                if (id.trim().equals(event.getVenueId())) {
                    Map<String, Object> eventData = new HashMap<>();
                    eventData.put("id", event.getId());
                    eventData.put("name", event.getName());
                    eventData.put("date", event.getDate());
                    eventList.add(eventData);
                }
            }
        }

        Map<String, Object> detailResponse = new LinkedHashMap<>();
        detailResponse.put("id", venue.getId());
        detailResponse.put("name", venue.getName());
        detailResponse.put("address", venue.getAddress());
        detailResponse.put("maxCapacity", venue.getMaxCapacity());
        detailResponse.put("events", eventList);

        return detailResponse;
    }

    public Map<String, Object> createVenue(Map<String, Object> data) {
        if (data == null || data.isEmpty()) {
            throw new IllegalArgumentException("Request body harus berformat JSON dan tidak boleh kosong.");
        }
        if (!data.containsKey("name") || data.get("name") == null || String.valueOf(data.get("name")).trim().isEmpty()) {
            throw new IllegalArgumentException("Field 'name' tidak boleh kosong");
        }
        if (!data.containsKey("address") || data.get("address") == null || String.valueOf(data.get("address")).trim().isEmpty()) {
            throw new IllegalArgumentException("Field 'address' tidak boleh kosong");
        }
        if (!data.containsKey("maxCapacity") || data.get("maxCapacity") == null) {
            throw new IllegalArgumentException("Field 'maxCapacity' tidak boleh kosong");
        }

        int validatedCapacity = parseCapacity(data.get("maxCapacity"));

        Venue venue = new Venue();
        String generatedId = UniformIdGenerator.generateId("VNU-");

        venue.setId(generatedId);
        venue.setName(String.valueOf(data.get("name")).trim());
        venue.setAddress(String.valueOf(data.get("address")).trim());
        venue.setMaxCapacity(validatedCapacity);

        venueRepository.save(venue);

        Map<String, Object> response = new HashMap<>();
        response.put("id", venue.getId());
        response.put("name", venue.getName());
        response.put("address", venue.getAddress());
        response.put("maxCapacity", venue.getMaxCapacity());

        return response;
    }

    public Map<String, Object> updateVenue(String id, Map<String, Object> data) {
        if (data == null || data.isEmpty()) {
            throw new IllegalArgumentException("Request body harus berformat JSON dan tidak boleh kosong.");
        }

        Venue venue = venueRepository.findById(id.trim());
        if (venue == null) {
            throw new ResourceNotFoundException("Venue dengan id '" + id + "'tidak ditemukan.");
        }

        if (data.containsKey("name")) {
            Object nameObj = data.get("name");
            if (nameObj == null || String.valueOf(nameObj).trim().isEmpty()) {
                throw new IllegalArgumentException("Field 'name' tidak boleh kosong.");
            }
            venue.setName(String.valueOf(nameObj).trim());
        }

        if (data.containsKey("address")) {
            Object addressObj = data.get("address");
            if (addressObj == null || String.valueOf(addressObj).trim().isEmpty()) {
                throw new IllegalArgumentException("Field 'address' tidak boleh kosong.");
            }
            venue.setAddress(String.valueOf(addressObj).trim());
        }

        if (data.containsKey("maxCapacity")) {
            Object capacityObj = data.get("maxCapacity");
            if (capacityObj == null) {
                throw new IllegalArgumentException("Field 'maxCapacity' tidak boleh kosong.");
            }
            int validatedCapacity = parseCapacity(capacityObj);
            venue.setMaxCapacity(validatedCapacity);
        }

        venueRepository.update(venue);

        Map<String, Object> response = new HashMap<>();
        response.put("id", venue.getId());
        response.put("name", venue.getName());
        response.put("address", venue.getAddress());
        response.put("maxCapacity", venue.getMaxCapacity());

        return response;
    }

    private int parseCapacity(Object capacityObj) {
        int capacity;
        
        if (capacityObj instanceof Integer) {
            capacity = (Integer) capacityObj;
        } else if (capacityObj instanceof Long) {
            capacity = ((Long) capacityObj).intValue();
        } else if (capacityObj instanceof Double) {
            capacity = ((Double) capacityObj).intValue();
        } else if (capacityObj instanceof String) {
            capacity = Integer.parseInt(String.valueOf(capacityObj).trim());
        } else {
            throw new IllegalArgumentException("Tipe data field 'maxCapacity' harus berupa angka.");
        }

        if (capacity <= 0) {
            throw new IllegalArgumentException("Nilai dari field 'maxCapacity' harus lebih dari 0");
        }
        
        return capacity;
    }
}