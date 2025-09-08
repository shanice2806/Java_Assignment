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
public class Admin_GUI extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Admin_GUI.class.getName());

    /**
     * Creates new form Admin_GUI
     */
    public Admin_GUI() {
        initComponents();
        loadPendingPre();
        loadExpiredItem();
        loadLowStock();
        
    }

     public Admin_GUI(String fullname) {
        initComponents();
        lblWelcome.setText("Welcome, "+ fullname);
        loadPendingPre();
        loadExpiredItem();
        loadLowStock();
    }
     
     
     //LOAD PRESCRIPTION TABLE
    private void loadPendingPre() {

    String[][] data = File_Handling.read("prescription", 13);

    javax.swing.table.DefaultTableModel model =
        new javax.swing.table.DefaultTableModel(
            new Object[]{"Prescription ID","Patient ID","Item ID","Quantity","Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

    for (String[] r : data) {
        if (r == null || r.length < 12) continue;              
        String status = Admin.t(r[11]);
        if (!"PENDING".equalsIgnoreCase(status)) continue;


        model.addRow(new Object[] {
            Admin.t(r[0]), 
            Admin.t(r[2]), 
            Admin.t(r[1]), 
            Admin.t(r[9]), 
            status 
        });
    }

    tblPre.setModel(model);
}

     
     private static final int COL_PRE_ID = 0; 
     
     
     
    
     //TO LOAD EXPIRY TABLE
     private static java.time.LocalDate d(String s) {
    try { return java.time.LocalDate.parse(Admin.t(s)); } catch (Exception e) { return null; }
}

    private static String expiryStatus(java.time.LocalDate exp, java.time.LocalDate today) {
        if (exp == null) return "Unknown";
        if (!exp.isAfter(today)) return "Expired"; // today >= exp
        long days = java.time.temporal.ChronoUnit.DAYS.between(today, exp);
        return (days <= 30) ? "Expiring Soon" : "Safe to Use";
    }

     private void loadExpiredItem() {
 
    String[][] inv = File_Handling.read("inventory", 7);

 
    String[][] sup = File_Handling.read("supplies", 8);

 
    java.util.Map<String, String> nameByItem = new java.util.HashMap<>();
    for (String[] r : sup) {
        if (r == null || r.length < 2) continue;
        nameByItem.put(Admin.t(r[0]), Admin.t(r[1]));
    }

    javax.swing.table.DefaultTableModel model =
        new javax.swing.table.DefaultTableModel(
            new Object[]{"Item ID","Name","Batch No","Expiry Date","Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

    java.time.LocalDate today = java.time.LocalDate.now();

    for (String[] r : inv) {
        if (r == null || r.length < 6) continue;
        String itemId  = Admin.t(r[0]);
        String batchNo = Admin.t(r[1]);
        String expStr  = Admin.t(r[5]);
        if (itemId.isEmpty()) continue;

        java.time.LocalDate exp = d(expStr);
        String status = expiryStatus(exp, today);

 
        if (!"Expired".equals(status)) continue;

        String name = nameByItem.getOrDefault(itemId, "N/A");
        model.addRow(new Object[]{ itemId, name, batchNo, expStr, status });
    }

 
    tblED.setModel(model);
}

     
//LOAD LOW STOCK TABLE
    private static int toInt(String s) {
    try { return Integer.parseInt(Admin.t(s)); } catch (Exception e) { return 0; }
}
private void loadLowStock() {

    String[][] inv = File_Handling.read("inventory", 7);


    String[][] sup = File_Handling.read("supplies", 8);


    java.util.Map<String, Integer> qtyByItem = new java.util.LinkedHashMap<>();
    for (String[] r : inv) {
        if (r == null || r.length < 4) continue;
        String id = Admin.t(r[0]);
        int q = toInt(r[3]);
        if (id.isEmpty() || q <= 0) continue;
        qtyByItem.put(id, qtyByItem.getOrDefault(id, 0) + q);
    }


    java.util.Map<String, String>  nameByItem = new java.util.HashMap<>();
    java.util.Map<String, Integer> rlByItem   = new java.util.HashMap<>();
    java.util.LinkedHashSet<String> allIds    = new java.util.LinkedHashSet<>(qtyByItem.keySet());

    for (String[] r : sup) {
        if (r == null || r.length < 8) continue;
        String id = Admin.t(r[0]);
        if (id.isEmpty()) continue;
        nameByItem.put(id, Admin.t(r[1]));
        rlByItem.put(id, toInt(r[7]));
        allIds.add(id);
    }


    javax.swing.table.DefaultTableModel model =
        new javax.swing.table.DefaultTableModel(
            new Object[]{"Item ID","Name","Quantity","Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

    for (String id : allIds) {
        int qty   = qtyByItem.getOrDefault(id, 0);
        String nm = nameByItem.getOrDefault(id, "N/A");
        int rl    = rlByItem.getOrDefault(id, 0);

        // Keep ONLY Low On Stock rows
        if (qty > rl) continue;

        model.addRow(new Object[]{ id, nm, qty, "Low On Stock" });
    }
 
    tblQuantity.setModel(model);
}
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        AdminPanel = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lblWelcome = new javax.swing.JLabel();
        btnEnter = new javax.swing.JButton();
        btnHome = new javax.swing.JButton();
        btnLogOut = new javax.swing.JButton();
        btnDispense = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblPre = new javax.swing.JTable();
        jLabel4 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblQuantity = new javax.swing.JTable();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tblED = new javax.swing.JTable();
        btnAdd = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        btnDelete = new javax.swing.JButton();
        selection2 = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(194, 208, 223));
        setBounds(new java.awt.Rectangle(0, 0, 900, 600));
        setMinimumSize(new java.awt.Dimension(900, 600));

        AdminPanel.setBackground(new java.awt.Color(194, 208, 223));
        AdminPanel.setFont(new java.awt.Font("Times New Roman", 0, 13)); // NOI18N
        AdminPanel.setMaximumSize(new java.awt.Dimension(700, 400));
        AdminPanel.setMixingCutoutShape(null);
        AdminPanel.setRequestFocusEnabled(false);
        AdminPanel.setSize(new java.awt.Dimension(700, 400));

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 35)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(77, 77, 77));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("ADMIN DASHBOARD");

        lblWelcome.setFont(new java.awt.Font("Times New Roman", 2, 16)); // NOI18N
        lblWelcome.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblWelcome.setText("Welcome");
        lblWelcome.setToolTipText("");
        lblWelcome.setVerticalAlignment(javax.swing.SwingConstants.TOP);

        btnEnter.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        btnEnter.setText("➜");
        btnEnter.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEnterActionPerformed(evt);
            }
        });

        btnHome.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        btnHome.setText(" 🏠");
        btnHome.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHomeActionPerformed(evt);
            }
        });

        btnLogOut.setFont(new java.awt.Font("Helvetica Neue", 1, 14)); // NOI18N
        btnLogOut.setText("➜]");
        btnLogOut.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLogOutActionPerformed(evt);
            }
        });

        btnDispense.setFont(new java.awt.Font("Times New Roman", 0, 13)); // NOI18N
        btnDispense.setText("DISPENSE");
        btnDispense.setActionCommand("");
        btnDispense.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDispenseActionPerformed(evt);
            }
        });

        tblPre.setFont(new java.awt.Font("Times New Roman", 0, 13)); // NOI18N
        tblPre.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Patient ID", "Prescription ID", "Item ID", "Quantity", "Status"
            }
        ));
        tblPre.setDoubleBuffered(true);
        jScrollPane2.setViewportView(tblPre);

        jLabel4.setFont(new java.awt.Font("Times New Roman", 2, 18)); // NOI18N
        jLabel4.setText("Pending Prescription");

        tblQuantity.setFont(new java.awt.Font("Times New Roman", 0, 13)); // NOI18N
        tblQuantity.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane3.setViewportView(tblQuantity);

        jLabel5.setFont(new java.awt.Font("Times New Roman", 2, 18)); // NOI18N
        jLabel5.setText("Low Stock Item");

        tblED.setFont(new java.awt.Font("Times New Roman", 0, 13)); // NOI18N
        tblED.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane4.setViewportView(tblED);

        btnAdd.setFont(new java.awt.Font("Times New Roman", 0, 13)); // NOI18N
        btnAdd.setText("ADD ");
        btnAdd.setActionCommand("");
        btnAdd.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Times New Roman", 2, 18)); // NOI18N
        jLabel6.setText("Expired Item");

        btnDelete.setFont(new java.awt.Font("Times New Roman", 0, 13)); // NOI18N
        btnDelete.setText("DELETE");
        btnDelete.setActionCommand("");
        btnDelete.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDeleteActionPerformed(evt);
            }
        });

        selection2.setFont(new java.awt.Font("Times New Roman", 0, 13)); // NOI18N
        selection2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Assistance", "Manage Inventory", "Stock Report", "Hospital Information", "Healthcare Program", "Ward Bed Availability", "Manage User", " ", " " }));
        selection2.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        selection2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                selection2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout AdminPanelLayout = new javax.swing.GroupLayout(AdminPanel);
        AdminPanel.setLayout(AdminPanelLayout);
        AdminPanelLayout.setHorizontalGroup(
            AdminPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(AdminPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(AdminPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(AdminPanelLayout.createSequentialGroup()
                        .addComponent(selection2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(4, 4, 4)
                        .addComponent(btnEnter, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(130, 130, 130)
                        .addComponent(lblWelcome, javax.swing.GroupLayout.PREFERRED_SIZE, 215, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 228, Short.MAX_VALUE)
                        .addComponent(btnHome, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnLogOut, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(AdminPanelLayout.createSequentialGroup()
                        .addGap(401, 401, 401)
                        .addComponent(btnDispense)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, AdminPanelLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addGroup(AdminPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, AdminPanelLayout.createSequentialGroup()
                                .addComponent(jLabel4)
                                .addGap(369, 369, 369))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, AdminPanelLayout.createSequentialGroup()
                                .addComponent(jLabel6)
                                .addGap(392, 392, 392))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, AdminPanelLayout.createSequentialGroup()
                                .addComponent(jLabel5)
                                .addGap(385, 385, 385))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, AdminPanelLayout.createSequentialGroup()
                                .addComponent(btnAdd)
                                .addGap(400, 400, 400))))))
            .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING)
            .addComponent(jScrollPane3, javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, AdminPanelLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnDelete)
                .addGap(392, 392, 392))
            .addComponent(jScrollPane4, javax.swing.GroupLayout.Alignment.TRAILING)
        );

        AdminPanelLayout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {btnAdd, btnDelete, btnDispense});

        AdminPanelLayout.setVerticalGroup(
            AdminPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(AdminPanelLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(AdminPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblWelcome)
                    .addComponent(btnEnter, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHome, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLogOut, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(selection2, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 31, Short.MAX_VALUE)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnDispense, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnAdd, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 137, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnDelete, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(AdminPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(AdminPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnEnterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEnterActionPerformed
    String choice = (String) selection2.getSelectedItem();
    Admin.openScreen(this,choice);
    }//GEN-LAST:event_btnEnterActionPerformed

    private void btnHomeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHomeActionPerformed
    Admin.home(this);
    }//GEN-LAST:event_btnHomeActionPerformed

    private void btnLogOutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLogOutActionPerformed
    Admin.logOut(this);
    }//GEN-LAST:event_btnLogOutActionPerformed

    private void btnDispenseActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDispenseActionPerformed
 
    int viewRow = tblPre.getSelectedRow();
    if (viewRow == -1) {
        JOptionPane.showMessageDialog(this, "Please select a prescription to view.");
        return;
    }
 
    int modelRow = tblPre.convertRowIndexToModel(viewRow);

 
    Object cell = tblPre.getModel().getValueAt(modelRow, COL_PRE_ID);
    String pid = Admin.t(cell == null ? "" : cell.toString());
    if (pid.isEmpty()) {
         JOptionPane.showMessageDialog(this, "Selected row has no Prescription ID.");
        return;
    }

    try {
        Admin.openOnCommand(this, new Admin_Dispense(pid));
    } catch (Throwable ignore) {
 
        new Admin_Dispense(pid).setVisible(true);
        this.dispose();
    }      // TODO add your handling code here:
    }//GEN-LAST:event_btnDispenseActionPerformed

    private void btnAddActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddActionPerformed
    Admin.openOnCommand(this, new Admin_Add_Inventory());        // TODO add your handling code here:
    }//GEN-LAST:event_btnAddActionPerformed

    private void btnDeleteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDeleteActionPerformed
 int viewRow = tblED.getSelectedRow(); 
    if (viewRow == -1) {
        JOptionPane.showMessageDialog(this, "Please select a batch to delete.");
        return;
    }
    int modelRow = tblED.convertRowIndexToModel(viewRow);

    String itemId = Admin.t(String.valueOf(tblED.getModel().getValueAt(modelRow, 0)));
    String batchNo = Admin.t(String.valueOf(tblED.getModel().getValueAt(modelRow, 2)));
    String status  = Admin.t(String.valueOf(tblED.getModel().getValueAt(modelRow, 4)));

    if (!"EXPIRED".equalsIgnoreCase(status)) {
        JOptionPane.showMessageDialog(this, "Only EXPired batches can be deleted.");
        return;
    }

    int ok = JOptionPane.showConfirmDialog(
            this,
            "Delete expired batch?\nItem: " + itemId + "\nBatch: " + batchNo,
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
    );
    if (ok != JOptionPane.YES_OPTION) return;

 
    String[][] inv = File_Handling.read("inventory", 7); 
    java.util.List<String[]> keep = new java.util.ArrayList<>();
    boolean removed = false;

    for (String[] r : inv) {
        if (r == null || r.length == 0) continue;
        String id = (r[0] == null) ? "" : r[0].trim();
        String bn = (r[1] == null) ? "" : r[1].trim();

        if (id.equalsIgnoreCase(itemId) && bn.equalsIgnoreCase(batchNo)) {
            removed = true; 
            continue;
        }
        if (r.length < 7) r = java.util.Arrays.copyOf(r, 7);
        keep.add(r);
    }

    if (!removed) {
        JOptionPane.showMessageDialog(this, "Batch not found or already deleted.");
        return;
    }

 
    File_Handling.overwrite("inventory", keep.toArray(new String[keep.size()][7]));
    JOptionPane.showMessageDialog(this, "Batch " + batchNo + " of " + itemId + " deleted.");
    loadExpiredItem(); 
    tblED.clearSelection();            // TODO add your handling code here:
    }//GEN-LAST:event_btnDeleteActionPerformed

    private void selection2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_selection2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_selection2ActionPerformed

    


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
        java.awt.EventQueue.invokeLater(() -> new Admin_GUI().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel AdminPanel;
    private javax.swing.JButton btnAdd;
    private javax.swing.JButton btnDelete;
    private javax.swing.JButton btnDispense;
    private javax.swing.JButton btnEnter;
    private javax.swing.JButton btnHome;
    private javax.swing.JButton btnLogOut;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JComboBox<String> selection2;
    private javax.swing.JTable tblED;
    private javax.swing.JTable tblPre;
    private javax.swing.JTable tblQuantity;
    // End of variables declaration//GEN-END:variables
}
