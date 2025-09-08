/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignment;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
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

    public static List<String[]> readPipeFile(String assignmentDataprogram, int i) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
    private File_Handling() {}

// Get file directly from src/assignment/Data
    public static File resolveDataFile(String name) {
        String base = System.getProperty("user.dir"); // project root
        return new File(base + "/src/assignment/Data/" + name);
    }

    /* ---------------- READ ---------------- */
    public static String[][] read(String name, int cols) {
        File f = resolveDataFile(name);
        ArrayList<String[]> rows = new ArrayList<>();
        try (Scanner sc = new Scanner(f)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] c = line.split("\\|", -1);
                if (c.length < cols) c = Arrays.copyOf(c, cols);
                rows.add(c);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "File not found: " + f.getAbsolutePath(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
        return rows.toArray(new String[rows.size()][cols]);
    }
    
     public static void append(String name, String[] row) {
        File f = resolveDataFile(name);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f, true))) {
            bw.write(String.join("|", row));
            bw.newLine();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "Error writing to: " + f.getAbsolutePath(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }
     
      /* ---------------- OVERWRITE ---------------- */
    public static void overwrite(String name, String[][] table) {
        File f = resolveDataFile(name);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f, false))) {
            for (String[] row : table) {
                bw.write(String.join("|", row));
                bw.newLine();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "Error updating: " + f.getAbsolutePath(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }
     

    
     /* ---------------- DELETE by ID ---------------- */
    public static boolean deleteById(String name, String id) {
        File src = resolveDataFile(name);
        File tmp = new File(src.getAbsolutePath() + ".tmp");
        boolean deleted = false;

        try (Scanner sc = new Scanner(src);
             PrintWriter out = new PrintWriter(new FileWriter(tmp))) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String first = line.split("\\|", -1)[0].trim();
                if (first.equalsIgnoreCase(id)) {
                    deleted = true; // skip this line
                    continue;
                }
                out.println(line);
            }
        } catch (IOException e) {
            return false;
        }

        if (deleted) {
            if (src.delete()) tmp.renameTo(src);
        } else {
            tmp.delete();
        }
        return deleted;
    }

    /* Load Into Labels */
    public static void loadToLabels(String name, int expectedCols, JLabel[] labels) {
        String[][] data = read(name, expectedCols);
        if (data.length > 0) {
            String[] row = data[0];
            for (int i = 0; i < labels.length && i < row.length; i++) {
                labels[i].setText(row[i]);
            }
        } else {
            for (JLabel lbl : labels) lbl.setText("N/A");
        }
    } //////////////// put into Admin_Hospital_Information

    /* ---------------- LOAD INTO TABLE ---------------- */
    public static void loadTable(String name,
                                 int expectedCols,
                                 JTable table,
                                 String[] headers,
                                 int[] colsToShow) {
        String[][] data = read(name, expectedCols);

        DefaultTableModel model = new DefaultTableModel(headers, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        for (String[] row : data) {
            if (row == null || row.length == 0) continue;
            Object[] display = new Object[colsToShow.length];
            for (int i = 0; i < colsToShow.length; i++) {
                int idx = colsToShow[i];
                display[i] = (idx >= 0 && idx < row.length) ? row[idx] : "";
            }
            model.addRow(display);
        }
        table.setModel(model);
    }
        
        //remove spacing 
    public static String standard (String s) {
    if (s == null) return "";
    String v = s.replaceFirst("^\\s+", "");  // remove leading spaces only
    return v.replace("|", "/");

    }
    
    // Find the row index in an already-read table by matching a key column
    public static int indexOf(String[][] data, int keyCol, String key) {
    if (data == null || key == null) return -1;
    for (int i = 0; i < data.length; i++) {
        String[] r = data[i];
        if (r != null && r.length > keyCol && key.equalsIgnoreCase(r[keyCol] == null ? "" : r[keyCol].trim())) {
            return i;
        }
    }
    return -1;
}
    
    public static void loadLabelsByID(String name, int expectedCols, int keyIndex, String key, JLabel[] labels) {
    String target = (key == null) ? "" : key.trim();
    String[][] data = read(name, expectedCols);
    for (String[] row : data) {
        if (row == null) continue;
        String k = (keyIndex >= 0 && keyIndex < row.length) ? row[keyIndex].trim() : "";
        if (k.equalsIgnoreCase(target)) {
            for (int i = 0; i < labels.length && i < row.length; i++) labels[i].setText(row[i]);
            return;
        }
    }
    // not found
    for (JLabel l : labels) l.setText("N/A");
}

}
   



