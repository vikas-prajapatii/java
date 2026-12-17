package lowleveldesgine.parking.vehicle;

import lowleveldesgine.parking.enums.VehicleType;

public class Bike extends Vehicle {
    public Bike(String vehicleNumber) {
        super(vehicleNumber, VehicleType.BIKE);
    }
}
