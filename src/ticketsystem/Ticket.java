package ticketsystem;

import java.util.Objects;

/**
 * Abstract superclass representing an airline ticket.
 * Inherited by EconomyTicket and BusinessTicket.
 */
public abstract class Ticket implements Refundable {

	private final int ticketId;
	private String seatNumber;
	private static int totalTickets = 0;

	protected double basePrice;
	protected Flight flight;
	public static final double TAX_RATE = 0.18;

	public Ticket(int ticketId, Flight flight, double basePrice, String seatNumber) {
		this.ticketId = ticketId;
		this.flight = flight;
		this.basePrice = basePrice;
		this.seatNumber = seatNumber;
		totalTickets++;
	}

	public int getTicketId() {
		return ticketId;
	}

	public Flight getFlight() {
		return flight;
	}

	public double getBasePrice() {
		return basePrice;
	}

	public String getSeatNumber() {
		return seatNumber;
	}

	public static int getTotalTickets() {
		return totalTickets;
	}

	static void setTotalTickets(int count) {
		totalTickets = count;
	}

	/**
	 * Calculates the total price of the ticket including class-specific fees and tax.
	 *
	 * @return total ticket price
	 */
	public abstract double calculateTotalPrice();

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null || !(obj instanceof Ticket))
			return false;
		Ticket other = (Ticket) obj;
		return this.ticketId == other.ticketId;
	}

	@Override
	public int hashCode() {
		return Objects.hash(ticketId);
	}

	@Override
	public String toString() {
		return "Ticket #" + ticketId + " | Seat: " + seatNumber + " | " + flight
				+ " | Base: " + String.format("%.2f", basePrice)
				+ " | Total: " + String.format("%.2f", calculateTotalPrice());
	}
}
