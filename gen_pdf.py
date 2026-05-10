from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib.units import cm
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle,
    HRFlowable, PageBreak, Preformatted, KeepTogether
)
from reportlab.lib.enums import TA_LEFT, TA_CENTER, TA_RIGHT
from reportlab.lib.colors import HexColor, white, black

# ── Colors ──────────────────────────────────────────────────────────────────
NAVY     = HexColor('#081430')
MID_NAVY = HexColor('#0F2560')
CODE_BG  = HexColor('#F0F2F5')
CODE_FG  = HexColor('#1A1A2E')
BODY_FG  = HexColor('#1C1C2E')
MUTED    = HexColor('#687080')
LINE_CLR = HexColor('#DDE2EE')
TBL_HDR  = HexColor('#1A3070')
TBL_ALT  = HexColor('#F5F7FC')
FAB_CLR  = HexColor('#1652AA')
DAN_CLR  = HexColor('#1A7A45')
FRE_CLR  = HexColor('#6B2FA0')
CONN_CLR = HexColor('#2C3E6A')
FAB_LIGHT = HexColor('#D6E4FF')
DAN_LIGHT = HexColor('#D1F0DC')
FRE_LIGHT = HexColor('#E8D5F5')

W, H = A4
M    = 2.0 * cm
CW   = W - 2 * M

OUT = r"C:\Users\Administrator\Documents\Programing Project\Lucky7Flights\DOCUMENTATION.pdf"
doc = SimpleDocTemplate(OUT, pagesize=A4,
    leftMargin=M, rightMargin=M, topMargin=M, bottomMargin=M)

# ── Styles ───────────────────────────────────────────────────────────────────
def ps(name, **kw):
    kw.setdefault('fontName', 'Helvetica')
    kw.setdefault('fontSize', 10)
    kw.setdefault('textColor', BODY_FG)
    kw.setdefault('leading',   15)
    return ParagraphStyle(name, **kw)

S_TITLE  = ps('title',  fontName='Helvetica-Bold', fontSize=30, textColor=NAVY,
               alignment=TA_CENTER, spaceAfter=6, leading=36)
S_STITLE = ps('stitle', fontSize=14, textColor=MUTED, alignment=TA_CENTER, spaceAfter=4)
S_CAP    = ps('cap',    fontSize=9,  textColor=MUTED, alignment=TA_CENTER, spaceAfter=22)
S_H2     = ps('h2', fontName='Helvetica-Bold', fontSize=13, textColor=MID_NAVY,
               spaceBefore=16, spaceAfter=6)
S_H3     = ps('h3', fontName='Helvetica-Bold', fontSize=11, textColor=NAVY,
               spaceBefore=10, spaceAfter=4)
S_BODY   = ps('body', leading=16, spaceAfter=6)
S_MUTED  = ps('muted', fontSize=9, textColor=MUTED, spaceAfter=4)
S_CODE   = ps('code', fontName='Courier', fontSize=8.5, textColor=CODE_FG, leading=13)
S_TH     = ps('th', fontName='Helvetica-Bold', fontSize=9.5, textColor=white, leading=12)
S_TD     = ps('td', fontSize=9.5, textColor=BODY_FG, leading=14)
S_BN     = ps('band_n', fontName='Helvetica-Bold', fontSize=21, textColor=white, leading=26)
S_BF     = ps('band_f', fontSize=10, textColor=HexColor('#AACCFF'),
               alignment=TA_RIGHT, leading=14)
S_CONN   = ps('connH', fontName='Helvetica-Bold', fontSize=18, textColor=white, leading=24)
S_SMALL  = ps('small', fontSize=8.5, textColor=MUTED, leading=12)
S_FAB_TD = ps('fab_td', fontSize=9.5, textColor=HexColor('#0D3A8A'), leading=14,
               fontName='Helvetica-Bold')
S_DAN_TD = ps('dan_td', fontSize=9.5, textColor=HexColor('#0E5430'), leading=14,
               fontName='Helvetica-Bold')
S_FRE_TD = ps('fre_td', fontSize=9.5, textColor=HexColor('#4A1A75'), leading=14,
               fontName='Helvetica-Bold')

# ── Helpers ───────────────────────────────────────────────────────────────────
def P(text, s=None):   return Paragraph(text, s or S_BODY)
def H2(t):             return Paragraph(t, S_H2)
def H3(t):             return Paragraph(t, S_H3)
def SP(h=0.3):         return Spacer(1, h * cm)
def HR():              return HRFlowable(width='100%', color=LINE_CLR,
                                          spaceAfter=6, spaceBefore=6, thickness=0.5)

