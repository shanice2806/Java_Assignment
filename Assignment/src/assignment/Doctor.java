/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignment;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 *
 * @author SHANICEWONG
 */
public class Doctor {
    public static class Appointment {
        public String id, patientId, status, reason;
        public LocalDateTime dateTime;
        public Appointment(String id, String patientId, LocalDateTime dt, String status, String reason) {
            this.id = id; this.patientId = patientId; this.dateTime = dt; this.status = status; this.reason = reason;
        }    
    }
    public static class Patient {
         public String id;
        public String name;
        public String gender;
        public String dob;
        public String contact_no;
        public String conditions;
        
    
        
        public Patient(String id, String name) { this.id = id; this.name = name; }
    }
    public static class MedicalRecord {
    public String patientId;
    public String diagnosis;
    public String treatmentPlan;
    public String doctorNote;
    public String followUpRequired;
    public String labTestRequired;
    public String referralNeeded;
    public String recordStatus;

    public MedicalRecord(String patientId) {this.patientId = patientId;}
    }

    public static class Prescription {
    public String patientId;
    public String medicine;
    public String dosage;
    public String frequency;
    public String quantity;
    public String instructions;
    public String dispenseStatus;

    public Prescription(String patientId) {
        this.patientId = patientId;
    }
}

    
    public static class Inventory {
        public String sku, name; public int stock;
        public Inventory(String sku, String name, int stock){ this.sku=sku; this.name=name; this.stock=stock; }
    }
    private final File_Handling_Doctor store;
    private String doctorId;
    private final Map<String, Patient> patients = new LinkedHashMap<>();
    private final List<Appointment> appts = new ArrayList<>();
    private final List<Inventory> inventory = new ArrayList<>();
    
    public Doctor(String baseFolder) {
        this.store = new File_Handling_Doctor(baseFolder);
        loadAll();
    }
    public Doctor(String baseFolder, String doctorId) {
        this(baseFolder);          // reuse the 1-arg constructor
        this.doctorId = doctorId;  // store it if you need it later
    }
    private void loadAll(){
        for (String line : store.readFile("patients.txt")) {
            if (line.isBlank()) continue;
            String[] a = line.split(",", -1);
            patients.put(a[0], new Patient(a[0], a[1]));
        }
        for (String line : store.readFile("appointments.txt")) {
            if (line.isBlank()) continue;
            String[] a = line.split(",", -1);
            appts.add(new Appointment(a[0], a[1], LocalDateTime.parse(a[2]), a[3], a[4]));
        }
        for (String line : store.readFile("inventory.txt")) {
            if (line.isBlank()) continue;
            String[] a = line.split(",", -1);
            inventory.add(new Inventory(a[0], a[1], Integer.parseInt(a[2])));
        }
        appts.sort(Comparator.comparing(ap -> ap.dateTime));
    }
    public String todayString() { return LocalDate.now().toString(); }
    
    public Optional<Appointment> nextAppointmentFrom(LocalDate from) {
        return appts.stream()
                .filter(a -> !a.dateTime.toLocalDate().isBefore(from))
                .min(Comparator.comparing(a -> a.dateTime));
    }
    public long pendingApprovalsCount() {
        return appts.stream().filter(a -> "REQUESTED".equalsIgnoreCase(a.status)).count();
    }
    public List<Inventory> firstNInventory(int n) {
        return inventory.stream().limit(n).collect(Collectors.toList());
    }
    public String patientName(String patientId) {
        Patient p = patients.get(patientId);
        return (p == null) ? patientId : p.name;
    }
    public static final DateTimeFormatter DT_DMY_HM = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    public List<Appointment> listAppointments(LocalDate from, LocalDate to) {
    return appts.stream()
            .filter(a -> from == null || !a.dateTime.toLocalDate().isBefore(from))
            .filter(a -> to   == null || !a.dateTime.toLocalDate().isAfter(to))
            .sorted(Comparator.comparing(a -> a.dateTime))
            .collect(Collectors.toList());
}
    public List<LocalDate> distinctAppointmentDates() {
    return appts.stream()
            .map(a -> a.dateTime.toLocalDate())
            .distinct()
            .sorted()
            .collect(Collectors.toList());
}
    public void updateAppointmentStatus(String apptId, String newStatus) {
    boolean changed = false;
    for (Appointment a : appts) {
        if (a.id.equals(apptId)) {
            a.status = newStatus;
            changed = true;
            break;
        }
    }
    if (changed) saveAppointmentsToFile();
}
    private void saveAppointmentsToFile() {
    List<String> lines = appts.stream().map(a ->
        String.join(",",
            a.id, a.patientId,
            a.dateTime.toString(),     // ISO 8601, e.g. 2025-09-06T10:00
            a.status,
            a.reason)
    ).collect(Collectors.toList());
    store.writeFile("appointments.txt", lines);
}
    public Patient findPatient(String key) {
    // Example: match by id or name
    for (Patient p : patients.values()) {
        if (p.id.equalsIgnoreCase(key) || p.name.equalsIgnoreCase(key)) {
            return p;
        }
    }
    return null; // not found
}

    public MedicalRecord findMedicalRecord(String patientId) {
    for (MedicalRecord r : records) {   // make sure you have a List<MedicalRecord> records
        if (r.patientId.equals(patientId)) {
            return r;
        }
    }
    return null;
}

    public Prescription findPrescription(String patientId) {
    for (Prescription rx : prescriptions) {  // make sure you have a List<Prescription> prescriptions
        if (rx.patientId.equals(patientId)) {
            return rx;
        }
    }
    return null;
}
    private final List<MedicalRecord> records   = new ArrayList<>();      // <— add
    private final List<Prescription> prescriptions = new ArrayList<>();
}
