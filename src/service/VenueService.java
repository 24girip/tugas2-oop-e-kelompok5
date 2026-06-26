//Author : Nanda
package service;

import exception.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Event;
import model.Venue;
import repository.EventRepository;
import repository.VenueRepository;

public class VenueService {

    private final VenueRepository venueRepository;
    private final EventRepository eventRepository;

    private static final List<String> UPDATABLE_COLUMNS = List.of("name", "address", "maxCapacity");

    /**
     * Membuat objek VenueService dan menginisialisasi repository
     * yang digunakan untuk mengelola data venue dan event.
     */
    public VenueService() {
        this.venueRepository = new VenueRepository();
        this.eventRepository = new EventRepository();
    }

    /**
     * Mengambil seluruh data Venue melalui repository.
     *
     * @return sebuah List of Map yang berisi seluruh data Venue yang berhasil diambil.
     */
    public List<Map<String, Object>> getAllVenues() {
        List<Venue> venues = venueRepository.findAll();
        List<Map<String, Object>> venueList = new ArrayList<>();

        for (Venue venue : venues) {
            Map<String, Object> venueData = new LinkedHashMap<>();
            venueData.put("id", venue.getId());
            venueData.put("name", venue.getName());
            venueData.put("address", venue.getAddress());
            venueData.put("maxCapacity", venue.getMaxCapacity());
            venueList.add(venueData);
        }
        return venueList;
    }

    /**
     * Mengambil data Venue spesifik berdasarkan id melalui repository.
     * Selain mengambil informasi venue, method ini juga menyertakan
     * daftar event yang menggunakan venue tersebut.
     *
     * @param id sebuah String id yang mewakili Venue.
     * @return sebuah Map yang berisikan detail Venue beserta daftar Event yang terkait.
     * @throws ResourceNotFoundException jika Venue dengan id yang diberikan tidak ditemukan.
     */
    public Map<String, Object> getVenueDetail(String id) {
        Venue venue = venueRepository.findById(id.trim());
        if (venue == null) {
            throw new ResourceNotFoundException("Venue dengan id '" + id + "' tidak ditemukan.");
        }

        List<Event> allEvents = eventRepository.findAll(null);
        List<Map<String, Object>> eventList = new ArrayList<>();

        if (allEvents != null) {
            for (Event event : allEvents) {
                if (id.trim().equals(event.getVenueId())) {
                    Map<String, Object> eventData = new LinkedHashMap<>();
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

    /**
     * Memvalidasi requestBody untuk membuat Venue,
     * lalu menginstruksikannya ke repository.
     *
     * @param data sebuah Map yang berisi data Venue yang akan dibuat.
     * @return sebuah Map yang berisi data Venue yang berhasil dibuat.
     * @throws IllegalArgumentException jika requestBody kosong, terdapat field
     * yang tidak valid, field wajib tidak diisi, atau nilai maxCapacity tidak valid.
     */
    public Map<String, Object> createVenue(Map<String, Object> data) {
        if (data == null || data.isEmpty()) {
            throw new IllegalArgumentException("Request body harus berformat JSON dan tidak boleh kosong.");
        }

        for (String key : data.keySet()) {
            if (!GlobalUtility.isInList(key.trim(), UPDATABLE_COLUMNS)) {
                throw new IllegalArgumentException("Field '" + key + "' bukan merupakan kolom data yang valid.");
            }
        }

        String name = GlobalUtility.extractString(data, "name");
        String address = GlobalUtility.extractString(data, "address");
        Object maxCapacityObj = data.get("maxCapacity");

        if (name == null) {
            throw new IllegalArgumentException("Field 'name' tidak boleh kosong.");
        }
        if (address == null) {
            throw new IllegalArgumentException("Field 'address' tidak boleh kosong.");
        }
        if (maxCapacityObj == null || String.valueOf(maxCapacityObj).trim().isEmpty()) {
            throw new IllegalArgumentException("Field 'maxCapacity' tidak boleh kosong.");
        }

        int validatedCapacity = parseCapacity(maxCapacityObj);

        Venue venue = new Venue();
        venue.setId(GlobalUtility.generateId("VNU-"));
        venue.setName(name);
        venue.setAddress(address);
        venue.setMaxCapacity(validatedCapacity);

        venueRepository.save(venue);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", venue.getId());
        response.put("name", venue.getName());
        response.put("address", venue.getAddress());
        response.put("maxCapacity", venue.getMaxCapacity());

        return response;
    }

    /**
     * Memvalidasi requestBody untuk memperbarui data Venue,
     * kemudian menginstruksikannya ke repository.
     *
     * @param id sebuah String id yang mewakili Venue.
     * @param data sebuah Map yang berisi field atau data Venue yang akan diperbarui.
     * @return sebuah Map yang berisi data Venue setelah berhasil diperbarui.
     * @throws ResourceNotFoundException jika Venue dengan id yang diberikan tidak ditemukan.
     * @throws IllegalArgumentException jika requestBody kosong, terdapat field
     * yang tidak valid, field wajib bernilai kosong, atau nilai maxCapacity tidak valid.
     */
    public Map<String, Object> updateVenue(String id, Map<String, Object> data) {
        if (data == null || data.isEmpty()) {
            throw new IllegalArgumentException("Request body harus berformat JSON dan tidak boleh kosong.");
        }

        Venue venue = venueRepository.findById(id.trim());
        if (venue == null) {
            throw new ResourceNotFoundException("Venue dengan id '" + id + "' tidak ditemukan.");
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
            venue.setName(name);
        }

        if (data.containsKey("address")) {
            String address = GlobalUtility.extractString(data, "address");
            if (address == null) {
                throw new IllegalArgumentException("Field 'address' tidak boleh kosong.");
            }
            venue.setAddress(address);
        }

        if (data.containsKey("maxCapacity")) {
            Object capacityObj = data.get("maxCapacity");
            if (capacityObj == null || String.valueOf(capacityObj).trim().isEmpty()) {
                throw new IllegalArgumentException("Field 'maxCapacity' tidak boleh kosong.");
            }
            venue.setMaxCapacity(parseCapacity(capacityObj));
        }

        venueRepository.update(venue);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", venue.getId());
        response.put("name", venue.getName());
        response.put("address", venue.getAddress());
        response.put("maxCapacity", venue.getMaxCapacity());

        return response;
    }

    /**
     * Memvalidasi nilai maxCapacity dan mengubahnya menjadi tipe data integer.
     *
     * @param capacityObj objek yang berisi nilai kapasitas maksimum venue.
     * @return sebuah nilai integer yang telah divalidasi sebagai kapasitas venue.
     * @throws IllegalArgumentException jika tipe data bukan berupa angka
     * atau nilai kapasitas kurang dari atau sama dengan nol.
     */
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

