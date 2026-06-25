package model;
import java.util.List;

public class Seminar extends Event implements Refundable {

    public Seminar() {
        setType("seminar");
    }

    public Seminar(String id, String name, String venueId,
                   String organizerId, String date, double basePrice) {
        super(id, "seminar", name, venueId, organizerId, date, basePrice);
    }

    @Override
    public double calculateTicketPrice(String category) {
        return this.basePrice;
    }

    @Override
    public double calculateRefund(int daysBeforeEvent) {
        if (daysBeforeEvent > 1)
            return 100;
        else
            return 0;
    }

    @Override
    public boolean isRefundable() {
        return true;
    }
    public List<String> getCategories() {
        return List.of("general");
    }
}