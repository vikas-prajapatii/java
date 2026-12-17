package lowleveldesgine.parking.gate;

import lowleveldesgine.parking.model.ParkingTicket;
import lowleveldesgine.parking.service.ParkingLotService;
import lowleveldesgine.parking.vehicle.Vehicle;

import java.time.LocalDateTime;

public class EntryGate {
    private final String gateId;
    private final ParkingLotService parkingLotService;

    public EntryGate(String gateId, ParkingLotService parkingLotService) {
        if (gateId == null || gateId.isBlank()) {
            throw new IllegalArgumentException("Gate ID cannot be null or blank");
        }
        if (parkingLotService == null) {
            throw new IllegalArgumentException("ParkingLotService cannot be null");
        }
        this.gateId = gateId;
        this.parkingLotService = parkingLotService;
    }

    public ParkingTicket enter(Vehicle vehicle) {
        return parkingLotService.parkVehicle(vehicle);
    }

    public ParkingTicket enter(Vehicle vehicle, LocalDateTime entryTime) {
        return parkingLotService.parkVehicle(vehicle, entryTime);
    }

    public String getGateId() {
        return gateId;
    }
}
