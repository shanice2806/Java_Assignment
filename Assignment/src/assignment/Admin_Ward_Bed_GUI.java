/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package assignment;

import javax.swing.JOptionPane;

/**
 *
 * @author SHANICEWONG
 */
public class Admin_Ward_Bed_GUI extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Admin_Ward_Bed_GUI.class.getName());

    /**
     * Creates new form Admin_Ward_Bed_GUI
     */
    public Admin_Ward_Bed_GUI() {
        initComponents();
        loadAvaiBed();
        loadWardPatient();
    }
    
//LOAD AVAILABLE BED
private void loadAvaiBed() {
    // bed.txt structure:
    // bedID | wardID | bedNumber | bedType | status   (5 columns)
    String[][] bed = File_Handling.read("bed", 5);

    // Build the table model with all columns visible
    javax.swing.table.DefaultTableModel model =
        new javax.swing.table.DefaultTableModel(
            new Object[]{"Bed ID", "Ward ID", "Bed No", "Bed Type", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

    for (String[] r : bed) {
        if (r == null || r.length == 0) continue;

        // Normalize / trim
        String bedId   = (r.length > 0 && r[0] != null) ? r[0].trim() : "";
        String wardId  = (r.length > 1 && r[1] != null) ? r[1].trim() : "";
        String bedNo   = (r.length > 2 && r[2] != null) ? r[2].trim() : "";
        String bedType = (r.length > 3 && r[3] != null) ? r[3].trim() : "";
        String status  = (r.length > 4 && r[4] != null) ? r[4].trim() : "";

        // Only show AVAILABLE beds
        if (!"AVAILABLE".equalsIgnoreCase(status)) continue;

        model.addRow(new Object[]{ bedId, wardId, bedNo, bedType, status });
    }

    // Set into your top table (rename tblAB if your variable differs)
    tblAB.setModel(model);
    // Optional niceties:
    tblAB.setAutoCreateRowSorter(true);
    tblAB.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
}


//LOAD WARD PATIENT
private void loadWardPatient() {
    // bed_assignment: assignmentID | bedID | patientID | admissionDate | dischargeDate | status
    String[][] ba   = File_Handling.read("bed_assignment", 6);

    // bed:  bedID | wardID | bedNumber | bedType | status
    String[][] beds = File_Handling.read("bed", 5);

    // ward: wardID | wardName | wardType | floor | status
    String[][] wards= File_Handling.read("ward", 5);

    // bedID -> wardID
    java.util.Map<String,String> bedToWard = new java.util.HashMap<>();
    for (String[] r : beds) {
        if (r == null || r.length < 2) continue;
        String bedId  = Admin.t(r[0]);
        String wardId = Admin.t(r[1]);
        if (!bedId.isEmpty()) bedToWard.put(bedId, wardId);
    }

    // wardID -> floor (Ward Level)
    java.util.Map<String,String> wardToLevel = new java.util.HashMap<>();
    for (String[] r : wards) {
        if (r == null || r.length < 4) continue;
        String wardId = Admin.t(r[0]);
        String floor  = Admin.t(r[3]);
        if (!wardId.isEmpty()) wardToLevel.put(wardId, floor);
    }

    javax.swing.table.DefaultTableModel model =
        new javax.swing.table.DefaultTableModel(
            new Object[]{"Admission ID","Bed ID","Ward ID","Ward Level","Patient ID","Admission Date","Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

    for (String[] r : ba) {
        if (r == null || r.length < 6) continue;

        String admId = Admin.t(r[0]); // assignmentID (shown as Admission ID)
        String bedId = Admin.t(r[1]);
        String pid   = Admin.t(r[2]);
        String adm   = Admin.t(r[3]);
        String st    = Admin.t(r[5]);

        if (!"OCCUPIED".equalsIgnoreCase(st)) continue;

        String wardId = bedToWard.getOrDefault(bedId, "N/A");
        String level  = wardToLevel.getOrDefault(wardId, "N/A");

        model.addRow(new Object[]{ admId, bedId, wardId, level, pid, adm, st });
    }

    tblWP.setModel(model);
    tblWP.setAutoCreateRowSorter(true);
    tblWP.setRowSelectionAllowed(true);
    tblWP.setColumnSelectionAllowed(false);
    tblWP.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
}

// returns the VIEW row index (after any sorting); -1 if not found
    private int findPatient(String pId) {
    String pid = Admin.t(pId);
    if (pid.isEmpty()) return -1;

    final int PID_COL = 4; // Patient ID is now column 4 in the MODEL
    javax.swing.table.TableModel model = tblWP.getModel();

    for (int viewRow = 0; viewRow < tblWP.getRowCount(); viewRow++) {
        int modelRow = tblWP.convertRowIndexToModel(viewRow);
        Object val = model.getValueAt(modelRow, PID_COL);
        String tablePid = (val == null) ? "" : val.toString().trim();
        if (pid.equalsIgnoreCase(tablePid)) return viewRow;
    }
    return -1;
}






    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        selection = new javax.swing.JComboBox<>();
        btnEnter = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblWP = new javax.swing.JTable();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblAB = new javax.swing.JTable();
        btnAssign = new javax.swing.JButton();
        btnCheckout = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        tfPID = new javax.swing.JTextField();
        btnSEARCH = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBounds(new java.awt.Rectangle(0, 25, 900, 600));
        setMinimumSize(new java.awt.Dimension(900, 600));
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(194, 208, 223));
        jPanel1.setMaximumSize(new java.awt.Dimension(700, 400));
        jPanel1.setMinimumSize(new java.awt.Dimension(700, 400));
        jPanel1.setPreferredSize(new java.awt.Dimension(700, 400));
        jPanel1.setSize(new java.awt.Dimension(700, 400));

        jLabel3.setFont(new java.awt.Font("Times New Roman", 1, 35)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(77, 77, 77));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("WARD BED");
        jLabel3.setToolTipText("");

        selection.setFont(new java.awt.Font("Times New Roman", 0, 13)); // NOI18N
        selection.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Assistance", "Manage Inventory", "Stock Report", "Hospital Information", "Healthcare Program", "Ward Bed Availability", "Manage User", " ", " " }));
        selection.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        selection.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                selectionActionPerformed(evt);
            }
        });

        btnEnter.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        btnEnter.setText("➜");
        btnEnter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEnterActionPerformed(evt);
            }
        });

        jButton4.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jButton4.setText(" 🏠");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jButton3.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        jButton3.setText("➜]");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        tblWP.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane1.setViewportView(tblWP);

        jLabel1.setFont(new java.awt.Font("Times New Roman", 2, 18)); // NOI18N
        jLabel1.setText("Available Bed ");

        tblAB.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane3.setViewportView(tblAB);

        btnAssign.setFont(new java.awt.Font("Times New Roman", 0, 13)); // NOI18N
        btnAssign.setText("ASSIGN BED");
        btnAssign.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAssignActionPerformed(evt);
            }
        });

        btnCheckout.setFont(new java.awt.Font("Times New Roman", 0, 13)); // NOI18N
        btnCheckout.setText("DISCHARGE");
        btnCheckout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCheckoutActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Times New Roman", 2, 18)); // NOI18N
        jLabel2.setText("Ward Patient");

        btnSEARCH.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        btnSEARCH.setText("🔍");
        btnSEARCH.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSEARCHActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(selection, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnEnter, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 883, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 5, Short.MAX_VALUE)))))
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnAssign)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addGap(218, 218, 218)
                        .addComponent(tfPID, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnSEARCH, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(12, 12, 12))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addGap(402, 402, 402))
            .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(397, 397, 397)
                .addComponent(btnCheckout)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel1Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {btnAssign, btnCheckout});

        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(selection, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnEnter, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnAssign)
                .addGap(28, 28, 28)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel2)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(tfPID, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnSEARCH, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnCheckout)
                .addContainerGap(22, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 900, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 600, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void selectionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_selectionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_selectionActionPerformed

    private void btnEnterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEnterActionPerformed
        String choice = (String) selection.getSelectedItem();
        Admin.openScreen(choice);
        // TODO add your handling code here:
    }//GEN-LAST:event_btnEnterActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jButton3ActionPerformed

    private void btnAssignActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAssignActionPerformed
    // 1) Must select a row
    int viewRow = tblAB.getSelectedRow();
    if (viewRow == -1) {
        javax.swing.JOptionPane.showMessageDialog(this, "Please select an AVAILABLE bed first.");
        return;
    }

    // 2) Convert view index -> model index (in case of sorting)
    int modelRow = tblAB.convertRowIndexToModel(viewRow);

    // 3) Read Bed ID from column 0 (change if your Bed ID column differs)
    String bedId = String.valueOf(tblAB.getModel().getValueAt(modelRow, 0)).trim();
    if (bedId.isEmpty()) {
        javax.swing.JOptionPane.showMessageDialog(this, "Selected row has no Bed ID.");
        return;
    }

    // 4) (Optional) Double-check status column is AVAILABLE
    int lastCol = tblAB.getModel().getColumnCount() - 1; // assuming last column is Status
    String status = String.valueOf(tblAB.getModel().getValueAt(modelRow, lastCol)).trim();
    if (!"AVAILABLE".equalsIgnoreCase(status)) {
        javax.swing.JOptionPane.showMessageDialog(this, "Selected bed is not AVAILABLE.");
        return;
    }

    // 5) Open Assign screen with Bed ID pre-filled
    // If you have Admin.openOnCommand helper, use it; otherwise call setVisible(true)
    Admin.openOnCommand(this, new Admin_Assign_Bed(bedId));        // TODO add your handling code here:
    }//GEN-LAST:event_btnAssignActionPerformed

    private void btnCheckoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCheckoutActionPerformed
