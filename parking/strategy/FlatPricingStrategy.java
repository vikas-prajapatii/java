package lowleveldesgine.parking.strategy;

import lowleveldesgine.parking.enums.VehicleType;
import lowleveldesgine.parking.model.ParkingTicket;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;

public class FlatPricingStrategy implements PricingStrategy {
    private final Map<VehicleType, Double> flatRates;

    public FlatPricingStrategy() {
        this.flatRates = new EnumMap<>(VehicleType.class);
        this.flatRates.put(VehicleType.BIKE, 30.0);
        this.flatRates.put(VehicleType.CAR, 80.0);
        this.flatRates.put(VehicleType.BUS, 150.0);
    }

    public FlatPricingStrategy(Map<VehicleType, Double> customRates) {
        if (customRates == null || customRates.isEmpty()) {
            throw new IllegalArgumentException("Flat rates cannot be null or empty");
        }
        this.flatRates = new EnumMap<>(VehicleType.class);
        this.flatRates.putAll(customRates);
    }

    @Override
    public double calculateFee(ParkingTicket ticket, LocalDateTime exitTime) {
        if (ticket == null || exitTime == null) {
            throw new IllegalArgumentException("Ticket and exit time cannot be null");
        }
        if (exitTime.isBefore(ticket.getEntryTime())) {
            throw new IllegalArgumentException("Exit time cannot be before entry time");
        }

        VehicleType vehicleType = ticket.getVehicle().getVehicleType();
        Double rate = flatRates.get(vehicleType);
        if (rate == null) {
            throw new IllegalStateException("No flat rate configured for vehicle type: " + vehicleType);
        }
        return rate;
    }
}
