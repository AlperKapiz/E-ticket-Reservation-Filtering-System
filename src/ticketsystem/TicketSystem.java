package ticketsystem;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Scanner;

/**
 * Static system class that manages users, routes, flights, tickets,
 * text file persistence, price sorting, annotation auditing, and custom events.
 */
public class TicketSystem {

	private static ArrayList<Ticket> tickets = new ArrayList<>();
	private static ArrayList<Route> routes = new ArrayList<>();
	private static HashSet<User> users = new HashSet<>();
	private static ArrayList<TicketSystemListener> listeners = new ArrayList<>();

	public static final String DEFAULT_DATA_FILE = "data/tickets_data.txt";

	/**
	 * Adds a new user if the ID is positive and unique and fields are not empty.
	 *
	 * @param user user to add
	 * @return true if added, false otherwise
	 */
	public static boolean addUser(User user) {
		if (user == null || user.getId() <= 0
				|| user.getUsername() == null || user.getUsername().trim().isEmpty()
				|| user.getPassword() == null || user.getPassword().trim().isEmpty()) {
			return false;
		}
		return users.add(user);
	}

	/**
	 * Adds a new route if its fields are valid and its route ID is unique.
	 *
	 * @param route route to add
	 * @return true if added, false otherwise
	 */
	public static boolean addRoute(Route route) {
		try {
			if (route == null || route.getRouteId() <= 0
					|| route.getRouteName() == null || route.getRouteName().trim().isEmpty()
					|| route.getDepartureCity() == null || route.getDepartureCity().trim().isEmpty()
					|| route.getArrivalCity() == null || route.getArrivalCity().trim().isEmpty()
					|| findRouteById(route.getRouteId()) != null) {
				return false;
			}
			routes.add(route);
			return true;
		} finally {
			Route.setTotalRoutes(routes.size());
		}
	}

	/**
	 * Creates a new flight and adds it to the specified route.
	 *
	 * @param routeId       route ID
	 * @param flightId      unique flight ID
	 * @param departureTime departure time
	 * @param arrivalTime   arrival time
	 * @return created Flight or null if invalid
	 */
	public static Flight addFlightToRoute(int routeId, int flightId, String departureTime, String arrivalTime) {
		if (flightId <= 0
				|| departureTime == null || departureTime.trim().isEmpty()
				|| arrivalTime == null || arrivalTime.trim().isEmpty()
				|| findFlightById(flightId) != null) {
			return null;
		}
		Route route = findRouteById(routeId);
		if (route == null) {
			return null;
		}
		return route.addFlight(flightId, departureTime.trim(), arrivalTime.trim());
	}

	/**
	 * Validates and books a ticket for the given user, then notifies all listeners.
	 *
	 * @param userId ID of the user purchasing the ticket
	 * @param ticket ticket object to add
	 * @throws InvalidTicketException if any ticket field, flight, seat, or user is invalid
	 */
	@AuditAction(description = "Validate and book a ticket for a user", category = "TICKET")
	public static void addTicket(int userId, Ticket ticket) throws InvalidTicketException {
		try {
			if (ticket == null) {
				throw new InvalidTicketException("Ticket cannot be null.");
			}
			if (ticket.getTicketId() <= 0) {
				throw new InvalidTicketException("Ticket ID must be greater than zero.");
			}
			if (ticket.getFlight() == null || findFlightById(ticket.getFlight().getFlightId()) == null) {
				throw new InvalidTicketException("Ticket must reference a registered flight.");
			}
			if (!Double.isFinite(ticket.getBasePrice()) || ticket.getBasePrice() <= 0) {
				throw new InvalidTicketException("Base price must be greater than zero.");
			}
			if (ticket.getSeatNumber() == null || ticket.getSeatNumber().trim().isEmpty()
					|| ticket.getSeatNumber().contains(";")) {
				throw new InvalidTicketException("Seat number cannot be empty or contain ';'.");
			}
			if (ticket instanceof BusinessTicket) {
				BusinessTicket bt = (BusinessTicket) ticket;
				if (bt.getExtraBaggageKg() < 0 || !Double.isFinite(bt.getServiceFee()) || bt.getServiceFee() < 0) {
					throw new InvalidTicketException("Extra baggage and service fee cannot be negative.");
				}
			}
			if (searchTicketById(ticket.getTicketId()) != null) {
				throw new InvalidTicketException("Ticket ID " + ticket.getTicketId() + " already exists.");
			}
			for (Ticket existing : tickets) {
				if (existing.getFlight().getFlightId() == ticket.getFlight().getFlightId()
						&& existing.getSeatNumber().trim().equalsIgnoreCase(ticket.getSeatNumber().trim())) {
					throw new InvalidTicketException("Seat " + ticket.getSeatNumber().trim()
							+ " is already booked on Flight #" + ticket.getFlight().getFlightId() + ".");
				}
			}

			User owner = findUserById(userId);
			if (owner == null) {
				throw new InvalidTicketException("User ID " + userId + " was not found.");
			}

			tickets.add(ticket);
			owner.addTicket(ticket);
			notifyListeners(new TicketEvent("ADDED", ticket,
					"Ticket #" + ticket.getTicketId() + " added for " + owner.getUsername()));
		} finally {
			Ticket.setTotalTickets(tickets.size());
		}
	}

