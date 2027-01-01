import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;

/**
 * MediCore — Hospital & Clinical Operations Suite
 * Java Swing desktop application. Demonstration data is stored in memory.
 */
public class Main {
    private static final Color BG = new Color(11, 19, 32);
    private static final Color SIDEBAR = new Color(15, 27, 43);
    private static final Color PANEL = new Color(21, 35, 53);
    private static final Color PANEL_ALT = new Color(26, 43, 63);
    private static final Color BORDER_COL = new Color(40, 59, 78);
    private static final Color TEAL = new Color(42, 211, 190);
    private static final Color BLUE = new Color(83, 151, 255);
    private static final Color PURPLE = new Color(174, 139, 255);
    private static final Color TEXT = new Color(232, 241, 249);
    private static final Color MUTED = new Color(139, 159, 180);
    private static final Color RED = new Color(255, 103, 117);
    private static final Color AMBER = new Color(255, 190, 92);

    private final JFrame frame = new JFrame("MediCore | Hospital & Clinical Operations Suite");
    private final CardLayout pages = new CardLayout();
    private final JPanel content = new JPanel(pages);
    private final List<Patient> patients = new CopyOnWriteArrayList<>();
    private final Map<String, Medicine> inventory = new LinkedHashMap<>();
    private final List<Bill> bills = new ArrayList<>();
    private final List<Doctor> doctors = new ArrayList<>();
    private final PriorityQueue<Patient> triage = new PriorityQueue<>(
        Comparator.comparingInt((Patient p) -> p.severity).thenComparingLong(p -> p.arrival)
    );
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private int patientSequence = 105;
    private int billSequence = 3004;
    private int treatedCount = 0;
    private JLabel clockLabel;
    private JLabel statusLabel;
    private JLabel topTitleLabel;
    private javax.swing.Timer clockTimer;
    private javax.swing.Timer pulseTimer;
    private float pulse = 0f;

    static class Patient {
        String id, name, department, status;
        int severity;
        long arrival;
        Patient(String id, String name, String department, int severity) {
            this.id = id;
            this.name = name;
            this.department = department;
            this.severity = severity;
            this.arrival = System.nanoTime();
            this.status = "Waiting";
        }
        String priority() { return severity == 1 ? "CRITICAL" : severity == 2 ? "URGENT" : "ROUTINE"; }
    }