def esc(s):
    return s.replace('&', '&amp;').replace('<', '&lt;').replace('>', '&gt;')

def CODE(text):
    pre = Preformatted(esc(text.strip()), S_CODE)
    t = Table([[pre]], colWidths=[CW])
    t.setStyle(TableStyle([
        ('BACKGROUND',    (0,0),(0,0), CODE_BG),
        ('TOPPADDING',    (0,0),(0,0), 10),
        ('BOTTOMPADDING', (0,0),(0,0), 10),
        ('LEFTPADDING',   (0,0),(0,0), 14),
        ('RIGHTPADDING',  (0,0),(0,0), 14),
        ('BOX', (0,0),(0,0), 0.5, HexColor('#C8CEDC')),
    ]))
    return t

def SECTION(name, file_label, color):
    t = Table(
        [[Paragraph(name, S_BN), Paragraph(file_label, S_BF)]],
        colWidths=[CW * 0.58, CW * 0.42]
    )
    t.setStyle(TableStyle([
        ('BACKGROUND',    (0,0),(-1,-1), color),
        ('TOPPADDING',    (0,0),(-1,-1), 15),
        ('BOTTOMPADDING', (0,0),(-1,-1), 15),
        ('LEFTPADDING',   (0,0),(0,0),   18),
        ('RIGHTPADDING',  (-1,0),(-1,0), 14),
        ('VALIGN',        (0,0),(-1,-1), 'MIDDLE'),
    ]))
    return t

def HDR_TABLE(headers, rows, col_widths=None, row_colors=None):
    cw = col_widths or [CW / len(headers)] * len(headers)
    hdr = [Paragraph(h, S_TH) for h in headers]
    data = []
    for i, row in enumerate(rows):
        styles = row_colors[i] if row_colors else [S_TD] * len(row)
        data.append([Paragraph(str(c), s) for c, s in zip(row, styles)])
    t = Table([hdr] + data, colWidths=cw)
    bg_colors = []
    if row_colors:
        cell_bgs = [FAB_LIGHT, FAB_LIGHT, FAB_LIGHT, FAB_LIGHT, FAB_LIGHT,
                    DAN_LIGHT, FRE_LIGHT]
    t.setStyle(TableStyle([
        ('BACKGROUND',     (0,0),(-1,0),  TBL_HDR),
        ('ROWBACKGROUNDS', (0,1),(-1,-1), [white, TBL_ALT]),
        ('GRID',           (0,0),(-1,-1), 0.4, LINE_CLR),
        ('TOPPADDING',     (0,0),(-1,-1), 7),
        ('BOTTOMPADDING',  (0,0),(-1,-1), 7),
        ('LEFTPADDING',    (0,0),(-1,-1), 10),
        ('RIGHTPADDING',   (0,0),(-1,-1), 10),
        ('VALIGN',         (0,0),(-1,-1), 'TOP'),
    ]))
    return t

def CLASS_TABLE(rows):
    """Colour-coded class ownership table."""
    cw = [CW*0.18, CW*0.14, CW*0.32, CW*0.36]
    hdr = [Paragraph(h, S_TH) for h in
           ["Class", "Owner", "In root Main.java", "In subfolder file"]]
    data = []
    row_bgs = []
    for cls, owner, desc, subfolder, bg, txt_s in rows:
        data.append([
            Paragraph(cls,       txt_s),
            Paragraph(owner,     txt_s),
            Paragraph(desc,      S_TD),
            Paragraph(subfolder, S_SMALL),
        ])
        row_bgs.append(bg)
    t = Table([hdr] + data, colWidths=cw)
    cmds = [
        ('BACKGROUND', (0,0),(-1,0),  TBL_HDR),
        ('GRID',       (0,0),(-1,-1), 0.4, LINE_CLR),
        ('TOPPADDING', (0,0),(-1,-1), 7),
        ('BOTTOMPADDING',(0,0),(-1,-1), 7),
        ('LEFTPADDING', (0,0),(-1,-1), 10),
        ('RIGHTPADDING',(0,0),(-1,-1), 10),
        ('VALIGN',     (0,0),(-1,-1), 'TOP'),
    ]
    for i, bg in enumerate(row_bgs):
        cmds.append(('BACKGROUND', (0, i+1), (-1, i+1), bg))
    t.setStyle(TableStyle(cmds))
    return t

