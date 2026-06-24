package model;
import java.util.List;

public class SportMatch extends Event {

    public SportMatch() {
        setType("sport_match");
    }

    public SportMatch(String id, String name, String venueId,
                      String organizerId, String date, double basePrice) {
        super(id, "sport_match", name, venueId, organizerId, date, basePrice);
    }

    @Override
    public double calculateTicketPrice(String category) {
        switch(category.trim()){
            case "tribune":
                return this.basePrice;
            case "vip":
                return this.basePrice * 2.5;
            case "vvip":
                return this.basePrice * 5.0;
            default:
                return this.basePrice;
        }
    }

    @Override
    public List<String> getCategories() {
        return List.of("vvip", "vip", "tribune");
    }
}