	/**
	 * Generic method that formats any ArrayList into a multi-line string.
	 *
	 * @param list list of items
	 * @param <T>  element type
	 * @return formatted string
	 */
	public static <T> String displayList(ArrayList<T> list) {
		if (list == null || list.isEmpty()) {
			return "No records found.\n";
		}
		String result = "";
		for (T item : list) {
			result += item + "\n";
		}
		return result;
	}

	/**
	 * Returns all booked tickets as a formatted string.
	 *
	 * @return formatted tickets list
	 */
	public static String displayAllTickets() {
		if (tickets.isEmpty()) {
			return "No tickets booked yet.\n";
		}
		return "=== ALL TICKETS (" + Ticket.getTotalTickets() + ") ===\n" + displayList(tickets);
	}

	public static String displayAllRoutes() {
		if (routes.isEmpty()) {
			return "No routes defined yet.\n";
		}
		String result = "=== ALL ROUTES (" + Route.getTotalRoutes() + ") ===\n";
		for (Route r : routes) {
			result += r + "\n";
			for (Flight f : r.getFlights()) {
				result += "   - " + f + "\n";
			}
		}
		return result;
	}

	public static String displayAllUsers() {
		if (users.isEmpty()) {
			return "No users registered yet.\n";
		}
		return "=== ALL USERS (" + users.size() + ") ===\n" + displayList(new ArrayList<>(users));
	}

	/**
	 * Searches for a ticket by its ID.
	 *
	 * @param ticketId ticket ID
	 * @return matching Ticket or null if not found
	 */
	public static Ticket searchTicketById(int ticketId) {
		for (Ticket t : tickets) {
			if (t.getTicketId() == ticketId) {
				return t;
			}
		}
		return null;
	}

	/**
	 * Searches for tickets with total price less than or equal to maxPrice.
	 *
	 * @param maxPrice maximum total price
	 * @return SearchResult containing matching tickets
	 */
	public static SearchResult<Ticket> searchTicketsByPrice(double maxPrice) {
		ArrayList<Ticket> matched = new ArrayList<>();
		for (Ticket t : tickets) {
			if (t.calculateTotalPrice() <= maxPrice) {
				matched.add(t);
			}
		}
		return new SearchResult<>(matched);
	}

	/**
	 * Deletes a ticket by its ID and notifies all listeners.
	 *
	 * @param ticketId ID of the ticket to delete
	 * @return true if deleted, false if not found
	 */
	@AuditAction(description = "Delete a ticket by ID", category = "TICKET")
	public static boolean deleteTicket(int ticketId) {
		Ticket target = searchTicketById(ticketId);
		if (target == null) {
			return false;
		}
		tickets.remove(target);
		Ticket.setTotalTickets(tickets.size());
		for (User u : users) {
			u.removeTicket(ticketId);
		}
		notifyListeners(new TicketEvent("DELETED", target, "Ticket #" + ticketId + " was deleted."));
		return true;
	}

	/**
	 * Calculates total revenue across all booked tickets.
	 *
	 * @return total ticket revenue
	 */
	@AuditAction(description = "Calculate total ticket revenue", category = "CALCULATION")
	public static double calculateTotalRevenue() {
		double total = 0.0;
		for (Ticket t : tickets) {
			total += t.calculateTotalPrice();
		}
		return total;
	}

	/**
	 * Calculates total refundable amount polymorphically through the Refundable interface.
	 *
	 * @return total refundable amount
	 */
	@AuditAction(description = "Calculate total refundable amount", category = "CALCULATION")
	public static double calculateTotalRefunds() {
		double total = 0.0;
		for (Refundable r : tickets) {
			if (r.isRefundable()) {
				total += r.calculateRefundAmount();
			}
		}
		return total;
	}

	/**
	 * Returns all tickets sorted by total price (lowest first) using a Comparator lambda.
	 *
	 * @return sorted list of tickets
	 */
	public static ArrayList<Ticket> getSortedTicketsByPrice() {
		ArrayList<Ticket> sorted = new ArrayList<>(tickets);
		Comparator<Ticket> priceComparator = (t1, t2) -> Double.compare(t1.calculateTotalPrice(), t2.calculateTotalPrice());
		sorted.sort(priceComparator);
		return sorted;
	}

