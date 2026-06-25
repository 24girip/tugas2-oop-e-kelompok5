package model;
import java.util.List;


public class Concert extends Event implements Refundable {

    public Concert() {
        setType("concert");
    }

    public Concert(String id, String name, String venueId,
                   String organizerId, String date, double basePrice) {
        super(id, "concert", name, venueId, organizerId, date, basePrice);
    }

    @Override
    public double calculateTicketPrice(String category) {
        switch(category.trim()){
            case "vip":
                return this.basePrice * 3.0;
            case "regular":
                return this.basePrice;
            case "festival":
                return this.basePrice * 0.7;
            default:
                return this.basePrice;
        }
    }

    @Override
    public double calculateRefund(int daysBeforeEvent) {
        if (daysBeforeEvent > 14)
            return 100;
        else if (daysBeforeEvent > 7)
            return 50;
        else
            return 0;
    }

    @Override
    public boolean isRefundable() {
        return true;
    }
    public List<String> getCategories() {
        return List.of("vip", "regular", "festival");
    }
}