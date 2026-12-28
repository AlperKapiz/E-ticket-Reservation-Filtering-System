package ticketsystem;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * JUnit 5 tests for {@link TicketSystem} business logic with valid and invalid inputs.
 */
public class TicketSystemTest {

	private Flight flight1;
	private Flight flight2;

	@BeforeEach
	void setUp() {
		TicketSystem.clearAll();
		TicketSystem.addUser(new User(1, "alice", "1234"));
		TicketSystem.addUser(new User(2, "bob", "5678"));
		TicketSystem.addRoute(new Route(10, "IST-ANK", "Istanbul", "Ankara"));
		flight1 = TicketSystem.addFlightToRoute(10, 101, "09:00", "10:15");
		flight2 = TicketSystem.addFlightToRoute(10, 102, "15:00", "16:15");
	}

	@Test
	void testAddTicketValidInputs() throws InvalidTicketException {
		EconomyTicket eco = new EconomyTicket(1001, flight1, 1000.0, "12A", true);
		EconomyTicket promoEco = new EconomyTicket(1002, flight1, 400.0, "14B", false);
		BusinessTicket biz = new BusinessTicket(1003, flight2, 2000.0, "1A", 10, 300.0);

		TicketSystem.addTicket(1, eco);
		TicketSystem.addTicket(2, promoEco);
		TicketSystem.addTicket(2, biz);

		assertEquals(3, TicketSystem.getTicketCount());
		assertEquals(3, Ticket.getTotalTickets());
		assertEquals(1, Route.getTotalRoutes());
		assertEquals(1357.0, eco.calculateTotalPrice(), 0.01);
		assertEquals(472.0, promoEco.calculateTotalPrice(), 0.01);
		assertEquals(3304.0, biz.calculateTotalPrice(), 0.01);
		assertEquals(5133.0, TicketSystem.calculateTotalRevenue(), 0.01);

		assertTrue(eco.isRefundable());
		assertFalse(promoEco.isRefundable());
		assertTrue(biz.isRefundable());
		assertEquals(678.5, eco.calculateRefundAmount(), 0.01);
		assertEquals(0.0, promoEco.calculateRefundAmount(), 0.01);
		assertEquals(2808.4, biz.calculateRefundAmount(), 0.01);
		assertEquals(3486.9, TicketSystem.calculateTotalRefunds(), 0.01);
	}

	@Test
	void testAddTicketInvalidInputs() throws InvalidTicketException {
		assertThrows(InvalidTicketException.class, () -> TicketSystem.addTicket(1, null));

		EconomyTicket badId = new EconomyTicket(0, flight1, 800.0, "10A", false);
		assertThrows(InvalidTicketException.class, () -> TicketSystem.addTicket(1, badId));
		assertEquals(0, Ticket.getTotalTickets());

		EconomyTicket nullFlight = new EconomyTicket(2000, null, 800.0, "10A", false);
		assertThrows(InvalidTicketException.class, () -> TicketSystem.addTicket(1, nullFlight));

		Flight unknownFlight = new Flight(999, "10:00", "11:00");
		EconomyTicket unregisteredFlight = new EconomyTicket(2001, unknownFlight, 800.0, "10A", false);
		assertThrows(InvalidTicketException.class, () -> TicketSystem.addTicket(1, unregisteredFlight));

		EconomyTicket negPrice = new EconomyTicket(2002, flight1, -500.0, "10A", false);
		assertThrows(InvalidTicketException.class, () -> TicketSystem.addTicket(1, negPrice));

		EconomyTicket emptySeat = new EconomyTicket(2003, flight1, 800.0, "  ", false);
		assertThrows(InvalidTicketException.class, () -> TicketSystem.addTicket(1, emptySeat));

		BusinessTicket negBaggage = new BusinessTicket(2005, flight1, 1500.0, "2A", -5, 200.0);
		assertThrows(InvalidTicketException.class, () -> TicketSystem.addTicket(1, negBaggage));

		BusinessTicket negFee = new BusinessTicket(2006, flight1, 1500.0, "2B", 5, -100.0);
		assertThrows(InvalidTicketException.class, () -> TicketSystem.addTicket(1, negFee));

		EconomyTicket unknownUser = new EconomyTicket(2007, flight1, 800.0, "10B", false);
		assertThrows(InvalidTicketException.class, () -> TicketSystem.addTicket(999, unknownUser));

		EconomyTicket first = new EconomyTicket(3001, flight1, 900.0, "14A", false);
		EconomyTicket duplicateId = new EconomyTicket(3001, flight2, 950.0, "15A", true);
		EconomyTicket duplicateSeat = new EconomyTicket(3002, flight1, 950.0, "14a", true);
		TicketSystem.addTicket(1, first);
		assertThrows(InvalidTicketException.class, () -> TicketSystem.addTicket(2, duplicateId));
		assertThrows(InvalidTicketException.class, () -> TicketSystem.addTicket(2, duplicateSeat));
		assertEquals(1, Ticket.getTotalTickets());
	}

