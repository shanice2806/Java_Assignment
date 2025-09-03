/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignment;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author SHANICEWONG
 */
public final class File_Handling {
    private File_Handling() {}

    public static File resolveDataFile(String name) {
    String base = System.getProperty("user.dir"); // your project root when running in NetBeans
    File f = new File(
        new File(
            new File(
                new File(base, "src"),
            "assignment"),
        "Data"),
        name
    );
    // Ensure the folder exists (no-op if it already does)
    File parent = f.getParentFile();
    if (parent != null) parent.mkdirs();
    return f;
}
    
    
    // Read File
    public static String[][] read(String name, int cols) {
    File f = resolveDataFile(name);  // <-- points to src/assignment/Data/name
    ArrayList<String[]> rows = new ArrayList<>();
    try (Scanner sc = new Scanner(f)) {
        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;
            String[] c = line.split("\\|", -1);
            if (c.length < cols) c = Arrays.copyOf(c, cols);
            rows.add(c);
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(null,
            "File not found: " + f.getAbsolutePath(),
            "File Error", JOptionPane.ERROR_MESSAGE);
    }
    return rows.toArray(new String[rows.size()][cols]);
}


    //overwrite
    public static void overwriteWithPipe(String resourcePath, String[][] table) {
    try {
        java.net.URL url = File_Handling.class.getClassLoader().getResource(resourcePath);
        if (url == null) throw new Exception("Resource not found: " + resourcePath);
        java.io.File file = new java.io.File(url.toURI());

        try (java.io.PrintWriter out = new java.io.PrintWriter(new java.io.FileWriter(file))) {
            for (String[] row : table) {
                out.println(String.join("|", row));
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
        javax.swing.JOptionPane.showMessageDialog(null, 
            "Error updating file: " + resourcePath, 
            "File Error", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
}

    // Load Data into Labels
    public static void loadtolabels(String resourcePath, int expectedCols, JLabel[] labels) {
        String[][] data = read(resourcePath, expectedCols);
        if (data.length > 0) {
            String[] row = data[0];
            for (int i = 0; i < labels.length && i < row.length; i++) {
                labels[i].setText(row[i]);
            }
        } else {
            for (JLabel lbl : labels) lbl.setText("N/A");
        }
    }
    
    //Load Data into Tables 
    public static void loadTable(String resourcePath,
                             int expectedCols,
                             JTable table,
                             String[] headers,
                             int[] colsToShow) {
    String[][] data = read(resourcePath, expectedCols);  // your read(...) already splits by "|"

    DefaultTableModel model = new DefaultTableModel(headers, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    for (String[] row : data) {
        // skip empty/short rows safely
        if (row == null || row.length == 0) continue;

        Object[] display = new Object[colsToShow.length];
        for (int i = 0; i < colsToShow.length; i++) {
            int idx = colsToShow[i];
            display[i] = (idx < row.length) ? row[idx] : "";
        }
        model.addRow(display);
    }
    table.setModel(model);
}

}

