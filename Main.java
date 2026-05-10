import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

class Flight {
    int id, seats;
    String destination, departureTime, price;

    Flight(int id, String destination, String departureTime, String price, int seats) {
        this.id = id;
        this.destination = destination;
        this.departureTime = departureTime;
        this.price = price;
        this.seats = seats;
    }

    @Override
    public String toString() {
        return id + ". " + destination + "  |  " + departureTime + "  |  " + price + "  (" + seats + " seats)";
    }
}

class Customer {
    int id;
    String name, email;

    Customer(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    @Override
    public String toString() {
        return "#" + id + " " + name;
    }
}

class Reservation {
    int id;
    Customer customer;
    Flight flight;

    Reservation(int id, Customer customer, Flight flight) {
        this.id = id;
        this.customer = customer;
        this.flight = flight;
    }
}

public class Main {
    static ArrayList<Flight>      flights      = new ArrayList<>();
    static ArrayList<Customer>    customers    = new ArrayList<>();
    static ArrayList<Reservation> reservations = new ArrayList<>();
    static int nextCustId = 1, nextResId = 1;
    static JFrame frame;

    static void show(JPanel panel) {
        frame.setContentPane(panel);
        frame.revalidate();
        frame.repaint();
    }

    static Customer addCustomer(String name, String email) {
        Customer c = new Customer(nextCustId++, name, email);
        customers.add(c);
        return c;
    }

    static Reservation addReservation(Customer c, Flight f) {
        Reservation r = new Reservation(nextResId++, c, f);
        reservations.add(r);
        f.seats--;
        return r;
    }

    public static void main(String[] args) {
        flights.add(new Flight(1, "Paris, France",    "09:00 AM", "$450", 120));
        flights.add(new Flight(2, "London, UK",        "11:30 AM", "$380",  85));
        flights.add(new Flight(3, "New York, USA",     "02:15 PM", "$720", 200));
        flights.add(new Flight(4, "Dubai, UAE",        "06:00 PM", "$560", 150));
        flights.add(new Flight(5, "Tokyo, Japan",      "08:45 PM", "$890",  60));
        flights.add(new Flight(6, "Barcelona, Spain",  "03:30 PM", "$410",  95));
        flights.add(new Flight(7, "Sydney, Australia", "10:00 PM", "$980",  45));

        SwingUtilities.invokeLater(() -> {
            frame = new JFrame("Lucky 7 Flights");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(900, 580);
            frame.setLocationRelativeTo(null);
            frame.setResizable(false);
            show(new MenuPanel());
            frame.setVisible(true);
        });
    }
}

// MenuPanel - uses BorderLayout for overall structure, GridLayout for buttons
// ActionListener pattern from week10 Calculator: implements interface, uses getActionCommand()
class MenuPanel extends JPanel implements ActionListener {

    MenuPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(8, 20, 48));

        JLabel title = new JLabel("Lucky 7 Flights", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 38));
        title.setForeground(new Color(212, 175, 55));
        title.setPreferredSize(new Dimension(900, 200));
        add(title, BorderLayout.NORTH);

        // GridLayout for buttons - same pattern as week10 Calculator panel
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(8, 20, 48));
        GridLayout gl = new GridLayout(3, 1, 0, 15);
        btnPanel.setLayout(gl);

        JButton viewBtn = new JButton("View Flights");
        viewBtn.setFont(new Font("Arial", Font.BOLD, 15));
        viewBtn.setBackground(new Color(22, 82, 170));
        viewBtn.setForeground(Color.WHITE);
        viewBtn.setFocusPainted(false);
        viewBtn.setBorderPainted(false);
        viewBtn.addActionListener(this);
        btnPanel.add(viewBtn);

        JButton bookBtn = new JButton("Book / Add Customer");
        bookBtn.setFont(new Font("Arial", Font.BOLD, 15));
        bookBtn.setBackground(new Color(118, 65, 158));
        bookBtn.setForeground(Color.WHITE);
        bookBtn.setFocusPainted(false);
        bookBtn.setBorderPainted(false);
        bookBtn.addActionListener(this);
        btnPanel.add(bookBtn);

        JButton exitBtn = new JButton("Exit");
        exitBtn.setFont(new Font("Arial", Font.BOLD, 15));
        exitBtn.setBackground(new Color(170, 42, 42));
        exitBtn.setForeground(Color.WHITE);
        exitBtn.setFocusPainted(false);
        exitBtn.setBorderPainted(false);
        exitBtn.addActionListener(this);
        btnPanel.add(exitBtn);

        add(btnPanel, BorderLayout.CENTER);

        JLabel footer = new JLabel("Lucky 7 Flights  |  Programming II Project", SwingConstants.CENTER);
        footer.setFont(new Font("Arial", Font.PLAIN, 11));
        footer.setForeground(new Color(80, 110, 160));
        footer.setPreferredSize(new Dimension(900, 40));
        add(footer, BorderLayout.SOUTH);
    }

    // actionPerformed handles all buttons by checking getActionCommand() - same as Calculator.java
    public void actionPerformed(ActionEvent ae) {
        if (ae.getActionCommand().equals("View Flights")) {
            Main.show(new FlightsPanel());
        } else if (ae.getActionCommand().equals("Book / Add Customer")) {
            Main.show(new BookingPanel());
        } else if (ae.getActionCommand().equals("Exit")) {
            System.exit(0);
        }
    }
}

