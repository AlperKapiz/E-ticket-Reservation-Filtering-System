package ticketsystem;

/**
 * Business class ticket with extra baggage allowance and a service fee.
 */
public class BusinessTicket extends Ticket {

	private int extraBaggageKg;
	private double serviceFee;
	public static final double EXTRA_KG_RATE = 50.0;

	public BusinessTicket(int ticketId, Flight flight, double basePrice, String seatNumber,
			int extraBaggageKg, double serviceFee) {
		super(ticketId, flight, basePrice, seatNumber);
		this.extraBaggageKg = extraBaggageKg;
		this.serviceFee = serviceFee;
	}

	public int getExtraBaggageKg() {
		return extraBaggageKg;
	}

	public double getServiceFee() {
		return serviceFee;
	}

	@Override
	public double calculateTotalPrice() {
		double total = basePrice + serviceFee + (EXTRA_KG_RATE * extraBaggageKg);
		return total * (1 + TAX_RATE);
	}

	@Override
	public double calculateRefundAmount() {
		return calculateTotalPrice() * 0.85;
	}

	@Override
	public boolean isRefundable() {
		return true;
	}

	@Override
	public String toString() {
		return "[Business] " + super.toString() + " | Extra Baggage: " + extraBaggageKg + "kg"
				+ " | Service Fee: " + String.format("%.2f", serviceFee);
	}
}
