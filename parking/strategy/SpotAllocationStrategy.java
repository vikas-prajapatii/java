package lowleveldesgine.parking.strategy;

import lowleveldesgine.parking.model.ParkingFloor;
import lowleveldesgine.parking.vehicle.Vehicle;

import java.util.List;
import java.util.Optional;

public interface SpotAllocationStrategy {
    Optional<SpotAllocation> allocateSpot(List<ParkingFloor> floors, Vehicle vehicle);
}