	@Test
	void testSearchDeleteSortAndListener() throws InvalidTicketException {
		ArrayList<String> receivedEvents = new ArrayList<>();
		TicketSystem.addListener(event -> receivedEvents.add(event.getEventType()));

		BusinessTicket expensive = new BusinessTicket(101, flight1, 2500.0, "1A", 5, 300.0);
		EconomyTicket cheap = new EconomyTicket(102, flight2, 800.0, "18C", false);

		TicketSystem.addTicket(1, expensive);
		TicketSystem.addTicket(2, cheap);

		SearchResult<Ticket> cheapResults = TicketSystem.searchTicketsByPrice(1500.0);
		assertEquals(1, cheapResults.getCount());
		assertEquals(102, cheapResults.getItems().get(0).getTicketId());

		ArrayList<Ticket> sorted = TicketSystem.getSortedTicketsByPrice();
		assertEquals(102, sorted.get(0).getTicketId());
		assertEquals(101, sorted.get(1).getTicketId());

		assertTrue(TicketSystem.deleteTicket(102));
		assertFalse(TicketSystem.deleteTicket(102));
		assertNull(TicketSystem.searchTicketById(102));
		assertEquals(1, Ticket.getTotalTickets());
		assertEquals(0, TicketSystem.findUserById(2).getPurchasedTickets().size());

		assertEquals(3, receivedEvents.size());
		assertEquals("ADDED", receivedEvents.get(0));
		assertEquals("ADDED", receivedEvents.get(1));
		assertEquals("DELETED", receivedEvents.get(2));
	}

	@Test
	void testSaveAndLoadData() throws Exception {
		TicketSystem.addTicket(1, new EconomyTicket(501, flight1, 1000.0, "9A", true));
		TicketSystem.addTicket(2, new BusinessTicket(502, flight2, 2000.0, "1C", 8, 250.0));
		double expectedRevenue = TicketSystem.calculateTotalRevenue();

		File tempFile = File.createTempFile("tickets_test_", ".txt");
		try {
			TicketSystem.saveData(tempFile.getAbsolutePath());
			TicketSystem.clearAll();
			assertEquals(0, TicketSystem.getTicketCount());

			ArrayList<String> loadEvents = new ArrayList<>();
			TicketSystem.addListener(event -> loadEvents.add(event.getEventType()));

			TicketSystem.loadData(tempFile.getAbsolutePath());
			assertEquals(2, TicketSystem.getTicketCount());
			assertEquals(expectedRevenue, TicketSystem.calculateTotalRevenue(), 0.01);
			assertNotNull(TicketSystem.searchTicketById(501));
			assertNotNull(TicketSystem.searchTicketById(502));
			assertEquals(1, loadEvents.size());
			assertEquals("LOADED", loadEvents.get(0));
		} finally {
			tempFile.delete();
		}
	}

	@Test
	void testAddTicketRejectsSemicolonAndNaN() {
		EconomyTicket badSeat = new EconomyTicket(4001, flight1, 800.0, "12;A", false);
		assertThrows(InvalidTicketException.class, () -> TicketSystem.addTicket(1, badSeat));

		EconomyTicket nanPrice = new EconomyTicket(4002, flight1, Double.NaN, "12B", false);
		assertThrows(InvalidTicketException.class, () -> TicketSystem.addTicket(1, nanPrice));
		assertEquals(0, TicketSystem.getTicketCount());
	}

	@Test
	void testFailedLoadKeepsExistingData() throws Exception {
		TicketSystem.addTicket(1, new EconomyTicket(601, flight1, 1000.0, "3A", false));

		File badFile = File.createTempFile("tickets_bad_", ".txt");
		try {
			try (PrintWriter out = new PrintWriter(badFile)) {
				out.println("USER;5;eve;pw");
				out.println("BROKEN;LINE");
			}
			assertThrows(InvalidTicketException.class,
					() -> TicketSystem.loadData(badFile.getAbsolutePath()));
			assertEquals(1, TicketSystem.getTicketCount());
			assertNotNull(TicketSystem.searchTicketById(601));
			assertNull(TicketSystem.findUserById(5));
		} finally {
			badFile.delete();
		}
	}
}
