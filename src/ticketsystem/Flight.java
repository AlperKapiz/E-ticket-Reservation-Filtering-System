package ticketsystem;

/**
 * Represents a flight. 
 */

public class Flight {
	private final int flightId;
	private String departureTime;
	private String arrivalTime;
	
	public Flight(int flightId, String departureTime, String arrivalTime) {
		this.flightId = flightId;
		this.departureTime = departureTime;
		this.arrivalTime = arrivalTime;
	}
	
    public int getFlightId() {
        return flightId;
    }

    public String getDepartureTime() {
        return departureTime;
    }

    public String getArrivalTime() {
        return arrivalTime;
    }

	@Override
	public String toString() {
		return "Flight Id: " + flightId + ", departureTime: " + departureTime + ", arrivalTime: " + arrivalTime;
	}
    
}

