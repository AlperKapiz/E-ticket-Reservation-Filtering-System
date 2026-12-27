package ticketsystem;

import java.util.Objects;

/**
 * Abstract superclass representing a flight ticket.
 * Inherited by {@link EconomyTicket} and {@link BusinessTicket}, and implements
 * {@link Refundable} for polymorphic refund calculations.
 */
public abstract class Ticket implements Refundable {

    private final int ticketId;
    private String seatNumber;
    private static int totalTickets = 0;

    /** Base fare of the ticket before subclass fees and tax. */
    protected double basePrice;
    /** Scheduled flight associated with this ticket. */
    protected Flight flight;

    /** Standard tax rate applied to all tickets (18%). */
    public static final double TAX_RATE = 0.18;

    /**
     * Constructs a Ticket and increments the static ticket counter.
     *
     * @param ticketId   unique ticket identifier
     * @param flight     associated flight
     * @param basePrice  base ticket fare before fees and tax
     * @param seatNumber assigned seat code (e.g., "12A")
     */
    public Ticket(int ticketId, Flight flight, double basePrice, String seatNumber) {
        this.ticketId = ticketId;
        this.flight = flight;
        this.basePrice = basePrice;
        this.seatNumber = seatNumber;
        totalTickets++;
    }

    /**
     * Returns the unique ticket ID.
     *
     * @return ticket ID
     */
    public int getTicketId() {
        return ticketId;
    }

    /**
     * Returns the flight associated with this ticket.
     *
     * @return associated flight
     */
    public Flight getFlight() {
        return flight;
    }

    /**
     * Returns the base fare before subclass fees and tax.
     *
     * @return base price
     */
    public double getBasePrice() {
        return basePrice;
    }

    /**
     * Returns the seat number assigned to this ticket.
     *
     * @return seat number
     */
    public String getSeatNumber() {
        return seatNumber;
    }

    /**
     * Returns the total number of Ticket instances created.
     *
     * @return total tickets created
     */
    public static int getTotalTickets() {
        return totalTickets;
    }

    /**
     * Resets the static total ticket counter (used when clearing/reloading data).
     */
    static void resetTotalTickets() {
        totalTickets = 0;
    }

    /**
     * Calculates the final ticket price including subclass fees and tax.
     *
     * @return total ticket price
     */
    public abstract double calculateTotalPrice();

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Ticket)) {
            return false;
        }
        Ticket other = (Ticket) obj;
        return this.ticketId == other.ticketId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(ticketId);
    }

    @Override
    public String toString() {
        return "Ticket #" + ticketId + " | Seat: " + seatNumber
                + " | " + flight
                + " | Base: " + String.format("%.2f", basePrice)
                + " | Total: " + String.format("%.2f", calculateTotalPrice());
    }
}
