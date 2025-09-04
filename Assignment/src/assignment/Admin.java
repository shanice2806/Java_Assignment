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
            case "Assistance":
                new Admin_Assistance_GUI().setVisible(true);
                break;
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
    
    //Delete from Table

    public static Set<String> selectedKeys(JTable table, int keyColumnInView) {
    Set<String> keys = new LinkedHashSet<>();
    int[] sel = table.getSelectedRows();
    if (sel == null) return keys;

    TableModel model = table.getModel();
    for (int viewRow : sel) {
        int modelRow = table.convertRowIndexToModel(viewRow);
        Object val = model.getValueAt(modelRow, keyColumnInView);
        if (val != null) keys.add(val.toString().trim());
    }
    return keys;
}

private static boolean containsIgnoreCase(Set<String> keys, String k) {
    if (k == null) return false;
    String t = k.trim();
    for (String s : keys) if (s.equalsIgnoreCase(t)) return true;
    return false;
}

    /** Delete rows whose key (in file) matches any selected key. */
    public static boolean deleteByKey(String fileName,
                                      int expectedCols,
                                      int keyIndexInFile,
                                      Set<String> keys) {
        String[][] rows = File_Handling.read(fileName, expectedCols);
        if (rows == null) rows = new String[0][expectedCols];

    List<String[]> keep = new ArrayList<>();
    boolean removed = false;

    for (String[] r : rows) {
        if (r == null || r.length == 0) continue;
        if (r.length < expectedCols) r = Arrays.copyOf(r, expectedCols);

        String k = (r[keyIndexInFile] == null) ? "" : r[keyIndexInFile].trim();
        if (containsIgnoreCase(keys, k)) {
            removed = true;               // skip -> delete
        } else {
            keep.add(r);
        }
    }

    if (removed) {
        File_Handling.overwrite(fileName, keep.toArray(new String[keep.size()][expectedCols]));
    }
    return removed;
}

    public static void confirmDelete(Component parent,
                                 JTable table,
                                 int keyColumnInView,
                                 String primaryFile, int primaryCols, int primaryKeyIndex,
                                 String cascadeFile, int cascadeCols, int cascadeKeyIndex,
                                 Runnable reload) {

    Set<String> keys = selectedKeys(table, keyColumnInView);
    if (keys.isEmpty()) {
        JOptionPane.showMessageDialog(parent, "Please select at least one row to delete.");
        return;
    }

    int ok = JOptionPane.showConfirmDialog(
            parent,
            "Delete " + keys.size() + " item(s)?"
            + (cascadeFile != null ? "\nRelated records will also be removed." : ""),
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
    );
    if (ok != JOptionPane.YES_OPTION) return;

    boolean removed = deleteByKey(primaryFile, primaryCols, primaryKeyIndex, keys);
    if (!removed) {
        JOptionPane.showMessageDialog(parent, "Nothing deleted (keys not found).");
        return;
    }

    if (cascadeFile != null) {
        deleteByKey(cascadeFile, cascadeCols, cascadeKeyIndex, keys);
    }

    JOptionPane.showMessageDialog(parent, "Delete completed.");
    if (reload != null) reload.run();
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


}

    