# ── Story ─────────────────────────────────────────────────────────────────────
story = []

# ──────────────────────────────── COVER ──────────────────────────────────────
story += [
    SP(3),
    P("Lucky 7 Flights", S_TITLE),
    P("Project Documentation", S_STITLE),
    P("Programming II  —  Team Project", S_CAP),
    HR(),
    SP(0.4),
    P("This document is written in each team member's own words. "
      "Every section is explained by the person who built that part.", S_MUTED),
    SP(0.8),
]

# Team table
story.append(HDR_TABLE(
    headers=["Member", "File", "Responsibility"],
    rows=[
        ["Fabio",   "Fabio/Main.java",                "Data classes, app core, main menu"],
        ["Daniele", "Daniele/FlightsPanel.java",       "Flights table screen"],
        ["Frenci",  "Frenci/BookingPanel.java",        "Booking and customer screen"],
    ],
    col_widths=[CW*0.14, CW*0.37, CW*0.49]
))

story += [SP(0.8), H2("Project File Structure")]

story.append(P(
    "The project has <b>two layers of files</b>. The three subfolder files are each "
    "student's individual contribution. The root <b>Main.java</b> is the combined, "
    "single-file version of all three — this is the file that <b>run.bat compiles and runs</b>. "
    "Every class that exists in a subfolder also lives in the root file:"
))

story.append(CODE(
"""Lucky7Flights/
|
|-- Main.java              <-- COMPILED FILE (all 7 classes together)
|                              run.bat: javac Main.java && java Main
|
|-- Fabio/
|   |-- Main.java          <-- Fabio's part:  Flight, Customer, Reservation,
|                                              Main, MenuPanel
|
|-- Daniele/
|   |-- FlightsPanel.java  <-- Daniele's part: FlightsPanel
|
|-- Frenci/
    |-- BookingPanel.java  <-- Frenci's part:  BookingPanel"""
))

story += [SP(0.4)]

story.append(P("<b>Class ownership — every class in root Main.java and its author:</b>"))

story.append(CLASS_TABLE([
    # cls,           owner,     desc in root file,          subfolder path,               bg,        style
    ("Flight",      "Fabio",   "Flight data class",         "Fabio/Main.java",            FAB_LIGHT, S_FAB_TD),
    ("Customer",    "Fabio",   "Customer data class",       "Fabio/Main.java",            FAB_LIGHT, S_FAB_TD),
    ("Reservation", "Fabio",   "Reservation data class",    "Fabio/Main.java",            FAB_LIGHT, S_FAB_TD),
    ("Main",        "Fabio",   "Data storage + navigation", "Fabio/Main.java",            FAB_LIGHT, S_FAB_TD),
    ("MenuPanel",   "Fabio",   "Main menu screen",          "Fabio/Main.java",            FAB_LIGHT, S_FAB_TD),
    ("FlightsPanel","Daniele", "Flights table screen",      "Daniele/FlightsPanel.java",  DAN_LIGHT, S_DAN_TD),
    ("BookingPanel","Frenci",  "Booking + customer screen", "Frenci/BookingPanel.java",   FRE_LIGHT, S_FRE_TD),
]))

# ─────────────────────────────── FABIO ───────────────────────────────────────
story += [PageBreak(), SECTION("Fabio", "Fabio/Main.java  +  root Main.java (lines 1–186)", FAB_CLR), SP(0.5)]

story.append(P(
    "My job was to build the foundation the whole application runs on. "
    "I wrote three things: the <b>data classes</b> (Flight, Customer, Reservation), "
    "the <b>Main class</b> — where the app starts, where all data lives, and "
    "navigation between screens — and the <b>MenuPanel</b>, the first screen the user sees. "
    "All of this lives in my subfolder file <b>Fabio/Main.java</b>, and the same code "
    "is also at the top of the root <b>Main.java</b> that run.bat compiles."
))

story += [H2("Part 1 — The Data Classes")]
story.append(P(
    "Before any screen could be built, we needed to agree on what a flight, a customer, "
    "and a reservation actually look like in code. I wrote these as simple classes — "
    "the same way we learned in <b>Week 4</b> with BankAccount and Aircraft."
))

