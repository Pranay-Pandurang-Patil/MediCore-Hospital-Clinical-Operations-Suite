import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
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
    private static final Color TEAL = new Color(42, 211, 190);
    private static final Color BLUE = new Color(83, 151, 255);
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
    private int patientSequence = 105;
    private int billSequence = 3001;
    private int treatedCount = 0;
    private boolean shiftActive = true;
    private JLabel clockLabel;
    private JLabel statusLabel;
    private JPanel dashboardPage;
    private javax.swing.Timer clockTimer;
    private javax.swing.Timer pulseTimer;
    private float pulse = 0f;

    static class Patient {
        String id, name, department, status;
        int severity;
        long arrival;
        Patient(String id, String name, String department, int severity) {
            this.id=id; this.name=name; this.department=department; this.severity=severity;
            this.arrival=System.nanoTime(); this.status="Waiting";
        }
        String priority() { return severity==1 ? "CRITICAL" : severity==2 ? "URGENT" : "ROUTINE"; }
    }
    static class Medicine {
        String id, name, category;
        int stock, expiryDays;
        double price;
        Medicine(String id,String name,String category,int stock,double price,int expiryDays) {
            this.id=id;this.name=name;this.category=category;this.stock=stock;this.price=price;this.expiryDays=expiryDays;
        }
    }
    static class Bill {
        String id, patient, department;
        double amount;
        LocalDate date=LocalDate.now();
        Bill(String id,String patient,String department,double amount) {
            this.id=id;this.patient=patient;this.department=department;this.amount=amount;
        }
    }
    static class Doctor {
        String name, department, state="Available";
        Doctor(String name,String department){this.name=name;this.department=department;}
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch(Exception ignored) {}
        SwingUtilities.invokeLater(() -> new Main());
    }

    Main() {
        seed();
        buildShell();
        showPage("Dashboard");
        startTimers();
    }

    private void seed() {
        doctors.add(new Doctor("Dr. Sharma","Emergency"));
        doctors.add(new Doctor("Dr. Rao","Cardiology"));
        doctors.add(new Doctor("Dr. Mehta","General Medicine"));
        addPatientSeed("P101","Aarav Kulkarni","Cardiology",2,"Treated");
        addPatientSeed("P102","Meera Joshi","Emergency",1,"Treated");
        addPatientSeed("P103","Rohan Desai","Orthopedics",3,"Waiting");
        addPatientSeed("P104","Isha Patil","General Medicine",2,"Waiting");
        inventory.put("MED101",new Medicine("MED101","Adrenaline Injection","Emergency",5,180,45));
        inventory.put("MED102",new Medicine("MED102","Paracetamol 500mg","Analgesic",50,15,180));
        inventory.put("MED103",new Medicine("MED103","Insulin Glargine","Diabetes",18,650,12));
        inventory.put("MED104",new Medicine("MED104","Atropine Sulfate","Emergency",4,120,15));
        inventory.put("MED105",new Medicine("MED105","Amoxicillin 250mg","Antibiotic",35,45,90));
        bills.add(new Bill("B3001","Aarav Kulkarni","Cardiology",4850));
        bills.add(new Bill("B3002","Meera Joshi","Emergency",7200));
        bills.add(new Bill("B3003","Rohan Desai","Orthopedics",3150));
        triage.addAll(patients.stream().filter(p->p.status.equals("Waiting")).collect(Collectors.toList()));
        treatedCount=2;
    }
    private void addPatientSeed(String id,String name,String dept,int sev,String state) {
        Patient p=new Patient(id,name,dept,sev); p.status=state; patients.add(p);
    }

    private void buildShell() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(1120,720));
        frame.setSize(1440,900);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(BG);
        frame.setLayout(new BorderLayout());
        frame.add(buildSidebar(),BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);
        right.add(buildTopbar(),BorderLayout.NORTH);
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(18,22,22,22));
        dashboardPage=buildDashboard();
        content.add(dashboardPage,"Dashboard");
        content.add(buildEmergencyPage(),"Emergency");
        content.add(buildPharmacyPage(),"Pharmacy");
        content.add(buildBillingPage(),"Billing");
        content.add(buildDoctorsPage(),"Doctors");
        right.add(content,BorderLayout.CENTER);
        frame.add(right,BorderLayout.CENTER);
        frame.setVisible(true);
    }

    private JPanel buildSidebar() {
        JPanel side=new JPanel();
        side.setPreferredSize(new Dimension(238,0));
        side.setBackground(SIDEBAR);
        side.setBorder(new MatteBorder(0,0,0,1,new Color(38,57,76)));
        side.setLayout(new BoxLayout(side,BoxLayout.Y_AXIS));
        JPanel brand=new JPanel(new FlowLayout(FlowLayout.LEFT,12,8)); brand.setOpaque(false);
        brand.setBorder(new EmptyBorder(22,16,26,8));
        JLabel mark=new JLabel("✚"); mark.setFont(new Font("Dialog",Font.BOLD,25)); mark.setForeground(TEAL);
        JPanel brandText=new JPanel(); brandText.setOpaque(false); brandText.setLayout(new BoxLayout(brandText,BoxLayout.Y_AXIS));
        JLabel name=new JLabel("MediCore"); name.setForeground(TEXT); name.setFont(new Font("SansSerif",Font.BOLD,20));
        JLabel sub=new JLabel("CLINICAL OPERATIONS"); sub.setForeground(MUTED); sub.setFont(new Font("SansSerif",Font.BOLD,8));
        brandText.add(name);brandText.add(Box.createVerticalStrut(3));brandText.add(sub);brand.add(mark);brand.add(brandText);side.add(brand);
        JLabel section=new JLabel("  WORKSPACE"); section.setForeground(new Color(102,126,150)); section.setFont(new Font("SansSerif",Font.BOLD,10));
        section.setBorder(new EmptyBorder(10,18,10,0));side.add(section);
        String[][] nav={{"◫","Dashboard"},{"✚","Emergency"},{"▦","Pharmacy"},{"₹","Billing"},{"◉","Doctors"}};
        for(String[] item:nav) {
            JButton b=new JButton(item[0]+"    "+item[1]);
            b.setHorizontalAlignment(SwingConstants.LEFT);b.setFont(new Font("SansSerif",Font.BOLD,13));
            b.setForeground(item[1].equals("Dashboard")?TEAL:MUTED);
            b.setBackground(item[1].equals("Dashboard")?new Color(24,54,66):SIDEBAR);
            b.setBorder(new EmptyBorder(13,18,13,12));b.setFocusPainted(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE,47));
            b.addActionListener(e->{showPage(item[1]); for(Component c:side.getComponents()) if(c instanceof JButton){((JButton)c).setForeground(MUTED);((JButton)c).setBackground(SIDEBAR);} b.setForeground(TEAL);b.setBackground(new Color(24,54,66));});
            side.add(b);side.add(Box.createVerticalStrut(4));
        }
        side.add(Box.createVerticalGlue());
        JPanel shift=new JPanel();shift.setOpaque(false);shift.setLayout(new BoxLayout(shift,BoxLayout.Y_AXIS));
        shift.setBorder(new EmptyBorder(12,17,22,17));
        JLabel shiftTitle=new JLabel("HOSPITAL STATUS");shiftTitle.setForeground(new Color(102,126,150));shiftTitle.setFont(new Font("SansSerif",Font.BOLD,9));
        JLabel live=new JLabel("●  All systems operational");live.setForeground(TEAL);live.setFont(new Font("SansSerif",Font.PLAIN,11));
        shift.add(shiftTitle);shift.add(Box.createVerticalStrut(10));shift.add(live);side.add(shift);
        return side;
    }

    private JPanel buildTopbar() {
        JPanel top=new JPanel(new BorderLayout());top.setOpaque(false);
        top.setBorder(new CompoundBorder(new MatteBorder(0,0,1,0,new Color(38,57,76)),new EmptyBorder(18,26,16,26)));
        JPanel left=new JPanel();left.setOpaque(false);left.setLayout(new BoxLayout(left,BoxLayout.Y_AXIS));
        JLabel title=new JLabel("Hospital overview");title.setFont(new Font("SansSerif",Font.BOLD,21));title.setForeground(TEXT);
        JLabel crumb=new JLabel("MediCore  /  Clinical workspace");crumb.setFont(new Font("SansSerif",Font.PLAIN,11));crumb.setForeground(MUTED);
        left.add(title);left.add(Box.createVerticalStrut(4));left.add(crumb);
        JPanel right=new JPanel(new FlowLayout(FlowLayout.RIGHT,14,0));right.setOpaque(false);
        clockLabel=new JLabel();clockLabel.setForeground(MUTED);clockLabel.setFont(new Font("SansSerif",Font.BOLD,12));
        statusLabel=new JLabel("● LIVE");statusLabel.setForeground(TEAL);statusLabel.setFont(new Font("SansSerif",Font.BOLD,11));
        right.add(statusLabel);right.add(clockLabel);
        top.add(left,BorderLayout.WEST);top.add(right,BorderLayout.EAST);return top;
    }

    private void startTimers() {
        clockTimer=new javax.swing.Timer(1000,e->clockLabel.setText(java.time.LocalTime.now().withNano(0).toString()+"  |  "+LocalDate.now()));
        clockTimer.start();
        pulseTimer=new javax.swing.Timer(40,e->{pulse+=0.045f;if(pulse>1)pulse=0;statusLabel.repaint();});pulseTimer.start();
    }

    private JPanel buildDashboard() {
        JPanel page=basePage();
        JPanel heading=sectionHeading("Good day, Hospital Team","Here’s what is happening across your hospital today.");
        page.add(heading);
        page.add(new AnimatedBanner());
        page.add(Box.createVerticalStrut(15));
        JPanel metrics=new JPanel(new GridLayout(1,4,14,14));metrics.setOpaque(false);
        metrics.add(metric("REGISTERED PATIENTS",()->""+patients.size(),"↗  Patient records",BLUE));
        metrics.add(metric("IN TRIAGE QUEUE",()->""+triage.size(),"●  Priority monitored",AMBER));
        metrics.add(metric("AVAILABLE DOCTORS",()->""+doctors.stream().filter(d->d.state.equals("Available")).count(),"◉  Clinical team",TEAL));
        metrics.add(metric("TODAY'S REVENUE",()->String.format("₹%,.0f",revenue()),"↗  Recorded billing",new Color(174,139,255)));
        page.add(metrics);page.add(Box.createVerticalStrut(18));
        JPanel row=new JPanel(new GridLayout(1,2,14,14));row.setOpaque(false);
        row.add(buildActivityPanel());row.add(buildQuickActions());page.add(row);
        page.add(Box.createVerticalStrut(16));
        page.add(buildSnapshotPanel());
        return page;
    }
    private JPanel basePage(){JPanel p=new JPanel();p.setOpaque(false);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));return p;}
    private JPanel sectionHeading(String title,String subtitle) {
        JPanel p=new JPanel();p.setOpaque(false);p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setBorder(new EmptyBorder(4,2,18,0));
        JLabel t=new JLabel(title);t.setFont(new Font("SansSerif",Font.BOLD,24));t.setForeground(TEXT);
        JLabel s=new JLabel(subtitle);s.setFont(new Font("SansSerif",Font.PLAIN,12));s.setForeground(MUTED);
        p.add(t);p.add(Box.createVerticalStrut(6));p.add(s);return p;
    }
    private JPanel metric(String label,java.util.function.Supplier<String> value,String foot,Color accent) {
        JPanel p=card();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setBorder(new CompoundBorder(new LineBorder(new Color(42,61,80)),new EmptyBorder(17,18,16,18)));
        JLabel l=new JLabel(label);l.setForeground(MUTED);l.setFont(new Font("SansSerif",Font.BOLD,9));
        JLabel v=new JLabel(value.get());v.setForeground(TEXT);v.setFont(new Font("SansSerif",Font.BOLD,29));
        JLabel f=new JLabel(foot);f.setForeground(accent);f.setFont(new Font("SansSerif",Font.PLAIN,10));
        p.add(l);p.add(Box.createVerticalStrut(12));p.add(v);p.add(Box.createVerticalStrut(9));p.add(f);
        return p;
    }
    private JPanel card(){JPanel p=new JPanel();p.setBackground(PANEL);p.setBorder(new LineBorder(new Color(40,59,78)));return p;}
    private JPanel titledCard(String title,String subtitle) {
        JPanel p=card();p.setLayout(new BorderLayout(8,12));p.setBorder(new CompoundBorder(new LineBorder(new Color(40,59,78)),new EmptyBorder(17,18,17,18)));
        JPanel h=new JPanel();h.setOpaque(false);h.setLayout(new BoxLayout(h,BoxLayout.Y_AXIS));
        JLabel t=new JLabel(title);t.setForeground(TEXT);t.setFont(new Font("SansSerif",Font.BOLD,14));
        JLabel s=new JLabel(subtitle);s.setForeground(MUTED);s.setFont(new Font("SansSerif",Font.PLAIN,10));
        h.add(t);h.add(Box.createVerticalStrut(4));h.add(s);p.add(h,BorderLayout.NORTH);return p;
    }
    private JPanel buildActivityPanel() {
        JPanel p=titledCard("Clinical activity","Recent patient movement");
        JPanel list=new JPanel();list.setOpaque(false);list.setLayout(new BoxLayout(list,BoxLayout.Y_AXIS));
        String[] events={"Emergency triage queue synchronized","Pharmacy stock audit available","Patient billing records updated","Doctor coordination service active"};
        String[] times={"Just now","2 min ago","12 min ago","Today"};
        for(int i=0;i<events.length;i++){
            JPanel r=new JPanel(new BorderLayout());r.setOpaque(false);r.setBorder(new EmptyBorder(9,0,9,0));
            JLabel dot=new JLabel("●");dot.setForeground(i==0?TEAL:i==1?AMBER:BLUE);dot.setBorder(new EmptyBorder(0,0,0,10));
            JLabel text=new JLabel(events[i]);text.setForeground(TEXT);text.setFont(new Font("SansSerif",Font.PLAIN,11));
            JLabel time=new JLabel(times[i]);time.setForeground(MUTED);time.setFont(new Font("SansSerif",Font.PLAIN,9));
            r.add(dot,BorderLayout.WEST);r.add(text,BorderLayout.CENTER);r.add(time,BorderLayout.EAST);list.add(r);
            if(i<3){JSeparator sep=new JSeparator();sep.setForeground(new Color(43,61,80));list.add(sep);}
        }
        p.add(list,BorderLayout.CENTER);return p;
    }
    private JPanel buildQuickActions() {
        JPanel p=titledCard("Quick actions","Common operational tasks");
        JPanel grid=new JPanel(new GridLayout(2,2,10,10));grid.setOpaque(false);
        grid.add(actionButton("＋  Register patient","Emergency",TEAL));
        grid.add(actionButton("▦  Manage pharmacy","Pharmacy",BLUE));
        grid.add(actionButton("₹  Create a bill","Billing",new Color(174,139,255)));
        grid.add(actionButton("◉  Doctor roster","Doctors",AMBER));
        p.add(grid,BorderLayout.CENTER);return p;
    }
    private JButton actionButton(String text,String page,Color c) {
        JButton b=new JButton("<html><div style='text-align:left;padding:5px'>"+text+"<br><span style='font-size:9px;color:#91A7BA'>Open module →</span></div></html>");
        b.setHorizontalAlignment(SwingConstants.LEFT);b.setBackground(PANEL_ALT);b.setForeground(c);b.setFont(new Font("SansSerif",Font.BOLD,11));
        b.setBorder(new LineBorder(new Color(51,72,94)));b.setFocusPainted(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e->showPage(page));return b;
    }
    private JPanel buildSnapshotPanel() {
        JPanel p=titledCard("Operational snapshot","Live overview of core hospital resources");
        JPanel body=new JPanel(new GridLayout(1,3,18,0));body.setOpaque(false);
        body.add(snapshot("Emergency care","Triage queue",()->triage.size()+" patients",TEAL));
        body.add(snapshot("Pharmacy","Items requiring attention",()->inventory.values().stream().filter(m->m.stock<10||m.expiryDays<30).count()+" alerts",AMBER));
        body.add(snapshot("Billing","Total billed today",()->String.format("₹%,.0f",revenue()),BLUE));
        p.add(body,BorderLayout.CENTER);return p;
    }
    private JPanel snapshot(String title,String sub,java.util.function.Supplier<String> val,Color c){
        JPanel x=new JPanel();x.setOpaque(false);x.setLayout(new BoxLayout(x,BoxLayout.Y_AXIS));
        JLabel a=new JLabel(title);a.setForeground(c);a.setFont(new Font("SansSerif",Font.BOLD,11));
        JLabel b=new JLabel(sub);b.setForeground(MUTED);b.setFont(new Font("SansSerif",Font.PLAIN,9));
        JLabel v=new JLabel(val.get());v.setForeground(TEXT);v.setFont(new Font("SansSerif",Font.BOLD,19));
        x.add(a);x.add(Box.createVerticalStrut(8));x.add(b);x.add(Box.createVerticalStrut(5));x.add(v);return x;
    }


    /** Animated visual header: moving gradient, orbit rings and a soft pulse. */
    class AnimatedBanner extends JPanel {
        private float phase = 0f;
        AnimatedBanner() {
            setOpaque(false);
            setPreferredSize(new Dimension(700, 108));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 108));
            new javax.swing.Timer(35, e -> { phase += 0.018f; if (phase > 1f) phase = 0f; repaint(); }).start();
        }
        @Override protected void paintComponent(Graphics raw) {
            super.paintComponent(raw);
            Graphics2D g = (Graphics2D) raw.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(), h=getHeight();
            float shift=(float)(Math.sin(phase*Math.PI*2)*0.5+0.5);
            g.setPaint(new GradientPaint((int)(-w*shift),0,new Color(20,75,91),w,h,new Color(34,48,83)));
            g.fillRoundRect(0,0,w,h,18,18);
            g.setColor(new Color(255,255,255,18));
            for(int i=0;i<5;i++) {
                int d=70+i*22; int x=w-145-d/2+(int)(Math.sin(phase*6+i)*10); int y=52-d/2;
                g.setStroke(new BasicStroke(1.2f)); g.drawOval(x,y,d,d);
            }
            int glow=(int)(30+25*Math.sin(phase*Math.PI*2));
            g.setColor(new Color(42,211,190,glow));g.fillOval(w-170,12,110,85);
            g.setColor(new Color(42,211,190,190));g.setFont(new Font("SansSerif",Font.BOLD,10));g.drawString("MEDICORE  /  CARE COORDINATION",22,28);
            g.setColor(Color.WHITE);g.setFont(new Font("SansSerif",Font.BOLD,21));g.drawString("Connected care. Clearer operations.",22,58);
            g.setColor(new Color(216,231,242));g.setFont(new Font("SansSerif",Font.PLAIN,11));g.drawString("One workspace for emergency, pharmacy and patient billing.",22,80);
            g.dispose();
        }
    }

    private JPanel buildEmergencyPage() {
        JPanel p=basePage();p.add(sectionHeading("Emergency triage","Register patients, prioritize cases and coordinate doctor dispatch."));
        JPanel top=new JPanel(new GridLayout(1,3,12,12));top.setOpaque(false);
        top.add(metric("WAITING PATIENTS",()->""+triage.size(),"Priority queue",AMBER));
        top.add(metric("TREATED PATIENTS",()->""+treatedCount,"Completed care",TEAL));
        top.add(metric("SHIFT STATUS",()->shiftActive?"ACTIVE":"ENDED","Doctor coordination",BLUE));p.add(top);p.add(Box.createVerticalStrut(15));
        JPanel controls=titledCard("Patient registration","Severity 1 = Critical  ·  2 = Urgent  ·  3 = Routine");
        JPanel form=new JPanel(new GridBagLayout());form.setOpaque(false);GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(5,5,5,5);g.fill=GridBagConstraints.HORIZONTAL;
        JTextField name=field("Patient full name");JComboBox<String> dept=new JComboBox<>(new String[]{"Emergency","Cardiology","General Medicine","Orthopedics","Neurology","Pediatrics"});
        JComboBox<String> sev=new JComboBox<>(new String[]{"1 - Critical","2 - Urgent","3 - Routine"});
        styleCombo(dept);styleCombo(sev);
        addForm(form,g,0,"Patient name",name);addForm(form,g,1,"Department",dept);addForm(form,g,2,"Severity",sev);
        JButton add=primaryButton("＋  Register patient");add.addActionListener(e->{
            String n=name.getText().trim();if(n.isEmpty()){warn("Enter the patient's name.");return;}
            if(!shiftActive){warn("The doctor shift has ended.");return;}
            int s=sev.getSelectedIndex()+1;Patient patient=new Patient("P"+(++patientSequence),n,(String)dept.getSelectedItem(),s);
            patients.add(patient);synchronized(triage){triage.offer(patient);}name.setText("");refreshAll();info("Patient "+patient.id+" added to the triage queue.");
        });
        g.gridx=3;g.gridy=0;g.gridheight=3;g.weightx=0;form.add(add,g);controls.add(form,BorderLayout.CENTER);p.add(controls);p.add(Box.createVerticalStrut(14));
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT,8,0));actions.setOpaque(false);
        JButton dispatch=primaryButton("▶  Dispatch next patient");dispatch.addActionListener(e->dispatchNext());
        JButton end=secondaryButton("End doctor shift");end.addActionListener(e->{shiftActive=false;doctors.forEach(d->d.state="Shift ended");refreshAll();info("Doctor shift ended.");});
        JButton reset=secondaryButton("Restart shift");reset.addActionListener(e->{shiftActive=true;doctors.forEach(d->d.state="Available");refreshAll();});
        actions.add(dispatch);actions.add(end);actions.add(reset);p.add(actions);p.add(Box.createVerticalStrut(12));
        p.add(patientTableCard());return p;
    }
    private JPanel patientTableCard(){
        JPanel c=titledCard("Patient registry","Priority is reflected in the queue status");
        String[] cols={"PATIENT ID","PATIENT NAME","DEPARTMENT","SEVERITY","STATUS"};
        DefaultTableModel m=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        patients.forEach(x->m.addRow(new Object[]{x.id,x.name,x.department,x.priority(),x.status}));
        JTable table=table(m);c.add(new JScrollPane(table),BorderLayout.CENTER);return c;
    }
    private void dispatchNext(){
        if(!shiftActive){warn("Doctor shift is not active.");return;}
        Patient p; synchronized(triage){p=triage.poll();}
        if(p==null){info("There are no patients waiting in triage.");return;}
        Doctor d=doctors.stream().filter(x->x.state.equals("Available")).findFirst().orElse(null);
        if(d==null){synchronized(triage){triage.offer(p);}warn("No doctor is currently available.");return;}
        d.state="Treating "+p.name;p.status="In treatment";refreshAll();
        // A worker thread simulates treatment; Swing updates are marshalled to the EDT.
        final Doctor assigned=d; final Patient patient=p;
        new Thread(()->{
            try{Thread.sleep(2600);}catch(InterruptedException ignored){}
            SwingUtilities.invokeLater(()->{patient.status="Treated";assigned.state="Available";treatedCount++;refreshAll();});
        },"MediCore-"+d.name.replace(" ","")).start();
        info(p.name+" dispatched to "+d.name+".");
    }

    private JPanel buildPharmacyPage(){
        JPanel p=basePage();p.add(sectionHeading("Pharmacy inventory","Monitor medicine stock, dispense items and review expiry alerts."));
        JPanel stats=new JPanel(new GridLayout(1,3,12,12));stats.setOpaque(false);
        stats.add(metric("MEDICINE CATALOGUE",()->""+inventory.size(),"Tracked products",BLUE));
        stats.add(metric("LOW STOCK ALERTS",()->""+inventory.values().stream().filter(m->m.stock<10).count(),"Below 10 units",RED));
        stats.add(metric("EXPIRY WATCH",()->""+inventory.values().stream().filter(m->m.expiryDays<30).count(),"Within 30 days",AMBER));
        p.add(stats);p.add(Box.createVerticalStrut(15));
        JPanel controls=titledCard("Inventory actions","Add medicine or dispense existing stock");
        JPanel f=new JPanel(new GridBagLayout());f.setOpaque(false);GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(4,5,4,5);g.fill=GridBagConstraints.HORIZONTAL;
        JTextField id=field("e.g. MED106"),name=field("Medicine name"),qty=field("Stock"),price=field("Unit price"),expiry=field("Days to expiry");
        addForm(f,g,0,"Medicine ID",id);addForm(f,g,1,"Medicine name",name);addForm(f,g,2,"Stock quantity",qty);addForm(f,g,3,"Unit price (₹)",price);addForm(f,g,4,"Expiry (days)",expiry);
        JButton add=primaryButton("＋  Add medicine");add.addActionListener(e->{try{
            String key=id.getText().trim().toUpperCase();if(key.isEmpty()||name.getText().trim().isEmpty())throw new Exception();
            int q=Integer.parseInt(qty.getText().trim()),ex=Integer.parseInt(expiry.getText().trim());double pr=Double.parseDouble(price.getText().trim());
            if(q<0||ex<0||pr<0||inventory.containsKey(key))throw new Exception();
            inventory.put(key,new Medicine(key,name.getText().trim(),"General",q,pr,ex));refreshAll();info("Medicine added to inventory.");
        }catch(Exception ex){warn("Check the fields. Use a unique ID and valid non-negative numbers.");}});
        g.gridx=5;g.gridy=0;g.gridheight=5;f.add(add,g);controls.add(f,BorderLayout.CENTER);p.add(controls);p.add(Box.createVerticalStrut(12));
        JPanel bottom=new JPanel(new GridLayout(1,2,12,12));bottom.setOpaque(false);
        JPanel tableCard=titledCard("Medicine catalogue","Current stock and expiry information");
        String[] cols={"ID","MEDICINE","STOCK","UNIT PRICE","EXPIRY"};
        DefaultTableModel m=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        inventory.values().forEach(x->m.addRow(new Object[]{x.id,x.name,x.stock,String.format("₹%.2f",x.price),x.expiryDays+" days"}));
        JTable t=table(m);tableCard.add(new JScrollPane(t),BorderLayout.CENTER);bottom.add(tableCard);
        JPanel dispense=titledCard("Dispense medicine","Stock is updated immediately after validation");
        JPanel df=new JPanel();df.setOpaque(false);df.setLayout(new BoxLayout(df,BoxLayout.Y_AXIS));
        JComboBox<String> choose=new JComboBox<>(inventory.keySet().toArray(new String[0]));styleCombo(choose);
        JTextField amount=field("Quantity to dispense");
        JButton go=primaryButton("Dispense selected medicine");go.addActionListener(e->{try{Medicine med=inventory.get((String)choose.getSelectedItem());int n=Integer.parseInt(amount.getText().trim());if(n<=0||med==null||med.stock<n)throw new Exception();med.stock-=n;amount.setText("");refreshAll();info(n+" unit(s) dispensed from "+med.name+".");}catch(Exception ex){warn("Enter a valid quantity available in stock.");}});
        df.add(label("Medicine ID"));df.add(choose);df.add(Box.createVerticalStrut(10));df.add(label("Quantity"));df.add(amount);df.add(Box.createVerticalStrut(12));df.add(go);
        JLabel alerts=new JLabel("<html><br><b>Watchlist</b><br>Low stock: "+inventory.values().stream().filter(x->x.stock<10).map(x->x.name).collect(Collectors.joining(", "))+"<br>Near expiry: "+inventory.values().stream().filter(x->x.expiryDays<30).map(x->x.name).collect(Collectors.joining(", "))+"</html>");
        alerts.setForeground(AMBER);alerts.setFont(new Font("SansSerif",Font.PLAIN,10));df.add(alerts);dispense.add(df,BorderLayout.CENTER);bottom.add(dispense);p.add(bottom);return p;
    }

    private JPanel buildBillingPage(){
        JPanel p=basePage();p.add(sectionHeading("Patient billing & analytics","Create patient bills and review hospital revenue."));
        JPanel metrics=new JPanel(new GridLayout(1,3,12,12));metrics.setOpaque(false);
        metrics.add(metric("TOTAL REVENUE",()->String.format("₹%,.2f",revenue()),"All recorded bills",TEAL));
        metrics.add(metric("BILLS GENERATED",()->""+bills.size(),"Billing records",BLUE));
        metrics.add(metric("HIGHEST BILL",()->String.format("₹%,.0f",bills.stream().mapToDouble(b->b.amount).max().orElse(0)),"Maximum bill value",AMBER));
        p.add(metrics);p.add(Box.createVerticalStrut(15));
        JPanel form=titledCard("Generate patient bill","Enter patient and service details");
        JPanel f=new JPanel(new GridBagLayout());f.setOpaque(false);GridBagConstraints g=new GridBagConstraints();g.insets=new Insets(5,5,5,5);g.fill=GridBagConstraints.HORIZONTAL;
        JTextField patient=field("Patient name"),amount=field("Amount in ₹");
        JComboBox<String> department=new JComboBox<>(new String[]{"Emergency","Cardiology","General Medicine","Orthopedics","Neurology","Pediatrics"});styleCombo(department);
        addForm(f,g,0,"Patient name",patient);addForm(f,g,1,"Department",department);addForm(f,g,2,"Bill amount (₹)",amount);
        JButton create=primaryButton("＋  Generate bill");create.addActionListener(e->{try{
            String n=patient.getText().trim();double a=Double.parseDouble(amount.getText().trim());if(n.isEmpty()||a<=0)throw new Exception();
            bills.add(new Bill("B"+(billSequence++),n,(String)department.getSelectedItem(),a));patient.setText("");amount.setText("");refreshAll();info("Bill generated successfully.");
        }catch(Exception ex){warn("Enter a patient name and a valid positive amount.");}});
        g.gridx=3;g.gridy=0;g.gridheight=3;f.add(create,g);form.add(f,BorderLayout.CENTER);p.add(form);p.add(Box.createVerticalStrut(13));
        JPanel tableCard=titledCard("Billing ledger","Consolidated patient billing records");
        String[] cols={"BILL ID","PATIENT","DEPARTMENT","DATE","AMOUNT"};
        DefaultTableModel m=new DefaultTableModel(cols,0){public boolean isCellEditable(int r,int c){return false;}};
        bills.forEach(b->m.addRow(new Object[]{b.id,b.patient,b.department,b.date,String.format("₹%,.2f",b.amount)}));
        JTable t=table(m);tableCard.add(new JScrollPane(t),BorderLayout.CENTER);p.add(tableCard);p.add(Box.createVerticalStrut(12));
        JLabel analytics=new JLabel("  Department-wise patients: "+patients.stream().collect(Collectors.groupingBy(x->x.department,Collectors.counting()))+"     |     Highest bill: "+bills.stream().max(Comparator.comparingDouble(b->b.amount)).map(b->b.patient+" (₹"+String.format("%.2f",b.amount)+")").orElse("—"));
        analytics.setForeground(MUTED);analytics.setFont(new Font("SansSerif",Font.PLAIN,11));p.add(analytics);return p;
    }

    private JPanel buildDoctorsPage(){
        JPanel p=basePage();p.add(sectionHeading("Doctor coordination","Monitor availability and treatment assignments."));
        JPanel row=new JPanel(new GridLayout(1,3,12,12));row.setOpaque(false);
        row.add(metric("DOCTORS ON ROSTER",()->""+doctors.size(),"Clinical team",BLUE));
        row.add(metric("AVAILABLE",()->""+doctors.stream().filter(d->d.state.equals("Available")).count(),"Ready for dispatch",TEAL));
        row.add(metric("ACTIVE TREATMENTS",()->""+doctors.stream().filter(d->d.state.startsWith("Treating")).count(),"Concurrent work",AMBER));p.add(row);p.add(Box.createVerticalStrut(15));
        JPanel c=titledCard("Clinical roster","Doctor status updates as triage dispatches are processed");
        JPanel list=new JPanel();list.setOpaque(false);list.setLayout(new BoxLayout(list,BoxLayout.Y_AXIS));
        for(Doctor d:doctors){JPanel r=new JPanel(new BorderLayout(12,0));r.setOpaque(false);r.setBorder(new EmptyBorder(14,8,14,8));
            JLabel icon=new JLabel("◉");icon.setForeground(TEAL);icon.setFont(new Font("SansSerif",Font.BOLD,20));
            JPanel info=new JPanel();info.setOpaque(false);info.setLayout(new BoxLayout(info,BoxLayout.Y_AXIS));
            JLabel n=new JLabel(d.name);n.setForeground(TEXT);n.setFont(new Font("SansSerif",Font.BOLD,13));
            JLabel dep=new JLabel(d.department);dep.setForeground(MUTED);dep.setFont(new Font("SansSerif",Font.PLAIN,10));info.add(n);info.add(Box.createVerticalStrut(4));info.add(dep);
            JLabel state=new JLabel("●  "+d.state);state.setForeground(d.state.equals("Available")?TEAL:AMBER);state.setFont(new Font("SansSerif",Font.BOLD,11));
            r.add(icon,BorderLayout.WEST);r.add(info,BorderLayout.CENTER);r.add(state,BorderLayout.EAST);list.add(r);list.add(new JSeparator());
        }c.add(list,BorderLayout.CENTER);p.add(c);return p;
    }

    private void addForm(JPanel panel,GridBagConstraints g,int row,String title,JComponent input){
        g.gridx=row;g.gridy=0;g.gridheight=1;g.weightx=1;JPanel cell=new JPanel();cell.setOpaque(false);cell.setLayout(new BoxLayout(cell,BoxLayout.Y_AXIS));
        cell.add(label(title));cell.add(Box.createVerticalStrut(5));cell.add(input);g.gridx=row;g.gridy=0; // position handled below
        g.gridx=row;g.gridy=0;
        // Each form field is placed horizontally using its column index.
        g.gridx=row;g.gridy=0;g.weightx=1;panel.add(cell,g);
    }
    private JLabel label(String s){JLabel l=new JLabel(s);l.setForeground(MUTED);l.setFont(new Font("SansSerif",Font.BOLD,10));return l;}
    private JTextField field(String hint){
        JTextField f=new JTextField();f.setForeground(TEXT);f.setCaretColor(TEAL);f.setBackground(new Color(13,25,39));f.setFont(new Font("SansSerif",Font.PLAIN,11));
        f.setBorder(new CompoundBorder(new LineBorder(new Color(54,76,98)),new EmptyBorder(9,10,9,10)));f.setPreferredSize(new Dimension(150,35));f.setToolTipText(hint);return f;
    }
    private void styleCombo(JComboBox<?> c){c.setBackground(new Color(13,25,39));c.setForeground(TEXT);c.setFont(new Font("SansSerif",Font.PLAIN,11));c.setBorder(new LineBorder(new Color(54,76,98)));c.setPreferredSize(new Dimension(155,35));}
    private JButton primaryButton(String s){JButton b=new JButton(s);b.setBackground(new Color(24,139,130));b.setForeground(Color.WHITE);b.setFont(new Font("SansSerif",Font.BOLD,11));b.setBorder(new EmptyBorder(11,15,11,15));b.setFocusPainted(false);b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));return b;}
    private JButton secondaryButton(String s){JButton b=new JButton(s);b.setBackground(PANEL_ALT);b.setForeground(TEXT);b.setFont(new Font("SansSerif",Font.BOLD,10));b.setBorder(new CompoundBorder(new LineBorder(new Color(58,80,101)),new EmptyBorder(9,12,9,12)));b.setFocusPainted(false);return b;}
    private JTable table(DefaultTableModel model){
        JTable t=new JTable(model);t.setRowHeight(34);t.setBackground(PANEL);t.setForeground(TEXT);t.setFont(new Font("SansSerif",Font.PLAIN,11));
        t.setGridColor(new Color(42,60,79));t.setSelectionBackground(new Color(32,81,88));t.setSelectionForeground(Color.WHITE);t.setFillsViewportHeight(true);
        JTableHeader h=t.getTableHeader();h.setBackground(new Color(17,30,46));h.setForeground(MUTED);h.setFont(new Font("SansSerif",Font.BOLD,9));h.setPreferredSize(new Dimension(0,34));
        return t;
    }
    private double revenue(){return bills.stream().mapToDouble(b->b.amount).sum();}
    private void showPage(String name){pages.show(content,name);String title=name.equals("Dashboard")?"Hospital overview":name+" management";frame.setTitle("MediCore | "+title);}
    private void refreshAll(){
        // Rebuild the current screen so all derived counts and tables reflect the latest state.
        String current=frame.getTitle();String page=current.contains("Emergency")?"Emergency":current.contains("Pharmacy")?"Pharmacy":current.contains("Billing")?"Billing":current.contains("Doctors")?"Doctors":"Dashboard";
        content.removeAll();content.add(buildDashboard(),"Dashboard");content.add(buildEmergencyPage(),"Emergency");content.add(buildPharmacyPage(),"Pharmacy");content.add(buildBillingPage(),"Billing");content.add(buildDoctorsPage(),"Doctors");pages.show(content,page);
        frame.revalidate();frame.repaint();
    }
    private void info(String s){JOptionPane.showMessageDialog(frame,s,"MediCore",JOptionPane.INFORMATION_MESSAGE);}
    private void warn(String s){JOptionPane.showMessageDialog(frame,s,"Please check",JOptionPane.WARNING_MESSAGE);}
}
