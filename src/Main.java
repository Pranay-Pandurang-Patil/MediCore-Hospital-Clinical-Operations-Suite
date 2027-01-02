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
    private final List<Doctor> doctors = new CopyOnWriteArrayList<>();
    private final PriorityQueue<Patient> triage = new PriorityQueue<>(
        Comparator.comparingInt((Patient p) -> p.severity).thenComparingLong(p -> p.arrival)
    );
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private int patientSeq = 105, billSeq = 3004, treatedCount = 2;

    private JLabel clockLbl, titleLbl;
    private JLabel dPatients, dTriage, dDoctors, dRevenue, eWaiting, eTreated, eTotal;
    private DefaultTableModel emModel, phModel, biModel, drModel;
    private JTable phTable, drTable;

    static class Patient {
        String id, name, department, status = "Waiting", doctor = "—";
        int severity;
        long arrival = System.nanoTime();
        Patient(String id, String name, String department, int severity) {
            this.id = id; this.name = name; this.department = department; this.severity = severity;
        }
        String priority() { return severity == 1 ? "CRITICAL" : severity == 2 ? "URGENT" : "ROUTINE"; }
    }

    static class Medicine {
        String id, name, category;
        int stock, expiryDays;
        double price;
        Medicine(String id, String name, String category, int stock, double price, int expiryDays) {
            this.id = id; this.name = name; this.category = category;
            this.stock = stock; this.price = price; this.expiryDays = expiryDays;
        }
        String alert() {
            if (stock < 10 && expiryDays < 30) return "LOW & EXPIRING";
            if (stock < 10) return "LOW STOCK";
            if (expiryDays < 30) return "EXPIRING SOON";
            return "OK";
        }
    }

    static class Bill {
        String id, patient, department;
        double amount;
        LocalDate date = LocalDate.now();
        Bill(String id, String patient, String department, double amount) {
            this.id = id; this.patient = patient; this.department = department; this.amount = amount;
        }
    }

    static class Doctor {
        String name, department, state = "Available";
        Doctor(String name, String department) { this.name = name; this.department = department; }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(Main::new);
    }

    Main() {
        seed();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1280, 800);
        frame.setMinimumSize(new Dimension(1024, 660));
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(BG);
        frame.setLayout(new BorderLayout());
        frame.add(buildSidebar(), BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);
        right.add(buildTopbar(), BorderLayout.NORTH);
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(18, 22, 22, 22));
        content.add(buildDashboard(), "Dashboard");
        content.add(buildEmergency(), "Emergency");
        content.add(buildPharmacy(), "Pharmacy");
        content.add(buildBilling(), "Billing");
        content.add(buildDoctors(), "Doctors");
        right.add(content, BorderLayout.CENTER);
        frame.add(right, BorderLayout.CENTER);

        refreshAll();
        showPage("Dashboard");
        new javax.swing.Timer(1000, e -> clockLbl.setText(java.time.LocalTime.now().withNano(0) + "  |  " + LocalDate.now())).start();
        frame.setVisible(true);
    }

    private void seed() {
        doctors.add(new Doctor("Dr. Sharma", "Emergency"));
        doctors.add(new Doctor("Dr. Rao", "Cardiology"));
        doctors.add(new Doctor("Dr. Mehta", "General Medicine"));

        Patient p1 = new Patient("P101", "Aarav Kulkarni", "Cardiology", 2); p1.status = "Treated"; p1.doctor = "Dr. Rao";
        Patient p2 = new Patient("P102", "Meera Joshi", "Emergency", 1); p2.status = "Treated"; p2.doctor = "Dr. Sharma";
        patients.addAll(Arrays.asList(p1, p2,
            new Patient("P103", "Rohan Desai", "Orthopedics", 3),
            new Patient("P104", "Isha Patil", "General Medicine", 2)));
        triage.addAll(patients.stream().filter(p -> p.status.equals("Waiting")).collect(Collectors.toList()));

        inventory.put("MED101", new Medicine("MED101", "Adrenaline Injection", "Emergency", 5, 180, 45));
        inventory.put("MED102", new Medicine("MED102", "Paracetamol 500mg", "Analgesic", 50, 15, 180));
        inventory.put("MED103", new Medicine("MED103", "Insulin Glargine", "Diabetes", 18, 650, 12));
        inventory.put("MED104", new Medicine("MED104", "Atropine Sulfate", "Emergency", 4, 120, 15));
        inventory.put("MED105", new Medicine("MED105", "Amoxicillin 250mg", "Antibiotic", 35, 45, 90));

        bills.add(new Bill("B3001", "Aarav Kulkarni", "Cardiology", 4850));
        bills.add(new Bill("B3002", "Meera Joshi", "Emergency", 7200));
        bills.add(new Bill("B3003", "Rohan Desai", "Orthopedics", 3150));
    }

    private double revenue() { return bills.stream().mapToDouble(b -> b.amount).sum(); }

    private void showPage(String name) {
        pages.show(content, name);
        titleLbl.setText(name.equals("Dashboard") ? "Hospital overview" : name);
        navButtons.forEach((k, b) -> {
            boolean active = k.equals(name);
            b.setForeground(active ? TEAL : MUTED);
            b.setBackground(active ? new Color(24, 54, 66) : SIDEBAR);
        });
    }

    private void refreshAll() {
        long availDocs = doctors.stream().filter(d -> d.state.equals("Available")).count();
        dPatients.setText("" + patients.size());
        dTriage.setText("" + triage.size());
        dDoctors.setText("" + availDocs);
        dRevenue.setText(String.format("₹%,.0f", revenue()));
        eWaiting.setText("" + triage.size());
        eTreated.setText("" + treatedCount);
        eTotal.setText("" + patients.size());

        emModel.setRowCount(0);
        patients.stream()
            .sorted(Comparator.comparingInt((Patient p) -> p.severity).thenComparingLong(p -> p.arrival))
            .forEach(p -> emModel.addRow(new Object[]{p.id, p.name, p.department, p.priority(), p.status, p.doctor}));

        phModel.setRowCount(0);
        inventory.values().forEach(m -> phModel.addRow(new Object[]{
            m.id, m.name, m.category, m.stock, String.format("%.2f", m.price), m.expiryDays, m.alert()
        }));

        biModel.setRowCount(0);
        bills.forEach(b -> biModel.addRow(new Object[]{b.id, b.patient, b.department, String.format("%.2f", b.amount), b.date}));

        drModel.setRowCount(0);
        doctors.forEach(d -> drModel.addRow(new Object[]{d.name, d.department, d.state}));
    }

    private JButton btn(String text, Color bg, Color fg) {
        JButton b = new JButton(text);
        b.setUI(new BasicButtonUI());
        b.setOpaque(true);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(9, 16, 9, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel metricCard(String label, JLabel val, String foot, Color accent) {
        JPanel p = new JPanel();
        p.setBackground(PANEL);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new CompoundBorder(new LineBorder(BORDER_COL), new EmptyBorder(16, 18, 15, 18)));
        JLabel l = new JLabel(label); l.setForeground(MUTED); l.setFont(new Font("SansSerif", Font.BOLD, 10));
        val.setForeground(TEXT); val.setFont(new Font("SansSerif", Font.BOLD, 28));
        JLabel f = new JLabel(foot); f.setForeground(accent); f.setFont(new Font("SansSerif", Font.PLAIN, 11));
        p.add(l); p.add(Box.createVerticalStrut(10)); p.add(val); p.add(Box.createVerticalStrut(8)); p.add(f);
        return p;
    }

    private JTable darkTable(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setBackground(PANEL); t.setForeground(TEXT); t.setGridColor(BORDER_COL);
        t.setRowHeight(32); t.setFont(new Font("SansSerif", Font.PLAIN, 12));
        t.setSelectionBackground(new Color(24, 54, 66)); t.setSelectionForeground(TEAL);
        t.getTableHeader().setBackground(PANEL_ALT); t.getTableHeader().setForeground(MUTED);
        t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        return t;
    }

    private JScrollPane scroll(JTable t) {
        JScrollPane sp = new JScrollPane(t);
        sp.getViewport().setBackground(PANEL);
        sp.setBorder(new LineBorder(BORDER_COL));
        sp.setAlignmentX(Component.LEFT_ALIGNMENT);
        return sp;
    }

    private JPanel heading(String title, String sub) {
        JPanel p = new JPanel();
        p.setOpaque(false); p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(4, 2, 16, 0));
        JLabel t = new JLabel(title); t.setFont(new Font("SansSerif", Font.BOLD, 24)); t.setForeground(TEXT);
        JLabel s = new JLabel(sub); s.setFont(new Font("SansSerif", Font.PLAIN, 12)); s.setForeground(MUTED);
        p.add(t); p.add(Box.createVerticalStrut(5)); p.add(s);
        return p;
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setPreferredSize(new Dimension(225, 0));
        side.setBackground(SIDEBAR);
        side.setBorder(new MatteBorder(0, 0, 0, 1, BORDER_COL));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("  ✚  MediCore");
        brand.setForeground(TEAL); brand.setFont(new Font("SansSerif", Font.BOLD, 21));
        brand.setBorder(new EmptyBorder(24, 14, 28, 10));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(brand);

        for (String name : new String[]{"Dashboard", "Emergency", "Pharmacy", "Billing", "Doctors"}) {
            JButton b = btn("   " + name, SIDEBAR, MUTED);
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setBorder(new EmptyBorder(13, 18, 13, 12));
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            b.addActionListener(e -> showPage(name));
            navButtons.put(name, b);
            side.add(b); side.add(Box.createVerticalStrut(4));
        }
        return side;
    }

    private JPanel buildTopbar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER_COL), new EmptyBorder(16, 24, 14, 24)));
        titleLbl = new JLabel("Hospital overview");
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 20)); titleLbl.setForeground(TEXT);
        clockLbl = new JLabel(); clockLbl.setForeground(MUTED); clockLbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        top.add(titleLbl, BorderLayout.WEST); top.add(clockLbl, BorderLayout.EAST);
        return top;
    }

    private JPanel buildDashboard() {
        JPanel p = new JPanel(); p.setOpaque(false); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(heading("Good day, Hospital Team", "Live overview of hospital triage, pharmacy, doctors and billing."));
        JPanel grid = new JPanel(new GridLayout(1, 4, 14, 14));
        grid.setOpaque(false); grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        dPatients = new JLabel(); dTriage = new JLabel(); dDoctors = new JLabel(); dRevenue = new JLabel();
        grid.add(metricCard("REGISTERED PATIENTS", dPatients, "↗  Patient records", BLUE));
        grid.add(metricCard("IN TRIAGE QUEUE", dTriage, "●  Priority queue", AMBER));
        grid.add(metricCard("AVAILABLE DOCTORS", dDoctors, "◉  Clinical team", TEAL));
        grid.add(metricCard("TODAY'S REVENUE", dRevenue, "↗  Recorded billing", PURPLE));
        p.add(grid);
        p.add(Box.createVerticalStrut(20));
        JPanel quick = new JPanel(new GridLayout(1, 4, 12, 12));
        quick.setOpaque(false); quick.setAlignmentX(Component.LEFT_ALIGNMENT);
        quick.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
        JButton q1 = btn("Emergency Triage →", PANEL_ALT, TEAL); q1.addActionListener(e -> showPage("Emergency"));
        JButton q2 = btn("Pharmacy Stock →", PANEL_ALT, BLUE); q2.addActionListener(e -> showPage("Pharmacy"));
        JButton q3 = btn("Billing & Revenue →", PANEL_ALT, PURPLE); q3.addActionListener(e -> showPage("Billing"));
        JButton q4 = btn("Doctor Roster →", PANEL_ALT, AMBER); q4.addActionListener(e -> showPage("Doctors"));
        quick.add(q1); quick.add(q2); quick.add(q3); quick.add(q4);
        p.add(quick);
        return p;
    }

    private JPanel buildEmergency() {
        JPanel p = new JPanel(); p.setOpaque(false); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(heading("Emergency triage", "Priority queue ordering with multithreaded doctor dispatch."));
        JPanel top = new JPanel(new GridLayout(1, 3, 12, 12));
        top.setOpaque(false); top.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        eWaiting = new JLabel(); eTreated = new JLabel(); eTotal = new JLabel();
        top.add(metricCard("WAITING", eWaiting, "●  Queue", AMBER));
        top.add(metricCard("TREATED", eTreated, "✓  Completed", TEAL));
        top.add(metricCard("REGISTERED", eTotal, "↗  Total", BLUE));
        p.add(top); p.add(Box.createVerticalStrut(12));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false); bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        JButton add = btn("＋ Register Patient", TEAL, BG);
        add.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(frame, "Patient Name:");
            if (name == null || name.trim().isEmpty()) return;
            String[] depts = {"Emergency", "Cardiology", "Orthopedics", "General Medicine"};
            String dept = (String) JOptionPane.showInputDialog(frame, "Department:", "Register", 3, null, depts, depts[0]);
            String[] sevs = {"1 - CRITICAL", "2 - URGENT", "3 - ROUTINE"};
            String sev = (String) JOptionPane.showInputDialog(frame, "Severity:", "Register", 3, null, sevs, sevs[0]);
            if (dept == null || sev == null) return;
            Patient np = new Patient("P" + (patientSeq++), name.trim(), dept, Integer.parseInt(sev.substring(0, 1)));
            patients.add(np); triage.add(np); refreshAll();
        });
        JButton treat = btn("✓ Treat Next Priority", BLUE, Color.WHITE);
        treat.addActionListener(e -> {
            Patient next = triage.poll();
            if (next == null) { JOptionPane.showMessageDialog(frame, "No patients waiting."); return; }
            Doctor doc = doctors.stream().filter(d -> d.state.equals("Available")).findFirst().orElse(null);
            if (doc != null) {
                doc.state = "Busy"; next.doctor = doc.name;
                new Thread(() -> {
                    try { Thread.sleep(5000); } catch (InterruptedException ignored) {}
                    SwingUtilities.invokeLater(() -> { doc.state = "Available"; refreshAll(); });
                }).start();
            }
            next.status = "Treated"; treatedCount++; refreshAll();
        });
        bar.add(add); bar.add(treat); p.add(bar); p.add(Box.createVerticalStrut(10));

        emModel = new DefaultTableModel(new String[]{"ID", "Patient", "Department", "Priority", "Status", "Doctor"}, 0);
        p.add(scroll(darkTable(emModel)));
        return p;
    }

    private JPanel buildPharmacy() {
        JPanel p = new JPanel(); p.setOpaque(false); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(heading("Pharmacy inventory", "Monitor stock, expiry alerts, restock and dispense medicines."));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false); bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        JButton restock = btn("＋ Restock", TEAL, BG); restock.addActionListener(e -> adjustStock(true));
        JButton dispense = btn("− Dispense", AMBER, BG); dispense.addActionListener(e -> adjustStock(false));
        bar.add(restock); bar.add(dispense); p.add(bar); p.add(Box.createVerticalStrut(10));

        phModel = new DefaultTableModel(new String[]{"ID", "Medicine", "Category", "Stock", "Price (₹)", "Expiry (Days)", "Alert"}, 0);
        phTable = darkTable(phModel);
        phTable.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
                String a = String.valueOf(v);
                if (!s) { setBackground(PANEL); setForeground(a.equals("LOW & EXPIRING") ? RED : a.equals("OK") ? TEAL : AMBER); }
                return comp;
            }
        });
        p.add(scroll(phTable));
        return p;
    }

    private void adjustStock(boolean add) {
        int r = phTable.getSelectedRow();
        if (r < 0) { JOptionPane.showMessageDialog(frame, "Select a medicine row first."); return; }
        Medicine m = inventory.get(String.valueOf(phModel.getValueAt(r, 0)));
        String s = JOptionPane.showInputDialog(frame, (add ? "Restock" : "Dispense") + " quantity for " + m.name + ":");
        if (s == null) return;
        try {
            int q = Integer.parseInt(s.trim());
            if (q <= 0 || (!add && q > m.stock)) { JOptionPane.showMessageDialog(frame, "Invalid quantity."); return; }
            m.stock += add ? q : -q; refreshAll();
        } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(frame, "Enter a whole number."); }
    }

    private JPanel buildBilling() {
        JPanel p = new JPanel(); p.setOpaque(false); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(heading("Billing & revenue", "Create patient bills and track daily revenue."));
JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false); bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        JButton add = btn("＋ New Bill", PURPLE, BG);
        add.addActionListener(e -> {
            String pt = JOptionPane.showInputDialog(frame, "Patient Name:");
            String dept = JOptionPane.showInputDialog(frame, "Department:", "General Medicine");
            String amt = JOptionPane.showInputDialog(frame, "Amount (₹):");
            if (pt == null || dept == null || amt == null) return;
            try {
                bills.add(new Bill("B" + (billSeq++), pt.trim(), dept.trim(), Double.parseDouble(amt.trim())));
                refreshAll();
            } catch (NumberFormatException ex) { JOptionPane.showMessageDialog(frame, "Invalid amount."); }
        });
        bar.add(add); p.add(bar); p.add(Box.createVerticalStrut(10));
        biModel = new DefaultTableModel(new String[]{"Bill ID", "Patient", "Department", "Amount (₹)", "Date"}, 0);
        p.add(scroll(darkTable(biModel)));
        return p;
    }

    private JPanel buildDoctors() {
        JPanel p = new JPanel(); p.setOpaque(false); p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(heading("Doctor roster", "View and toggle clinical team availability."));
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setOpaque(false); bar.setAlignmentX(Component.LEFT_ALIGNMENT);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        JButton toggle = btn("⇄ Toggle Availability", BLUE, Color.WHITE);
        toggle.addActionListener(e -> {
            int r = drTable.getSelectedRow();
            if (r < 0) { JOptionPane.showMessageDialog(frame, "Select a doctor row first."); return; }
            Doctor d = doctors.get(r);
            d.state = d.state.equals("Available") ? "Busy" : "Available";
            refreshAll();
        });
        bar.add(toggle); p.add(bar); p.add(Box.createVerticalStrut(10));
        drModel = new DefaultTableModel(new String[]{"Doctor Name", "Department", "Status"}, 0);
        drTable = darkTable(drModel);
        p.add(scroll(drTable));
        return p;
    }
}
