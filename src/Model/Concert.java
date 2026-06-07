package model;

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
        // TODO:
        // vip = basePrice * 3.0
        // regular = basePrice * 1.0
        // festival = basePrice * 0.7
        return 0;
    }

    @Override
    public double calculateRefund(int daysBeforeEvent) {
        // TODO:
        // > 14 hari = 100
        // 7 - 14 hari = 50
        // < 7 hari = 0
        return 0;
    }

    @Override
    public boolean isRefundable() {
        return true;
    }
}