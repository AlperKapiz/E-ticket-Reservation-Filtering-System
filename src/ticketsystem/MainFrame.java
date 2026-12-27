package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import ticketsystem.InvalidTicketException;
import ticketsystem.Ticket;
import ticketsystem.TicketEvent;
import ticketsystem.TicketSystem;
import ticketsystem.TicketSystemListener;

/**
 * Main application dashboard frame.
 * Implements {@link TicketSystemListener} to react automatically to custom
 * {@link TicketEvent} notifications fired by {@link TicketSystem}.
 */
public class MainFrame extends JFrame implements TicketSystemListener {

    private static final long serialVersionUID = 1L;

    private JTextArea displayArea;
    private JTextArea eventLogArea;
    private JLabel statusLabel;

    private AddTicketFrame addTicketFrame;
    private SearchManageFrame searchManageFrame;
    private RouteUserFrame routeUserFrame;

    /**
     * Constructs and initializes the MainFrame and registers it as a listener
     * on {@link TicketSystem}.
     */
    public MainFrame() {
        setTitle("Airline Ticket Reservation System — Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 650);
        setLocationRelativeTo(null);

        TicketSystem.addListener(this);
        initComponents();
        refreshTicketDisplay();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setContentPane(root);

        // Top controls (two clean rows)
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 6, 6));

        JPanel frameButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        frameButtonsPanel.setBorder(BorderFactory.createTitledBorder("Operations & Windows"));

        JButton btnOpenAdd = new JButton("Add Ticket");
        JButton btnOpenSearch = new JButton("Search / Delete / Sort");
        JButton btnOpenRouteUser = new JButton("Manage Routes & Users");
        JButton btnSave = new JButton("Save Data");
        JButton btnLoad = new JButton("Load Data");

        frameButtonsPanel.add(btnOpenAdd);
        frameButtonsPanel.add(btnOpenSearch);
        frameButtonsPanel.add(btnOpenRouteUser);
        frameButtonsPanel.add(btnSave);
        frameButtonsPanel.add(btnLoad);

        JPanel viewButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        viewButtonsPanel.setBorder(BorderFactory.createTitledBorder("Display & Reports"));

        JButton btnDisplayTickets = new JButton("Display Tickets");
        JButton btnDisplayRoutes = new JButton("Display Routes");
        JButton btnDisplayUsers = new JButton("Display Users");
        JButton btnSortPrice = new JButton("Sort by Price");
        JButton btnCalcRevenue = new JButton("Revenue & Refunds");
        JButton btnAuditReport = new JButton("Audited Actions (@AuditAction)");

        viewButtonsPanel.add(btnDisplayTickets);
        viewButtonsPanel.add(btnDisplayRoutes);
        viewButtonsPanel.add(btnDisplayUsers);
        viewButtonsPanel.add(btnSortPrice);
        viewButtonsPanel.add(btnCalcRevenue);
        viewButtonsPanel.add(btnAuditReport);

        topPanel.add(frameButtonsPanel);
        topPanel.add(viewButtonsPanel);
        root.add(topPanel, BorderLayout.NORTH);

        // Center display area
        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane displayScroll = new JScrollPane(displayArea);
        displayScroll.setBorder(BorderFactory.createTitledBorder("System Output"));
        root.add(displayScroll, BorderLayout.CENTER);

        // Bottom live custom-event log + status bar
        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        eventLogArea = new JTextArea(5, 40);
        eventLogArea.setEditable(false);
        eventLogArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane logScroll = new JScrollPane(eventLogArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("Live Event Log (TicketSystemListener)"));
        bottomPanel.add(logScroll, BorderLayout.CENTER);