story += [H3("Flight")]
story.append(P(
    "A Flight stores everything about one flight: where it goes, when it leaves, "
    "what it costs, and how many seats are left. The <b>seats</b> field is the important "
    "one — it decreases by one every time someone books."
))
story.append(CODE(
"""class Flight {
    int id, seats;
    String destination, departureTime, price;

    Flight(int id, String destination, String departureTime, String price, int seats) {
        this.id            = id;
        this.destination   = destination;
        this.departureTime = departureTime;
        this.price         = price;
        this.seats         = seats;
    }
}"""
))
story.append(P(
    "I also added a <b>toString()</b> method. Both Daniele's table and Frenci's "
    "dropdown use this automatically to display each flight as text:"
))
story.append(CODE(
"""@Override
public String toString() {
    return id + ". " + destination + "  |  " + departureTime
         + "  |  " + price + "  (" + seats + " seats)";
}"""
))

story += [H3("Customer")]
story.append(P(
    "A customer has an id, a name, and an email. "
    "The toString() makes it show up in Frenci's dropdown as \"#1 Fabio\":"
))
story.append(CODE(
"""class Customer {
    int id;
    String name, email;

    Customer(int id, String name, String email) {
        this.id = id;   this.name = name;   this.email = email;
    }

    @Override
    public String toString() { return "#" + id + " " + name; }
}"""
))

story += [H3("Reservation")]
story.append(P(
    "A reservation is just a link between a customer and a flight — "
    "it holds a reference to both objects."
))
story.append(CODE(
"""class Reservation {
    int id;
    Customer customer;
    Flight   flight;

    Reservation(int id, Customer customer, Flight flight) {
        this.id = id;   this.customer = customer;   this.flight = flight;
    }
}"""
))

story += [H2("Part 2 — The Main Class")]
story.append(P(
    "The Main class does three jobs: it <b>stores all the data</b>, it "
    "<b>provides methods for other panels to use</b>, and it <b>starts the application</b>. "
    "It is the public class, so it also gives the file its name."
))

story += [H3("Data storage")]
story.append(P("These three ArrayLists are from <b>Week 5</b>. Everything lives here:"))
story.append(CODE(
"""static ArrayList<Flight>      flights      = new ArrayList<>();
static ArrayList<Customer>    customers    = new ArrayList<>();
static ArrayList<Reservation> reservations = new ArrayList<>();"""
))

story += [H3("Navigation")]
story.append(P(
    "Instead of opening new windows, we swap the content of the same frame. "
    "Daniele and Frenci both call <b>Main.show(...)</b> to navigate:"
))
story.append(CODE(
"""static void show(JPanel panel) {
    frame.setContentPane(panel);
    frame.revalidate();
    frame.repaint();
}"""
))

story += [H3("Adding data")]
story.append(P(
    "Frenci calls both of these from BookingPanel. "
    "addReservation() automatically decreases the seat count:"
))
story.append(CODE(
"""static Customer addCustomer(String name, String email) {
    Customer c = new Customer(nextCustId++, name, email);
    customers.add(c);
    return c;
}

static Reservation addReservation(Customer c, Flight f) {
    Reservation r = new Reservation(nextResId++, c, f);
    reservations.add(r);
    f.seats--;
    return r;
}"""
))

story += [H2("Part 3 — MenuPanel")]
story.append(P(
    "The first screen. I used <b>BorderLayout</b> (Week 8) for the overall structure "
    "and <b>GridLayout</b> (Week 10 Calculator) for the three buttons:"
))
story.append(CODE(
"""+------------------------------------------+
|   NORTH  -  Title label (gold text)      |
+------------------------------------------+
|                                          |
|   CENTER  -  GridLayout (3 rows x 1)    |
|     [ View Flights              ]        |
|     [ Book / Add Customer       ]        |
|     [ Exit                      ]        |
|                                          |
+------------------------------------------+
|   SOUTH  -  Footer label                 |
+------------------------------------------+"""
))
story += [H3("The ActionListener pattern")]
story.append(P(
    "I used <b>implements ActionListener</b> from <b>Week 10 (Calculator.java)</b>. "
    "The panel itself is the listener. All button clicks go to one single "
    "actionPerformed method, and I use <b>getActionCommand()</b> to check which "
    "button was pressed — the same if/else if chain as the Calculator:"
))
story.append(CODE(
"""class MenuPanel extends JPanel implements ActionListener {

    MenuPanel() {
        viewBtn.addActionListener(this);   // 'this' = the panel itself
        bookBtn.addActionListener(this);
        exitBtn.addActionListener(this);
    }

    public void actionPerformed(ActionEvent ae) {
        if (ae.getActionCommand().equals("View Flights")) {
            Main.show(new FlightsPanel());
        } else if (ae.getActionCommand().equals("Book / Add Customer")) {
            Main.show(new BookingPanel());
        } else if (ae.getActionCommand().equals("Exit")) {
            System.exit(0);
        }
    }
}"""
))

