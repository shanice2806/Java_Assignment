/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package assignment;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JScrollPane;
import javax.swing.JOptionPane;



/**
 *
 * @author Amirul
 */
public class Doctor_med_prescribe extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Doctor_med_prescribe.class.getName());
    private final Doctor svc = new Doctor("data", "D001");
    private Doctor.Patient currentPatient;
    private Doctor.Prescription currentRx;
    
    private final java.time.format.DateTimeFormatter DMY = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private void fillPatientInfo(Doctor.Patient p) {
    // safely handle nulls
    if (p == null) {
        lblPatientName.setText("-");
        lblPatientAllergy.setText("-");
        lblPatientCondition.setText("-");
    }
    }
    /**
     * Creates new form Doctor_med_prescribe
     */
    public Doctor_med_prescribe() {
        initComponents();
        initOptionsPopup();
        txtFindPatient.addActionListener(e -> btnSearch.doClick());
    }
    private JPopupMenu optionsMenu;
    private void initOptionsPopup(){
        optionsMenu = new JPopupMenu();

        JMenuItem mDash = new JMenuItem("Dashboard");
        mDash.addActionListener(e -> { new Doctor_dashboard().setVisible(true); dispose(); });

        JMenuItem mRecords = new JMenuItem("Medical Records");
        mRecords.addActionListener(e -> new Doctor_medical_records_check().setVisible(true));

        JMenuItem mReport = new JMenuItem("Medical Report");
        mReport.addActionListener(e -> new Doctor_generate_med_report().setVisible(true));

        JMenuItem mAppts = new JMenuItem("Appointments");
        mAppts.addActionListener(e -> new Doctor_appointment().setVisible(true));

        optionsMenu.add(mDash);
        optionsMenu.add(mRecords);
        optionsMenu.add(mReport);
        optionsMenu.add(mAppts);

        btnMenu.addActionListener(ev -> optionsMenu.show(btnMenu, 0, btnMenu.getHeight()));
    }

    private void clearPatientPanel() {
    lblPatientName.setText("-");
    lblPatientAllergy.setText("-");
    lblPatientCondition.setText("-");
    }

private void fillPatientPanel(Doctor.Patient p) {
    lblPatientName.setText(nz(p.name != null ? p.name : p.name));
    lblPatientAllergy.setText(nz(p.allergy));
    lblPatientCondition.setText(nz(p.conditions != null ? p.conditions : p.conditions));
}

private void setCombo(JComboBox<?> combo, String value) {
    if (value == null) return;
    combo.setSelectedItem(value);
}

