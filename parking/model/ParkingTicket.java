package lowleveldesgine.parking.model;

import lowleveldesgine.parking.enums.TicketStatus;
import lowleveldesgine.parking.vehicle.Vehicle;

import java.time.LocalDateTime;

public class ParkingTicket {
    private final String ticketId;
    private final Vehicle vehicle;
    private final ParkingSpot parkingSpot;
    private final int floorNumber;
    private final LocalDateTime entryTime;

    private LocalDateTime exitTime;
    private double amount;
    private TicketStatus status;

    public ParkingTicket(
            String ticketId,
            Vehicle vehicle,
            ParkingSpot parkingSpot,
            int floorNumber,
            LocalDateTime entryTime
    ) {
        if (ticketId == null || ticketId.isBlank()) {
            throw new IllegalArgumentException("Ticket ID cannot be null or blank");
        }
        if (vehicle == null || parkingSpot == null || entryTime == null) {
            throw new IllegalArgumentException("Ticket details cannot be null");
        }
        this.ticketId = ticketId;
        this.vehicle = vehicle;
        this.parkingSpot = parkingSpot;
        this.floorNumber = floorNumber;
        this.entryTime = entryTime;
        this.status = TicketStatus.ACTIVE;
    }

    public void closeTicket(LocalDateTime exitTime, double amount) {
        if (this.status == TicketStatus.PAID) {
            throw new IllegalStateException("Ticket is already paid: " + ticketId);
        }
        if (exitTime == null || exitTime.isBefore(entryTime)) {
            throw new IllegalArgumentException("Exit time cannot be null or before entry time");
        }
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        this.exitTime = exitTime;
        this.amount = amount;
        this.status = TicketStatus.PAID;
    }

    public String getTicketId() {
        return ticketId;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public ParkingSpot getParkingSpot() {
        return parkingSpot;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public double getAmount() {
        return amount;
    }

    public TicketStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "ParkingTicket{" +
                "ticketId='" + ticketId + '\'' +
                ", vehicle=" + vehicle +
                ", floor=" + floorNumber +
                ", spot=" + parkingSpot.getSpotId() +
                ", status=" + status +
                '}';
    }
}
