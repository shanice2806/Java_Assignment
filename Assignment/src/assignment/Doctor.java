/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignment;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class Doctor {
    public static final String DEFAULT_BASE = "src/assignment/Data";
    private static final String DELIM = "\\|";
    private static final String FN_PATIENT        = "patient";
    private static final String FN_APPOINTMENT    = "appointments";
    private static final String FN_MEDICAL_RECORD = "medical_records";
    private static final String FN_PRESCRIPTION   = "prescription";
    private static final String FN_SUPPLIES       = "supplies";
    private static final String FN_INVENTORY      = "inventory";


    
    public static class Appointment {
        public  String id, patientId, doctorId, status, reason;
        public  LocalDateTime dateTime;
        public Appointment(String id, String patientId, String doctorId,
                           LocalDateTime dt, String status, String reason) {
            this.id=id; this.patientId=patientId; this.doctorId=doctorId;
            this.dateTime=dt; this.status=status; this.reason=reason;
        }
    }

    public static class Patient {
        public  String id, name, gender, dob, contact_no, conditions, allergy;
        public Patient(String id, String name, String gender, String dob,
                       String contact_no, String conditions, String allergy) {
            this.id=id; this.name=name; this.gender=gender; this.dob=dob;
            this.contact_no=contact_no; this.conditions=conditions; this.allergy=allergy;
        }
    }

    public static class MedicalRecord {
        public final String recordId, patientId, diagnosis, doctorNote, doctorId,
                treatmentPlan, followUpRequired, labTestRequired, referralNeeded, recordStatus;
        public final LocalDate date;
        public MedicalRecord(String recordId, String patientId, LocalDate date,
                             String diagnosis, String doctorNote, String doctorId,
                             String treatmentPlan, String followUpRequired,
                             String labTestRequired, String referralNeeded, String recordStatus) {
            this.recordId=recordId; this.patientId=patientId; this.date=date;
            this.diagnosis=diagnosis; this.doctorNote=doctorNote; this.doctorId=doctorId;
            this.treatmentPlan=treatmentPlan; this.followUpRequired=followUpRequired;
            this.labTestRequired=labTestRequired; this.referralNeeded=referralNeeded; this.recordStatus=recordStatus;
        }
    }

    public static class Prescription {
        public String preId, itemId, patientId, doctorId, preDate, startDate, endDate,
                frequency, dosage, quantity, instructions, dispenseStatus, therapyStatus, medicineName;
    }

    public static class Inventory {
        public final String itemId, name; public final int stock;
        public Inventory(String itemId, String name, int stock){ this.itemId=itemId; this.name=name; this.stock=stock; }
    }
    private static int indexOfIgnoreCase(String[] cols, String key) {
    for (int i = 0; i < cols.length; i++) {
        if (cols[i] != null && cols[i].trim().equalsIgnoreCase(key)) return i;
    }
    return -1;
}

    /* ---------- fields ---------- */
    private final File_Handling_Doctor store;
    
    private final String doctorId;
    private final String baseFolder;

    private final Map<String,Patient> patients = new LinkedHashMap<>();
    private final List<Appointment> appts = new ArrayList<>();
    private final List<MedicalRecord> records = new ArrayList<>();
    private final List<Prescription> prescriptions = new ArrayList<>();
    private final Map<String,String> itemNameById = new HashMap<>(); // supplies map
    


    /* ---------- ctor ---------- */
    public Doctor (String baseFolder) {
        this(baseFolder,"");
    }
    public Doctor(String baseFolder, String doctorId) {
        this.baseFolder = baseFolder;
        this.doctorId = doctorId;
        this.store = new File_Handling_Doctor(baseFolder);
        loadAll();
    }

    public String getDoctorId() { return doctorId; }

    /* ---------- loading ---------- */
    private void loadAll() {
        loadSupplies();
        loadPatients();
        loadAppointments();
        loadMedicalRecords();
        loadPrescriptions();
        appts.sort(Comparator.comparing(a -> a.dateTime));
    }

    private void loadSupplies() {
        for (Map<String,String> r : store.readFileAsTable(FN_SUPPLIES, DELIM)) {
            String id = val(r,"itemID","ItemID");
            String nm = val(r,"name","Name");
            if (!id.isBlank()) itemNameById.put(id, nm);
        }
    }

    private void loadPatients() {
        for (Map<String,String> r : store.readFileAsTable(FN_PATIENT, DELIM)) {
            String id = val(r,"patientID","PatientID");
            if (id.isBlank()) continue;
            patients.put(id, new Patient(
                id,
                val(r,"fullName","name","FullName"),
                val(r,"gender","Gender"),
                val(r,"DOB","dob"),
                val(r,"contact_no","contact","Contact"),
                val(r,"chronicConditions","conditions","ChronicConditions"),
                val(r,"allergies","Allergies")
            ));
        }
    }

    private void loadAppointments() {
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter tf = DateTimeFormatter.ofPattern("HH:mm");
        for (Map<String,String> r : store.readFileAsTable(FN_APPOINTMENT, DELIM)) {
            String did = val(r,"DoctorID","doctorID");
            if (!doctorId.equalsIgnoreCase(did)) continue;           // only this doctor’s
            try {
                LocalDate d = LocalDate.parse(val(r,"AppointmentDate"), df);
                LocalTime t = LocalTime.parse(val(r,"Time"), tf);
                appts.add(new Appointment(
                    val(r,"AppointmentID"),
                    val(r,"PatientID","patientID"),
                    did,
                    LocalDateTime.of(d,t),
                    val(r,"Status"),
                    val(r,"ReasonForVisit","reason")
                ));
            } catch (Exception ignore) { /* skip malformed rows */ }
        }
    }

    private void loadMedicalRecords() {
        DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (Map<String,String> r : store.readFileAsTable(FN_MEDICAL_RECORD, DELIM)) {
            String did = val(r,"DoctorID","doctorID");
            if (!doctorId.equalsIgnoreCase(did)) continue;
            LocalDate d = parseDate(val(r,"Date","date"), df);
            records.add(new MedicalRecord(
                val(r,"RecordID","recordId","id"),
                val(r,"PatientID","patientID"),
                d,
                val(r,"Diagnosis"),
                val(r,"DoctorNote","note"),
                did,
                val(r,"TreatmentPlan","treatmentPlan"),
                val(r,"Follow-up Required","followUpRequired","FollowUpRequired"),
                val(r,"LabTestRequired","labTestRequired"),
                val(r,"ReferralNeeded","referralNeeded"),
                val(r,"RecordStatus","status")
            ));
        }
        records.sort(Comparator.comparing(r -> r.date, Comparator.nullsLast(Comparator.naturalOrder())));
    }

    private void loadPrescriptions() {
        for (Map<String,String> r : store.readFileAsTable(FN_PRESCRIPTION, DELIM)) {
            String did = val(r,"doctorID","DoctorID");
            if (!doctorId.equalsIgnoreCase(did)) continue;
            Prescription rx = new Prescription();
            rx.preId = val(r,"preID","PreID");
            rx.itemId = val(r,"itemID","ItemID");
            rx.medicineName = itemNameById.getOrDefault(rx.itemId, rx.itemId);
            rx.patientId = val(r,"patientID","PatientID");
            rx.doctorId = did;
            rx.preDate = val(r,"preDate","PreDate","Date");
            rx.startDate = val(r,"startDate");
            rx.endDate = val(r,"endDate");
            rx.frequency = val(r,"frequency");
            rx.dosage = val(r,"dosage");
            rx.quantity = val(r,"quantity");
            rx.instructions = val(r,"instructions");
            rx.dispenseStatus = val(r,"dispenseStatus","DispenseStatus");
            rx.therapyStatus = val(r,"therapyStatus","TherapyStatus");
            prescriptions.add(rx);
        }
    }

    /* ---------- Queries (used by frames) ---------- */

    public Optional<Appointment> nextAppointmentFrom(LocalDate from) {
        LocalDateTime start = from == null ? LocalDateTime.now() : from.atStartOfDay();
        return appts.stream()
            .filter(a -> !"Cancelled".equalsIgnoreCase(a.status))
            .filter(a -> !a.dateTime.isBefore(start))
            .min(Comparator.comparing(a -> a.dateTime));
    }

    public long pendingApprovalsCount() {
        return prescriptions.stream()
            .filter(p -> "PENDING".equalsIgnoreCase(p.dispenseStatus))
            .count();
    }

    public List<Appointment> listAppointments(LocalDate from, LocalDate to) {
        return appts.stream()
            .filter(a -> from==null || !a.dateTime.toLocalDate().isBefore(from))
            .filter(a -> to==null   || !a.dateTime.toLocalDate().isAfter(to))
            .sorted(Comparator.comparing(a -> a.dateTime))
            .collect(Collectors.toList());
    }

    public List<LocalDate> distinctAppointmentDates() {
        return appts.stream().map(a -> a.dateTime.toLocalDate()).distinct().sorted().collect(Collectors.toList());
    }

    public Patient findPatient(String key) {
        if (key == null) return null;
        for (Patient p : patients.values()) {
            if (p.id.equalsIgnoreCase(key) || safe(p.name).equalsIgnoreCase(key)) return p;
        }
        return null;
    }
    public void updatePatient(Patient p) {
    if (p == null || p.id == null || p.id.isEmpty()) return;

    // update in-memory cache
    patients.put(p.id, p);

    // write back to disk
    savePatientToFile(p);
}
    private void savePatientToFile(Patient p) {
    try {
        java.util.List<String> lines = store.readFile(FN_PATIENT);
        if (lines == null || lines.isEmpty()) return;

        String header = lines.get(0);
        String[] cols = header.split("\\|", -1);

        int iId   = idxOf(cols, "patientID", "PatientID");
        int iName = idxOf(cols, "fullName", "name");
        int iDob  = idxOf(cols, "DOB", "dob");
        int iGen  = idxOf(cols, "gender");
        int iTel  = idxOf(cols, "contact_no", "contact", "phone");
        int iCond = idxOf(cols, "chronicConditions", "conditions");
        int iAlg  = idxOf(cols, "allergies", "allergy");

        for (int i = 1; i < lines.size(); i++) {
            String[] a = lines.get(i).split("\\|", -1);
            if (iId < 0 || a.length <= iId) continue;
            if (!p.id.equalsIgnoreCase(a[iId])) continue;

            if (iName >= 0 && iName < a.length) a[iName] = nz(p.name);
            if (iDob  >= 0 && iDob  < a.length) a[iDob]  = nz(p.dob);
            if (iGen  >= 0 && iGen  < a.length) a[iGen]  = nz(p.gender);
            if (iTel  >= 0 && iTel  < a.length) a[iTel]  = nz(p.contact_no);
            if (iCond >= 0 && iCond < a.length) a[iCond] = nz(p.conditions);
            if (iAlg  >= 0 && iAlg  < a.length) a[iAlg]  = nz(p.allergy);

            lines.set(i, String.join("|", a));
            break;
        }
        store.writeFile(FN_PATIENT, lines);
    } catch (Exception ex) {
        ex.printStackTrace();
    }
}
    private static int idxOf(String[] cols, String... names) {
    for (int i = 0; i < cols.length; i++) {
        String c = cols[i] == null ? "" : cols[i].trim();
        for (String n : names) if (c.equalsIgnoreCase(n)) return i;
    }
    return -1;
}



    public MedicalRecord latestMedicalRecord(String patientId) {
        return records.stream()
            .filter(r -> patientId.equalsIgnoreCase(r.patientId))
            .max(Comparator.comparing(r -> r.date, Comparator.nullsFirst(Comparator.naturalOrder())))
            .orElse(null);
    }

    public Prescription latestPrescription(String patientId) {
        return prescriptions.stream()
            .filter(r -> patientId.equalsIgnoreCase(r.patientId))
            .max(Comparator.comparing(r -> parseDateSafe(r.preDate)))
            .orElse(null);
    }

    public String patientName(String patientId) {
        Patient p = patients.get(patientId);
        return p == null ? patientId : p.name;
    }

    /* ---------- Writing prescriptions ---------- */

    public void saveOrUpdatePrescription(Prescription rx) {
        // upsert by (patientId, itemId)
        for (int i=0; i<prescriptions.size(); i++) {
            Prescription p = prescriptions.get(i);
            if (eq(p.patientId, rx.patientId) && eq(p.itemId, rx.itemId)) {
                prescriptions.set(i, rx);
                persistPrescriptions();
                return;
            }
        }
        // new
        if (isEmpty(rx.preId)) rx.preId = nextPreId();
        prescriptions.add(rx);
        persistPrescriptions();
    }

    private void persistPrescriptions() {
        List<String> lines = new ArrayList<>();
        // header
        lines.add("preID|itemID|patientID|doctorID|preDate|startDate|endDate|frequency|dosage|quantity|instructions|dispenseStatus|therapyStatus");
        // rows
        for (Prescription r : prescriptions) lines.add(rxToLine(r));
        store.writeFile("prescription.txt", lines);
    }
    private void saveAppointmentStatusToFile(String apptId, String newStatus) {
    try {
        java.util.List<String> lines = store.readFile(FN_APPOINTMENT);
        if (lines == null || lines.isEmpty()) return;

        String header = lines.get(0);
        String[] cols = header.split("\\|", -1);
        int idxId     = indexOfIgnoreCase(cols, "AppointmentID");
        int idxStatus = indexOfIgnoreCase(cols, "Status");
        if (idxId < 0 || idxStatus < 0) return;

        for (int i = 1; i < lines.size(); i++) {
            String[] a = lines.get(i).split("\\|", -1);
            if (a.length <= Math.max(idxId, idxStatus)) continue;
            if (apptId.equals(a[idxId])) {
                a[idxStatus] = newStatus;
                lines.set(i, String.join("|", a));
                break;
            }
        }
        store.writeFile(FN_APPOINTMENT, lines);
    } catch (Exception ex) {
        ex.printStackTrace();
    }
    }

    private String rxToLine(Prescription r) {
        return String.join("|",
            nz(r.preId), nz(r.itemId), nz(r.patientId), nz(r.doctorId),
            nz(r.preDate), nz(r.startDate), nz(r.endDate),
            nz(r.frequency), nz(r.dosage), nz(r.quantity),
            nz(r.instructions), nz(r.dispenseStatus), nz(r.therapyStatus)
        );
    }

    private String nextPreId() {
        int max = 0;
        for (Prescription p : prescriptions) {
            String n = p.preId == null ? "" : p.preId.replaceAll("\\D+", "");
            try { max = Math.max(max, Integer.parseInt(n)); } catch (Exception ignore) {}
        }
        return "PR" + String.format("%04d", max+1);
    }

    /* ---------- helpers ---------- */
    private static String val(Map<String,String> m, String... keys) {
        for (String k : keys) {
            String v = m.get(k);
            if (v != null && !v.isEmpty()) return v.trim();
        }
        return "";
    }
    private static String nz(String s){ return s==null? "" : s; }
    private static String safe(String s){ return s==null? "" : s; }
    private static boolean eq(String a,String b){ return nz(a).equalsIgnoreCase(nz(b)); }
    private static LocalDate parseDate(String s, DateTimeFormatter f){
        try { return (s==null||s.isBlank()) ? null : LocalDate.parse(s.trim(), f); }
        catch(Exception e){ return null; }
    }
    private static boolean isEmpty(String s) {
    return s == null || s.trim().isEmpty();
    }
    private static LocalDate parseDateSafe(String s){
        if (s==null||s.isBlank()) return LocalDate.MIN;
        for (String fmt : new String[]{"yyyy-MM-dd","dd/MM/yyyy","MM/dd/yyyy"}) {
            try { return LocalDate.parse(s, DateTimeFormatter.ofPattern(fmt)); } catch(Exception ignored){}
        }
        return LocalDate.MIN;
    }
    public void updateAppointmentStatus (String apptId, String newStatus) {
        boolean changed = false;
        for (Appointment a : appts) {
            if (a.id.equals(apptId)) {
                a.status = newStatus;
                changed = true;
                break;
            }
        }
        if (changed) saveAppointmentStatusToFile(apptId, newStatus);
    }
}


    