	public static void addListener(TicketSystemListener listener) {
		if (listener != null && !listeners.contains(listener)) {
			listeners.add(listener);
		}
	}

	private static void notifyListeners(TicketEvent event) {
		for (TicketSystemListener listener : listeners) {
			listener.onTicketChanged(event);
		}
	}

	/**
	 * Reads methods marked with @AuditAction via reflection and returns a formatted report.
	 *
	 * @return formatted report of annotated methods
	 */
	public static String getAuditedOperationsReport() {
		String result = "=== Audited Operations (@AuditAction) ===\n";
		for (Method m : TicketSystem.class.getDeclaredMethods()) {
			if (m.isAnnotationPresent(AuditAction.class)) {
				AuditAction info = m.getAnnotation(AuditAction.class);
				result += "[" + info.category() + "] " + m.getName() + "() - " + info.description() + "\n";
			}
		}
		return result;
	}

	/**
	 * Saves all users, routes, flights, and tickets to a semicolon-delimited text file.
	 *
	 * @param filePath output file path
	 * @throws IOException if writing fails
	 */
	@AuditAction(description = "Save system data to text file", category = "FILE")
	public static void saveData(String filePath) throws IOException {
		File file = new File(filePath);
		if (!file.exists() && !file.isAbsolute() && new File("Ticket System").isDirectory()) {
			file = new File("Ticket System", filePath);
		}
		if (file.getParentFile() != null && !file.getParentFile().exists()) {
			file.getParentFile().mkdirs();
		}

		try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
			out.println("# Airline Ticket Reservation System Data File");
			for (User u : users) {
				out.println("USER;" + u.getId() + ";" + u.getUsername() + ";" + u.getPassword());
			}
			for (Route r : routes) {
				out.println("ROUTE;" + r.getRouteId() + ";" + r.getRouteName()
						+ ";" + r.getDepartureCity() + ";" + r.getArrivalCity());
				for (Flight f : r.getFlights()) {
					out.println("FLIGHT;" + r.getRouteId() + ";" + f.getFlightId()
							+ ";" + f.getDepartureTime() + ";" + f.getArrivalTime());
				}
			}
			for (Ticket t : tickets) {
				int ownerId = findOwnerUserId(t.getTicketId());
				if (t instanceof EconomyTicket) {
					EconomyTicket et = (EconomyTicket) t;
					out.println("ECONOMY;" + ownerId + ";" + et.getTicketId() + ";"
							+ et.getFlight().getFlightId() + ";" + et.getBasePrice() + ";"
							+ et.getSeatNumber() + ";" + et.hasMeal());
				} else if (t instanceof BusinessTicket) {
					BusinessTicket bt = (BusinessTicket) t;
					out.println("BUSINESS;" + ownerId + ";" + bt.getTicketId() + ";"
							+ bt.getFlight().getFlightId() + ";" + bt.getBasePrice() + ";"
							+ bt.getSeatNumber() + ";" + bt.getExtraBaggageKg() + ";"
							+ bt.getServiceFee());
				}
			}
			if (out.checkError()) {
				throw new IOException("Could not write file: " + filePath);
			}
		}
	}

	/**
	 * Loads users, routes, flights, and tickets from a semicolon-delimited text file.
	 *
	 * @param filePath input file path
	 * @throws IOException            if the file does not exist or cannot be read
	 * @throws InvalidTicketException if any record in the file is malformed or invalid
	 */
	@AuditAction(description = "Load system data from text file", category = "FILE")
	public static void loadData(String filePath) throws IOException, InvalidTicketException {
		File file = new File(filePath);
		if (!file.exists() && !file.isAbsolute() && new File("Ticket System").isDirectory()) {
			file = new File("Ticket System", filePath);
		}
		if (!file.exists()) {
			throw new IOException("Data file not found: " + filePath);
		}

		// Keep copies so existing data can be restored if loading fails
		ArrayList<Ticket> oldTickets = new ArrayList<>(tickets);
		ArrayList<Route> oldRoutes = new ArrayList<>(routes);
		HashSet<User> oldUsers = new HashSet<>(users);
		boolean loaded = false;

		// Pause listeners so loading does not fire one ADDED event per ticket
		ArrayList<TicketSystemListener> oldListeners = new ArrayList<>(listeners);
		listeners.clear();

		tickets.clear();
		routes.clear();
		users.clear();
		Ticket.setTotalTickets(0);
		Route.setTotalRoutes(0);

		try (Scanner sc = new Scanner(file)) {
			while (sc.hasNextLine()) {
				String line = sc.nextLine().trim();
				if (line.isEmpty() || line.startsWith("#")) {
					continue;
				}
				String[] parts = line.split(";");
				String type = parts[0];

				if (type.equals("USER") && parts.length == 4) {
					if (!addUser(new User(Integer.parseInt(parts[1]), parts[2].trim(), parts[3].trim()))) {
						throw new InvalidTicketException("Invalid record in data file: " + line);
					}
				} else if (type.equals("ROUTE") && parts.length == 5) {
					if (!addRoute(new Route(Integer.parseInt(parts[1]), parts[2].trim(),
							parts[3].trim(), parts[4].trim()))) {
						throw new InvalidTicketException("Invalid record in data file: " + line);
					}
				} else if (type.equals("FLIGHT") && parts.length == 5) {
					if (addFlightToRoute(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]),
							parts[3].trim(), parts[4].trim()) == null) {
						throw new InvalidTicketException("Invalid record in data file: " + line);
					}
				} else if (type.equals("ECONOMY") && parts.length == 7) {
					Flight flight = findFlightById(Integer.parseInt(parts[3]));
					Ticket ticket = new EconomyTicket(Integer.parseInt(parts[2]), flight,
							Double.parseDouble(parts[4]), parts[5].trim(),
							Boolean.parseBoolean(parts[6]));
					addTicket(Integer.parseInt(parts[1]), ticket);
				} else if (type.equals("BUSINESS") && parts.length == 8) {
					Flight flight = findFlightById(Integer.parseInt(parts[3]));
					Ticket ticket = new BusinessTicket(Integer.parseInt(parts[2]), flight,
							Double.parseDouble(parts[4]), parts[5].trim(),
							Integer.parseInt(parts[6]), Double.parseDouble(parts[7]));
					addTicket(Integer.parseInt(parts[1]), ticket);
				} else {
					throw new InvalidTicketException("Invalid record in data file: " + line);
				}
			}
			loaded = true;
		} catch (NumberFormatException ex) {
			throw new InvalidTicketException("Invalid number format in data file.");
		} finally {
			listeners.addAll(oldListeners);
			if (!loaded) {
				tickets.clear();
				tickets.addAll(oldTickets);
				routes.clear();
				routes.addAll(oldRoutes);
				users.clear();
				users.addAll(oldUsers);
				Ticket.setTotalTickets(tickets.size());
				Route.setTotalRoutes(routes.size());
			}
		}

		notifyListeners(new TicketEvent("LOADED", null,
				"Loaded " + Ticket.getTotalTickets() + " ticket(s) from " + file.getPath()));
	}

	/**
	 * Loads initial project data from DEFAULT_DATA_FILE, or creates minimal starter users/flights if missing.
	 */
	public static void initializeData() {
		try {
			loadData(DEFAULT_DATA_FILE);
		} catch (Exception e) {
			System.out.println("Could not load " + DEFAULT_DATA_FILE + ": " + e.getMessage()
					+ " Starter data will be used.");
			clearAll();
			addUser(new User(1, "alice", "1234"));
			addUser(new User(2, "bob", "5678"));
			addRoute(new Route(10, "IST-ANK", "Istanbul", "Ankara"));
			addFlightToRoute(10, 101, "08:30", "09:45");
		}
	}

	public static void clearAll() {
		tickets.clear();
		routes.clear();
		users.clear();
		listeners.clear();
		Ticket.setTotalTickets(0);
		Route.setTotalRoutes(0);
	}

	public static User findUserById(int userId) {
		for (User u : users) {
			if (u.getId() == userId) {
				return u;
			}
		}
		return null;
	}

	public static Flight findFlightById(int flightId) {
		for (Route r : routes) {
			for (Flight f : r.getFlights()) {
				if (f.getFlightId() == flightId) {
					return f;
				}
			}
		}
		return null;
	}

	public static String[] getUserLabels() {
		String[] labels = new String[users.size()];
		int i = 0;
		for (User u : users) {
			labels[i] = u.getId() + " - " + u.getUsername();
			i++;
		}
		return labels;
	}

	public static String[] getAllFlightLabels() {
		ArrayList<String> labels = new ArrayList<>();
		for (Route r : routes) {
			for (Flight f : r.getFlights()) {
				labels.add(f.getFlightId() + " - " + r.getRouteName()
						+ " (" + f.getDepartureTime() + " -> " + f.getArrivalTime() + ")");
			}
		}
		return labels.toArray(new String[0]);
	}

	public static int getTicketCount() {
		return Ticket.getTotalTickets();
	}

	private static Route findRouteById(int routeId) {
		for (Route r : routes) {
			if (r.getRouteId() == routeId) {
				return r;
			}
		}
		return null;
	}

	private static int findOwnerUserId(int ticketId) {
		for (User u : users) {
			for (Ticket t : u.getPurchasedTickets()) {
				if (t.getTicketId() == ticketId) {
					return u.getId();
				}
			}
		}
		return -1;
	}
}
