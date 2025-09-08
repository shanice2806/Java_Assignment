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
            if (row != null && row.length >= 2) {
                String fileUserId = row[1].trim();
                if (fileUserId.equalsIgnoreCase(userID.trim())) {
                    return row[0].trim(); // patientID
                }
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

    //---------------------Generate Appointment ID-----------------
    public static String generateNextAppointmentID() {
        String[][] appointments = File_Handling.read("appointments", 9);
        int max = 0;
        for (String[] row : appointments) {
            if (row != null && row.length >= 1 && row[0].startsWith("A")) {
                try {
                    int num = Integer.parseInt(row[0].substring(1));
                    if (num > max) max = num;
                } catch (NumberFormatException e) {}
            }
        }
        return "A" + String.format("%03d", max + 1);
    }

    //------------------Create Appointment and Mark Slot as Booked-----------
    public static void createAppointment(String patientID, String slotID, String doctorName, String date, String time, String purpose) {
        String appointmentID = generateNextAppointmentID();
        String timestamp = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(new java.util.Date());

        String[] newAppointment = {
            appointmentID, patientID, slotID, doctorName, date, time,
            "Confirmed", purpose, timestamp
        };

        File_Handling.append("appointments", newAppointment);

        // Update doctor_schedule
        String[][] schedule = File_Handling.read("doctor_schedule", 8);
        for (String[] schedule1 : schedule) {
            if (schedule1 != null && schedule1[0].equals(slotID)) {
                schedule1[6] = "Booked"; // status column
                break;
            }
        }
        File_Handling.overwrite("doctor_schedule", schedule);
    }

    

    
    
}
