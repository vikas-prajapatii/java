package lowleveldesgine.parking.gate;

import lowleveldesgine.parking.enums.PaymentMode;
import lowleveldesgine.parking.model.Payment;
import lowleveldesgine.parking.service.ParkingLotService;

import java.time.LocalDateTime;

public class ExitGate {
    private final String gateId;
    private final ParkingLotService parkingLotService;

    public ExitGate(String gateId, ParkingLotService parkingLotService) {
        if (gateId == null || gateId.isBlank()) {
            throw new IllegalArgumentException("Gate ID cannot be null or blank");
        }
        if (parkingLotService == null) {
            throw new IllegalArgumentException("ParkingLotService cannot be null");
        }
        this.gateId = gateId;
        this.parkingLotService = parkingLotService;
    }

    public Payment exit(String ticketId, PaymentMode paymentMode) {
        return parkingLotService.unparkVehicle(ticketId, paymentMode);
    }

    public Payment exit(String ticketId, PaymentMode paymentMode, LocalDateTime exitTime) {
        return parkingLotService.unparkVehicle(ticketId, paymentMode, exitTime);
    }

    public String getGateId() {
        return gateId;
    }
}
