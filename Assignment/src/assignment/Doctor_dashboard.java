package assignment;


/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */



import javax.swing.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.util.logging.Logger;
import assignment.Doctor;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.*;


/**
 *
 * @author Amirul
 */




public class Doctor_dashboard extends JFrame {

    // ===== injected at login =====
    private final String doctorId;
    private final Doctor svc;
    private String doctorName;
    private String specialization;

    // ===== file handler =====
    private final File_Handling_Doctor fhd = new File_Handling_Doctor(Doctor.DEFAULT_BASE);
    private static final String DELIM = "\\|";
    private static final LocalDate SYSTEM_DATE = LocalDate.of(2025, 7,10);



    // ---- no-arg ctor for testing / NetBeans main ----
    // ---- no-arg ctor used by Login (page.java calls this) ----
public Doctor_dashboard() {
    // 1) Ask for the DoctorID (keeps page.java untouched)
    String id = JOptionPane.showInputDialog(
        null, "Enter your Doctor ID:", "Doctor Login", JOptionPane.QUESTION_MESSAGE);

    if (id == null || id.isBlank()) {
        // user cancelled or empty – keep app stable
        id = "D000"; // fallback (or show message & return if you prefer)
    }
    id = id.trim();
    Doctor.clearSessionOnStartup();

    // 2) Resolve doctor name & specialization from file(s)
    Map<String,String> row = findUserByDoctorId(id);
    String name = pick(row, "name", "Name");
    String spec = pick(row, "specialization", "Specialization", "Spec");

    // 3) Set service + fields, then build UI like your real ctor
    Doctor.Profile p = Doctor.getDoctorProfile(id);
    this.svc = new Doctor(Doctor.DEFAULT_BASE, id);
    this.doctorId = p.id;
    this.doctorName = (p.name == null || p.name.isBlank()) ? "-" : p.name;
    this.specialization = (p.specialization == null || p.specialization.isBlank()) ? "-" : p.specialization;

    initComponents();
    refreshDoctorHeader();
    try {
        afterInit();
    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, ex.toString(), "Init error", JOptionPane.ERROR_MESSAGE);
    }
}


    // ===== build a simple UI so it always runs (replace with NetBeans layout if you have one)
    private void initComponentsSimple() {
        lblDoctorHeader = new JLabel("Dr. - ");
        lblDate = new JLabel();
        lblNextPatient = new JLabel("-");
        lblNextTime = new JLabel("-");
        lblNextReason = new JLabel("-");
        JTextPendingApproval = new JTextArea(8, 26);
        JTextStock = new JTextArea(8, 26);
        btnAppointments = new JButton("Appointments");
        btnPrescribe = new JButton("Prescribe");
        btnReports = new JButton("Reports");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel();
        root.add(lblDoctorHeader);
        root.add(lblDate);
        root.add(new JLabel("Next Appointment:"));
        root.add(lblNextPatient);
        root.add(lblNextTime);
        root.add(lblNextReason);
        root.add(new JLabel("Pending Approvals:"));
        root.add(new JScrollPane(JTextPendingApproval));
        root.add(new JLabel("Stock:"));
        root.add(new JScrollPane(JTextStock));
        root.add(btnAppointments);
        root.add(btnPrescribe);
        root.add(btnReports);

        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
    }

    // ===== run after UI exists
    private void afterInit() {
    refreshDoctorHeader();                                 // keep what constructor set
    lblDate.setText(SYSTEM_DATE.toString());


    loadNextAppointment();     // these already filter by doctorId
    loadPendingApprovals();
    loadLowReorderSupplies(25);
}

    // Try multiple key spellings safely
    private static String pick(Map<String,String> row, String... keys) {
    for (String k : keys) {
        String v = row.get(k);
        if (v != null && !v.isBlank()) return v.trim();
    }
    return "";
}

// Load a table by filename (same DELIM you already use)
    private List<Map<String,String>> readTable(String file) {
    try { return fhd.readFileAsTable(file, DELIM); }
    catch (Exception e) { return java.util.Collections.emptyList(); }
}

