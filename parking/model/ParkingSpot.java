package lowleveldesgine.parking.model;

import lowleveldesgine.parking.enums.SpotStatus;
import lowleveldesgine.parking.enums.VehicleType;
import lowleveldesgine.parking.vehicle.Vehicle;

public class ParkingSpot {
    private final String spotId;
    private final VehicleType supportedVehicleType;

    private SpotStatus status;
    private Vehicle parkedVehicle;

    public ParkingSpot(String spotId, VehicleType supportedVehicleType) {
        if (spotId == null || spotId.isBlank()) {
            throw new IllegalArgumentException("Spot ID cannot be null or blank");
        }
        if (supportedVehicleType == null) {
            throw new IllegalArgumentException("Supported vehicle type cannot be null");
        }
        this.spotId = spotId;
        this.supportedVehicleType = supportedVehicleType;
        this.status = SpotStatus.AVAILABLE;
    }

    public synchronized boolean isAvailable() {
        return status == SpotStatus.AVAILABLE;
    }

    public synchronized boolean canFitVehicle(Vehicle vehicle) {
        return vehicle != null
                && isAvailable()
                && supportedVehicleType == vehicle.getVehicleType();
    }

    public synchronized void parkVehicle(Vehicle vehicle) {
        if (!canFitVehicle(vehicle)) {
            throw new IllegalStateException("Parking spot is unavailable or incompatible: " + spotId);
        }
        this.parkedVehicle = vehicle;
        this.status = SpotStatus.OCCUPIED;
    }

    public synchronized void removeVehicle() {
        if (status != SpotStatus.OCCUPIED) {
            throw new IllegalStateException("Parking spot is already empty: " + spotId);
        }
        this.parkedVehicle = null;
        this.status = SpotStatus.AVAILABLE;
    }

    public synchronized void markUnderMaintenance() {
        if (status == SpotStatus.OCCUPIED) {
            throw new IllegalStateException("Cannot put occupied spot under maintenance: " + spotId);
        }
        this.status = SpotStatus.MAINTENANCE;
    }

    public synchronized void markAvailable() {
        if (status == SpotStatus.OCCUPIED) {
            throw new IllegalStateException("Remove parked vehicle before marking spot available: " + spotId);
        }
        this.status = SpotStatus.AVAILABLE;
    }

    public String getSpotId() {
        return spotId;
    }

    public VehicleType getSupportedVehicleType() {
        return supportedVehicleType;
    }

    public synchronized SpotStatus getStatus() {
        return status;
    }

    public synchronized Vehicle getParkedVehicle() {
        return parkedVehicle;
    }

    @Override
    public String toString() {
        return "ParkingSpot{" +
                "spotId='" + spotId + '\'' +
                ", type=" + supportedVehicleType +
                ", status=" + status +
                '}';
    }
}