        statusLabel = new JLabel("Ready. Tickets loaded: " + TicketSystem.getTicketCount());
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 4, 2, 4));
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);
        root.add(bottomPanel, BorderLayout.SOUTH);

        // Wire button events using lambdas
        btnOpenAdd.addActionListener(e -> openAddTicketFrame());
        btnOpenSearch.addActionListener(e -> openSearchManageFrame());
        btnOpenRouteUser.addActionListener(e -> openRouteUserFrame());

        btnDisplayTickets.addActionListener(e -> refreshTicketDisplay());
        btnDisplayRoutes.addActionListener(e -> {
            displayArea.setText(TicketSystem.displayAllRoutes());
            statusLabel.setText("Displayed all routes.");
        });
        btnDisplayUsers.addActionListener(e -> {
            displayArea.setText(TicketSystem.displayAllUsers());
            statusLabel.setText("Displayed all users.");
        });
        btnSortPrice.addActionListener(e -> {
            ArrayList<Ticket> sorted = TicketSystem.getSortedTicketsByPrice();
            displayArea.setText("=== TICKETS SORTED BY TOTAL PRICE ===\n"
                    + TicketSystem.displayList(sorted));
            statusLabel.setText("Sorted " + sorted.size() + " ticket(s) by price.");
        });
        btnCalcRevenue.addActionListener(e -> {
            double revenue = TicketSystem.calculateTotalRevenue();
            double refunds = TicketSystem.calculateTotalRefunds();
            String summary = "=== FINANCIAL SUMMARY ===\n"
                    + "Total Tickets Booked : " + TicketSystem.getTicketCount() + "\n"
                    + "Total Revenue        : " + String.format("%.2f", revenue) + "\n"
                    + "Total Refundable Val : " + String.format("%.2f", refunds) + "\n";
            displayArea.setText(summary);
            statusLabel.setText("Calculated total revenue and polymorphic refund total.");
        });
        btnAuditReport.addActionListener(e -> {
            displayArea.setText(TicketSystem.getAuditedOperationsReport());
            statusLabel.setText("Inspected @AuditAction custom annotation via reflection.");
        });
        btnSave.addActionListener(e -> handleSaveData());
        btnLoad.addActionListener(e -> handleLoadData());
    }

    private void openAddTicketFrame() {
        if (addTicketFrame == null) {
            addTicketFrame = new AddTicketFrame();
        }
        addTicketFrame.refreshCombos();
        addTicketFrame.setVisible(true);
        addTicketFrame.toFront();
    }

    private void openSearchManageFrame() {
        if (searchManageFrame == null) {
            searchManageFrame = new SearchManageFrame();
        }
        searchManageFrame.setVisible(true);
        searchManageFrame.toFront();
    }

    private void openRouteUserFrame() {
        if (routeUserFrame == null) {
            routeUserFrame = new RouteUserFrame();
        }
        routeUserFrame.refreshData();
        routeUserFrame.setVisible(true);
        routeUserFrame.toFront();
    }

    private void handleSaveData() {
        try {
            TicketSystem.saveData(TicketSystem.DEFAULT_DATA_FILE);
            statusLabel.setText("Saved data to " + TicketSystem.DEFAULT_DATA_FILE);
            JOptionPane.showMessageDialog(this,
                    "Data saved successfully to:\n" + TicketSystem.DEFAULT_DATA_FILE,
                    "Save Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to save data: " + ex.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleLoadData() {
        try {
            TicketSystem.loadData(TicketSystem.DEFAULT_DATA_FILE);
            statusLabel.setText("Loaded data from " + TicketSystem.DEFAULT_DATA_FILE);
            JOptionPane.showMessageDialog(this,
                    "Data loaded successfully from:\n" + TicketSystem.DEFAULT_DATA_FILE,
                    "Load Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException | InvalidTicketException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to load data: " + ex.getMessage(),
                    "Load Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Refreshes the main text area with the latest ticket listing.
     */
    public void refreshTicketDisplay() {
        displayArea.setText(TicketSystem.displayAllTickets());
        statusLabel.setText("Total tickets in system: " + TicketSystem.getTicketCount());
    }

    /**
     * Custom event callback triggered automatically by {@link TicketSystem}
     * whenever tickets are added, deleted, or reloaded.
     *
     * @param event the fired {@link TicketEvent}
     */
    @Override
    public void onTicketChanged(TicketEvent event) {
        eventLogArea.append(event.toString() + "\n");
        refreshTicketDisplay();
        statusLabel.setText(event.getMessage());
    }
}