// Find a user row by doctor id with tolerant keys
    private Map<String,String> findUserByDoctorId(String id) {
    // try common locations/names – keep the one you actually have
    for (String fname : List.of("user", "users", "doctor")) {
        List<Map<String,String>> rows = readTable(fname);
        if (rows.isEmpty()) continue;
        Map<String,String> hit = rows.stream()
            .filter(r -> id.equalsIgnoreCase(pick(r, "doctorID", "DoctorID", "ID")))
            .findFirst().orElse(null);
        if (hit != null) return hit;
    }
    return java.util.Collections.emptyMap();
}


    /* =============== LEFT CARD =============== */
    // Show (doctorId, doctorName, specialization) on the header label
    private void refreshDoctorHeader() {
    String id   = (doctorId == null || doctorId.isBlank()) ? "-" : doctorId.trim();
    String name = (doctorName == null || doctorName.isBlank()) ? "-" : doctorName.trim();
    String spec = (specialization == null || specialization.isBlank()) ? "-" : specialization.trim();

    // Example format: (D001) Dr. A. Rahman — General
    lblDoctorHeader.setText(String.format("(%s) Dr. %s — %s", id, name, spec));
    lblDoctorHeader.setToolTipText(String.format("Logged in as %s [%s] • %s", name, id, spec));
}

    // Put this next to your other methods in Doctor_dashboard.java
    private void loadNextAppointment() {
    List<String> lines = fhd.readFile("appointments");

    DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    DateTimeFormatter tf = DateTimeFormatter.ofPattern("HH:mm");

    LocalDateTime bestWhen = null;
    String bestPatientId = null, bestDate = null, bestTime = null, bestReason = null;

    for (String raw : lines) {
        if (raw == null) continue;
        String line = raw.trim();
        if (line.isEmpty() || line.startsWith("#")) continue;

        String[] a = line.split(DELIM, -1);
        if (a.length < 9) continue;

        String patientId   = a[1].trim();
        String doctorName  = a[3].trim();
        String date        = a[4].trim();
        String time        = a[5].trim();
        String status      = a[6].trim();
        String reason      = a[7].trim();

        if (!doctorName.equalsIgnoreCase(this.doctorName)) continue;
        if ("cancelled".equalsIgnoreCase(status)) continue;

        try {
            LocalDate d = LocalDate.parse(date, df);
            LocalTime t = LocalTime.parse(time, tf);
            LocalDateTime when = LocalDateTime.of(d, t);

            // ✅ compare against SYSTEM_DATE instead of the real clock
            if (when.isAfter(SYSTEM_DATE.atStartOfDay())
                && (bestWhen == null || when.isBefore(bestWhen))) {
                bestWhen = when;
                bestPatientId = patientId;
                bestDate = date;
                bestTime = time;
                bestReason = reason;
            }
        } catch (Exception ignored) {}
    }

    if (bestWhen == null) {
        lblNextPatient.setText("-");
        lblNextTime.setText("-");
        lblNextReason.setText("-");
        return;
    }

    lblNextPatient.setText(fhd.getPatientName(bestPatientId));
    lblNextTime.setText(bestDate + " " + bestTime);
    lblNextReason.setText(bestReason);
}







    /* =============== MIDDLE CARD =============== */
    // Middle card: show how many appointments are pending for this doctor
// ===== Middle card: Pending approvals count/list =====
    private void loadPendingApprovals() {
    // appointments.txt (no header):
    // ApptID|PatientID|ScheduleID|DoctorName|AppointmentDate|Time|Status|ReasonForVisit[|CreatedAt]
    List<String> apptLines = fhd.readFile("appointments");

    int count = 0;
    List<String> lines = new ArrayList<>();

    String myName = (doctorName == null) ? "" : doctorName.trim();

    // ---- Pass 1: match by DoctorName (simple) ----
    for (String raw : apptLines) {
        if (raw == null) continue;
        String s = raw.trim();
        if (s.isEmpty() || s.startsWith("#")) continue;

        String[] a = s.split(DELIM, -1);
        if (a.length < 7) continue;

        String patientId = safe(a, 1);
        String docName   = safe(a, 3);
        String date      = safe(a, 4);
        String time      = safe(a, 5);
        String status    = safe(a, 6);
        String reason    = (a.length > 7) ? safe(a, 7) : "";

        if (!docName.equalsIgnoreCase(myName)) continue;
        if (!"pending".equalsIgnoreCase(status)) continue;

        count++;
        String patient = fhd.getPatientName(patientId);
        lines.add(String.format("%s %s • %s • %s", date, time, patient, reason));
    }

    // ---- Pass 2 (fallback): join by ScheduleID -> DoctorID via doctor_schedule.txt ----
    if (count == 0) {
        // doctor_schedule.txt (no header):
        // ScheduleID|DoctorID|DoctorName|Specialization|Date|Time|Status|RoomNumber
        Map<String,String> schedToDoctorId = new HashMap<>();
        for (String raw : fhd.readFile("doctor_schedule.txt")) {
            if (raw == null) continue;
            String[] s = raw.trim().split(DELIM, -1);
            if (s.length < 2) continue;
            schedToDoctorId.put(s[0].trim(), s[1].trim());  // Sxxx -> Dxxx
        }

        for (String raw : apptLines) {
            if (raw == null) continue;
            String[] a = raw.trim().split(DELIM, -1);
            if (a.length < 7) continue;

            String patientId  = safe(a, 1);
            String scheduleId = safe(a, 2);
            String date       = safe(a, 4);
            String time       = safe(a, 5);
            String status     = safe(a, 6);
            String reason     = (a.length > 7) ? safe(a, 7) : "";

            String did = schedToDoctorId.get(scheduleId);
            if (did == null || !did.equalsIgnoreCase(this.doctorId)) continue;
            if (!"pending".equalsIgnoreCase(status)) continue;

            count++;
            String patient = fhd.getPatientName(patientId);
            lines.add(String.format("%s %s • %s • %s", date, time, patient, reason));
        }
    }

    // ---- Display ----
    if (count == 0) {
        JTextPendingApproval.setText("No pending approvals.");
    } else {
        JTextPendingApproval.setText(count + " pending approval(s):\n" + String.join("\n", lines));
    }
}

