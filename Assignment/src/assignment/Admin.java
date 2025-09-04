/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignment;
import java.awt.Component;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.TableModel;
import javax.swing.text.JTextComponent;
/**
 *
 * @author SHANICEWONG
 */
public final class Admin {
    
    //HOME
    public static void home (JFrame currentFrame) {
        Admin_GUI home = new Admin_GUI();
        home.setVisible(true);
        home.setLocationRelativeTo(null); 
        currentFrame.dispose(); 
    }

    //LOG OUT
    public static void logOut(JFrame currentFrame) {
        page login = new page();
        login.setVisible(true);
        login.setLocationRelativeTo(null); 
        currentFrame.dispose();
    }

    //OPEN SCREEN
    public static void openScreen(String choice) {
        switch (choice) {
            case "Manage Inventory":
                new Admin_Manage_Inventory_GUI().setVisible(true);
                break;
            case "Stock Report":
                new Admin_Stock_Report_GUI().setVisible(true);
                break;
            case "Hospital Information":
                new Admin_Hospital_Information().setVisible(true);
                break;
            case "Healthcare Program":
                new Admin_Healthcare_Program_GUI().setVisible(true);
                break;
            case "Ward Bed Availability":
                new Admin_Ward_Bed_GUI().setVisible(true);
                break;
            case "Manage User":
                new Admin_Manage_User().setVisible(true);
                break;
        }
    }

    
    //OPEN SCREEN (Button)
    public static void openOnCommand(JFrame currentFrame, JFrame targetFrame) {
        targetFrame.setVisible(true);
        targetFrame.setLocationRelativeTo(null);
        if (currentFrame != null) {
            currentFrame.dispose(); 
        }
    }
    
    //ClearField
    public static void clearField(JTextComponent... fields) {
        if (fields == null) return;
        for (JTextComponent f : fields) if (f != null) f.setText("");
    }
    
    //Keep Existing Value unless got Input
    public static String editOrKeep(String current, JTextComponent field) {
        if (field == null) return current;
        String v = field.getText();
        if (v == null) return current;
        v = v.replaceFirst("^\\s+", "");   // left-trim only
        v = v.replace("|", "/");           // don't break pipe-separated files
        return v.isEmpty() ? current : v;
    }
    
 
    // ID Exist (index 0)
public static boolean IDexist(String fileBaseName, int cols, String id) {
    // default: ID is column 0, case-insensitive
    return IDexist(fileBaseName, cols, 0, id, true);
}
    //ID Exist (Flexible)
public static boolean IDexist(String fileBaseName, int cols, int idColumn, String id, boolean ignoreCase) {
    if (id == null) return false;
    String[][] rows = File_Handling.read(fileBaseName, cols);
    if (rows == null) return false;

    String needle = id.trim();
    for (String[] row : rows) {
        if (row == null || row.length <= idColumn) continue;
        String cell = row[idColumn];
        if (cell == null) continue;

        if (ignoreCase ? cell.trim().equalsIgnoreCase(needle) : cell.trim().equals(needle)) {
            return true;
        }
    }
    return false;
}

//Delete Row (Using UserID)
public static boolean deleteRoleRow(String roleFile, int roleCols, int userIdIndex, String userId) {
    String target = (userId == null) ? "" : userId.trim();
    String[][] rows = File_Handling.read(roleFile, roleCols);

    java.util.List<String[]> keep = new java.util.ArrayList<>();
    boolean removed = false;

    for (String[] r : rows) {
        if (r == null || r.length == 0) continue;
        if (r.length < roleCols) r = java.util.Arrays.copyOf(r, roleCols);

        String uid = (r[userIdIndex] == null) ? "" : r[userIdIndex].trim();
        if (uid.equalsIgnoreCase(target)) {
            removed = true;      // skip -> delete
            continue;
        }
        keep.add(r);
    }

    if (removed) {
        File_Handling.overwrite(roleFile, keep.toArray(new String[keep.size()][roleCols]));
    }
    return removed;
}

// Trim null to "", compare case-insensitively everywhere
public static String t(String s) { return (s == null) ? "" : s.trim(); }

/** Find the first row whose key column equals key (ignore case). Returns -1 if not found.
     * @param table
     * @param keyCol
     * @param key
     * @return  */
public static int findIndex(String[][] table, int keyCol, String key) {
    String k = t(key);
    for (int i = 0; i < table.length; i++) {
        String[] r = table[i];
        if (r == null || r.length == 0) continue;
        String v = (r.length > keyCol && r[keyCol] != null) ? r[keyCol].trim() : "";
        if (v.equalsIgnoreCase(k)) return i;
    }
    return -1;
}

/** If row is shorter than expected, pad it (so you can index safely). */
public static String[] pad(String[] row, int expected) {
    if (row == null) return new String[expected];
    return (row.length < expected) ? java.util.Arrays.copyOf(row, expected) : row;
}

/** Copy selected columns from a row into text fields (same order). */
public static void fillFields(javax.swing.text.JTextComponent[] fields,
                              String[] row, int[] cols) {
    for (int i = 0; i < fields.length && i < cols.length; i++) {
        String v = (cols[i] >= 0 && cols[i] < row.length) ? row[cols[i]] : "";
        fields[i].setText(v == null ? "" : v);
    }
}

}


    


