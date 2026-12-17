package lowleveldesgine.parking.strategy;

import lowleveldesgine.parking.model.ParkingFloor;
import lowleveldesgine.parking.vehicle.Vehicle;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class NearestSpotStrategy implements SpotAllocationStrategy {
    @Override
    public Optional<SpotAllocation> allocateSpot(List<ParkingFloor> floors, Vehicle vehicle) {
        if (floors == null || vehicle == null) {
            return Optional.empty();
        }
        return floors.stream()
                .sorted(Comparator.comparingInt(ParkingFloor::getFloorNumber))
                .map(floor -> floor.findAvailableSpot(vehicle)
                        .map(spot -> new SpotAllocation(floor, spot)))
                .flatMap(Optional::stream)
                .findFirst();
    }
}
