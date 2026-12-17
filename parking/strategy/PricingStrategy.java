package lowleveldesgine.parking.strategy;

import lowleveldesgine.parking.model.ParkingTicket;

import java.time.LocalDateTime;

public interface PricingStrategy {
    double calculateFee(ParkingTicket ticket, LocalDateTime exitTime);
}
