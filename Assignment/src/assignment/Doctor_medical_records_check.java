/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package assignment;

import assignment.Doctor_dashboard;
import assignment.Doctor_generate_med_report;
import assignment.Doctor_med_prescribe;
import assignment.Doctor.MedicalRecord;
import assignment.Doctor.Prescription;
import assignment.Doctor.Patient;
import javax.swing.*;
import java.util.*;
import java.awt.event.*;
/**
 *
 * @author Amirul
 */
public class Doctor_medical_records_check extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Doctor_medical_records_check.class.getName());
    private final Doctor svc;
    private Doctor.Patient currentPatient;
    private Doctor.Prescription currentRx;
    private Doctor.MedicalRecord currentRecord;
    private void fillPatientInfo(Doctor.Patient p) {
    // safely handle nulls
    if (p == null) {
        lblName.setText("-");
        lblGender.setText("-");
        lblDOB.setText("-");
        lblContact.setText("-");
        lblConditions.setText("-");
        lblAllergy.setText("-");
        return;
    }
    lblName.setText(nz(p.name));
    lblGender.setText(nz(p.gender));
    lblDOB.setText(nz(p.dob));
    lblContact.setText(nz(p.contact_no));
    lblConditions.setText(nz(p.conditions));
    lblAllergy.setText(nz(p.allergy));
}

    private void fillMedicalRecord(Doctor.MedicalRecord r) {
    if (r == null) {
        lblDiagnosis.setText("-");
        lblTreatment.setText("-");
        lblNote.setText("-");
        lblFollowup.setText("-");
        lblLabtest.setText("-");
        lblReferral.setText("-");
        lblStatus.setText("-");
        return;
    }
    lblDiagnosis.setText(nz(r.diagnosis));
    lblTreatment.setText(nz(r.treatmentPlan));
    lblNote.setText(nz(r.doctorNote));
    lblFollowup.setText(nz(r.followUpRequired));
    lblLabtest.setText(nz(r.labTestRequired));
    lblReferral.setText(nz(r.referralNeeded));
    lblStatus.setText(nz(r.recordStatus));
}

    private void fillPrescription(Doctor.Prescription rx) {
    if (rx == null) {
        lblMedicine.setText("-");
        lblDosage.setText("-");
        lblFrequency.setText("-");
        lblQuantity.setText("-");
        lblInstructions.setText("-");
        lblStatusPrescriptions.setText("-");
        return;
    }
    lblMedicine.setText(nz(rx.medicineName));
    lblDosage.setText(nz(rx.dosage));
    lblFrequency.setText(nz(rx.frequency));
    lblQuantity.setText(nz(rx.quantity));
    lblInstructions.setText(nz(rx.instructions));
    lblStatusPrescriptions.setText(nz(rx.dispenseStatus));
}

    private String nz(String s){ return (s==null||s.isEmpty()) ? "-" : s; }




    

    /**
     * Creates new form Doctor_medical_records_check
     */
    public Doctor_medical_records_check(String doctorId) {
        this.svc = new Doctor(Doctor.DEFAULT_BASE);
        

        initComponents();
        setLocationRelativeTo(null);
        

        initOptionsPopup();
        btnSearch.addActionListener(e -> doSearch());
        txtSearchPatient.addActionListener(e -> doSearch());
    }
    private void doSearch() {
        String key = txtSearchPatient.getText().trim();
    if (key.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Enter a Patient ID ");
        txtSearchPatient.requestFocus();
        return;
    }
     Doctor.Patient p = svc.findPatient(key);

    if (p != null) {
        fillMedicalRecord(svc.latestMedicalRecord(p.id));
        fillPrescription(svc.latestPrescription(p.id));
    } else {
        fillMedicalRecord(null);
        fillPrescription(null);
        JOptionPane.showMessageDialog(this, "Patient not found.");
    
    }

    // populate the three panels
    currentPatient = p;
    fillPatientInfo(p);
    
    String patientId = p.id;
    fillMedicalRecord(svc.latestMedicalRecord(p.id));
    fillPrescription(svc.latestPrescription(p.id));





}
    public Doctor_medical_records_check(){
        this("D000");
    }
    private JPopupMenu optionsMenu;
    private void initOptionsPopup(){
        optionsMenu = new JPopupMenu();

        JMenuItem mDash = new JMenuItem("Dashboard");
        mDash.addActionListener(e -> { new Doctor_dashboard().setVisible(true); dispose(); });

        JMenuItem mAppt = new JMenuItem ("Appointments");
        mAppt.addActionListener (e -> new Doctor_appointment().setVisible(true));

        JMenuItem mReport = new JMenuItem("Medical Report");
        mReport.addActionListener(e -> new Doctor_generate_med_report().setVisible(true));

        JMenuItem mRx = new JMenuItem("Prescribe Medicine");
        mRx.addActionListener(e -> new Doctor_med_prescribe().setVisible(true));

        optionsMenu.add(mDash);
        optionsMenu.add(mReport);
        optionsMenu.add(mRx);
        optionsMenu.add(mAppt);

        btnMore.addActionListener(ev -> optionsMenu.show(btnMore, 0, btnMore.getHeight()));
    }
    
    
    

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel10 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        btnHome = new javax.swing.JButton();
        btnMore = new javax.swing.JButton();
        txtSearchPatient = new javax.swing.JTextField();
        btnSearch = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        lblName = new javax.swing.JLabel();
        lblGender = new javax.swing.JLabel();
        lblDOB = new javax.swing.JLabel();
        lblContact = new javax.swing.JLabel();
        lblConditions = new javax.swing.JLabel();
        btnEditPatientInfo = new javax.swing.JButton();
        lblAllergy = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        btnEditRecords = new javax.swing.JButton();
        lblDiagnosis = new javax.swing.JLabel();
        lblTreatment = new javax.swing.JLabel();
        lblNote = new javax.swing.JLabel();
        lblFollowup = new javax.swing.JLabel();
        lblLabtest = new javax.swing.JLabel();
        lblReferral = new javax.swing.JLabel();
        lblStatus = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        lblMedicine = new javax.swing.JLabel();
        lblDosage = new javax.swing.JLabel();
        lblFrequency = new javax.swing.JLabel();
        lblQuantity = new javax.swing.JLabel();
        lblInstructions = new javax.swing.JLabel();
        lblStatusPrescriptions = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();

        jLabel10.setText("jLabel10");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(194, 208, 223));

        jPanel1.setBackground(new java.awt.Color(194, 208, 223));

        btnHome.setText("Home");
        btnHome.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHomeActionPerformed(evt);
            }
        });

        btnMore.setText("More");

        txtSearchPatient.setText("Search Patient");
        txtSearchPatient.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtSearchPatientActionPerformed(evt);
            }
        });

        btnSearch.setText("Search");
        btnSearch.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSearchActionPerformed(evt);
            }
        });

        jLabel2.setText("Patient Info");

        lblName.setText("Name");

        lblGender.setText("Gender");

        lblDOB.setText("DOB");

        lblContact.setText("Contact");

        lblConditions.setText("Conditions");

        btnEditPatientInfo.setText("Edit");
        btnEditPatientInfo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditPatientInfoActionPerformed(evt);
            }
        });

        lblAllergy.setText("Allergy");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(65, 65, 65)
                                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 67, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(15, 15, 15)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblGender)
                                    .addComponent(lblName)
                                    .addComponent(lblDOB)
                                    .addComponent(lblContact)
                                    .addComponent(lblConditions)
                                    .addComponent(lblAllergy))))
                        .addGap(0, 62, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnEditPatientInfo)))
                .addContainerGap())
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblName)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblGender)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblDOB)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblContact)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblConditions)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblAllergy)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnEditPatientInfo)
                .addContainerGap())
        );

        jLabel3.setText("Medical Records");

        btnEditRecords.setText("Edit");
        btnEditRecords.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditRecordsActionPerformed(evt);
            }
        });

        lblDiagnosis.setText("Diagnosis");

        lblTreatment.setText("Treatment Plan");

        lblNote.setText("Note");

        lblFollowup.setText("Follow-up");

        lblLabtest.setText("Lab Test");

        lblReferral.setText("Referral");

        lblStatus.setText("Status");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnEditRecords))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(49, 49, 49)
                                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel3Layout.createSequentialGroup()
                                .addGap(30, 30, 30)
                                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblDiagnosis)
                                    .addComponent(lblTreatment)
                                    .addComponent(lblNote)
                                    .addComponent(lblFollowup)
                                    .addComponent(lblLabtest)
                                    .addComponent(lblReferral)
                                    .addComponent(lblStatus))))
                        .addGap(0, 45, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblDiagnosis)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTreatment)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblNote)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblFollowup)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblLabtest)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblReferral)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblStatus)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 32, Short.MAX_VALUE)
                .addComponent(btnEditRecords)
                .addContainerGap())
        );

        jLabel4.setText("Patient Prescriptions");

        lblMedicine.setText("Medicine");

        lblDosage.setText("Dosage");

        lblFrequency.setText("Frequency");

        lblQuantity.setText("Quantity");

        lblInstructions.setText("Instructions");

        lblStatusPrescriptions.setText("Status");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(40, 40, 40)
                        .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(26, 26, 26)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblDosage)
                            .addComponent(lblMedicine)
                            .addComponent(lblFrequency)
                            .addComponent(lblQuantity)
                            .addComponent(lblInstructions)
                            .addComponent(lblStatusPrescriptions))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblMedicine)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblDosage)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblFrequency)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblQuantity)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblInstructions)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblStatusPrescriptions)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jLabel1.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel1.setText("Patient Medical Records");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(txtSearchPatient, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnSearch))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnHome)
                            .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel1))
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(128, 128, 128)
                                .addComponent(btnMore))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                .addContainerGap(15, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnHome)
                    .addComponent(btnMore)
                    .addComponent(jLabel1))
                .addGap(28, 28, 28)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtSearchPatient, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSearch))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(31, Short.MAX_VALUE))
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
    doSearch();
        
    }//GEN-LAST:event_btnSearchActionPerformed

    private void btnEditPatientInfoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditPatientInfoActionPerformed
        // TODO add your handling code here:
        EditPatientInfoDialog dlg = new EditPatientInfoDialog(this, true, svc,currentPatient);
        dlg.setVisible(true);
        dlg.setLocationRelativeTo(this);
        
        if (dlg.isSaved()) {
            currentPatient = dlg.getUpdatedPatient();
            fillPatientInfo(currentPatient);
        }
    }//GEN-LAST:event_btnEditPatientInfoActionPerformed

    private void btnEditRecordsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditRecordsActionPerformed
        // TODO add your handling code here:
        JOptionPane.showMessageDialog(this, " Edit Patient Records");
    }//GEN-LAST:event_btnEditRecordsActionPerformed

    private void txtSearchPatientActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtSearchPatientActionPerformed
        // TODO add your handling code here:
        doSearch();
    }//GEN-LAST:event_txtSearchPatientActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new Doctor_medical_records_check().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEditPatientInfo;
    private javax.swing.JButton btnEditRecords;
    private javax.swing.JButton btnHome;
    private javax.swing.JButton btnMore;
    private javax.swing.JButton btnSearch;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JLabel lblAllergy;
    private javax.swing.JLabel lblConditions;
    private javax.swing.JLabel lblContact;
    private javax.swing.JLabel lblDOB;
    private javax.swing.JLabel lblDiagnosis;
    private javax.swing.JLabel lblDosage;
    private javax.swing.JLabel lblFollowup;
    private javax.swing.JLabel lblFrequency;
    private javax.swing.JLabel lblGender;
    private javax.swing.JLabel lblInstructions;
    private javax.swing.JLabel lblLabtest;
    private javax.swing.JLabel lblMedicine;
    private javax.swing.JLabel lblName;
    private javax.swing.JLabel lblNote;
    private javax.swing.JLabel lblQuantity;
    private javax.swing.JLabel lblReferral;
    private javax.swing.JLabel lblStatus;
    private javax.swing.JLabel lblStatusPrescriptions;
    private javax.swing.JLabel lblTreatment;
    private javax.swing.JTextField txtSearchPatient;
    // End of variables declaration//GEN-END:variables
}
