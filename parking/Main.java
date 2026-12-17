package lowleveldesgine.parking;

import lowleveldesgine.parking.enums.PaymentMode;
import lowleveldesgine.parking.enums.VehicleType;
import lowleveldesgine.parking.exception.InvalidTicketException;
import lowleveldesgine.parking.exception.ParkingFullException;
import lowleveldesgine.parking.gate.EntryGate;
import lowleveldesgine.parking.gate.ExitGate;
import lowleveldesgine.parking.model.ParkingFloor;
import lowleveldesgine.parking.model.ParkingSpot;
import lowleveldesgine.parking.model.ParkingTicket;
import lowleveldesgine.parking.model.Payment;
import lowleveldesgine.parking.service.ParkingLotService;
import lowleveldesgine.parking.service.PaymentService;
import lowleveldesgine.parking.strategy.HourlyPricingStrategy;
import lowleveldesgine.parking.strategy.NearestSpotStrategy;
import lowleveldesgine.parking.vehicle.Bike;
import lowleveldesgine.parking.vehicle.Bus;
import lowleveldesgine.parking.vehicle.Car;
import lowleveldesgine.parking.vehicle.Vehicle;

import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) {
        ParkingLotService parkingLot = new ParkingLotService(
                "Central City Parking",
                new NearestSpotStrategy(),
                new HourlyPricingStrategy(),
                new PaymentService()
        );

        ParkingFloor floor1 = new ParkingFloor(1);
        floor1.addParkingSpot(new ParkingSpot("F1-C1", VehicleType.CAR));
        floor1.addParkingSpot(new ParkingSpot("F1-B1", VehicleType.BIKE));
        floor1.addParkingSpot(new ParkingSpot("F1-BUS1", VehicleType.BUS));

        ParkingFloor floor2 = new ParkingFloor(2);
        floor2.addParkingSpot(new ParkingSpot("F2-C1", VehicleType.CAR));
        floor2.addParkingSpot(new ParkingSpot("F2-B1", VehicleType.BIKE));

        parkingLot.addFloor(floor1);
        parkingLot.addFloor(floor2);

        EntryGate entryGate = new EntryGate("ENTRY-1", parkingLot);
        ExitGate exitGate = new ExitGate("EXIT-1", parkingLot);

        System.out.println("=== " + parkingLot.getName() + " ===");
        printAvailability(parkingLot);

        LocalDateTime baseTime = LocalDateTime.of(2026, 12, 17, 10, 0);

        Vehicle car1 = new Car("UP14AB1234");
        Vehicle car2 = new Car("UP18FE5664");
        Vehicle bike1 = new Bike("UP14XY5678");
        Vehicle bus1 = new Bus("DL01BUS001");

        ParkingTicket car1Ticket = entryGate.enter(car1, baseTime);
        ParkingTicket car2Ticket = entryGate.enter(car2, baseTime.plusMinutes(15));
        ParkingTicket bike1Ticket = entryGate.enter(bike1, baseTime.plusMinutes(30));
        ParkingTicket bus1Ticket = entryGate.enter(bus1, baseTime.plusMinutes(45));

        System.out.println("\n--- Tickets Issued ---");
        System.out.println(car1Ticket);
        System.out.println(car2Ticket);
        System.out.println(bike1Ticket);
        System.out.println(bus1Ticket);

        System.out.println("\n--- After Parking ---");
        printAvailability(parkingLot);

        // Try parking another car when all CAR spots are full
        try {
            entryGate.enter(new Car("UP16ZZ9999"), baseTime.plusHours(1));
        } catch (ParkingFullException ex) {
            System.out.println("\nExpected full lot error: " + ex.getMessage());
        }

        // Unpark car1 after 2 hours 15 minutes (billed for 3 hours @ 50/hr = 150.0)
        Payment car1Payment = exitGate.exit(
                car1Ticket.getTicketId(),
                PaymentMode.UPI,
                baseTime.plusHours(2).plusMinutes(15)
        );
        System.out.println("\n--- Exit & Payment ---");
        System.out.println(car1Payment);

        // Unpark bike1 after 45 minutes (billed for minimum 1 hour @ 20/hr = 20.0)
        Payment bike1Payment = exitGate.exit(
                bike1Ticket.getTicketId(),
                PaymentMode.CARD,
                baseTime.plusHours(1).plusMinutes(15)
        );
        System.out.println(bike1Payment);

        // Try reusing an already closed ticket
        try {
            exitGate.exit(car1Ticket.getTicketId(), PaymentMode.CASH, baseTime.plusHours(3));
        } catch (InvalidTicketException ex) {
            System.out.println("\nExpected invalid ticket error: " + ex.getMessage());
        }

        System.out.println("\n--- Final Availability ---");
        printAvailability(parkingLot);
        System.out.println("Active tickets remaining: " + parkingLot.getActiveTicketCount());
    }

    private static void printAvailability(ParkingLotService parkingLot) {
        System.out.println("Total available spots: " + parkingLot.getAvailableSpotsCount()
                + " | CAR=" + parkingLot.getAvailableSpotsCount(VehicleType.CAR)
                + ", BIKE=" + parkingLot.getAvailableSpotsCount(VehicleType.BIKE)
                + ", BUS=" + parkingLot.getAvailableSpotsCount(VehicleType.BUS));
    }
}
