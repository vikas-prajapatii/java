package lowleveldesgine.parking.strategy;

import lowleveldesgine.parking.model.ParkingFloor;
import lowleveldesgine.parking.model.ParkingSpot;

public record SpotAllocation(ParkingFloor floor, ParkingSpot spot) {
}