private static String nz(String s) { return (s == null || s.isEmpty()) ? "-" : s; }
private Doctor.Patient pickPatient(java.util.List<Doctor.Patient> list) {
    // what to show in the list
    String[] display = list.stream()
            .map(p -> String.format("%s  —  %s", p.id, p.name))
            .toArray(String[]::new);

    JList<String> jlist = new JList<>(display);
    jlist.setVisibleRowCount(Math.min(8, display.length));
    JScrollPane sp = new JScrollPane(jlist);

    int res = JOptionPane.showConfirmDialog(
            this, sp, "Select Patient", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

    if (res == JOptionPane.OK_OPTION) {
        int idx = jlist.getSelectedIndex();
        if (idx >= 0) return list.get(idx);
    }
    return null;
}
    private boolean validateBeforeSave() {
    if (currentPatient == null) {
        JOptionPane.showMessageDialog(this, "Find a patient first.");
        return false;
    }
    if (cmbMedName.getSelectedItem() == null) {
        JOptionPane.showMessageDialog(this, "Select a medicine.");
        return false;
    }

   
    String allergies = (lblPatientAllergy.getText() == null) ? "" : lblPatientAllergy.getText();
    String med = String.valueOf(cmbMedName.getSelectedItem());
    if (!allergies.isEmpty() && allergies.toLowerCase().contains(med.toLowerCase())) {
        int r = JOptionPane.showConfirmDialog(
                this,
                "This patient has an allergy that may conflict with the selected medicine.\nProceed anyway?",
                "Allergy Warning",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
        if (r != JOptionPane.YES_OPTION) return false;
    }

    return true;

}

    // --- Helper: collect all prescription details from form ---
private Doctor.Prescription collectPrescriptionData() {
    if (currentPatient == null) return null;

    Doctor.Prescription rx = new Doctor.Prescription();

    rx.patientId    = currentPatient.id;
    rx.doctorId     = svc.getDoctorId();   // adjust if your Doctor class stores differently
    rx.medicineName     = String.valueOf(cmbMedName.getSelectedItem());
    rx.dosage       = String.valueOf(cmbDosage.getSelectedItem());
    rx.frequency    = String.valueOf(cmbFrequency.getSelectedItem());
    rx.instructions = String.valueOf(cmbInstructions.getSelectedItem());
    rx.startDate    = String.valueOf(cmbStartDate.getSelectedItem());

    // optional extra combo for end date
    if (cmbStartDate != null) {
        rx.endDate = String.valueOf(cmbStartDate.getSelectedItem());
    }

    rx.preDate        = java.time.LocalDate.now().toString();
    rx.quantity       = "1";          // default if not filled
    rx.dispenseStatus = "PENDING";
    rx.therapyStatus  = "ACTIVE";

    return rx;
}
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel9 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        btnHome = new javax.swing.JButton();
        btnMenu = new javax.swing.JButton();
        btnCancelPrescription = new javax.swing.JButton();
        btnSavePrescription = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        lblPatientInfo = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        lblFrequency = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        lblPatientName = new javax.swing.JLabel();
        cmbMedName = new javax.swing.JComboBox<>();
        cmbDosage = new javax.swing.JComboBox<>();
        cmbFrequency = new javax.swing.JComboBox<>();
        cmbInstructions = new javax.swing.JComboBox<>();
        cmbStartDate = new javax.swing.JComboBox<>();
        cmbEndDate = new javax.swing.JComboBox<>();
        lblPatientAllergy = new javax.swing.JLabel();
        lblPatientCondition = new javax.swing.JLabel();
        txtFindPatient = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        btnAddPrescription = new javax.swing.JButton();

        jLabel9.setText("jLabel9");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(194, 208, 223));

        jPanel1.setBackground(new java.awt.Color(194, 208, 223));

        btnHome.setText("Home");
        btnHome.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHomeActionPerformed(evt);
            }
        });

        btnMenu.setText("Menu");

        btnCancelPrescription.setText("Cancel");
        btnCancelPrescription.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelPrescriptionActionPerformed(evt);
            }
        });

        btnSavePrescription.setText("Save Prescription");
        btnSavePrescription.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSavePrescriptionActionPerformed(evt);
            }
        });

        lblPatientInfo.setText("Patient Info");

        jLabel3.setText("Medicine");

        jLabel4.setText("Dosage");

        lblFrequency.setText("Frequency");

        jLabel6.setText("Instructions");

        jLabel7.setText("Start Date");

        lblPatientName.setText("Name");

        cmbMedName.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cmbDosage.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cmbFrequency.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cmbInstructions.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cmbStartDate.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cmbEndDate.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        lblPatientAllergy.setText("Allergies");

        lblPatientCondition.setText("Conditions");

        txtFindPatient.setText("Find Patient");

        btnSearch.setText("Search");
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblPatientName)
                            .addComponent(lblPatientAllergy)
                            .addComponent(lblPatientCondition))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 81, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel4)
                            .addComponent(jLabel3)
                            .addComponent(lblFrequency)
                            .addComponent(jLabel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(37, 37, 37)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(cmbMedName, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbDosage, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbFrequency, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbInstructions, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(cmbStartDate, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addComponent(cmbEndDate, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblPatientInfo)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(txtFindPatient, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnSearch)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(7, 7, 7)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtFindPatient, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearch))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblPatientInfo)
                .addGap(27, 27, 27)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(cmbMedName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPatientName))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(cmbDosage, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPatientAllergy))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblFrequency)
                    .addComponent(cmbFrequency, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblPatientCondition))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(cmbInstructions, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(cmbStartDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbEndDate, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(17, Short.MAX_VALUE))
        );

        jLabel1.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel1.setText("Prescribe Medications");

        btnAddPrescription.setText("Add Prescription");
        btnAddPrescription.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddPrescriptionActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(btnHome)
                .addGap(126, 126, 126)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnMenu)
                .addGap(44, 44, 44))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(172, 172, 172)
                        .addComponent(btnCancelPrescription)
                        .addGap(77, 77, 77)
                        .addComponent(btnSavePrescription)
                        .addGap(50, 50, 50)
                        .addComponent(btnAddPrescription, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(94, 94, 94)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(56, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnHome)
                    .addComponent(btnMenu)
                    .addComponent(jLabel1))
                .addGap(18, 18, 18)
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCancelPrescription)
                    .addComponent(btnSavePrescription)
                    .addComponent(btnAddPrescription))
                .addGap(21, 21, 21))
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

    private void btnHomeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHomeActionPerformed
        // TODO add your handling code here:
        new Doctor_dashboard().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnHomeActionPerformed

    private void btnSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchActionPerformed
        // TODO add your handling code here:
        String key = txtFindPatient.getText().trim();
    if (key.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Type a patient name or ID.");
        txtFindPatient.requestFocus();
        return;
    }

    Doctor.Patient p = svc.findPatient(key);
