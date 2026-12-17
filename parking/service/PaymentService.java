package lowleveldesgine.parking.service;

import lowleveldesgine.parking.enums.PaymentMode;
import lowleveldesgine.parking.enums.PaymentStatus;
import lowleveldesgine.parking.model.ParkingTicket;
import lowleveldesgine.parking.model.Payment;

import java.time.LocalDateTime;
import java.util.UUID;

public class PaymentService {
    public Payment processPayment(
            ParkingTicket ticket,
            double amount,
            PaymentMode paymentMode,
            LocalDateTime paymentTime
    ) {
        if (ticket == null || paymentMode == null || paymentTime == null) {
            throw new IllegalArgumentException("Payment details cannot be null");
        }
        if (amount < 0) {
            throw new IllegalArgumentException("Payment amount cannot be negative");
        }

        String paymentId = "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new Payment(
                paymentId,
                ticket.getTicketId(),
                amount,
                paymentMode,
                PaymentStatus.COMPLETED,
                paymentTime
        );
    }
}
