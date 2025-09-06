/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package assignment;

/**
 *
 * @author SHANICEWONG
 */
public class Admin_Stock_Report_GUI extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Admin_Stock_Report_GUI.class.getName());

    /**
     * Creates new form Admin_Stock_Report_GUI
     */
    public Admin_Stock_Report_GUI() {
        initComponents();
        loadStockSummaryTable();
        loadExpiryStatusTable();
    }
    
    // --- helpers (keep these once in the class) ---

private static int toInt(String s) {
    try { return Integer.parseInt(Admin.t(s)); } catch (Exception e) { return 0; }
}

// --- fill the FIRST table: Item ID | Name | Quantity | Status ---
private void loadStockSummaryTable() {
    // inventory: itemID | batchNo | orderDate | quantity | unit | expiryDate | location
    String[][] inv = File_Handling.read("inventory", 7);

    // supplies:  itemID | name | category | form | strength | unit | contraindications | reorderLevel
    String[][] sup = File_Handling.read("supplies", 8);

    // 1) sum quantity by item from inventory
    java.util.Map<String, Integer> qtyByItem = new java.util.LinkedHashMap<>();
    for (String[] r : inv) {
        if (r == null || r.length < 4) continue;
        String id = Admin.t(r[0]);
        int q = toInt(r[3]);
        if (id.isEmpty() || q <= 0) continue;
        qtyByItem.put(id, qtyByItem.getOrDefault(id, 0) + q);
    }

    // 2) from supplies: name + reorder level; union of item IDs (even if zero stock)
    java.util.Map<String, String>  nameByItem = new java.util.HashMap<>();
    java.util.Map<String, Integer> rlByItem   = new java.util.HashMap<>();
    java.util.LinkedHashSet<String> allIds    = new java.util.LinkedHashSet<>(qtyByItem.keySet());

    for (String[] r : sup) {
        if (r == null || r.length < 8) continue;
        String id = Admin.t(r[0]);
        if (id.isEmpty()) continue;
        nameByItem.put(id, Admin.t(r[1]));   // name
        rlByItem.put(id, toInt(r[7])); // reorder level
        allIds.add(id);
    }

    // 3) build model
    javax.swing.table.DefaultTableModel model =
        new javax.swing.table.DefaultTableModel(new Object[]{"Item ID","Name","Quantity","Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

    for (String id : allIds) {
        int qty    = qtyByItem.getOrDefault(id, 0);
        String nm  = nameByItem.getOrDefault(id, "N/A");
        int rl     = rlByItem.getOrDefault(id, 0);
        String st  = (qty <= rl) ? "Low On Stock" : "Sufficient";
        model.addRow(new Object[]{ id, nm, qty, st });
    }

    // use your actual top-table variable name
    tblQuantity.setModel(model);
}

private static java.time.LocalDate d(String s) {
    try { return java.time.LocalDate.parse(Admin.t(s)); } catch (Exception e) { return null; }
}

private static String expiryStatus(java.time.LocalDate exp, java.time.LocalDate today) {
    if (exp == null) return "Unknown";
    if (!exp.isAfter(today)) return "Expired"; // today >= exp
    long days = java.time.temporal.ChronoUnit.DAYS.between(today, exp);
    return (days <= 30) ? "Expiring Soon" : "Safe to Use";
}

private void loadExpiryStatusTable() {
    // inventory: itemID | batchNo | orderDate | quantity | unit | expiryDate | location
    String[][] inv = File_Handling.read("inventory", 7);

    // supplies:  itemID | name | category | form | strength | unit | contraindications | reorderLevel
    String[][] sup = File_Handling.read("supplies", 8);

    // map itemID -> name (for display)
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

        String name   = nameByItem.getOrDefault(itemId, "N/A");
        java.time.LocalDate exp = d(expStr);
        String status = expiryStatus(exp, today);

        model.addRow(new Object[]{ itemId, name, batchNo, expStr, status });
    }

    // TODO: change jTable2 to your bottom table variable name if different
    tblED.setModel(model);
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
        btnEnter = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblED = new javax.swing.JTable();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblQuantity = new javax.swing.JTable();
        btnManageInventory = new javax.swing.JButton();
        selection = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBounds(new java.awt.Rectangle(0, 25, 900, 600));
        setMinimumSize(new java.awt.Dimension(900, 600));

        jPanel1.setBackground(new java.awt.Color(194, 208, 223));
        jPanel1.setMaximumSize(new java.awt.Dimension(700, 400));
        jPanel1.setMinimumSize(new java.awt.Dimension(700, 400));
        jPanel1.setPreferredSize(new java.awt.Dimension(700, 400));
        jPanel1.setSize(new java.awt.Dimension(700, 400));

        jLabel3.setFont(new java.awt.Font("Times New Roman", 1, 35)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(77, 77, 77));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("STOCK REPORT");
        jLabel3.setToolTipText("");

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
        jScrollPane1.setViewportView(tblED);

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
        jScrollPane2.setViewportView(tblQuantity);

        btnManageInventory.setFont(new java.awt.Font("Times New Roman", 0, 13)); // NOI18N
        btnManageInventory.setText("Manage Inventory");
        btnManageInventory.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnManageInventoryActionPerformed(evt);
            }
        });

        selection.setFont(new java.awt.Font("Times New Roman", 0, 13)); // NOI18N
        selection.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Assistance", "Manage Inventory", "Stock Report", "Hospital Information", "Healthcare Program", "Ward Bed Availability", "Manage User", " ", " " }));
        selection.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        selection.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                selectionActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Times New Roman", 2, 18)); // NOI18N
        jLabel1.setText("Stock By Stock Level");

        jLabel2.setFont(new java.awt.Font("Times New Roman", 2, 18)); // NOI18N
        jLabel2.setText("Stock By Expiry Date");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGap(4, 4, 4)
                        .addComponent(selection, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnEnter, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 888, Short.MAX_VALUE))
                .addContainerGap())
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(372, 372, 372)
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(btnManageInventory)
                        .addGap(369, 369, 369))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addGap(367, 367, 367))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jButton4, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButton3, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(btnEnter, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(selection, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(21, 21, 21)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnManageInventory)
                .addGap(35, 35, 35))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 900, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 600, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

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

    private void btnManageInventoryActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnManageInventoryActionPerformed
    Admin.openOnCommand(this, new Admin_Manage_Inventory_GUI());        // TODO add your handling code here:
    }//GEN-LAST:event_btnManageInventoryActionPerformed

    private void selectionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_selectionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_selectionActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new Admin_Stock_Report_GUI().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEnter;
    private javax.swing.JButton btnManageInventory;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JComboBox<String> selection;
    private javax.swing.JTable tblED;
    private javax.swing.JTable tblQuantity;
    // End of variables declaration//GEN-END:variables
}