java.util.List<Doctor.Patient> matches =
        (p == null) ? java.util.Collections.emptyList() : java.util.List.of(p);


    if (matches.isEmpty()) {
        clearPatientPanel();
        JOptionPane.showMessageDialog(this, "No matching patient found.");
        return;
    }
    Doctor.Patient selected;
    if (matches.size() == 1) {
        selected = matches.get(0);
    } else {
        selected = pickPatient(matches);   // show a small picker dialog
        if (selected == null) {
            // user cancelled the picker
            return;
        }
    }

    currentPatient = selected;
    fillPatientPanel(currentPatient);

    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnCancelPrescriptionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelPrescriptionActionPerformed
        // TODO add your handling code here:
        int r = JOptionPane.showConfirmDialog(
            this,
            "Cancel changes?",
            "Confirm",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE);

    if (r == JOptionPane.OK_OPTION) {
        new Doctor_dashboard().setVisible(true);
        dispose();
    }
    }//GEN-LAST:event_btnCancelPrescriptionActionPerformed

    private void btnSavePrescriptionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSavePrescriptionActionPerformed
        // TODO add your handling code here:
        if (!validateBeforeSave()) return;

    Doctor.Prescription rx = collectPrescriptionData();
    if (rx == null) return;

    try {
        // Replace existing active prescription for this patient & same medicine (upsert)
        svc.saveOrUpdatePrescription(rx);
        currentRx = rx;   // remember what was saved
        JOptionPane.showMessageDialog(this, "Prescription saved.");
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Failed to save: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
    }//GEN-LAST:event_btnSavePrescriptionActionPerformed

    private void btnAddPrescriptionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddPrescriptionActionPerformed
        // TODO add your handling code here:

    if (!validateBeforeSave()) return;

    Doctor.Prescription rx = collectPrescriptionData();
    if (rx == null) return;

    try {
        svc.saveOrUpdatePrescription(rx);   // always append
        currentRx = rx;
        JOptionPane.showMessageDialog(this, "Prescription added.");
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Failed to add: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }


    }//GEN-LAST:event_btnAddPrescriptionActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new Doctor_med_prescribe().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAddPrescription;
    private javax.swing.JButton btnCancelPrescription;
    private javax.swing.JButton btnHome;
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnSavePrescription;
    private javax.swing.JButton btnSearch;
    private javax.swing.JComboBox<String> cmbDosage;
    private javax.swing.JComboBox<String> cmbEndDate;
    private javax.swing.JComboBox<String> cmbFrequency;
    private javax.swing.JComboBox<String> cmbInstructions;
    private javax.swing.JComboBox<String> cmbMedName;
    private javax.swing.JComboBox<String> cmbStartDate;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel lblFrequency;
    private javax.swing.JLabel lblPatientAllergy;
    private javax.swing.JLabel lblPatientCondition;
    private javax.swing.JLabel lblPatientInfo;
    private javax.swing.JLabel lblPatientName;
    private javax.swing.JTextField txtFindPatient;
    // End of variables declaration//GEN-END:variables
}
