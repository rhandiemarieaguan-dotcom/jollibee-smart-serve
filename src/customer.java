package smartserve;

public class Customer {
    private int customerId;
    private String name;
    private String contactNumber;

    public Customer(int customerId, String name, String contactNumber) {
        this.customerId = customerId;
        this.name = name;
        this.contactNumber = contactNumber;
    }

    public int getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getContactNumber() { return contactNumber; }

    public void scanQRCode(QRCodeAccess qr) {
        System.out.println(name + " scanned " + qr.getWebsiteLink());
    }

    public java.util.List<MenuItem> viewMenu(DigitalMenu menu) {
        return menu.displayItems();
    }

    public void placeOrder(Order order) {
        order.confirmOrder();
    }

    public Reservation reserveOrder(String reservationNumber, java.time.LocalDateTime pickupDateTime) {
        return new Reservation(reservationNumber, pickupDateTime, contactNumber);
    }
}
