package smartserve;

import java.time.LocalDateTime;

public class Payment {
    private int paymentId;
    private PaymentMethod method;
    private double amountDue;
    private double amountTendered;
    private double change;
    private LocalDateTime paymentDateTime;

    public Payment(int paymentId, PaymentMethod method, double amountDue, double amountTendered) {
        this.paymentId = paymentId;
        this.method = method;
        this.amountDue = amountDue;
        this.amountTendered = amountTendered;
        calculateChange();
    }

    public int getPaymentId() { return paymentId; }
    public PaymentMethod getMethod() { return method; }
    public double getAmountDue() { return amountDue; }
    public double getAmountTendered() { return amountTendered; }
    public double getChange() { return change; }
    public LocalDateTime getPaymentDateTime() { return paymentDateTime; }

    public double calculateChange() {
        change = Math.max(0, amountTendered - amountDue);
        return change;
    }

    public void recordPayment() {
        if (amountTendered < amountDue) {
            throw new IllegalStateException("Amount tendered is less than amount due.");
        }
        this.paymentDateTime = LocalDateTime.now();
    }
}