# ─────────────────────────────── DANIELE ─────────────────────────────────────
story += [PageBreak(),
          SECTION("Daniele", "Daniele/FlightsPanel.java  +  root Main.java (FlightsPanel class)", DAN_CLR),
          SP(0.5)]

story.append(P(
    "My job was to build the screen that shows all available flights. "
    "The user can't edit anything here — it's read-only. "
    "My code lives in <b>Daniele/FlightsPanel.java</b>. "
    "The same FlightsPanel class is also inside the root <b>Main.java</b> "
    "so that run.bat can compile everything in one shot."
))

story += [H2("Layout")]
story.append(P("I used <b>BorderLayout</b> exactly as we learned in <b>Week 8</b>:"))
story.append(CODE(
"""+------------------------------------------+
|   NORTH  -  "Available Flights" bar      |
+------------------------------------------+
|                                          |
|   CENTER  -  JTable wrapped in           |
|              JScrollPane                 |
|                                          |
+------------------------------------------+
|   SOUTH  -  "Back to Menu" button        |
+------------------------------------------+"""
))

story += [H2("The Header")]
story.append(P(
    "<b>setOpaque(true)</b> is needed because JLabel is transparent by default — "
    "without it the background colour would not show. "
    "BorderFactory.createEmptyBorder adds left padding:"
))
story.append(CODE(
"""JLabel title = new JLabel("  Available Flights");
title.setFont(new Font("Arial", Font.BOLD, 20));
title.setForeground(new Color(212, 175, 55));   // gold text
title.setBackground(new Color(12, 28, 65));      // darker blue bar
title.setOpaque(true);
title.setPreferredSize(new Dimension(0, 60));
title.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
add(title, BorderLayout.NORTH);"""
))

story += [H2("Building the Table")]
story.append(P(
    "JTable needs its data as a 2D array (Object[][]). "
    "I loop through Fabio's ArrayList and fill it row by row:"
))
story.append(CODE(
"""String[] columns = { "#", "Destination", "Departure Time", "Price", "Seats Left" };
Object[][] rows = new Object[Main.flights.size()][5];

for (int i = 0; i < Main.flights.size(); i++) {
    Flight f = Main.flights.get(i);
    rows[i] = new Object[]{ f.id, f.destination, f.departureTime, f.price, f.seats };
}"""
))
story.append(P(
    "I override <b>isCellEditable</b> so the user can't click a cell and change the data:"
))
story.append(CODE(
"""DefaultTableModel model = new DefaultTableModel(rows, columns) {
    @Override
    public boolean isCellEditable(int r, int c) { return false; }
};
JTable table = new JTable(model);"""
))

story += [H2("Styling the Table")]
story.append(CODE(
"""table.setBackground(new Color(14, 30, 62));
table.setForeground(Color.WHITE);
table.setGridColor(new Color(32, 62, 115));
table.setSelectionBackground(new Color(28, 88, 178));
table.setRowHeight(38);

JTableHeader header = table.getTableHeader();
header.setBackground(new Color(18, 48, 100));
header.setForeground(new Color(212, 175, 55));   // gold column titles"""
))

story += [H2("The Scroll Pane")]
story.append(P(
    "I wrapped the table in a JScrollPane. "
    "If there were 100 flights, the table would overflow without it:"
))
story.append(CODE(
"""JScrollPane scroll = new JScrollPane(table);
scroll.setBorder(BorderFactory.createEmptyBorder(15, 20, 0, 20));
scroll.getViewport().setBackground(new Color(14, 30, 62));
add(scroll, BorderLayout.CENTER);"""
))

story += [H2("The ActionListener")]
story.append(P(
    "Same pattern as Fabio used in MenuPanel — <b>implements ActionListener</b>, "
    "all clicks go to actionPerformed, routed with getActionCommand(). "
    "I only have one button so there is only one if:"
))
story.append(CODE(
"""public class FlightsPanel extends JPanel implements ActionListener {

    public void actionPerformed(ActionEvent ae) {
        if (ae.getActionCommand().equals("Back to Menu")) {
            Main.show(new MenuPanel());
        }
    }
}"""
))

