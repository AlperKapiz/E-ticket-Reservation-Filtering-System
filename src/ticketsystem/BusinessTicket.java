package ticketsystem;

/**
 * Represents a business class ticket with extra baggage allowance and a service fee.
 */
public class BusinessTicket extends Ticket {

    private int extraBaggageKg;
    private double serviceFee;

    /** Rate charged per extra kilogram of baggage. */
    public static final double EXTRA_KG_RATE = 50.0;

    /**
     * Constructs a BusinessTicket.
     *
     * @param ticketId       unique ticket identifier
     * @param flight         associated flight
     * @param basePrice      base ticket fare
     * @param seatNumber     seat number
     * @param extraBaggageKg extra baggage weight in kilograms
     * @param serviceFee     business class lounge/service fee
     */
    public BusinessTicket(int ticketId, Flight flight, double basePrice,
                          String seatNumber, int extraBaggageKg, double serviceFee) {
        super(ticketId, flight, basePrice, seatNumber);
        this.extraBaggageKg = extraBaggageKg;
        this.serviceFee = serviceFee;
    }

    /**
     * Returns the extra baggage weight in kilograms.
     *
     * @return extra baggage in kg
     */
    public int getExtraBaggageKg() {
        return extraBaggageKg;
    }

    /**
     * Returns the business service fee.
     *
     * @return service fee
     */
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
        return "[Business] " + super.toString()
                + " | Extra Baggage: " + extraBaggageKg + "kg"
                + " | Service Fee: " + String.format("%.2f", serviceFee);
    }
}