    static class Medicine {
        String id, name, category;
        int stock, expiryDays;
        double price;
        Medicine(String id, String name, String category, int stock, double price, int expiryDays) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.stock = stock;
            this.price = price;
            this.expiryDays = expiryDays;
        }
    }

    static class Bill {
        String id, patient, department;
        double amount;
        LocalDate date = LocalDate.now();
        Bill(String id, String patient, String department, double amount) {
            this.id = id;
            this.patient = patient;
            this.department = department;
            this.amount = amount;
        }
    }

    static class Doctor {
        String name, department, state = "Available";
        Doctor(String name, String department) {
            this.name = name;
            this.department = department;
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}
        SwingUtilities.invokeLater(Main::new);
    }

    Main() {
        seed();
        buildShell();
        showPage("Dashboard");
        startTimers();
    }

    private void seed() {
        doctors.add(new Doctor("Dr. Sharma", "Emergency"));
        doctors.add(new Doctor("Dr. Rao", "Cardiology"));
        doctors.add(new Doctor("Dr. Mehta", "General Medicine"));
        addPatientSeed("P101", "Aarav Kulkarni", "Cardiology", 2, "Treated");
        addPatientSeed("P102", "Meera Joshi", "Emergency", 1, "Treated");
        addPatientSeed("P103", "Rohan Desai", "Orthopedics", 3, "Waiting");
        addPatientSeed("P104", "Isha Patil", "General Medicine", 2, "Waiting");
        inventory.put("MED101", new Medicine("MED101", "Adrenaline Injection", "Emergency", 5, 180, 45));
        inventory.put("MED102", new Medicine("MED102", "Paracetamol 500mg", "Analgesic", 50, 15, 180));
        inventory.put("MED103", new Medicine("MED103", "Insulin Glargine", "Diabetes", 18, 650, 12));
        inventory.put("MED104", new Medicine("MED104", "Atropine Sulfate", "Emergency", 4, 120, 15));
        inventory.put("MED105", new Medicine("MED105", "Amoxicillin 250mg", "Antibiotic", 35, 45, 90));
        bills.add(new Bill("B3001", "Aarav Kulkarni", "Cardiology", 4850));
        bills.add(new Bill("B3002", "Meera Joshi", "Emergency", 7200));
        bills.add(new Bill("B3003", "Rohan Desai", "Orthopedics", 3150));
        triage.addAll(patients.stream().filter(p -> p.status.equals("Waiting")).collect(Collectors.toList()));
        treatedCount = 2;
    }

    private void addPatientSeed(String id, String name, String dept, int sev, String state) {
        Patient p = new Patient(id, name, dept, sev);
        p.status = state;
        patients.add(p);
    }

    private double revenue() {
        return bills.stream().mapToDouble(b -> b.amount).sum();
    }

    private void showPage(String name) {
        pages.show(content, name);
        if (topTitleLabel != null) {
            topTitleLabel.setText(name.equals("Dashboard") ? "Hospital overview" : name);
        }
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(name);
            entry.getValue().setForeground(active ? TEAL : MUTED);
            entry.getValue().setBackground(active ? new Color(24, 54, 66) : SIDEBAR);
        }
    }

    private void rebuildPages() {
        content.removeAll();
        content.add(buildDashboard(), "Dashboard");
        content.add(buildEmergencyPage(), "Emergency");
        content.add(buildPharmacyPage(), "Pharmacy");
        content.add(buildBillingPage(), "Billing");
        content.add(buildDoctorsPage(), "Doctors");
        content.revalidate();
        content.repaint();
    }

    private void buildShell() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(1120, 720));
        frame.setSize(1440, 900);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(BG);
        frame.setLayout(new BorderLayout());
        frame.add(buildSidebar(), BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);
        right.add(buildTopbar(), BorderLayout.NORTH);
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(18, 22, 22, 22));
        rebuildPages();
        right.add(content, BorderLayout.CENTER);
        frame.add(right, BorderLayout.CENTER);
        frame.setVisible(true);
    }

    private JButton styleButton(JButton b, Color bg, Color fg) {
        b.setUI(new BasicButtonUI());
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setPreferredSize(new Dimension(238, 0));
        side.setBackground(SIDEBAR);
        side.setBorder(new MatteBorder(0, 0, 0, 1, new Color(38, 57, 76)));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        brand.setOpaque(false);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        brand.setBorder(new EmptyBorder(20, 14, 20, 8));

        JLabel mark = new JLabel("✚");
        mark.setFont(new Font("Dialog", Font.BOLD, 25));
        mark.setForeground(TEAL);

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel name = new JLabel("MediCore");
        name.setForeground(TEXT);
        name.setFont(new Font("SansSerif", Font.BOLD, 20));
        JLabel sub = new JLabel("CLINICAL OPERATIONS");
        sub.setForeground(MUTED);
        sub.setFont(new Font("SansSerif", Font.BOLD, 9));
        brandText.add(name);
        brandText.add(Box.createVerticalStrut(3));
        brandText.add(sub);
        brand.add(mark);
        brand.add(brandText);
        side.add(brand);

        JLabel section = new JLabel("WORKSPACE");
        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        section.setForeground(new Color(102, 126, 150));
        section.setFont(new Font("SansSerif", Font.BOLD, 10));
        section.setBorder(new EmptyBorder(8, 20, 10, 0));
        side.add(section);

        String[][] nav = {{"◫", "Dashboard"}, {"✚", "Emergency"}, {"▦", "Pharmacy"}, {"₹", "Billing"}, {"◉", "Doctors"}};
        for (String[] item : nav) {
            String key = item[1];
            JButton b = styleButton(new JButton(item[0] + "   " + key), SIDEBAR, MUTED);
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setFont(new Font("SansSerif", Font.BOLD, 13));
            b.setBorder(new EmptyBorder(13, 20, 13, 12));
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            b.addActionListener(e -> showPage(key));
            navButtons.put(key, b);
            side.add(b);
            side.add(Box.createVerticalStrut(4));
        }

        side.add(Box.createVerticalGlue());

        JPanel shift = new JPanel();
        shift.setOpaque(false);
        shift.setAlignmentX(Component.LEFT_ALIGNMENT);
        shift.setLayout(new BoxLayout(shift, BoxLayout.Y_AXIS));
        shift.setBorder(new EmptyBorder(12, 20, 22, 17));
        JLabel shiftTitle = new JLabel("HOSPITAL STATUS");
        shiftTitle.setForeground(new Color(102, 126, 150));
        shiftTitle.setFont(new Font("SansSerif", Font.BOLD, 9));
        JLabel live = new JLabel("●  All systems operational");
        live.setForeground(TEAL);
        live.setFont(new Font("SansSerif", Font.PLAIN, 11));
        shift.add(shiftTitle);
        shift.add(Box.createVerticalStrut(8));
        shift.add(live);
        side.add(shift);
        return side;
    }

    private JPanel buildTopbar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, new Color(38, 57, 76)),
            new EmptyBorder(16, 26, 14, 26)
        ));
        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        topTitleLabel = new JLabel("Hospital overview");
        topTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 21));
        topTitleLabel.setForeground(TEXT);
        JLabel crumb = new JLabel("MediCore  /  Clinical workspace");
        crumb.setFont(new Font("SansSerif", Font.PLAIN, 11));
        crumb.setForeground(MUTED);
        left.add(topTitleLabel);
        left.add(Box.createVerticalStrut(4));
        left.add(crumb);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 6));
        right.setOpaque(false);
        clockLabel = new JLabel();
        clockLabel.setForeground(MUTED);
        clockLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        statusLabel = new JLabel("● LIVE");
        statusLabel.setForeground(TEAL);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        right.add(statusLabel);
        right.add(clockLabel);
        top.add(left, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);
        return top;
    }

    private void startTimers() {
        clockTimer = new javax.swing.Timer(1000, e ->
            clockLabel.setText(java.time.LocalTime.now().withNano(0).toString() + "  |  " + LocalDate.now())
        );
        clockTimer.start();
        pulseTimer = new javax.swing.Timer(40, e -> {
            pulse += 0.045f;
            if (pulse > 1) pulse = 0;
            statusLabel.repaint();
        });
        pulseTimer.start();
    }

    private JPanel buildDashboard() {
        JPanel page = basePage();
        page.add(sectionHeading("Good day, Hospital Team", "Here's what is happening across your hospital today."));
        AnimatedBanner banner = new AnimatedBanner();
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        page.add(banner);
        page.add(Box.createVerticalStrut(15));

        JPanel metrics = new JPanel(new GridLayout(1, 4, 14, 14));
        metrics.setOpaque(false);
        metrics.setAlignmentX(Component.LEFT_ALIGNMENT);
        metrics.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        metrics.add(metric("REGISTERED PATIENTS", () -> "" + patients.size(), "↗  Patient records", BLUE));
        metrics.add(metric("IN TRIAGE QUEUE", () -> "" + triage.size(), "●  Priority monitored", AMBER));
        metrics.add(metric("AVAILABLE DOCTORS", () -> "" + doctors.stream().filter(d -> d.state.equals("Available")).count(), "◉  Clinical team", TEAL));
        metrics.add(metric("TODAY'S REVENUE", () -> String.format("₹%,.0f", revenue()), "↗  Recorded billing", PURPLE));
        page.add(metrics);
        page.add(Box.createVerticalStrut(18));

        JPanel row = new JPanel(new GridLayout(1, 2, 14, 14));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 260));
        row.add(buildActivityPanel());
        row.add(buildQuickActions());
        page.add(row);
        page.add(Box.createVerticalStrut(16));

        JPanel snap = buildSnapshotPanel();
        snap.setAlignmentX(Component.LEFT_ALIGNMENT);
        snap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        page.add(snap);
        return page;
    }

    private JPanel basePage() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    private JPanel sectionHeading(String title, String subtitle) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(4, 2, 16, 0));
        JLabel t = new JLabel(title);
        t.setFont(new Font("SansSerif", Font.BOLD, 24));
        t.setForeground(TEXT);
        JLabel s = new JLabel(subtitle);
        s.setFont(new Font("SansSerif", Font.PLAIN, 12));
        s.setForeground(MUTED);
        p.add(t);
        p.add(Box.createVerticalStrut(5));
        p.add(s);
        return p;
    }

    private JPanel metric(String label, java.util.function.Supplier<String> value, String foot, Color accent) {
        JPanel p = card();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new CompoundBorder(new LineBorder(new Color(42, 61, 80)), new EmptyBorder(16, 18, 15, 18)));
        JLabel l = new JLabel(label);
        l.setForeground(MUTED);
        l.setFont(new Font("SansSerif", Font.BOLD, 10));
        JLabel v = new JLabel(value.get());
        v.setForeground(TEXT);
        v.setFont(new Font("SansSerif", Font.BOLD, 28));
        JLabel f = new JLabel(foot);
        f.setForeground(accent);
        f.setFont(new Font("SansSerif", Font.PLAIN, 11));
        p.add(l);
        p.add(Box.createVerticalStrut(10));
        p.add(v);
        p.add(Box.createVerticalStrut(8));
        p.add(f);
        return p;
    }

    private JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(PANEL);
        p.setBorder(new LineBorder(BORDER_COL));
        return p;
    }

    private JPanel titledCard(String title, String subtitle) {
        JPanel p = card();
        p.setLayout(new BorderLayout(8, 12));
        p.setBorder(new CompoundBorder(new LineBorder(BORDER_COL), new EmptyBorder(16, 18, 16, 18)));
        JPanel h = new JPanel();
        h.setOpaque(false);
        h.setLayout(new BoxLayout(h, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(title);
        t.setForeground(TEXT);
        t.setFont(new Font("SansSerif", Font.BOLD, 14));
        JLabel s = new JLabel(subtitle);
        s.setForeground(MUTED);
        s.setFont(new Font("SansSerif", Font.PLAIN, 11));
        h.add(t);
        h.add(Box.createVerticalStrut(4));
        h.add(s);
        p.add(h, BorderLayout.NORTH);
        return p;
    }

    private JPanel buildActivityPanel() {
        JPanel p = titledCard("Clinical activity", "Recent patient movement");
        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        String[] events = {
            "Emergency triage queue synchronized",
            "Pharmacy stock audit available",
            "Patient billing records updated",
            "Doctor coordination service active"
        };
        String[] times = {"Just now", "2 min ago", "12 min ago", "Today"};
        for (int i = 0; i < events.length; i++) {
            JPanel r = new JPanel(new BorderLayout());
            r.setOpaque(false);
            r.setBorder(new EmptyBorder(9, 0, 9, 0));
            JLabel dot = new JLabel("●");
            dot.setForeground(i == 0 ? TEAL : i == 1 ? AMBER : BLUE);
            dot.setBorder(new EmptyBorder(0, 0, 0, 10));
            JLabel text = new JLabel(events[i]);
            text.setForeground(TEXT);
            text.setFont(new Font("SansSerif", Font.PLAIN, 12));
            JLabel time = new JLabel(times[i]);
            time.setForeground(MUTED);
            time.setFont(new Font("SansSerif", Font.PLAIN, 10));
            r.add(dot, BorderLayout.WEST);
            r.add(text, BorderLayout.CENTER);
            r.add(time, BorderLayout.EAST);
            list.add(r);
            if (i < 3) {
                JSeparator sep = new JSeparator();
                sep.setForeground(new Color(43, 61, 80));
                list.add(sep);
            }
        }
        p.add(list, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildQuickActions() {
        JPanel p = titledCard("Quick actions", "Common operational tasks");
        JPanel grid = new JPanel(new GridLayout(2, 2, 10, 10));
        grid.setOpaque(false);
        grid.add(actionButton("＋  Register patient", "Emergency", TEAL));
        grid.add(actionButton("▦  Manage pharmacy", "Pharmacy", BLUE));
        grid.add(actionButton("₹  Create a bill", "Billing", PURPLE));
        grid.add(actionButton("◉  Doctor roster", "Doctors", AMBER));
        p.add(grid, BorderLayout.CENTER);
        return p;
    }

    private JButton actionButton(String text, String page, Color c) {
        JButton b = styleButton(
            new JButton("<html><div style='text-align:left;padding:4px 6px'>" + text +
                "<br><span style='font-size:10px;color:#91A7BA'>Open module →</span></div></html>"),
            PANEL_ALT, c
        );
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setBorder(new LineBorder
