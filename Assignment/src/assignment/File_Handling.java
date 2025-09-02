/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignment;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

/**
 *
 * @author SHANICEWONG
 */
public final class File_Handling {
    private File_Handling() {}

    // Read File
    public static String[][] read(String resourcePath, int cols) {
        try (InputStream in = File_Handling.class.getClassLoader().getResourceAsStream(resourcePath);
             Scanner sc = new Scanner(in)) {
            
            ArrayList<String[]> rows = new ArrayList<>();
            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] c = line.split("\\|", -1);
                if (c.length < cols) c = Arrays.copyOf(c, cols); // pad short rows
                rows.add(c);
            }
            return rows.toArray(new String[rows.size()][cols]);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, 
                "File not found: " + resourcePath, 
                "File Error", JOptionPane.ERROR_MESSAGE);
            return new String[0][cols];
        }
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
}