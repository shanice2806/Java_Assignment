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
    
    private final String patientID;
    private String name;
    private String email;

    public Patient(String patientID, String name, String email) {
        this.patientID = patientID;
        this.name = name;
        this.email = email;
    }

    public String getPatientID() {
        return patientID;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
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