// 1) A row in Ward Patient table must be selected
    int viewRow = tblWP.getSelectedRow();
    if (viewRow == -1) {
        javax.swing.JOptionPane.showMessageDialog(this, "Please select a patient to checkout.");
        return;
    }

    // 2) Convert to model row and read keys (assignmentID, bedID)
    int modelRow = tblWP.convertRowIndexToModel(viewRow);
    String assignmentId = String.valueOf(tblWP.getModel().getValueAt(modelRow, 0)).trim(); // Assignment ID
    String bedId        = String.valueOf(tblWP.getModel().getValueAt(modelRow, 1)).trim(); // Bed ID
    if (assignmentId.isEmpty() || bedId.isEmpty()) {
        javax.swing.JOptionPane.showMessageDialog(this, "Selected row is missing IDs.");
        return;
    }

    // (Optional) Confirm
    int ok = javax.swing.JOptionPane.showConfirmDialog(
            this,
            "Checkout assignment " + assignmentId + " (bed " + bedId + ")?",
            "Confirm Checkout",
            javax.swing.JOptionPane.YES_NO_OPTION
    );
    if (ok != javax.swing.JOptionPane.YES_OPTION) return;

    String today = java.time.LocalDate.now().toString();

    /* -------------------------------------------------------------
       3) Update bed_assignment: set dischargeDate = today, status = DISCHARGED
       ------------------------------------------------------------- */
    final int BA_COLS = 6; // assignmentID|bedID|patientID|admissionDate|dischargeDate|status
    String[][] ba = File_Handling.read("bed_assignment", BA_COLS);

    boolean foundAssign = false;
    for (int i = 0; i < ba.length; i++) {
        String[] r = ba[i];
        if (r == null || r.length == 0) continue;
        if (r.length < BA_COLS) r = java.util.Arrays.copyOf(r, BA_COLS);

        String id = (r[0] == null) ? "" : r[0].trim();
        if (assignmentId.equalsIgnoreCase(id)) {
            String curStatus = (r[5] == null) ? "" : r[5].trim();
            if ("DISCHARGED".equalsIgnoreCase(curStatus)) {
                javax.swing.JOptionPane.showMessageDialog(this, "This patient is already DISCHARGED.");
                return;
            }
            // write back updates
            r[4] = today;            // dischargeDate
            r[5] = "DISCHARGED";     // status
            ba[i] = r;
            foundAssign = true;
            break;
        }
    }

    if (!foundAssign) {
        javax.swing.JOptionPane.showMessageDialog(this, "Admission" + assignmentId + " not found.");
        return;
    }

    /* -------------------------------------------------------------
       4) Update bed: set status = AVAILABLE for the same bedID
       ------------------------------------------------------------- */
    final int BED_COLS = 5; // bedID|wardID|bedNumber|bedType|status
    String[][] beds = File_Handling.read("bed", BED_COLS);

    boolean foundBed = false;
    for (int i = 0; i < beds.length; i++) {
        String[] r = beds[i];
        if (r == null || r.length == 0) continue;
        if (r.length < BED_COLS) r = java.util.Arrays.copyOf(r, BED_COLS);

        String id = (r[0] == null) ? "" : r[0].trim();
        if (bedId.equalsIgnoreCase(id)) {
            r[4] = "AVAILABLE";   // flip bed back to available
            beds[i] = r;
            foundBed = true;
            break;
        }
    }

    if (!foundBed) {
        javax.swing.JOptionPane.showMessageDialog(this, "Bed " + bedId + " not found.");
        return;
    }

    // 5) Persist both files
    File_Handling.overwrite("bed_assignment", ba);
    File_Handling.overwrite("bed", beds);

    // 6) UI feedback + refresh tables
    javax.swing.JOptionPane.showMessageDialog(this, "Checkout complete for assignment " + assignmentId + ".");
    loadAvaiBed();  // now that a bed became AVAILABLE, refresh top table
    loadWardPatient();   // the discharged assignment should drop from OCCUPIED list
    tblWP.clearSelection();       // TODO add your handling code here:
    }//GEN-LAST:event_btnCheckoutActionPerformed

    private void btnSEARCHActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSEARCHActionPerformed
