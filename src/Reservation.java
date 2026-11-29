package smartserve;

import java.time.LocalDateTime;

public class Reservation {
    private String reservationNumber;
    private LocalDateTime pickupDateTime;
    private String contactNumber;
    private String status;
    private Order order; // converted to 0..1 Order

    public Reservation(String reservationNumber, LocalDateTime pickupDateTime, String contactNumber) {
        this.reservationNumber = reservationNumber;
        this.pickupDateTime = pickupDateTime;
        this.contactNumber = contactNumber;
        this.status = "Reserved";
    }

    public String getReservationNumber() { return reservationNumber; }
    public LocalDateTime getPickupDateTime() { return pickupDateTime; }
    public String getContactNumber() { return contactNumber; }
    public String getStatus() { return status; }
    public Order getOrder() { return order; }

    public void convertToOrder(Order order) {
        this.order = order;
        this.status = "Converted";
    }

    public void cancelReservation() { this.status = "Cancelled"; }

    public void sendReminder() {
        System.out.println("Reminder sent to " + contactNumber + " for " + reservationNumber);
    }

    public void notifyStaffIfLate() {
        if (LocalDateTime.now().isAfter(pickupDateTime)) {
            System.out.println("Staff notified: " + reservationNumber + " is late.");
        }
    }
}
