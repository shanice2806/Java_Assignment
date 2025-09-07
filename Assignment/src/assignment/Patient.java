/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignment;


/**
 *
 * @author SHANICEWONG
 */
public class Patient {
    
    private String patientID;

    public Patient(String patientID) {
        this.patientID = patientID;
    }

    public String getPatientID() {
        return patientID;
    }

    public void viewMedicalRecords() {
        System.out.println("Showing medical records for " + patientID);
        // can call File_Handling.read("medical_records", 12) here
    }

    public void bookAppointment(String slotID) {
        System.out.println("Booking appointment for " + patientID + " at slot " + slotID);
        // can call File_Handling.append(...) here
    }


}