# ──────────────────────────────── FRENCI ─────────────────────────────────────
story += [PageBreak(),
          SECTION("Frenci", "Frenci/BookingPanel.java  +  root Main.java (BookingPanel class)", FRE_CLR),
          SP(0.5)]

story.append(P(
    "My part is the most interactive screen in the app. It does two things: "
    "<b>add a new customer</b> and <b>make a reservation</b>. "
    "My code lives in <b>Frenci/BookingPanel.java</b>. "
    "The same BookingPanel class is also inside the root <b>Main.java</b> "
    "so everything compiles together."
))

story += [H2("Layout")]
story.append(P(
    "I used <b>BorderLayout</b> for the overall panel and <b>GridLayout</b> for the form. "
    "The GridLayout approach is taken directly from <b>Week 8 (Week8.java)</b> — "
    "labels in the left column, fields in the right. I used 9 rows:"
))
story.append(CODE(
"""+--------------------------------------------------+
|   NORTH  -  "Book a Flight" header bar           |
+--------------------------------------------------+
|   CENTER  -  GridLayout (9 rows x 2 columns)     |
|                                                  |
|   ADD CUSTOMER              |                    |
|   Full Name:                | [                ]|
|   Email Address:            | [                ]|
|   [ Save Customer ]         |                    |
|   (spacer row)              |                    |
|   MAKE RESERVATION          |                    |
|   Select Customer:          | [ dropdown      v]|
|   Select Flight:            | [ dropdown      v]|
|   [ Confirm Booking ]       |                    |
|                                                  |
+--------------------------------------------------+
|   SOUTH  -  status message  +  Back button       |
+--------------------------------------------------+"""
))

story += [H2("The Fields")]
story.append(P(
    "I declared the input fields as <b>instance variables outside the constructor</b>. "
    "This is the same technique from <b>Week 8 (Counter.java)</b> where countsTxt was "
    "a field so actionPerformed could access it. If declared inside the constructor, "
    "actionPerformed wouldn't be able to read them:"
))
story.append(CODE(
"""JTextField nameField  = new JTextField();
JTextField emailField = new JTextField();
JComboBox<Customer> customerCombo = new JComboBox<>();
JComboBox<Flight>   flightCombo   = new JComboBox<>();
JLabel statusLabel = new JLabel(" ", SwingConstants.CENTER);"""
))

story += [H2("Building the Form")]
story.append(P(
    "Same GridLayout pattern as Week 8 — label left, field right. "
    "The (10, 8) values are the horizontal and vertical gaps. "
    "For rows where the right cell is empty, I add a blank JLabel to keep the grid correct:"
))
story.append(CODE(
"""JPanel formPanel = new JPanel();
GridLayout gl = new GridLayout(9, 2, 10, 8);
formPanel.setLayout(gl);
formPanel.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));

formPanel.add(nameL);
formPanel.add(nameField);      // left = label, right = field

formPanel.add(saveBtn);
formPanel.add(new JLabel(""));  // blank filler to keep the grid correct"""
))

story += [H2("The ActionListener")]
story.append(P(
    "<b>implements ActionListener</b> from <b>Week 10 Calculator.java</b>. "
    "All three buttons register this as their listener. I split the logic into "
    "private methods to keep actionPerformed clean:"
))
story.append(CODE(
"""public void actionPerformed(ActionEvent ae) {
    if (ae.getActionCommand().equals("Save Customer")) {
        saveCustomer();
    } else if (ae.getActionCommand().equals("Confirm Booking")) {
        makeReservation();
    } else if (ae.getActionCommand().equals("Back to Menu")) {
        Main.show(new MenuPanel());
    }
}"""
))

story += [H2("Saving a Customer")]
story.append(P(
    "<b>.trim()</b> removes accidental spaces. Validation checks that nothing is blank "
    "and that the email has an @. After saving, refreshCombos() updates the dropdown:"
))
story.append(CODE(
"""private void saveCustomer() {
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
}"""
))

