package lowleveldesgine.parking.strategy;

import lowleveldesgine.parking.enums.VehicleType;
import lowleveldesgine.parking.model.ParkingTicket;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.Map;

public class HourlyPricingStrategy implements PricingStrategy {
    private final Map<VehicleType, Double> hourlyRates;

    public HourlyPricingStrategy() {
        this.hourlyRates = new EnumMap<>(VehicleType.class);
        this.hourlyRates.put(VehicleType.BIKE, 20.0);
        this.hourlyRates.put(VehicleType.CAR, 50.0);
        this.hourlyRates.put(VehicleType.BUS, 100.0);
    }

    public HourlyPricingStrategy(Map<VehicleType, Double> customRates) {
        if (customRates == null || customRates.isEmpty()) {
            throw new IllegalArgumentException("Hourly rates cannot be null or empty");
        }
        this.hourlyRates = new EnumMap<>(VehicleType.class);
        this.hourlyRates.putAll(customRates);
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
        Double rate = hourlyRates.get(vehicleType);
        if (rate == null) {
            throw new IllegalStateException("No hourly rate configured for vehicle type: " + vehicleType);
        }

        long minutes = Duration.between(ticket.getEntryTime(), exitTime).toMinutes();
        long billableHours = Math.max(1L, (long) Math.ceil(minutes / 60.0));
        return billableHours * rate;
    }
}
