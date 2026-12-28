package ticketsystem;

import java.util.ArrayList;

/**
 * Represents a travel route that owns a list of Flight objects (composition).
 */
public class Route {

	private final int routeId;
	private String routeName;
	private String departureCity;
	private String arrivalCity;
	private static int totalRoutes = 0;
	private ArrayList<Flight> flights;

	public Route(int routeId, String routeName, String departureCity, String arrivalCity) {
		this.routeId = routeId;
		this.routeName = routeName;
		this.departureCity = departureCity;
		this.arrivalCity = arrivalCity;
		this.flights = new ArrayList<>();
		totalRoutes++;
	}

	public int getRouteId() {
		return routeId;
	}

	public String getRouteName() {
		return routeName;
	}

	public String getDepartureCity() {
		return departureCity;
	}

	public String getArrivalCity() {
		return arrivalCity;
	}

	public static int getTotalRoutes() {
		return totalRoutes;
	}

	static void setTotalRoutes(int count) {
		totalRoutes = count;
	}

	/**
	 * Creates a new Flight and adds it to this route.
	 *
	 * @param flightId      unique flight ID
	 * @param departureTime departure time
	 * @param arrivalTime   arrival time
	 * @return created Flight object
	 */
	public Flight addFlight(int flightId, String departureTime, String arrivalTime) {
		Flight flight = new Flight(flightId, departureTime, arrivalTime);
		flights.add(flight);
		return flight;
	}

	public ArrayList<Flight> getFlights() {
		return flights;
	}

	@Override
	public String toString() {
		return "Route #" + routeId + " [" + routeName + "] " + departureCity + " -> " + arrivalCity
				+ " (" + flights.size() + " flight(s))";
	}
}