story += [H2("Making a Reservation")]
story.append(P(
    "Three guards before any booking goes through — no customer, no flight, "
    "or no seats left all return early with an error:"
))
story.append(CODE(
"""private void makeReservation() {
    Customer c = (Customer) customerCombo.getSelectedItem();
    Flight   f = (Flight)   flightCombo.getSelectedItem();

    if (c == null)    { showStatus("No customers yet - add one first.", false); return; }
    if (f == null)    { showStatus("Please select a flight.", false); return; }
    if (f.seats <= 0) { showStatus("This flight is fully booked.", false); return; }

    Reservation r = Main.addReservation(c, f);   // Fabio's method
    showStatus("Booking confirmed!  Reservation #" + r.id, true);
    refreshCombos();
}"""
))

story += [H2("The Status Message")]
story.append(P("Green = success, red = error. Every action calls this so the user always gets feedback:"))
story.append(CODE(
"""private void showStatus(String msg, boolean ok) {
    statusLabel.setForeground(ok ? new Color(72, 199, 116)
                                 : new Color(220, 72, 72));
    statusLabel.setText(msg);
}"""
))

# ───────────────────────── HOW IT CONNECTS ───────────────────────────────────
story += [PageBreak()]

conn_hdr = Table(
    [[Paragraph("How the Three Parts Connect", S_CONN)]],
    colWidths=[CW]
)
conn_hdr.setStyle(TableStyle([
    ('BACKGROUND',    (0,0),(0,0), CONN_CLR),
    ('TOPPADDING',    (0,0),(0,0), 15),
    ('BOTTOMPADDING', (0,0),(0,0), 15),
    ('LEFTPADDING',   (0,0),(0,0), 18),
]))
story.append(conn_hdr)
story.append(SP(0.5))

story.append(P(
    "All seven classes live together in the root <b>Main.java</b> that gets compiled. "
    "The subfolder files are each student's individual copy. "
    "At runtime, the classes talk to each other through the static fields and methods "
    "in Main:"
))

story.append(CODE(
"""
      +----------------------------------------------+
      |              Main  (Fabio)                    |
      |                                               |
      |  flights      [ ][ ][ ][ ][ ][ ][ ]          |
      |  customers    [ ][ ][ ] ...                   |
      |  reservations [ ][ ] ...                      |
      |                                               |
      |  show()             swaps the screen          |
      |  addCustomer()      called by Frenci          |
      |  addReservation()   called by Frenci          |
      +--------------------+-------------------------+
                           |  Main.show(...)
      +--------------------V-------------------------+
      |             MenuPanel  (Fabio)               |
      |   [ View Flights         ]                   |
      |   [ Book / Add Customer  ]                   |
      |   [ Exit                 ]                   |
      +-----------+------------------+---------------+
                  |                  |
   Main.show(FlightsPanel)  Main.show(BookingPanel)
                  |                  |
    +-------------V------+   +-------V------------------+
    |   FlightsPanel     |   |   BookingPanel (Frenci)  |
    |     (Daniele)      |   |                          |
    |  reads:            |   |  nameField  emailField   |
    |  Main.flights      |   |  customerCombo           |
    |  shows all 7       |   |  flightCombo             |
    |  flights in a      |   |  calls:                  |
    |  JTable            |   |  Main.addCustomer()      |
    +--------------------+   |  Main.addReservation()   |
                             +--------------------------+
"""
))

story += [SP(0.4), H2("Key Design Decisions")]

story.append(HDR_TABLE(
    headers=["Decision", "Why"],
    rows=[
        ["Root Main.java combines all classes",
         "run.bat compiles a single file — Java allows multiple classes in one file as long as only one is public"],
        ["All data lives in Main as static fields",
         "Any panel can read or write it without passing objects around"],
        ["Navigation uses Main.show(panel)",
         "One frame, swappable content — no new windows opening"],
        ["Each panel implements ActionListener",
         "Learned in Week 10 — one clean method instead of a new class per button"],
        ["GridLayout for forms",
         "Learned in Week 8 — automatically lines labels and fields in two columns"],
        ["Fields declared outside the constructor",
         "actionPerformed can read them — same technique as Counter.java (Week 8)"],
        ["toString() on Flight and Customer",
         "JTable and JComboBox call this automatically to display items as text"],
    ],
    col_widths=[CW * 0.42, CW * 0.58]
))

story += [
    SP(1.0), HR(),
    P("Lucky 7 Flights  —  Programming II Project",
      ps('foot', fontSize=9, textColor=MUTED, alignment=TA_CENTER))
]

doc.build(story)
print("Done:", OUT)
