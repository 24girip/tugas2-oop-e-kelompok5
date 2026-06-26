import server.Server;

import database.DatabaseManager;

import handler.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class App {

    public static void main(String[] args) throws Exception {
        // Inisialisasi database (buat tabel jika belum ada)
        DatabaseManager.initialize();

        // Port default 8080, bisa diubah lewat argument: java App 3000
        int port = 8080;
        if (args.length == 1) {
            port = Integer.parseInt(args[0]);
        }

        Server server = new Server(port);
        UserHandler userHandler = new UserHandler();
        TicketHandler ticketHandler = new TicketHandler();
        VenueHandler venueHandler = new VenueHandler();
        EventHandler eventHandler = new EventHandler();

        //User

        server.get("/api/users/{id}", (req, res) -> {
            userHandler.getUserById(req, res);
        });
        server.put("/api/users/{id}", (req, res) -> {
            userHandler.updateUser(req, res);
        });
        server.get("/api/users", (req, res) -> {
            userHandler.getAllUsers(req, res);
        });
        server.post("/api/users", (req, res) -> {
            userHandler.createUser(req, res);
        });

        //Ticket

        server.put("/api/tickets/{id}/refund", (req, res) -> {
            ticketHandler.refundTicket(req, res);
        });
        server.get("/api/tickets/{id}", (req, res) -> {
            ticketHandler.getTicketById(req, res);
        });
        server.get("/api/tickets", (req, res) -> {
            ticketHandler.getAllTickets(req, res);
        });
        server.post("/api/tickets", (req, res) -> {
            ticketHandler.purchaseTicket(req, res);
        });

        //Venue

        server.get("/api/venues/{id}", (req, res) -> {
            venueHandler.getVenueById(req, res);
        });
        server.put("/api/venues/{id}", (req, res) -> {
            venueHandler.updateVenue(req, res);
        });
        server.get("/api/venues", (req, res) -> {
            venueHandler.getAllVenues(req, res);
        });
        server.post("/api/venues", (req, res) -> {
            venueHandler.createVenue(req, res);
        });
        
        // Laporan - Bagian dari Event
        server.get("/api/events/price-summary", (req, res) -> {
            eventHandler.getPriceSummary(req, res);
        });
        server.get("/api/reports/sales", (req, res) -> {
            eventHandler.getSales(req, res);
        });

        // Event
        server.put("/api/events/{id}", (req, res) -> {
            eventHandler.updateEvent(req, res);
        });
        server.get("/api/events/{id}", (req, res) -> {
            eventHandler.getEventById(req, res);
        });
        server.get("/api/events", (req, res) -> {
            eventHandler.getAllEvents(req, res);
        });
        server.post("/api/events", (req, res) -> {
            eventHandler.createEvent(req, res);
        });

        // Jalankan server
        System.out.printf("Server berjalan di http://localhost:%d%n", port);
        System.out.println("Tekan Ctrl+C untuk menghentikan server.\n");
        System.out.println("Contoh pengujian dengan curl:");
        System.out.printf("  curl http://localhost:%d/api/contoh%n", port);
        System.out.printf("  curl http://localhost:%d/api/contoh/CTH-001%n", port);
        System.out.printf("  curl -X POST http://localhost:%d/api/contoh -H \"Content-Type: application/json\" -d '{\"nama\": \"Test\"}'%n%n", port);
        server.start();
    }
}

// =============================================
// CARA MENJALANKAN
//
// 1. Pastikan library JAR ada di folder lib/:
//    lib/
//    ├── jackson-annotations-2.13.3.jar
//    ├── jackson-core-2.13.3.jar
//    ├── jackson-databind-2.13.3.jar
//    └── sqlite-jdbc-3.49.1.0.jar
//
// 2. Kompilasi (jalankan dari folder src/):
//
//    Linux/Mac:
//      javac -cp ".:../lib/*" App.java server/*.java database/*.java
//
//    Windows:
//      javac -cp ".;../lib/*" App.java server/*.java database/*.java
//
// 3. Jalankan (dari folder src/):
//
//    Linux/Mac:
//      java -cp ".:../lib/*" App
//
//    Windows:
//      java -cp ".;../lib/*" App
//
// 4. Test dengan curl atau Postman di http://localhost:8080
// =============================================
