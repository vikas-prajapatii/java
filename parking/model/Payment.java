package lowleveldesgine.parking.model;

import lowleveldesgine.parking.enums.PaymentMode;
import lowleveldesgine.parking.enums.PaymentStatus;

import java.time.LocalDateTime;

public class Payment {
    private final String paymentId;
    private final String ticketId;
    private final double amount;
    private final PaymentMode paymentMode;
    private final PaymentStatus status;
    private final LocalDateTime paymentTime;

    public Payment(
            String paymentId,
            String ticketId,
            double amount,
            PaymentMode paymentMode,
            PaymentStatus status,
            LocalDateTime paymentTime
    ) {
        this.paymentId = paymentId;
        this.ticketId = ticketId;
        this.amount = amount;
        this.paymentMode = paymentMode;
        this.status = status;
        this.paymentTime = paymentTime;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getTicketId() {
        return ticketId;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentMode getPaymentMode() {
        return paymentMode;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public LocalDateTime getPaymentTime() {
        return paymentTime;
    }

    @Override
    public String toString() {
        return "Payment{" +
                "paymentId='" + paymentId + '\'' +
                ", ticketId='" + ticketId + '\'' +
                ", amount=" + amount +
                ", mode=" + paymentMode +
                ", status=" + status +
                '}';
    }
}
