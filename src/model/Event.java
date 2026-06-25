package model;
import java.util.List;

public abstract class Event {
    protected String id;
    protected String type;
    protected String name;
    protected String venueId;
    protected String organizerId;
    protected String date;
    protected double basePrice;

    public Event() {
    }

    public Event(String id, String type, String name, String venueId,
                 String organizerId, String date, double basePrice) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.venueId = venueId;
        this.organizerId = organizerId;
        this.date = date;
        this.basePrice = basePrice;
    }

    public abstract double calculateTicketPrice(String category);
    public abstract List<String> getCategories();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVenueId() {
        return venueId;
    }

    public void setVenueId(String venueId) {
        this.venueId = venueId;
    }

    public String getOrganizerId() {
        return organizerId;
    }

    public void setOrganizerId(String organizerId) {
        this.organizerId = organizerId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        this.basePrice = basePrice;
    }
}