package gui;

import java.awt.Font;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import ticketsystem.InvalidTicketException;
import ticketsystem.Ticket;
import ticketsystem.TicketEvent;
import ticketsystem.TicketSystem;
import ticketsystem.TicketSystemListener;

/**
 * Main GUI frame for the Airline Ticket Reservation System.
 * Implements TicketSystemListener to refresh automatically whenever tickets change.
 */
public class MainFrame extends JFrame implements TicketSystemListener {

	private static final long serialVersionUID = 1L;

	private JPanel contentPane;
	private JTextArea displayArea;
	private JTextArea eventLogArea;
	private JLabel lblStatus;

	private AddTicketFrame addTicketFrame;
	private SearchManageFrame searchManageFrame;

	public MainFrame() {
		setTitle("Airline Ticket Reservation System");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 960, 625);
		setResizable(false);

		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(null);
		setContentPane(contentPane);

		// Panel 1: Operations & Windows
		JPanel panelOps = new JPanel();
		panelOps.setBorder(new TitledBorder(null, "Operations & Windows",
				TitledBorder.LEADING, TitledBorder.TOP, null, null));
		panelOps.setBounds(15, 10, 915, 64);
		panelOps.setLayout(null);
		contentPane.add(panelOps);

		JButton btnOpenAdd = new JButton("Add Ticket");
		btnOpenAdd.setBounds(15, 22, 205, 30);
		btnOpenAdd.addActionListener(e -> {
			if (addTicketFrame == null) {
				addTicketFrame = new AddTicketFrame();
			}
			addTicketFrame.refreshCombos();
			addTicketFrame.setVisible(true);
			addTicketFrame.toFront();
		});
		panelOps.add(btnOpenAdd);

		JButton btnOpenSearch = new JButton("Search & Delete");
		btnOpenSearch.setBounds(240, 22, 220, 30);
		btnOpenSearch.addActionListener(e -> {
			if (searchManageFrame == null) {
				searchManageFrame = new SearchManageFrame();
			}
			searchManageFrame.setVisible(true);
			searchManageFrame.toFront();
		});
		panelOps.add(btnOpenSearch);

		JButton btnSave = new JButton("Save Data");
		btnSave.setBounds(485, 22, 200, 30);
		btnSave.addActionListener(e -> handleSaveData());
		panelOps.add(btnSave);

		JButton btnLoad = new JButton("Load Data");
		btnLoad.setBounds(700, 22, 200, 30);
		btnLoad.addActionListener(e -> handleLoadData());
		panelOps.add(btnLoad);

		// Panel 2: Display & Reports
		JPanel panelView = new JPanel();
		panelView.setBorder(new TitledBorder(null, "Display & Reports",
				TitledBorder.LEADING, TitledBorder.TOP, null, null));
		panelView.setBounds(15, 82, 915, 64);
		panelView.setLayout(null);
		contentPane.add(panelView);

		JButton btnDisplayTickets = new JButton("Display Tickets");
		btnDisplayTickets.setBounds(15, 22, 150, 30);
		btnDisplayTickets.addActionListener(e -> refreshTicketDisplay());
		panelView.add(btnDisplayTickets);

		JButton btnDisplayRoutes = new JButton("Display Routes");
		btnDisplayRoutes.setBounds(173, 22, 150, 30);
		btnDisplayRoutes.addActionListener(e -> {
			displayArea.setText(TicketSystem.displayAllRoutes());
			lblStatus.setText("Displayed all routes.");
		});
		panelView.add(btnDisplayRoutes);

		JButton btnDisplayUsers = new JButton("Display Users");
		btnDisplayUsers.setBounds(331, 22, 145, 30);
		btnDisplayUsers.addActionListener(e -> {
			displayArea.setText(TicketSystem.displayAllUsers());
			lblStatus.setText("Displayed all users.");
		});
		panelView.add(btnDisplayUsers);

		JButton btnSortPrice = new JButton("Sort by Price");
		btnSortPrice.setBounds(484, 22, 140, 30);
		btnSortPrice.addActionListener(e -> {
			ArrayList<Ticket> sorted = TicketSystem.getSortedTicketsByPrice();
			displayArea.setText("=== TICKETS SORTED BY PRICE ===\n" + TicketSystem.displayList(sorted));
			lblStatus.setText("Sorted " + sorted.size() + " ticket(s) by price.");
		});
		panelView.add(btnSortPrice);

