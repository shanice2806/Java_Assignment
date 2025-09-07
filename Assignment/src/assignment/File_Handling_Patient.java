/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignment;

/**
 *
 * @author Feliciaa
 */
public class File_Handling_Patient {
    
    //--------------Look up PatientID----------------------
    public static String lookupPatientID(String userID) {
        String[][] patients = File_Handling.read("patient", 16); // 16 columns
        for (String[] row : patients) {
            if (row != null && row.length >= 2 && row[1].equals(userID)) {
                return row[0]; // patientID
            }
        }
        return "UNKNOWN";
    }
    
    //-------------Get Patient Details-----------------------
    public static String[] getPatientDetails(String patientID) {
        String[][] patients = File_Handling.read("patients", 16);
        for (String[] row : patients) {
            if (row != null && row.length >= 2 && row[0].equals(patientID)) {
                return row;
            }
        }
        return null;
    }

    
}