String pid = Admin.t(tfPID.getText());
    if (pid.isEmpty()) {
        javax.swing.JOptionPane.showMessageDialog(this, "Enter a Patient ID to search.");
        return;
    }

    // try to find directly in the displayed (OCCUPIED-only) table
    int viewRow = findPatient(pid);
    if (viewRow != -1) {
        // select & scroll into view
        tblWP.requestFocusInWindow();
        tblWP.getSelectionModel().setSelectionInterval(viewRow, viewRow);
        tblWP.scrollRectToVisible(tblWP.getCellRect(viewRow, 0, true));
        return;
    }

    // Not in table → likely not warded now. Optional: check the file to clarify status.
    final int BA_COLS = 6; // assignmentID|bedID|patientID|admissionDate|dischargeDate|status
    String[][] ba = File_Handling.read("bed_assignment", BA_COLS);
    boolean seen = false;
    String lastDischarge = "";

    for (String[] r : ba) {
        if (r == null || r.length < 6) continue;
        String p = (r[2] == null) ? "" : r[2].trim();
        if (pid.equalsIgnoreCase(p)) {
            seen = true;
            lastDischarge = (r[4] == null) ? "" : r[4].trim();
            // you could break here; keeping last occurrence is fine for simple files
        }
    }

    if (!seen) {
        JOptionPane.showMessageDialog(this, "Patient " + pid + " not found in ward records.");
    } else {
        // was found historically but not currently OCCUPIED
        String msg = "Patient " + pid + " is not currently warded.";
        if (!lastDischarge.isEmpty()) msg += "\nDischarge date: " + lastDischarge;
        javax.swing.JOptionPane.showMessageDialog(this, msg);
    }

    // clear any old selection if any
    tblWP.clearSelection(); 
      // TODO add your handling code here:
    }//GEN-LAST:event_btnSEARCHActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new Admin_Ward_Bed_GUI().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAssign;
    private javax.swing.JButton btnCheckout;
    private javax.swing.JButton btnEnter;
    private javax.swing.JButton btnSEARCH;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JComboBox<String> selection;
    private javax.swing.JTable tblAB;
    private javax.swing.JTable tblWP;
    private javax.swing.JTextField tfPID;
    // End of variables declaration//GEN-END:variables
}
