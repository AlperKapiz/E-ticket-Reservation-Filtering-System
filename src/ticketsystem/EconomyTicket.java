package ticketsystem;

/**
 * Economy class ticket with an optional meal.
 * Promotional tickets below MIN_REFUNDABLE_PRICE are non-refundable.
 */
public class EconomyTicket extends Ticket {

	private boolean hasMeal;
	public static final double MEAL_FEE = 150.0;
	public static final double MIN_REFUNDABLE_PRICE = 500.0;

	public EconomyTicket(int ticketId, Flight flight, double basePrice, String seatNumber, boolean hasMeal) {
		super(ticketId, flight, basePrice, seatNumber);
		this.hasMeal = hasMeal;
	}

	public boolean hasMeal() {
		return hasMeal;
	}

	@Override
	public double calculateTotalPrice() {
		double total = basePrice;
		if (hasMeal) {
			total += MEAL_FEE;
		}
		return total * (1 + TAX_RATE);
	}

	@Override
	public double calculateRefundAmount() {
		if (!isRefundable()) {
			return 0.0;
		}
		return calculateTotalPrice() * 0.5;
	}

	@Override
	public boolean isRefundable() {
		return basePrice >= MIN_REFUNDABLE_PRICE;
	}

	@Override
	public String toString() {
		String mealText = "No";
		if (hasMeal) {
			mealText = "Yes";
		}
		return "[Economy] " + super.toString() + " | Meal: " + mealText;
	}
}
