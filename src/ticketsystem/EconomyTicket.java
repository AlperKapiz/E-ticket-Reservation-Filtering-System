package ticketsystem;

/**
 * Represents an economy class ticket with an optional meal add-on.
 */
public class EconomyTicket extends Ticket {

    private boolean hasMeal;

    /** Fixed surcharge added when a meal is selected. */
    public static final double MEAL_FEE = 150.0;

    /**
     * Constructs an EconomyTicket.
     *
     * @param ticketId   unique ticket identifier
     * @param flight     associated flight
     * @param basePrice  base ticket fare
     * @param seatNumber seat number
     * @param hasMeal    true if an in-flight meal is included
     */
    public EconomyTicket(int ticketId, Flight flight, double basePrice,
                         String seatNumber, boolean hasMeal) {
        super(ticketId, flight, basePrice, seatNumber);
        this.hasMeal = hasMeal;
    }

    /**
     * Returns whether an in-flight meal is included.
     *
     * @return true if meal is included
     */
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
        return calculateTotalPrice() * 0.50;
    }

    @Override
    public boolean isRefundable() {
        return true;
    }

    @Override
    public String toString() {
        return "[Economy] " + super.toString() + " | Meal: " + (hasMeal ? "Yes" : "No");
    }
}
