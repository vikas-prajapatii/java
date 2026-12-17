package lowleveldesgine.parking.model;

import lowleveldesgine.parking.enums.VehicleType;
import lowleveldesgine.parking.vehicle.Vehicle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class ParkingFloor {
    private final int floorNumber;
    private final List<ParkingSpot> parkingSpots;

    public ParkingFloor(int floorNumber) {
        if (floorNumber < 0) {
            throw new IllegalArgumentException("Floor number cannot be negative");
        }
        this.floorNumber = floorNumber;
        this.parkingSpots = new ArrayList<>();
    }

    public void addParkingSpot(ParkingSpot parkingSpot) {
        if (parkingSpot == null) {
            throw new IllegalArgumentException("Parking spot cannot be null");
        }
        boolean duplicate = parkingSpots.stream()
                .anyMatch(spot -> spot.getSpotId().equals(parkingSpot.getSpotId()));
        if (duplicate) {
            throw new IllegalArgumentException(
                    "Duplicate spot ID '" + parkingSpot.getSpotId() + "' on floor " + floorNumber
            );
        }
        parkingSpots.add(parkingSpot);
    }

    public List<ParkingSpot> getParkingSpots() {
        return Collections.unmodifiableList(parkingSpots);
    }

    public Optional<ParkingSpot> findAvailableSpot(Vehicle vehicle) {
        if (vehicle == null) {
            return Optional.empty();
        }
        return parkingSpots.stream()
                .filter(spot -> spot.canFitVehicle(vehicle))
                .findFirst();
    }

    public long getAvailableParkingSpots() {
        return parkingSpots.stream()
                .filter(ParkingSpot::isAvailable)
                .count();
    }

    public long getAvailableParkingSpots(VehicleType vehicleType) {
        if (vehicleType == null) {
            return 0;
        }
        return parkingSpots.stream()
                .filter(spot -> spot.isAvailable() && spot.getSupportedVehicleType() == vehicleType)
                .count();
    }

    public int getFloorNumber() {
        return floorNumber;
    }
}
