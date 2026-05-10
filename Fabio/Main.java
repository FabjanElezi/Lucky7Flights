import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

// ── Data classes ──────────────────────────────────────────────────────────────

class Flight {
    int id, seats;
    String destination, departureTime, price;

    // krijo nje fluturim te ri me te gjitha detajet - Fabio e beri kete
    Flight(int id, String destination, String departureTime, String price, int seats) {
        this.id = id;
        this.destination = destination;
        this.departureTime = departureTime;
        this.price = price;
        this.seats = seats;
    }

    // toString perdoret nga JComboBox dhe JTable per te shfaqur fluturimin si text
    @Override
    public String toString() {
        return id + ". " + destination + "  |  " + departureTime + "  |  " + price + "  (" + seats + " seats)";
    }
}

class Customer {
    int id;
    String name, email;

    // ruan emrin, emailin dhe nje id unik per klientin
    Customer(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    // shfaq klientin ne dropdown si "#1 Fabio" etj - Frenci e perdor kete ne BookingPanel
    @Override
    public String toString() {
        return "#" + id + " " + name;
    }
}

class Reservation {
    int id;
    Customer customer;
    Flight flight;

    // lidh nje customer me nje fluturim - kjo eshte "booking" e vertete bro
    Reservation(int id, Customer customer, Flight flight) {
        this.id = id;
        this.customer = customer;
        this.flight = flight;
    }
}

// ── Application entry point + data storage ────────────────────────────────────

public class Main {

    static ArrayList<Flight>      flights      = new ArrayList<>();
    static ArrayList<Customer>    customers    = new ArrayList<>();
    static ArrayList<Reservation> reservations = new ArrayList<>();
    static int nextCustId = 1, nextResId = 1;

    static JFrame frame;

    // ndryshon ekranin aktual - thirre kete nga cdo panel per te naviguar
    static void show(JPanel panel) {
        frame.setContentPane(panel);
        frame.revalidate();
        frame.repaint();
    }

    // shton nje klient te ri ne liste - id rritet automatikisht
    static Customer addCustomer(String name, String email) {
        Customer c = new Customer(nextCustId++, name, email);
        customers.add(c);
        return c;
    }

    // ben rezervimin dhe ul nje vend nga fluturimi automatikisht
    static Reservation addReservation(Customer c, Flight f) {
        Reservation r = new Reservation(nextResId++, c, f);
        reservations.add(r);
        f.seats--;
        return r;
    }

    // KETU FILLON GJITHE APLIKACIONI BRO
    public static void main(String[] args) {
        flights.add(new Flight(1, "Paris, France",    "09:00 AM", "$450", 120));
        flights.add(new Flight(2, "London, UK",        "11:30 AM", "$380",  85));
        flights.add(new Flight(3, "New York, USA",     "02:15 PM", "$720", 200));
        flights.add(new Flight(4, "Dubai, UAE",        "06:00 PM", "$560", 150));
        flights.add(new Flight(5, "Tokyo, Japan",      "08:45 PM", "$890",  60));
        flights.add(new Flight(6, "Barcelona, Spain",  "03:30 PM", "$410",  95));
        flights.add(new Flight(7, "Sydney, Australia", "10:00 PM", "$980",  45));

        // SwingUtilities.invokeLater siguron qe GUI hapet ne thread-in e duhur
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

// ── Main menu ─────────────────────────────────────────────────────────────────

// MenuPanel - BorderLayout per strukture, GridLayout per butonat
// ActionListener pattern nga week10 Calculator: implements interface, getActionCommand()
class MenuPanel extends JPanel implements ActionListener {

    MenuPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(8, 20, 48));

        // titulli ne krye - NORTH ne BorderLayout
        JLabel title = new JLabel("Lucky 7 Flights", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 38));
        title.setForeground(new Color(212, 175, 55));
        title.setPreferredSize(new Dimension(900, 200));
        add(title, BorderLayout.NORTH);

        // butonat ne mes - GridLayout 3x1 si ne Calculator.java te week10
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

        // footer ne fund - SOUTH ne BorderLayout
        JLabel footer = new JLabel("Lucky 7 Flights  |  Programming II Project", SwingConstants.CENTER);
        footer.setFont(new Font("Arial", Font.PLAIN, 11));
        footer.setForeground(new Color(80, 110, 160));
        footer.setPreferredSize(new Dimension(900, 40));
        add(footer, BorderLayout.SOUTH);
    }

    // nje actionPerformed per te gjitha butonat - kontrollohet me getActionCommand()
    // e njejta strukture si ne Calculator.java: if/else if per cdo komande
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
