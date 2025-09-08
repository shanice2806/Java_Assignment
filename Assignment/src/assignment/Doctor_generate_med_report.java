/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package assignment;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;

/**
 *
 * @author Amirul
 */
public class Doctor_generate_med_report extends javax.swing.JFrame {
    private final Doctor svc;
    private final String doctorId;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Doctor_generate_med_report.class.getName());
    private javax.swing.table.DefaultTableModel reportModel;
    private static final String DELIM = "\\|";
    private final File_Handling_Doctor fhd = new File_Handling_Doctor(Doctor.DEFAULT_BASE);
    
    


    
    /**
     * Creates new form Doctor_generate_med_report
     */
    public Doctor_generate_med_report(String doctorId) {

        
        this.doctorId = doctorId;
        initComponents();
        this.svc = new Doctor(Doctor.DEFAULT_BASE,(doctorId == null || doctorId.isBlank()) ? "ALL" : doctorId);
        initReportUI();
        
    }
    private void initReportUI() {

    reportModel = new javax.swing.table.DefaultTableModel(
        new Object[]{"Patient ID", "Name", "Gender", "Region", "Diagnosis", "Date"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    JtblReport.setModel(reportModel);
    initOptionsPopup();
        initFilterCombos();
        refreshReport();
    fillCombo(cmbCondition, new java.util.ArrayList<>(svc.distinctDiseases()));
    fillCombo(cmbGender,  java.util.Arrays.asList("All", "M", "F"));
    fillCombo(cmbRegion,  new java.util.ArrayList<>(svc.distinctRegions()));

java.awt.event.ItemListener l =
            e -> { if (e.getStateChange() == java.awt.event.ItemEvent.SELECTED) refreshReport(); };
    cmbCondition.addItemListener(l);
    cmbGender.addItemListener(l);
    cmbRegion.addItemListener(l);

    refreshReport();
}

// tiny helpers
private void fillCombo(javax.swing.JComboBox<String> combo, java.util.List<String> items) {
    combo.removeAllItems();
    combo.addItem("All");
    for (String s : items) combo.addItem(s); // sorted unique
}

private String sel(javax.swing.JComboBox<String> cb) {
    Object o = cb.getSelectedItem();
    return (o == null) ? "All" : o.toString();

    

    // First load

}
    private void initFilterCombos() {
    // disease / gender / region combos: cmbDisease, cmbGender, cmbRegion
    cmbCondition.removeAllItems();
    cmbCondition.addItem("All");
    for (String s : svc.distinctDiseases()) cmbCondition.addItem(s);
    
    cmbGender.removeAllItems();
    cmbGender.addItem("All");
    cmbGender.addItem("M");
    cmbGender.addItem("F");
    
    cmbRegion.removeAllItems();
    cmbRegion.addItem("All");
    for (String s : svc.distinctRegions()) cmbRegion.addItem(s);
    

    java.awt.event.ActionListener al = e -> refreshReport();
    cmbCondition.addActionListener(al);
    cmbGender.addActionListener(al);
    cmbRegion.addActionListener(al);
}
    // in Doctor_generate_med_report.java
private String getGender(String pid) {
    return svc.patientGender(pid);   // delegate to the service
}

    private void refreshReport() {
    reportModel.setRowCount(0);

    String cond   = (String) cmbCondition.getSelectedItem(); // disease
    String gender = (String) cmbGender.getSelectedItem();
    String region = (String) cmbRegion.getSelectedItem();

    java.util.List<Doctor.ReportRow> rows = svc.filterReport(cond, gender, region);

    for (Doctor.ReportRow r : rows) {
        reportModel.addRow(new Object[]{
            r.patientId, r.name, r.gender, r.region, r.diagnosis, r.date
        });
    }
}

    /* ==== helpers that feed the combos / report ==== */

// Replace your old file-reading version of this method
public java.util.List<String> distinctDiseases() {
    return new java.util.ArrayList<>(svc.distinctDiseases());
}

public java.util.List<String> distinctRegions() {
    return new java.util.ArrayList<>(svc.distinctRegions());
}


// New: use the service to resolve a patient's region from id
private String patientRegion(String pid) {
    return svc.patientRegion(pid);
}


    private JPopupMenu optionsMenu;
    private void initOptionsPopup(){
        optionsMenu = new JPopupMenu();

        JMenuItem mDash = new JMenuItem("Dashboard");
        mDash.addActionListener(e -> { new Doctor_dashboard().setVisible(true); dispose(); });

        JMenuItem mRecords = new JMenuItem("Medical Records");
        mRecords.addActionListener(e -> new Doctor_medical_records_check().setVisible(true));

        JMenuItem mAppt = new JMenuItem("Appointment");
        mAppt.addActionListener(e -> new Doctor_appointment().setVisible(true));



        optionsMenu.add(mDash);
        optionsMenu.add(mRecords);
        optionsMenu.add(mAppt);
        btnMenu.addActionListener(ev -> optionsMenu.show(btnMenu, 0, btnMenu.getHeight()));
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jComboBox2 = new javax.swing.JComboBox<>();
        jComboBox3 = new javax.swing.JComboBox<>();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jCheckBox1 = new javax.swing.JCheckBox();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        btnHome = new javax.swing.JButton();
        btnMenu = new javax.swing.JButton();
        cmbGender = new javax.swing.JComboBox<>();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jScrollPane3 = new javax.swing.JScrollPane();
        JtblReport = new javax.swing.JTable();
        btnExport = new javax.swing.JButton();
        btnPrint = new javax.swing.JButton();
        cmbRegion = new javax.swing.JComboBox<>();
        cmbCondition = new javax.swing.JComboBox<>();

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(jTable1);

        jCheckBox1.setText("My Patient Only");
        jCheckBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox1ActionPerformed(evt);
            }
        });

        jTextArea1.setColumns(20);
        jTextArea1.setRows(5);
        jScrollPane2.setViewportView(jTextArea1);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(194, 208, 223));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 0, 24)); // NOI18N
        jLabel1.setText("Medical Report");

        btnHome.setText("Home");
        btnHome.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHomeActionPerformed(evt);
            }
        });

        btnMenu.setText("Menu");

        cmbGender.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        JtblReport.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane3.setViewportView(JtblReport);

        jTabbedPane1.addTab("tab1", jScrollPane3);

        btnExport.setText("Export");
        btnExport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportActionPerformed(evt);
            }
        });

        btnPrint.setText("Print");
        btnPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrintActionPerformed(evt);
            }
        });

        cmbRegion.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cmbCondition.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addComponent(btnHome, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(228, 228, 228)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 81, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(65, 65, 65))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1)
                .addGap(14, 14, 14))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(178, 178, 178)
                .addComponent(btnExport, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 253, Short.MAX_VALUE)
                .addComponent(btnPrint, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(241, 241, 241))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(173, 173, 173)
                .addComponent(cmbCondition, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(cmbGender, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(cmbRegion, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnHome, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbGender, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbRegion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbCondition, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 381, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 30, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnPrint, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnExport, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(35, 35, 35))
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

    private void jCheckBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jCheckBox1ActionPerformed

    private void btnHomeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHomeActionPerformed
        // TODO add your handling code here:
        new Doctor_dashboard().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnHomeActionPerformed

    private void btnExportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportActionPerformed
        // TODO add your handling code here:
        javax.swing.JOptionPane.showMessageDialog(
        this, "Export successful.", "Export",
        javax.swing.JOptionPane.INFORMATION_MESSAGE
    );
    }//GEN-LAST:event_btnExportActionPerformed

    private void btnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrintActionPerformed
        // TODO add your handling code here:
        javax.swing.JOptionPane.showMessageDialog(
        this, "Print successful.", "Print",
        javax.swing.JOptionPane.INFORMATION_MESSAGE
    );
    }//GEN-LAST:event_btnPrintActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
    java.awt.EventQueue.invokeLater(() -> {
        String id = javax.swing.JOptionPane.showInputDialog(null, "Doctor ID:");
        if (id == null || id.isBlank()) id = "D001";   // fallback for testing
        new Doctor_generate_med_report(id).setVisible(true);
    });
}


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable JtblReport;
    private javax.swing.JButton btnExport;
    private javax.swing.JButton btnHome;
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnPrint;
    private javax.swing.JComboBox<String> cmbCondition;
    private javax.swing.JComboBox<String> cmbGender;
    private javax.swing.JComboBox<String> cmbRegion;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextArea jTextArea1;
    // End of variables declaration//GEN-END:variables
}