// FlightsPanel - uses BorderLayout from week8: NORTH=header, CENTER=table, SOUTH=back button
// ActionListener pattern from week10 Calculator
class FlightsPanel extends JPanel implements ActionListener {

    FlightsPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(8, 20, 48));

        JLabel title = new JLabel("  Available Flights");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(212, 175, 55));
        title.setBackground(new Color(12, 28, 65));
        title.setOpaque(true);
        title.setPreferredSize(new Dimension(0, 60));
        title.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        add(title, BorderLayout.NORTH);

        String[] columns = { "#", "Destination", "Departure Time", "Price", "Seats Left" };
        Object[][] rows = new Object[Main.flights.size()][5];
        for (int i = 0; i < Main.flights.size(); i++) {
            Flight f = Main.flights.get(i);
            rows[i] = new Object[]{ f.id, f.destination, f.departureTime, f.price, f.seats };
        }

        DefaultTableModel model = new DefaultTableModel(rows, columns) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setRowHeight(38);
        table.setBackground(new Color(14, 30, 62));
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(32, 62, 115));
        table.setSelectionBackground(new Color(28, 88, 178));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setBackground(new Color(18, 48, 100));
        header.setForeground(new Color(212, 175, 55));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(15, 20, 0, 20));
        scroll.getViewport().setBackground(new Color(14, 30, 62));
        add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel();
        footer.setBackground(new Color(8, 20, 48));
        JButton back = new JButton("Back to Menu");
        back.addActionListener(this);
        footer.add(back);
        add(footer, BorderLayout.SOUTH);
    }

    public void actionPerformed(ActionEvent ae) {
        if (ae.getActionCommand().equals("Back to Menu")) {
            Main.show(new MenuPanel());
        }
    }
}

// BookingPanel - uses BorderLayout + GridLayout for form (same pattern as week8 Week8.java)
// ActionListener pattern from week10 Calculator: implements interface, uses getActionCommand()
class BookingPanel extends JPanel implements ActionListener {
    JTextField nameField  = new JTextField();
    JTextField emailField = new JTextField();
    JComboBox<Customer> customerCombo = new JComboBox<>();
    JComboBox<Flight>   flightCombo   = new JComboBox<>();
    JLabel statusLabel = new JLabel(" ", SwingConstants.CENTER);

    BookingPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(8, 20, 48));

        JLabel header = new JLabel("  Book a Flight");
        header.setFont(new Font("Arial", Font.BOLD, 20));
        header.setForeground(new Color(212, 175, 55));
        header.setBackground(new Color(12, 28, 65));
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(0, 60));
        add(header, BorderLayout.NORTH);

        // GridLayout form: left column = labels, right column = fields
        // same pattern as week8 Week8.java (GridLayout 5x2 with labels + textfields)
        JPanel formPanel = new JPanel();
        formPanel.setBackground(new Color(8, 20, 48));
        GridLayout gl = new GridLayout(9, 2, 10, 8);
        formPanel.setLayout(gl);
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));

        JLabel addCustTitle = new JLabel("ADD CUSTOMER", SwingConstants.CENTER);
        addCustTitle.setFont(new Font("Arial", Font.BOLD, 14));
        addCustTitle.setForeground(Color.WHITE);
        formPanel.add(addCustTitle);
        formPanel.add(new JLabel(""));

        JLabel nameL = new JLabel("Full Name:");
        nameL.setFont(new Font("Arial", Font.PLAIN, 13));
        nameL.setForeground(new Color(180, 200, 230));
        formPanel.add(nameL);
        formPanel.add(nameField);

        JLabel emailL = new JLabel("Email Address:");
        emailL.setFont(new Font("Arial", Font.PLAIN, 13));
        emailL.setForeground(new Color(180, 200, 230));
        formPanel.add(emailL);
        formPanel.add(emailField);

        JButton saveBtn = new JButton("Save Customer");
        saveBtn.setBackground(new Color(28, 128, 72));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.addActionListener(this);
        formPanel.add(saveBtn);
        formPanel.add(new JLabel(""));

        formPanel.add(new JLabel(""));
        formPanel.add(new JLabel(""));

        JLabel reserveTitle = new JLabel("MAKE RESERVATION", SwingConstants.CENTER);
        reserveTitle.setFont(new Font("Arial", Font.BOLD, 14));
        reserveTitle.setForeground(Color.WHITE);
        formPanel.add(reserveTitle);
        formPanel.add(new JLabel(""));

        JLabel custL = new JLabel("Select Customer:");
        custL.setFont(new Font("Arial", Font.PLAIN, 13));
        custL.setForeground(new Color(180, 200, 230));
        formPanel.add(custL);
        formPanel.add(customerCombo);

        JLabel flightL = new JLabel("Select Flight:");
        flightL.setFont(new Font("Arial", Font.PLAIN, 13));
        flightL.setForeground(new Color(180, 200, 230));
        formPanel.add(flightL);
        formPanel.add(flightCombo);

        JButton confirmBtn = new JButton("Confirm Booking");
        confirmBtn.setBackground(new Color(112, 58, 158));
        confirmBtn.setForeground(Color.WHITE);
        confirmBtn.setFocusPainted(false);
        confirmBtn.addActionListener(this);
        formPanel.add(confirmBtn);
        formPanel.add(new JLabel(""));

        add(formPanel, BorderLayout.CENTER);

        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(new Color(8, 20, 48));
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        statusLabel.setPreferredSize(new Dimension(400, 25));
        footerPanel.add(statusLabel);
        JButton back = new JButton("Back to Menu");
        back.addActionListener(this);
        footerPanel.add(back);
        add(footerPanel, BorderLayout.SOUTH);

        refreshCombos();
    }

    // single actionPerformed handles all buttons - same pattern as week10 Calculator.java
    public void actionPerformed(ActionEvent ae) {
        if (ae.getActionCommand().equals("Save Customer")) {
            saveCustomer();
        } else if (ae.getActionCommand().equals("Confirm Booking")) {
            makeReservation();
        } else if (ae.getActionCommand().equals("Back to Menu")) {
            Main.show(new MenuPanel());
        }
    }

    private void saveCustomer() {
        String name  = nameField.getText().trim();
        String email = emailField.getText().trim();
        if (name.isEmpty() || email.isEmpty() || !email.contains("@")) {
            showStatus("Please enter a valid name and email address.", false);
            return;
        }
        Customer c = Main.addCustomer(name, email);
        showStatus("Customer #" + c.id + " saved!", true);
        nameField.setText("");
        emailField.setText("");
        refreshCombos();
    }

    private void makeReservation() {
        Customer c = (Customer) customerCombo.getSelectedItem();
        Flight   f = (Flight)   flightCombo.getSelectedItem();
        if (c == null) { showStatus("No customers yet — add one first.", false); return; }
        if (f == null) { showStatus("Please select a flight.", false); return; }
        if (f.seats <= 0) { showStatus("This flight is fully booked.", false); return; }
        Reservation r = Main.addReservation(c, f);
        showStatus("Booking confirmed!  Reservation #" + r.id, true);
        refreshCombos();
    }

    private void refreshCombos() {
        customerCombo.removeAllItems();
        for (Customer c : Main.customers) customerCombo.addItem(c);
        flightCombo.removeAllItems();
        for (Flight f : Main.flights) flightCombo.addItem(f);
    }

    private void showStatus(String msg, boolean ok) {
        statusLabel.setForeground(ok ? new Color(72, 199, 116) : new Color(220, 72, 72));
        statusLabel.setText(msg);
    }
}
