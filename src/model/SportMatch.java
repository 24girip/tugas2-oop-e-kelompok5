package model;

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
        // TODO:
        // tribune = basePrice * 1.0
        // vip = basePrice * 2.5
        // vvip = basePrice * 5.0
        return 0;
    }
}