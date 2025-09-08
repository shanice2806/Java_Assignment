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



    // ---- no-arg ctor for testing / NetBeans main ----
    public Doctor_dashboard() {
        this("D000", "Demo Doctor", "General");
    }

    // ---- real ctor used by Login ----
    public Doctor_dashboard(String doctorId, String name, String specialization) {
        this.svc = new Doctor(Doctor.DEFAULT_BASE, doctorId);
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.specialization = specialization;

        

        initComponents(); // build UI first
        try {
            afterInit();   // then load data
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
         String name = (doctorName == null || doctorName.isBlank()) ? "-" : doctorName;
    String spec = (specialization == null || specialization.isBlank()) ? "-" : specialization;

    lblDoctorHeader.setText("Dr. " + name + " - " + spec);
    lblDate.setText(java.time.LocalDate.now().toString());

        loadNextAppointment();
        loadPendingApprovals();
        loadLowStock();
    }

    /* =============== LEFT CARD =============== */
    private void loadNextAppointment() {
        List<Map<String,String>> appts = fhd.readFileAsTable("appointment.txt", DELIM);
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter tf = DateTimeFormatter.ofPattern("HH:mm");

        Map<String,String> next = appts.stream()
            .filter(a -> doctorId.equalsIgnoreCase(a.getOrDefault("DoctorID","")))
            .filter(a -> !"Cancelled".equalsIgnoreCase(a.getOrDefault("Status","")))
            .map(a -> {
                try {
                    LocalDate d = LocalDate.parse(a.getOrDefault("AppointmentDate",""), df);
                    LocalTime t = LocalTime.parse(a.getOrDefault("Time",""), tf);
                    a.put("_ldt", LocalDateTime.of(d, t).toString());
                } catch (Exception ignored) {}
                return a;
            })
            .filter(a -> a.containsKey("_ldt")
                      && LocalDateTime.parse(a.get("_ldt")).isAfter(LocalDateTime.now()))
            .sorted(Comparator.comparing(a -> LocalDateTime.parse(a.get("_ldt"))))
            .findFirst()
            .orElse(null);

        if (next == null) {
            lblNextPatient.setText("-");
            lblNextTime.setText("-");
            lblNextReason.setText("-");
            return;
        }

        String patientId = next.getOrDefault("PatientID", "");
        lblNextPatient.setText(fhd.getPatientName(patientId));
        lblNextTime.setText(next.getOrDefault("AppointmentDate","") + " " + next.getOrDefault("Time",""));
        lblNextReason.setText(next.getOrDefault("ReasonForVisit",""));
    }

    /* =============== MIDDLE CARD =============== */
    private void loadPendingApprovals() {
        List<Map<String,String>> pres = fhd.readFileAsTable("prescription.txt", DELIM);

        List<String> lines = pres.stream()
            .filter(p -> doctorId.equalsIgnoreCase(p.getOrDefault("doctorID","")))
            .filter(p -> "PENDING".equalsIgnoreCase(p.getOrDefault("dispenseStatus","")))
            .limit(10)
            .map(p -> String.format("%s • %s • qty %s",
                fhd.getPatientName(p.getOrDefault("patientID","")),
                fhd.getMedicineName(p.getOrDefault("itemID","")),
                p.getOrDefault("quantity","")))
            .collect(Collectors.toList());

        if (lines.isEmpty()) lines = List.of("No pending approvals.");
        JTextPendingApproval.setText(String.join("\n", lines));
    }

    /* =============== RIGHT CARD =============== */
    private void loadLowStock() {
        List<Map<String,String>> supplies  = fhd.readFileAsTable("supplies.txt",  DELIM);
        List<Map<String,String>> inventory = fhd.readFileAsTable("inventory.txt", DELIM);

        Map<String,Integer> qtyByItem = new HashMap<>();
        for (Map<String,String> inv : inventory) {
            String id = inv.getOrDefault("itemID","");
            int q = parseInt(inv.getOrDefault("quantity","0"));
            qtyByItem.merge(id, q, Integer::sum);
        }

        List<String> lines = new ArrayList<>();
        for (Map<String,String> s : supplies) {
            String id = s.getOrDefault("itemID","");
            int qty = qtyByItem.getOrDefault(id, 0);
            int reorder = parseInt(s.getOrDefault("reorderLevel","0"));
            if (qty <= reorder) {
                lines.add(String.format("%s • %d left (≤ %d)",
                    s.getOrDefault("name","(unknown)"), qty, reorder));
            }
        }
        if (lines.isEmpty()) lines = List.of("All stocks healthy.");
        JTextStock.setText(String.join("\n", lines));
    }

    private static int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return 0; }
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
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        btnLogout = new javax.swing.JButton();
        lblDoctorHeader = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        lblNextPatient = new javax.swing.JLabel();
        lblNextTime = new javax.swing.JLabel();
        lblNextReason = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        lblPending = new javax.swing.JLabel();
        jScrollPane6 = new javax.swing.JScrollPane();
        JTextPendingApproval = new javax.swing.JTextArea();
        jPanel4 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        lblStock1 = new javax.swing.JLabel();
        lblStock2 = new javax.swing.JLabel();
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

        lblDoctorHeader.setFont(new java.awt.Font("Times New Roman", 0, 12)); // NOI18N
        lblDoctorHeader.setText("Dr . Xxx - Cardiology");

        jLabel3.setFont(new java.awt.Font("Times New Roman", 0, 12)); // NOI18N
        jLabel3.setText("Next Appointment");

        lblNextPatient.setText("Patient");

        lblNextTime.setText("Time");

        lblNextReason.setText("Reason");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNextTime)
                            .addComponent(lblNextPatient)
                            .addComponent(lblNextReason)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(66, 66, 66)
                        .addComponent(jLabel3)))
                .addContainerGap(76, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel3)
                .addGap(48, 48, 48)
                .addComponent(lblNextPatient)
                .addGap(38, 38, 38)
                .addComponent(lblNextTime)
                .addGap(37, 37, 37)
                .addComponent(lblNextReason)
                .addContainerGap(209, Short.MAX_VALUE))
        );

        lblPending.setFont(new java.awt.Font("Times New Roman", 0, 12)); // NOI18N
        lblPending.setText("Pending Approvals");

        JTextPendingApproval.setColumns(20);
        JTextPendingApproval.setRows(5);
        jScrollPane6.setViewportView(JTextPendingApproval);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(60, 60, 60)
                        .addComponent(lblPending, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(36, 36, 36)
                        .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(34, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblPending)
                .addGap(33, 33, 33)
                .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 64, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel5.setFont(new java.awt.Font("Times New Roman", 0, 12)); // NOI18N
        jLabel5.setText("Stock");

        lblStock1.setText("Paracetamol");

        lblStock2.setText("jLabel4");

        JTextStock.setColumns(20);
        JTextStock.setRows(5);
        jScrollPane7.setViewportView(JTextStock);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(0, 53, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(lblStock2, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lblStock1)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(87, 87, 87))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                        .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(45, 45, 45))))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel5)
                .addGap(18, 18, 18)
                .addComponent(lblStock1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblStock2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 54, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        btnFindPatient.setText("Find Patient");
        btnFindPatient.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFindPatientActionPerformed(evt);
            }
        });

        btnReports.setText("Reports");
        btnReports.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReportsActionPerformed(evt);
            }
        });

        lblDate.setText("Date");

        btnAppointments.setFont(new java.awt.Font("Times New Roman", 0, 12)); // NOI18N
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
                            .addComponent(btnLogout)
                            .addComponent(lblDoctorHeader))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel1)
                                .addGap(435, 435, 435))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(btnAppointments, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(134, 134, 134)
                                .addComponent(btnReports, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(141, 141, 141))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(37, 37, 37)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(48, 48, 48)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblDate)
                            .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addContainerGap(49, Short.MAX_VALUE))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(btnLogout)
                        .addGap(56, 56, 56))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addComponent(lblDoctorHeader)
                                .addGap(23, 23, 23))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lblDate))
                                .addGap(31, 31, 31)))))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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
        // TODO add your handling code here:
        new Doctor_med_prescribe("D000").setVisible(true);
    }//GEN-LAST:event_btnPrescribeActionPerformed

    private void btnReportsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnReportsActionPerformed
        // TODO add your handling code here:
        new Doctor_generate_med_report().setVisible(true);
    }//GEN-LAST:event_btnReportsActionPerformed

    private void btnAppointmentsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAppointmentsActionPerformed
        // TODO add your handling code here:
        new Doctor_appointment().setVisible(true);
    }//GEN-LAST:event_btnAppointmentsActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
    java.awt.EventQueue.invokeLater(() -> {
        new Doctor_dashboard("D000", "Demo Doctor", "General").setVisible(true);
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
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel5;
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
