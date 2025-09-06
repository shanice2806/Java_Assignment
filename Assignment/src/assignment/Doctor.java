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
    public String getDoctorId() {
        return doctorId;
    }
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
        public String dob;
        public String gender;
        public String contact_no;
        public String conditions;
        public String allergy;
        
    
        
        public Patient(String id, String name) { this.id = id; this.name = name; }
    }
    public static class MedicalRecord {
    public String recordId;
    public String patientId;
    public String date;
    public String diagnosis;
    public String doctorNote;
    public String doctorId;
    public String treatmentPlan;
    public String followUpRequired;
    public String prescriptionId;
    public String labTestRequired;
    public String referralNeeded;
    public String recordStatus;

    public MedicalRecord(String patientId) {this.patientId = patientId;}
    }

    public static class Prescription {
    public String patientId;
    public String medicine;
    public String preId;
    public String doctorId;
    public String preDate;
    public String startDate;
    public String endDate;
    public String dosage;
    public String frequency;
    public String quantity;
    public String instructions;
    public String dispenseStatus;
    public String therapyStatus;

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
    private final Map<String, Patient> patients = new java.util.LinkedHashMap<>();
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

    public java.util.List<Patient> searchPatients(String key) {
        if (key == null) return java.util.Collections.emptyList();
        String k = key.trim().toLowerCase(Locale.ROOT);
        if (k.isEmpty()) return java.util.Collections.emptyList();

        return patients.values().stream()
                .filter(p ->
                        p.id.equalsIgnoreCase(k) ||
                        (p.name != null && p.name.toLowerCase(Locale.ROOT).contains(k)) ||
                        // Optional: if you also store fullName
                        (hasText(p.name) && p.name.toLowerCase(Locale.ROOT).contains(k))
                )
                .collect(Collectors.toList());
    }

    private static boolean hasText(String s) { return s != null && !s.isEmpty(); }
    // in Doctor.java (fields you already have)
    


// Call this after you load from disk
private void persistPrescriptions() {
    // convert to lines and write via File_Handling_Doctor
    List<String> lines = prescriptions.stream().map(this::rxToLine).collect(java.util.stream.Collectors.toList());
    store.writeFile("prescription.txt", lines); // adjust your file name
}

private String rxToLine(Prescription rx) {
    // align with your schema: preID|itemID|patientID|doctorID|preDate|startDate|endDate|frequency|dosage|quantity|instructions|dispenseStatus|therapyStatus
    // Generate preID if missing
    if (rx.medicine == null || rx.preId.isEmpty()) rx.preId = "RX" + System.currentTimeMillis();
    // If you only store item name, put it into itemID or add mapping
    String itemId = (rx.medicine != null && !rx.medicine.isEmpty()) ? rx.medicine : rx.preId;
    return String.join("|",
            nz(rx.preId), nz(rx.medicine), nz(rx.patientId), nz(rx.doctorId),
            nz(rx.preDate), nz(rx.startDate), nz(rx.endDate),
            nz(rx.frequency), nz(rx.dosage), nz(rx.quantity),
            nz(rx.instructions), nz(rx.dispenseStatus));
}

private static String nz(String s){ return (s==null)?"":s; }

// Replace or insert a prescription for a patient+medicine
public void saveOrUpdatePrescription(Prescription rx) {
    // simple upsert rule: match by (patientId, itemName) or (patientId, itemID)
    for (int i = 0; i < prescriptions.size(); i++) {
        Prescription p = prescriptions.get(i);
        boolean samePatient = nz(p.patientId).equals(nz(rx.patientId));
        boolean sameItem =
                !nz(p.medicine).isEmpty()  && nz(p.medicine).equals(nz(rx.medicine)) ||
                !nz(p.medicine).isEmpty()&& nz(p.medicine).equalsIgnoreCase(nz(rx.medicine));
        if (samePatient && sameItem) {
            prescriptions.set(i, rx);
            persistPrescriptions();
            return;
        }
    }
    prescriptions.add(rx);
    persistPrescriptions();
}

public void addPrescription(Prescription rx) {
    prescriptions.add(rx);
    persistPrescriptions();
}

    
}
