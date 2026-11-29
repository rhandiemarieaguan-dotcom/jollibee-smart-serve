package smartserve;

public class Employee {
    private int employeeId;
    private String name;
    private String role;

    public Employee(int employeeId, String name, String role) {
        this.employeeId = employeeId;
        this.name = name;
        this.role = role;
    }

    public int getEmployeeId() { return employeeId; }
    public String getName() { return name; }
    public String getRole() { return role; }

    public DineInOrder createDineInOrder(int orderId) { return new DineInOrder(orderId); }
    public TakeoutOrder createTakeoutOrder(int orderId) { return new TakeoutOrder(orderId); }

    public void updateOrderStatus(Order order, OrderStatus status) {
        order.updateStatus(status);
    }

    public void processPayment(Order order, Payment payment) {
        payment.recordPayment();
        order.attachPayment(payment);
    }

    public void manageReservation(Reservation reservation) {
        reservation.notifyStaffIfLate();
    }

    public void callCustomer(Reservation reservation) {
        System.out.println("Calling " + reservation.getContactNumber());
    }
}
