package model;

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
        // TODO:
        // semua kategori = basePrice
        return 0;
    }

    @Override
    public double calculateRefund(int daysBeforeEvent) {
        // TODO:
        // > 1 hari = 100
        // <= 1 hari = 0
        return 0;
    }

    @Override
    public boolean isRefundable() {
        return true;
    }
}