		JButton btnCalcRevenue = new JButton("Revenue");
		btnCalcRevenue.setBounds(632, 22, 125, 30);
		btnCalcRevenue.addActionListener(e -> {
			double revenue = TicketSystem.calculateTotalRevenue();
			double refunds = TicketSystem.calculateTotalRefunds();
			displayArea.setText("=== FINANCIAL SUMMARY ===\n"
					+ "Total Tickets  : " + TicketSystem.getTicketCount() + "\n"
					+ "Total Revenue  : " + String.format("%.2f", revenue) + "\n"
					+ "Total Refunds  : " + String.format("%.2f", refunds) + "\n");
			lblStatus.setText("Calculated total revenue and refunds.");
		});
		panelView.add(btnCalcRevenue);

		JButton btnAuditReport = new JButton("Audit Report");
		btnAuditReport.setBounds(765, 22, 135, 30);
		btnAuditReport.addActionListener(e -> {
			displayArea.setText(TicketSystem.getAuditedOperationsReport());
			lblStatus.setText("Displayed @AuditAction operations report.");
		});
		panelView.add(btnAuditReport);

		// Main output text area
		JLabel lblOutput = new JLabel("System Output:");
		lblOutput.setBounds(15, 156, 200, 20);
		contentPane.add(lblOutput);

		JScrollPane scrollDisplay = new JScrollPane();
		scrollDisplay.setBounds(15, 179, 915, 230);
		contentPane.add(scrollDisplay);

		displayArea = new JTextArea();
		displayArea.setEditable(false);
		displayArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
		scrollDisplay.setViewportView(displayArea);

		// Custom event log text area
		JLabel lblEventLog = new JLabel("Event Log (TicketSystemListener):");
		lblEventLog.setBounds(15, 419, 300, 20);
		contentPane.add(lblEventLog);

		JScrollPane scrollLog = new JScrollPane();
		scrollLog.setBounds(15, 442, 915, 105);
		contentPane.add(scrollLog);

		eventLogArea = new JTextArea();
		eventLogArea.setEditable(false);
		eventLogArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
		scrollLog.setViewportView(eventLogArea);

		lblStatus = new JLabel("Ready.");
		lblStatus.setBounds(15, 556, 915, 22);
		contentPane.add(lblStatus);

		TicketSystem.addListener(this);
		refreshTicketDisplay();
	}

	private void handleSaveData() {
		try {
			TicketSystem.saveData(TicketSystem.DEFAULT_DATA_FILE);
			lblStatus.setText("Saved data to " + TicketSystem.DEFAULT_DATA_FILE);
			JOptionPane.showMessageDialog(this, "Data saved successfully!",
					"Save", JOptionPane.INFORMATION_MESSAGE);
		} catch (IOException ex) {
			JOptionPane.showMessageDialog(this, "Failed to save data: " + ex.getMessage(),
					"Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void handleLoadData() {
		try {
			TicketSystem.loadData(TicketSystem.DEFAULT_DATA_FILE);
			if (addTicketFrame != null) {
				addTicketFrame.refreshCombos();
			}
			JOptionPane.showMessageDialog(this, "Data loaded successfully!",
					"Load", JOptionPane.INFORMATION_MESSAGE);
		} catch (IOException | InvalidTicketException ex) {
			JOptionPane.showMessageDialog(this, "Failed to load data: " + ex.getMessage(),
					"Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	/**
	 * Refreshes the output text area with all tickets in TicketSystem.
	 */
	public void refreshTicketDisplay() {
		displayArea.setText(TicketSystem.displayAllTickets());
		lblStatus.setText("Total tickets in system: " + TicketSystem.getTicketCount());
	}

	/**
	 * Called automatically by TicketSystem whenever a TicketEvent is fired.
	 *
	 * @param event fired ticket event
	 */
	@Override
	public void onTicketChanged(TicketEvent event) {
		eventLogArea.append(event.toString() + "\n");
		refreshTicketDisplay();
		lblStatus.setText(event.getMessage());
	}
}
