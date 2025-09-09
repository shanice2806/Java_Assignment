package assignment;
/*
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */



import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 *
 * @author Amirul
 */
public class Doctor_appointment extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Doctor_appointment.class.getName());
    private final Doctor svc ;
    private final String doctorId;
    private String specialization;
    private String doctorName;
    private DefaultTableModel apptModel;
    private static final String DELIM = "\\|";
    private java.util.List<Doctor.Appointment> current = java.util.Collections.emptyList();
    // at the top of Doctor_appointment
    private static final java.time.format.DateTimeFormatter DMY       =
        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"); // for dates in table
    private static final java.time.format.DateTimeFormatter HM        =
        java.time.format.DateTimeFormatter.ofPattern("HH:mm");     // for times in table
    private static final java.time.format.DateTimeFormatter DATE_OPT  =
        java.time.format.DateTimeFormatter.ISO_LOCAL_DATE;         // for combo items (yyyy-MM-dd)


    /**
     * Creates new form Doctor_appointment
     */
    public Doctor_appointment() {
        this("D000");
}
    public Doctor_appointment(String doctorId){
        this.doctorId = doctorId;
        this.svc = new Doctor(Doctor.DEFAULT_BASE,doctorId);
        initComponents();
        
        setLocationRelativeTo(null);
        initTable();
        initDateCombos();
        reloadAppointments(null, null);
        initOptionsPopup(); // for btnOptions
        System.out.println("[DEBUG] Appointments for doctorId=" + doctorId);

    }
    private void initTable() {
        apptModel = new DefaultTableModel(new Object[]{"Appt ID","Patient","Date","Time","Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblAppts.setModel(apptModel);
    }
    private void reloadAppointments(java.time.LocalDate from, java.time.LocalDate to) {
    apptModel.setRowCount(0);

    java.util.List<Doctor.Appointment> list = svc.listAppointments(from, to);
    for (Doctor.Appointment a : list) {
        // split the LocalDateTime safely
        java.time.LocalDate d = (a.dateTime == null) ? null : a.dateTime.toLocalDate();
        java.time.LocalTime t = (a.dateTime == null) ? null : a.dateTime.toLocalTime();

        String dateStr = (d == null) ? "-" : d.format(DMY);   // <-- DATE FORMATTER on LocalDate
        String timeStr = (t == null) ? "-" : t.format(HM);    // <-- TIME FORMATTER on LocalTime

        String patientName = svc.getPatientName(a.patientId);

        apptModel.addRow(new Object[]{
                a.id, patientName, dateStr, timeStr, a.status
        });
    }
}

    
    private void initDateCombos() {
    cmbFrom.removeAllItems();
    cmbTo.removeAllItems();
    cmbFrom.addItem("All");
    cmbTo.addItem("All");

    for (java.time.LocalDate d : svc.distinctAppointmentDates()) {
        String s = d.format(DATE_OPT);    // yyyy-MM-dd
        cmbFrom.addItem(s);
        cmbTo.addItem(s);
    }
}

// unchanged; parse with the same DATE_OPT used above
    private java.time.LocalDate parseComboDate(javax.swing.JComboBox<String> combo) {
    Object sel = combo.getSelectedItem();
    if (sel == null) return null;
    String s = sel.toString();
    if ("All".equalsIgnoreCase(s)) return null;
    try { return java.time.LocalDate.parse(s, DATE_OPT); }
    catch (Exception ignore) { return null; }
}
    


    private void refreshTable() {
    if (apptModel == null) return;                          // safety
    if (current == null) current = java.util.List.of(); // never null

    apptModel.setRowCount(0);

    for (Doctor.Appointment a : current) {
        String date = (a.dateTime == null)
                ? "-"
                : a.dateTime.toLocalDate().format(DMY);          // e.g., dd/MM/yyyy

        String time = (a.dateTime == null)
                ? "-"
                : a.dateTime.toLocalTime().format(HM);     // e.g., HH:mm

        apptModel.addRow(new Object[]{
                a.id,
                svc.getPatientName(a.patientId),
                date,
                time,
                nz(a.status)                                       // "-" if null/blank
        });
    }
}

    private static String nz(String s) {
    return (s == null || s.isBlank()) ? "-" : s;
}

    private JPopupMenu optionsMenu;
    private void initOptionsPopup(){
        optionsMenu = new JPopupMenu();

        JMenuItem mDash = new JMenuItem("Dashboard");
        mDash.addActionListener(e -> { new Doctor_dashboard().setVisible(true); dispose(); });

        JMenuItem mRecords = new JMenuItem("Medical Records");
        mRecords.addActionListener(e -> new Doctor_medical_records_check().setVisible(true));

        JMenuItem mReport = new JMenuItem("Medical Report");
        mReport.addActionListener(e -> new Doctor_generate_med_report(doctorId).setVisible(true));



        optionsMenu.add(mDash);
        optionsMenu.add(mRecords);
        optionsMenu.add(mReport);
        btnOptions.addActionListener(ev -> optionsMenu.show(btnOptions, 0, btnOptions.getHeight()));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        btnHome = new javax.swing.JButton();
        btnOptions = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        cmbFrom = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        cmbTo = new javax.swing.JComboBox<>();
        btnSearch = new javax.swing.JButton();
        btnConfirm = new javax.swing.JButton();
        btnComplete = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblAppts = new javax.swing.JTable();

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 471, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 265, Short.MAX_VALUE)
        );

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(194, 208, 223));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel1.setText("Appointments");

        btnHome.setText("Home");
        btnHome.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHomeActionPerformed(evt);
            }
        });

        btnOptions.setText("Options");

        jLabel2.setText("Date From");

        cmbFrom.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbFrom.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbFromActionPerformed(evt);
            }
        });

        jLabel3.setText("Date to");

        cmbTo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbTo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbToActionPerformed(evt);
            }
        });

        btnSearch.setText("Search");
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchActionPerformed(evt);
            }
        });

        btnConfirm.setText("Confirm");
        btnConfirm.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnConfirmActionPerformed(evt);
            }
        });

        btnComplete.setText("Complete");
        btnComplete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCompleteActionPerformed(evt);
            }
        });

        btnCancel.setText("Cancel");
        btnCancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelActionPerformed(evt);
            }
        });

        tblAppts.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"XXX", "xx/xx/xxxx", "xx:xx xx", "Confirmed"},
                {"XXX", "xx/xx/xxxx", "xx:xx xx", "Pending "},
                {"XXX", "xx/xx/xxxx", "xx:xx xx", "Cancelled"},
                {null, null, null, null}
            },
            new String [] {
                "Patient", "Date", "Time", "Status"
            }
        ));
        jScrollPane1.setViewportView(tblAppts);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addComponent(btnHome, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(229, 229, 229)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnOptions, javax.swing.GroupLayout.PREFERRED_SIZE, 97, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(58, 58, 58))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(163, 163, 163)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(cmbFrom, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jLabel3)
                        .addGap(18, 18, 18)
                        .addComponent(cmbTo, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(32, 32, 32)
                        .addComponent(btnSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(96, 96, 96)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 698, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(106, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(150, 150, 150)
                .addComponent(btnConfirm, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnComplete, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(130, 130, 130)
                .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(156, 156, 156))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnHome, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel1))
                    .addComponent(btnOptions, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cmbFrom, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(cmbTo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearch))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 387, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnConfirm, javax.swing.GroupLayout.DEFAULT_SIZE, 40, Short.MAX_VALUE)
                    .addComponent(btnComplete, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnCancel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(39, 39, 39))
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

    private void cmbFromActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFromActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbFromActionPerformed

    private void cmbToActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbToActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbToActionPerformed

    private void btnHomeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHomeActionPerformed
        // TODO add your handling code here:
        new Doctor_dashboard().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnHomeActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        // TODO add your handling code here:
        java.time.LocalDate from = parseComboDate(cmbFrom);
    java.time.LocalDate to   = parseComboDate(cmbTo);
    current = svc.listAppointments(from, to);
    refreshTable();
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnConfirmActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnConfirmActionPerformed
        // TODO add your handling code here:
        // Confirm button
        int row = tblAppts.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select an appointment."); return; }

        String apptId = apptModel.getValueAt(row, 0).toString(); // hidden/first col = ID
        boolean ok = Doctor.updateAppointmentStatus(apptId, "CONFIRMED");  // or COMPLETED / CANCELLED
        if (!ok) {
        JOptionPane.showMessageDialog(this, "Could not update status.");
        return;
}

        svc.applySessionOverlayToMemory(apptId);  // <<< update the in-memory row
        btnSearchActionPerformed(null);           // <<< refresh the table



    }//GEN-LAST:event_btnConfirmActionPerformed

    private void btnCompleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCompleteActionPerformed
        // TODO add your handling code here:
        // Complete button (same pattern)
        int row = tblAppts.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select an appointment."); return; }

        String apptId = apptModel.getValueAt(row, 0).toString(); // hidden/first col = ID
        boolean ok = Doctor.updateAppointmentStatus(apptId, "COMPLETED");  // or COMPLETED / CANCELLED
        if (!ok) {
        JOptionPane.showMessageDialog(this, "Could not update status.");
        return;
}

        svc.applySessionOverlayToMemory(apptId);  // <<< update the in-memory row
        btnSearchActionPerformed(null);           // <<< refresh the table
           // your existing refresh



    }//GEN-LAST:event_btnCompleteActionPerformed

    private void btnCancelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelActionPerformed
        // TODO add your handling code here:
        int row = tblAppts.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select an appointment."); return; }

        String apptId = apptModel.getValueAt(row, 0).toString(); // hidden/first col = ID
        boolean ok = Doctor.updateAppointmentStatus(apptId, "CANCELLED");  // or COMPLETED / CANCELLED
        if (!ok) {
        JOptionPane.showMessageDialog(this, "Could not update status.");
        return;
}

        svc.applySessionOverlayToMemory(apptId);  // <<< update the in-memory row
        btnSearchActionPerformed(null);           // <<< refresh the table
           // your existing refresh



    }//GEN-LAST:event_btnCancelActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Doctor_appointment().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnComplete;
    private javax.swing.JButton btnConfirm;
    private javax.swing.JButton btnHome;
    private javax.swing.JButton btnOptions;
    private javax.swing.JButton btnSearch;
    private javax.swing.JComboBox<String> cmbFrom;
    private javax.swing.JComboBox<String> cmbTo;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblAppts;
    // End of variables declaration//GEN-END:variables
}
