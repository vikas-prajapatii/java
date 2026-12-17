package lowleveldesgine.parking.service;

import lowleveldesgine.parking.enums.PaymentMode;
import lowleveldesgine.parking.enums.VehicleType;
import lowleveldesgine.parking.exception.InvalidTicketException;
import lowleveldesgine.parking.exception.ParkingFullException;
import lowleveldesgine.parking.model.ParkingFloor;
import lowleveldesgine.parking.model.ParkingSpot;
import lowleveldesgine.parking.model.ParkingTicket;
import lowleveldesgine.parking.model.Payment;
import lowleveldesgine.parking.strategy.PricingStrategy;
import lowleveldesgine.parking.strategy.SpotAllocation;
import lowleveldesgine.parking.strategy.SpotAllocationStrategy;
import lowleveldesgine.parking.vehicle.Vehicle;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

public class ParkingLotService {
    private final String name;
    private final List<ParkingFloor> floors;
    private final Map<String, ParkingTicket> activeTickets;
    private final Map<String, ParkingTicket> completedTickets;
    private final Set<String> parkedVehicleNumbers;
    private final SpotAllocationStrategy spotAllocationStrategy;
    private final PricingStrategy pricingStrategy;
    private final PaymentService paymentService;
    private final ReentrantLock lock;

    public ParkingLotService(
            String name,
            SpotAllocationStrategy spotAllocationStrategy,
            PricingStrategy pricingStrategy,
            PaymentService paymentService
    ) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Parking lot name cannot be null or blank");
        }
        if (spotAllocationStrategy == null || pricingStrategy == null || paymentService == null) {
            throw new IllegalArgumentException("Strategies and payment service cannot be null");
        }
        this.name = name;
        this.floors = new ArrayList<>();
        this.activeTickets = new HashMap<>();
        this.completedTickets = new HashMap<>();
        this.parkedVehicleNumbers = new HashSet<>();
        this.spotAllocationStrategy = spotAllocationStrategy;
        this.pricingStrategy = pricingStrategy;
        this.paymentService = paymentService;
        this.lock = new ReentrantLock();
    }

    public void addFloor(ParkingFloor floor) {
        if (floor == null) {
            throw new IllegalArgumentException("Floor cannot be null");
        }
        lock.lock();
        try {
            boolean exists = floors.stream()
                    .anyMatch(f -> f.getFloorNumber() == floor.getFloorNumber());
            if (exists) {
                throw new IllegalArgumentException("Floor already exists: " + floor.getFloorNumber());
            }
            floors.add(floor);
        } finally {
            lock.unlock();
        }
    }

    public ParkingTicket parkVehicle(Vehicle vehicle) {
        return parkVehicle(vehicle, LocalDateTime.now());
    }

    public ParkingTicket parkVehicle(Vehicle vehicle, LocalDateTime entryTime) {
        if (vehicle == null || entryTime == null) {
            throw new IllegalArgumentException("Vehicle and entry time cannot be null");
        }
        lock.lock();
        try {
            if (parkedVehicleNumbers.contains(vehicle.getVehicleNumber())) {
                throw new IllegalStateException(
                        "Vehicle is already parked: " + vehicle.getVehicleNumber()
                );
            }

            SpotAllocation allocation = spotAllocationStrategy.allocateSpot(floors, vehicle)
                    .orElseThrow(() -> new ParkingFullException(
                            "No available spot for vehicle type: " + vehicle.getVehicleType()
                    ));

            ParkingSpot spot = allocation.spot();
            ParkingFloor floor = allocation.floor();
            spot.parkVehicle(vehicle);

            String ticketId = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            ParkingTicket ticket = new ParkingTicket(
                    ticketId,
                    vehicle,
                    spot,
                    floor.getFloorNumber(),
                    entryTime
            );
            activeTickets.put(ticketId, ticket);
            parkedVehicleNumbers.add(vehicle.getVehicleNumber());
            return ticket;
        } finally {
            lock.unlock();
        }
    }

    public Payment unparkVehicle(String ticketId, PaymentMode paymentMode) {
        return unparkVehicle(ticketId, paymentMode, LocalDateTime.now());
    }

    public Payment unparkVehicle(String ticketId, PaymentMode paymentMode, LocalDateTime exitTime) {
        if (ticketId == null || ticketId.isBlank()) {
            throw new InvalidTicketException("Ticket ID cannot be null or blank");
        }
        if (paymentMode == null || exitTime == null) {
            throw new IllegalArgumentException("Payment mode and exit time cannot be null");
        }

        lock.lock();
        try {
            ParkingTicket ticket = activeTickets.get(ticketId);
            if (ticket == null) {
                throw new InvalidTicketException("Active ticket not found: " + ticketId);
            }

            double fee = pricingStrategy.calculateFee(ticket, exitTime);
            Payment payment = paymentService.processPayment(ticket, fee, paymentMode, exitTime);

            ticket.getParkingSpot().removeVehicle();
            ticket.closeTicket(exitTime, fee);

            activeTickets.remove(ticketId);
            parkedVehicleNumbers.remove(ticket.getVehicle().getVehicleNumber());
            completedTickets.put(ticketId, ticket);

            return payment;
        } finally {
            lock.unlock();
        }
    }

    public long getAvailableSpotsCount() {
        lock.lock();
        try {
            return floors.stream()
                    .mapToLong(ParkingFloor::getAvailableParkingSpots)
                    .sum();
        } finally {
            lock.unlock();
        }
    }

    public long getAvailableSpotsCount(VehicleType vehicleType) {
        lock.lock();
        try {
            return floors.stream()
                    .mapToLong(floor -> floor.getAvailableParkingSpots(vehicleType))
                    .sum();
        } finally {
            lock.unlock();
        }
    }

    public List<ParkingFloor> getFloors() {
        lock.lock();
        try {
            return Collections.unmodifiableList(new ArrayList<>(floors));
        } finally {
            lock.unlock();
        }
    }

    public int getActiveTicketCount() {
        lock.lock();
        try {
            return activeTickets.size();
        } finally {
            lock.unlock();
        }
    }

    public String getName() {
        return name;
    }
}
