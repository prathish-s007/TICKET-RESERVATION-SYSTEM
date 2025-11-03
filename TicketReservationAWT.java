import java.awt.*;
import java.awt.event.*;

/**
 * Simple Ticket Reservation System - Java AWT Frontend
 * Single-file example using pure AWT (no Swing).
 *
 * Features:
 * - Visual seat grid (40 seats by default)
 * - Select seats, Book selected seats, Cancel selected booked seats
 * - Shows booking summary and status
 *
 * Compile: javac TicketReservationAWT.java
 * Run:     java TicketReservationAWT
 *
 * Note: AWT requires a graphical environment (won't run on headless servers).
 */
public class TicketReservationAWT extends Frame implements ActionListener {
    private static final int ROWS = 5;
    private static final int COLS = 8; // ROWS * COLS = total seats
    private static final int TOTAL_SEATS = ROWS * COLS;

    private Button[] seatButtons = new Button[TOTAL_SEATS];
    private boolean[] booked = new boolean[TOTAL_SEATS];
    private boolean[] selected = new boolean[TOTAL_SEATS];

    // Controls
    private TextField tfName, tfPhone;
    private Button btnBook, btnCancelBooking, btnReset;
    private Label lblStatus;

    public TicketReservationAWT() {
        super("Ticket Reservation System (AWT)");
        setSize(900, 600);
        setLayout(new BorderLayout(10, 10));

        // Title
        Label title = new Label("Ticket Reservation System", Label.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        // Seat grid
        Panel seatsPanel = new Panel(new GridLayout(ROWS, COLS, 6, 6));
        for (int i = 0; i < TOTAL_SEATS; i++) {
            final int idx = i;
            seatButtons[i] = new Button("Seat " + (i + 1));
            seatButtons[i].setBackground(Color.LIGHT_GRAY);
            seatButtons[i].addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    toggleSelect(idx);
                }
            });
            seatsPanel.add(seatButtons[i]);
        }
        Panel centerWrap = new Panel(new BorderLayout());
        centerWrap.add(new Label("\nClick seats to select/unselect. Red = booked, Yellow = selected."), BorderLayout.NORTH);
        centerWrap.add(seatsPanel, BorderLayout.CENTER);
        add(centerWrap, BorderLayout.CENTER);

        // Controls
        Panel controls = new Panel(new GridLayout(2, 1, 6, 6));

        Panel inputRow = new Panel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        inputRow.add(new Label("Name:"));
        tfName = new TextField(18);
        inputRow.add(tfName);
        inputRow.add(new Label("Phone:"));
        tfPhone = new TextField(12);
        inputRow.add(tfPhone);

        btnBook = new Button("Book Selected");
        btnBook.addActionListener(this);
        inputRow.add(btnBook);

        btnCancelBooking = new Button("Cancel Selected Booking");
        btnCancelBooking.addActionListener(this);
        inputRow.add(btnCancelBooking);

        btnReset = new Button("Reset All (Admin)");
        btnReset.addActionListener(this);
        inputRow.add(btnReset);

        controls.add(inputRow);

        Panel statusRow = new Panel(new BorderLayout());
        lblStatus = new Label("Welcome! Select seats and click 'Book Selected'.", Label.LEFT);
        statusRow.add(lblStatus, BorderLayout.CENTER);

        // Summary button on right
        Button btnSummary = new Button("Show Summary");
        btnSummary.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showSummary();
            }
        });
        statusRow.add(btnSummary, BorderLayout.EAST);

        controls.add(statusRow);

        add(controls, BorderLayout.SOUTH);

        // Window close
        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent we) {
                dispose();
                System.exit(0);
            }
        });

        setVisible(true);
    }

    private void toggleSelect(int idx) {
        if (booked[idx]) {
            // If already booked, selecting will mark for cancellation (flip selected)
            selected[idx] = !selected[idx];
            updateButtonAppearance(idx);
            lblStatus.setText("Seat " + (idx + 1) + " is booked. Select and click 'Cancel Selected Booking' to free it.");
            return;
        }
        // For available seat, toggle selection
        selected[idx] = !selected[idx];
        updateButtonAppearance(idx);
        lblStatus.setText((selected[idx] ? "Selected " : "Unselected ") + "Seat " + (idx + 1));
    }

    private void updateButtonAppearance(int idx) {
        if (booked[idx]) {
            seatButtons[idx].setBackground(Color.RED);
        } else if (selected[idx]) {
            seatButtons[idx].setBackground(Color.YELLOW);
        } else {
            seatButtons[idx].setBackground(Color.LIGHT_GRAY);
        }
    }

    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == btnBook) {
            performBooking();
        } else if (src == btnCancelBooking) {
            performCancellation();
        } else if (src == btnReset) {
            resetAll();
        }
    }

    private void performBooking() {
        String name = tfName.getText().trim();
        String phone = tfPhone.getText().trim();
        int count = 0;
        for (boolean s : selected) if (s) count++;

        if (count == 0) {
            lblStatus.setText("No seats selected to book.");
            return;
        }
        if (name.isEmpty() || phone.isEmpty()) {
            lblStatus.setText("Please enter Name and Phone before booking.");
            return;
        }

        // Book all selected available seats
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < TOTAL_SEATS; i++) {
            if (selected[i] && !booked[i]) {
                booked[i] = true;
                selected[i] = false; // clear selection
                updateButtonAppearance(i);
                sb.append((i + 1)).append(",");
            }
        }
        if (sb.length() > 0) {
            sb.setLength(sb.length() - 1); // remove trailing comma
            lblStatus.setText("Booked seats: " + sb.toString() + " for " + name + " (" + phone + ")");
        } else {
            lblStatus.setText("Selected seats are already booked or none available.");
        }
    }

    private void performCancellation() {
        int cancelled = 0;
        for (int i = 0; i < TOTAL_SEATS; i++) {
            if (selected[i] && booked[i]) {
                booked[i] = false;
                selected[i] = false;
                updateButtonAppearance(i);
                cancelled++;
            }
        }
        if (cancelled > 0) {
            lblStatus.setText("Cancelled " + cancelled + " booking(s).");
        } else {
            lblStatus.setText("No booked seats selected to cancel. Select red seats first.");
        }
    }

    private void resetAll() {
        for (int i = 0; i < TOTAL_SEATS; i++) {
            booked[i] = false;
            selected[i] = false;
            updateButtonAppearance(i);
        }
        tfName.setText("");
        tfPhone.setText("");
        lblStatus.setText("All bookings reset.");
    }

    private void showSummary() {
        int bookedCount = 0;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < TOTAL_SEATS; i++) {
            if (booked[i]) {
                bookedCount++;
                sb.append(i + 1).append(",");
            }
        }
        String seats = (sb.length() > 0) ? sb.substring(0, sb.length() - 1) : "None";
        // Popup dialog (simple AWT Dialog)
        Dialog d = new Dialog(this, "Booking Summary", true);
        d.setLayout(new BorderLayout(6, 6));
        Label l = new Label("Booked: " + bookedCount + " / " + TOTAL_SEATS + "    Seats: " + seats);
        d.add(l, BorderLayout.CENTER);
        Button ok = new Button("OK");
        ok.addActionListener(new ActionListener() { public void actionPerformed(ActionEvent e) { d.dispose(); } });
        Panel p = new Panel();
        p.add(ok);
        d.add(p, BorderLayout.SOUTH);
        d.setSize(400, 120);
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }

    public static void main(String[] args) {
        new TicketReservationAWT();
    }
}
