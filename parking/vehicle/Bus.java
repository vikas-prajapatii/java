package lowleveldesgine.parking.vehicle;

import lowleveldesgine.parking.enums.VehicleType;

public class Bus extends Vehicle {
    public Bus(String vehicleNumber) {
        super(vehicleNumber, VehicleType.BUS);
    }
}
