/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignment;

import javax.swing.*;
import assignment.Doctor;

/**
 *
 * @author Amirul
 */
public class EditPatientInfoDialog extends JDialog {
    private final Doctor svc;
    private Doctor.Patient patient;
    private boolean saved = false;

    private JTextField txtName, txtGender, txtDOB, txtContact, txtConditions,txtAllergy;

    public EditPatientInfoDialog(java.awt.Frame owner, boolean modal, Doctor svc,Doctor.Patient patient) {
        super(owner, modal);
        this.svc = svc;
        this.patient = patient;
        initUI();
        loadPatientData();
    }
    public boolean isSaved() {return saved;}
    public Doctor.Patient getUpdatedPatient() {return patient;}

    private void initUI() {
        setTitle("Edit Patient Info");
        setSize(300, 300);
        setLocationRelativeTo(getParent());
        setLayout(new java.awt.GridLayout(7, 2));

        txtName = new JTextField();
        txtGender = new JTextField();
        txtDOB = new JTextField();
        txtContact = new JTextField();
        txtConditions = new JTextField();
        txtAllergy = new JTextField();

        add(new JLabel("Name:")); add(txtName);
        add(new JLabel("Gender:")); add(txtGender);
        add(new JLabel("DOB:")); add(txtDOB);
        add(new JLabel("Contact:")); add(txtContact);
        add(new JLabel("Conditions:")); add(txtConditions);
        add(new JLabel("Allergy:")); add(txtAllergy);

        JButton btnSave = new JButton("Save");
        btnSave.addActionListener(e -> savePatient());
        add(btnSave);
    }

    private void loadPatientData() {
        txtName.setText(patient.name);
        txtGender.setText(patient.gender);
        txtDOB.setText(patient.dob);
        txtContact.setText(patient.contact_no);
        txtConditions.setText(patient.conditions);
        txtAllergy.setText(patient.allergy);
    }

    private void savePatient() {
        patient.name = txtName.getText();
        patient.gender = txtGender.getText();
        patient.dob = txtDOB.getText();
        patient.contact_no = txtContact.getText();
        patient.conditions = txtConditions.getText();
        patient.allergy = txtAllergy.getText();
        svc.updatePatient(patient);
        saved = true;
        dispose();
    }


    
}