// small helpers
    private static String safe(String[] a, int i) { return (a != null && i >= 0 && i < a.length) ? a[i].trim() : ""; }




    /* =============== RIGHT CARD =============== */
    // Stock card: list meds with reorderLevel < threshold (from supplies.txt)
    private void loadLowReorderSupplies(int threshold) {
    List<String> result = new ArrayList<>();

    for (String raw : fhd.readFile("supplies")) {
        if (raw == null) continue;
        String line = raw.trim();
        if (line.isEmpty() || line.startsWith("#")) continue;
        // skip accidental header line
        String lower = line.toLowerCase();
        if (lower.contains("reorder") && lower.contains("name")) continue;

        // supplies.txt (no header):
        // itemID | name | category | form | strength | unit | contraindications | reorderLevel
        String[] a = line.split(DELIM, -1);
        if (a.length < 8) continue;

        String medName = a[1].trim();
        int reorder = safeInt(a[7], Integer.MAX_VALUE);

        if (reorder < threshold) {
            result.add(medName + " (reorder: " + reorder + ")");
        }
    }

    if (result.isEmpty()) {
        JTextStock.setText("No medicines with reorder level < " + threshold + ".");
    } else {
        JTextStock.setText(String.join("\n", result));
    }
}

    private static int safeInt(String s, int def) {
    try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
}


    




        
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jButton3 = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtStock = new javax.swing.JTextPane();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTextPane2 = new javax.swing.JTextPane();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtPendingApproval = new javax.swing.JTextPane();
        jScrollPane5 = new javax.swing.JScrollPane();
        jTextPendingApproval = new javax.swing.JTextPane();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTextStock = new javax.swing.JTextPane();
        btnPrescribe = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        lblStock1 = new javax.swing.JLabel();
        lblStock2 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        lblDoctorHeader = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        lblNextPatient = new javax.swing.JLabel();
        lblNextTime = new javax.swing.JLabel();
        lblNextReason = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        lblPending = new javax.swing.JLabel();
        jScrollPane6 = new javax.swing.JScrollPane();
        JTextPendingApproval = new javax.swing.JTextArea();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane7 = new javax.swing.JScrollPane();
        JTextStock = new javax.swing.JTextArea();
        btnFindPatient = new javax.swing.JButton();
        btnReports = new javax.swing.JButton();
        lblDate = new javax.swing.JLabel();
        btnAppointments = new javax.swing.JButton();

        jButton3.setText("jButton3");

        jScrollPane2.setViewportView(txtStock);

        jScrollPane3.setViewportView(jTextPane2);

        jScrollPane1.setViewportView(txtPendingApproval);

        jScrollPane5.setViewportView(jTextPendingApproval);

        jScrollPane4.setViewportView(jTextStock);

        btnPrescribe.setText("Prescribe");
        btnPrescribe.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrescribeActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 258, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 412, Short.MAX_VALUE)
        );

        lblStock1.setText("Paracetamol");

        lblStock2.setText("jLabel4");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(194, 208, 223));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel1.setText("Dashboard");

        btnLogout.setFont(new java.awt.Font("Times New Roman", 0, 12)); // NOI18N
        btnLogout.setText("Logout");
        btnLogout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogoutActionPerformed(evt);
            }
        });

        lblDoctorHeader.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        lblDoctorHeader.setText("Dr . Xxx - Cardiology");

        jLabel3.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        jLabel3.setText("Next Appointment");

        lblNextPatient.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        lblNextPatient.setText("Patient");

        lblNextTime.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        lblNextTime.setText("Time");

        lblNextReason.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        lblNextReason.setText("Reason");

        jLabel2.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        jLabel2.setText("Patient Name :");

        jLabel4.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        jLabel4.setText("Appointment Time :");

        jLabel6.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        jLabel6.setText("Reason For Visit :");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(66, 66, 66)
                        .addComponent(jLabel3))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lblNextTime)
                            .addComponent(lblNextPatient)
                            .addComponent(lblNextReason)
                            .addComponent(jLabel2)
                            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(76, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel3)
                .addGap(35, 35, 35)
                .addComponent(jLabel2)
                .addGap(18, 18, 18)
                .addComponent(lblNextPatient)
                .addGap(18, 18, 18)
                .addComponent(jLabel4)
                .addGap(18, 18, 18)
                .addComponent(lblNextTime)
                .addGap(18, 18, 18)
                .addComponent(jLabel6)
                .addGap(18, 18, 18)
                .addComponent(lblNextReason)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        lblPending.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        lblPending.setText("Pending Approvals");

        JTextPendingApproval.setColumns(20);
        JTextPendingApproval.setRows(5);
        jScrollPane6.setViewportView(JTextPendingApproval);

        jLabel5.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        jLabel5.setText("Stock");

        JTextStock.setColumns(20);
        JTextStock.setRows(5);
        jScrollPane7.setViewportView(JTextStock);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(36, 36, 36)
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(24, 24, 24)
                                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 408, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 408, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(60, 60, 60)
                        .addComponent(lblPending)))
                .addGap(0, 109, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(lblPending)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34)
                .addComponent(jLabel5)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(42, Short.MAX_VALUE))
        );

        btnFindPatient.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        btnFindPatient.setText("Find Patient");
        btnFindPatient.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFindPatientActionPerformed(evt);
            }
        });

        btnReports.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        btnReports.setText("Reports");
        btnReports.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReportsActionPerformed(evt);
            }
        });

        lblDate.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        lblDate.setText("Date");

        btnAppointments.setFont(new java.awt.Font("Times New Roman", 0, 14)); // NOI18N
        btnAppointments.setText("Appointments");
        btnAppointments.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAppointmentsActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(53, 53, 53)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(65, 65, 65)
                                .addComponent(btnFindPatient, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(btnLogout))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 131, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel1)
                                .addGap(435, 435, 435))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(btnAppointments, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(126, 126, 126)
                                .addComponent(btnReports, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(141, 141, 141))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblDoctorHeader, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 244, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(315, 315, 315)
                                .addComponent(lblDate))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(37, 37, 37)
                                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addContainerGap())))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblDate))
                        .addGap(31, 31, 31))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(27, 27, 27)
                                .addComponent(btnLogout))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(67, 67, 67)
                                .addComponent(lblDoctorHeader)))
                        .addGap(23, 23, 23)))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnAppointments, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnFindPatient, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnReports, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLogoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogoutActionPerformed
        // TODO add your handling code here:
        this.dispose();
    }//GEN-LAST:event_btnLogoutActionPerformed

    private void btnFindPatientActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFindPatientActionPerformed
        // TODO add your handling code here:
        new Doctor_medical_records_check(svc.getDoctorId()).setVisible(true);
    }//GEN-LAST:event_btnFindPatientActionPerformed

    private void btnPrescribeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrescribeActionPerformed

    }//GEN-LAST:event_btnPrescribeActionPerformed

    private void btnReportsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReportsActionPerformed
        // TODO add your handling code here:
        new Doctor_generate_med_report(doctorId).setVisible(true);
    }//GEN-LAST:event_btnReportsActionPerformed

    private void btnAppointmentsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAppointmentsActionPerformed
        // TODO add your handling code here:
        // from Dashboard "Appointments" button:
        new Doctor_appointment(this.doctorId).setVisible(true);
        dispose();

    }//GEN-LAST:event_btnAppointmentsActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
    java.awt.EventQueue.invokeLater(() -> {
        new Doctor_dashboard().setVisible(true);
    });
}



    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextArea JTextPendingApproval;
    private javax.swing.JTextArea JTextStock;
    private javax.swing.JButton btnAppointments;
    private javax.swing.JButton btnFindPatient;
    private javax.swing.JButton btnLogout;
    private javax.swing.JButton btnPrescribe;
    private javax.swing.JButton btnReports;
    private javax.swing.JButton jButton3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JTextPane jTextPane2;
    private javax.swing.JTextPane jTextPendingApproval;
    private javax.swing.JTextPane jTextStock;
    private javax.swing.JLabel lblDate;
    private javax.swing.JLabel lblDoctorHeader;
    private javax.swing.JLabel lblNextPatient;
    private javax.swing.JLabel lblNextReason;
    private javax.swing.JLabel lblNextTime;
    private javax.swing.JLabel lblPending;
    private javax.swing.JLabel lblStock1;
    private javax.swing.JLabel lblStock2;
    private javax.swing.JTextPane txtPendingApproval;
    private javax.swing.JTextPane txtStock;
    // End of variables declaration//GEN-END:variables
}
