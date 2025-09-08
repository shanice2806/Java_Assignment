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
    private static final String FN_USER = "user";
    private static final String FN_DOCTOR = "doctor";
    // Appointments date/time formats
    private static final java.time.format.DateTimeFormatter APPT_DATE =
        java.time.format.DateTimeFormatter.ISO_LOCAL_DATE;        // yyyy-MM-dd
    private static final java.time.format.DateTimeFormatter APPT_TIME =
        java.time.format.DateTimeFormatter.ofPattern("HH:mm");    // 09:00
    private static final java.time.format.DateTimeFormatter APPT_DT_ISO =
        java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME;   // 2025-08-20T09:00
    private static final java.time.format.DateTimeFormatter APPT_DT_SPACE =
        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"); // 2025-08-20 09:00
    private static final java.util.logging.Logger logger =
        java.util.logging.Logger.getLogger(Doctor.class.getName());
    


    



    




    
    public static class Appointment {
        public  String id, patientId, doctorId, status, reason;
        public  java.time.LocalDateTime dateTime;
        public Appointment(String id, String patientId, String doctorId,
                           LocalDateTime dt, String status, String reason) {
            this.id=id; this.patientId=patientId; this.doctorId=doctorId;
            this.dateTime=dt; this.status=status; this.reason=reason;
        }
    }
    public static final class Profile {
    public final String id, name, specialization;
    public Profile(String id, String name, String specialization) {
        this.id = id; this.name = name; this.specialization = specialization;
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

    private final Map<String,Patient> patient = new LinkedHashMap<>();
    private final List<Appointment> appt = new ArrayList<>();
    private final List<MedicalRecord> record = new ArrayList<>();
    private final List<Prescription> prescription = new ArrayList<>();
    private final Map<String,String> itemNameById = new HashMap<>(); // supplies map
    private static final java.util.Map<String, Profile> doctorById = new java.util.HashMap<>();
    private static final java.util.Map<String, String> sessionApptStatus = new java.util.HashMap<>();
    private static boolean sessionCleared = false;
    private boolean allDoctors() {
    return doctorId == null || doctorId.isBlank() || "ALL".equalsIgnoreCase(doctorId);
}
    private boolean eq(String a, String b) { return a == null ? b == null : a.equalsIgnoreCase(b); }


    


    /* ---------- ctor ---------- */
    public Doctor (String baseFolder) {
        this(baseFolder,"");
    }
    public Doctor(String baseFolder, String doctorId) {
        this.baseFolder = baseFolder;
        this.doctorId = doctorId;
        this.store = new File_Handling_Doctor(baseFolder);
        System.out.println("Base = " + store.getBaseFolder());
        store.debugProbe(Doctor.FN_PATIENT);
        System.out.println("[DEBUG] reading patients...");
        System.out.println("[DEBUG] loaded patients: " + patient.size());
        System.out.println("[DEBUG] patient ids: " + patient.keySet());        // should print ".../src/assignment/Data/supplies exists? true"
        debugDumpFirstLines();
        loadAll();
    }

    public String getDoctorId() { return doctorId; }
    
    private static String pick(java.util.Map<String,String> row, String... keys) {
    for (String k : keys) {
        String v = row.get(k);
        if (v != null && !v.isBlank()) return v.trim();
    }
    return "";
}
    private static String val(java.util.Map<String,String> r, String... keys) {
    for (String k : keys) {
        String v = r.get(k);
        if (v != null && !v.isBlank()) return v.trim();
    }
    return "";
}
// --- Doctor-specific helpers (safe: won't affect other files) ---
private static String docTok(String[] a, int i) {
    return (a != null && i >= 0 && i < a.length) ? a[i].trim() : "";
}

private static boolean docIsHeaderLike(String line, String... mustContainLower) {
    if (line == null) return false;
    String s = line.toLowerCase(java.util.Locale.ROOT);
    for (String k : mustContainLower) if (!s.contains(k)) return false;
    return true;
}



    
    private static void loadDoctors() {
    if (!doctorById.isEmpty()) return;
    File_Handling_Doctor fhd = new File_Handling_Doctor(Doctor.DEFAULT_BASE);

    // ===== A) Try header-aware (doctor.txt) =====
    try {
        for (java.util.Map<String,String> r : fhd.readFileAsTable(FN_DOCTOR, DELIM)) {
            String did   = val(r, "doctorID", "id", "ID");
            String name = val(r, "doctorName","name", "fullName");
            String spec = val(r, "speciality","specialization", "spec");
            if (!did.isBlank()) {
                doctorById.put(did, new Profile(did, nz(name), nz(spec)));
            }
        }
        if (!doctorById.isEmpty()) return;
    } catch (Exception ignore) {}

    // ===== B) Try header-aware users table (user.txt) =====
    try {
        java.util.List<String> lines = fhd.readFile(FN_DOCTOR);
        for (String line : lines) {
            if (line == null) continue;
            String t = line.trim();
            if (t.isEmpty() || t.startsWith("#")) continue;
            if (docIsHeaderLike(t, "doctor", "special")) continue; // skip accidental header

            String[] a  = t.split("\\|", -1);
            String did  = docTok(a, 0);         // doctorID   (e.g., D001)
            /*String uid = docTok(a, 1);*/       // userID     (e.g., U003) — not used here
            String name = docTok(a, 2);         // doctorName (e.g., John Smith)
            String spec = docTok(a, 3);         // speciality (e.g., Pulmonology)

            if (!isBlank(did))
                doctorById.put(did, new Profile(did, nz(name), nz(spec)));
        }
        if (!doctorById.isEmpty()) return;
    } catch (Exception ignore) {}

    // (Optional) If doctor.txt is missing completely, you could infer doctors
    // from user.txt by role=DOCTOR, but you will NOT have a doctorID (D001).
    // We skip that to avoid wrong mappings.
}

// small utilities used above
private static boolean isBlank(String s) { return s == null || s.isBlank(); }
private static String nz(String s) { return isBlank(s) ? "" : s.trim(); }
private static String firstNonBlank(java.util.Map<String,String> r, String... keys) {
    for (String k : keys) {
        String v = r.get(k);
        if (!isBlank(v)) return v.trim();
    }
    return "";
}

// public accessor
public static Profile getDoctorProfile(String doctorId) {
    loadDoctors();
    Profile p = doctorById.get(doctorId);
    if (p != null) {
        System.out.println("[DEBUG] doctor profile: " + p.id + " | " + p.name + " | " + p.specialization);
        return p;
    }
    System.out.println("[DEBUG] doctor profile NOT FOUND for id=" + doctorId);
    return new Profile(doctorId, "", "");
}

    /* ---------- loading ---------- */
    private void loadAll() {
        loadSupplies();
        loadPatients();
        loadAppointments();
        loadMedicalRecords();
        loadPrescriptions();
        appt.sort(Comparator.comparing(a -> a.dateTime));
    }

    private void loadSupplies() {
        for (Map<String,String> r : store.readFileAsTable(FN_SUPPLIES, DELIM)) {
            String id = val(r,"itemID","ItemID");
            String nm = val(r,"name","Name");
            if (!id.isBlank()) itemNameById.put(id, nm);
        }
    }

    private void loadPatients() {
    // Try header-aware first
    for (Map<String,String> r : store.readFileAsTable(FN_PATIENT, DELIM)) {
        String id   = val(r, "patientID", "id");
        String name = val(r, "fullName", "name");
        String gen  = val(r, "gender");
        String dob  = val(r, "DOB", "dob");
        String tel  = val(r, "contact_no", "contact");
        String cond = val(r, "chronicConditions", "conditions");
        String alg  = val(r, "allergies", "allergy");
        if (!id.isBlank()) patient.put(id, new Patient(id, name, gen, dob, tel, cond, alg));
    }
    if (!patient.isEmpty()) return; // parsed with header

    // ---- No-header fallback (fixed positions) ----
    java.util.List<String> lines = store.readFile(FN_PATIENT);
    for (String line : lines) {
        if (isHeaderLine(line, "patientid","fullname","gender")) continue;
        String[] a = line.split("\\|", -1);
        String id   = tok(a, 0);
        String name = tok(a, 2);
        String dob  = tok(a, 5);
        String gen  = tok(a, 6);
        String tel  = tok(a, 7);
        String cond = tok(a, 11);
        String alg  = tok(a, 12);
        if (!id.isBlank()) patient.put(id, new Patient(id, name, gen, dob, tel, cond, alg));
    }
}



    private void loadAppointments() {
    appt.clear();// get the display name for this doctor id (used when file has DoctorName instead of DoctorID)
    Doctor.Profile prof = getDoctorProfile(doctorId);   // or Doctor.getDoctorProfile(...) if static
    String myName = (prof != null ? prof.name : "");


    // ===== Header-aware read =====
    try {
        for (Map<String, String> r : store.readFileAsTable(FN_APPOINTMENT, DELIM)) {
            String did   = val(r, "DoctorID", "doctorID", "doctorId", "docId", "StaffID", "staffID");
            String dname = val(r, "DoctorName", "doctorName", "doctor", "Doctor");
            String apptId = val(r, "AppointmentID", "apptID", "id", "ApptID", "appointmentId");
            String status = val(r, "Status", "status", "apptStatus");
            status = sessionStatus(apptId,status);
            String reason = val(r, "ReasonForVisit", "reason", "Reason");
            
            

// keep rows for this doctor by ID OR by name (file may have only DoctorName)
    if (!allDoctors()) {
    boolean byId   = eq(did,   doctorId);
    boolean byName = eq(dname, myName);   // doctorName is your instance field
    if (!(byId || byName)) continue;
}


            java.time.LocalDate d = null;
            java.time.LocalTime t = null;

            try { d = java.time.LocalDate.parse(val(r, "AppointmentDate", "date", "Date"), APPT_DATE); }
            catch (Exception ignored) {}

            try { t = java.time.LocalTime.parse(val(r, "Time", "time", "Time"), APPT_TIME); }
            catch (Exception ignored) {}

            if (d == null) continue;
            if (t == null) t = java.time.LocalTime.MIDNIGHT;

            appt.add(new Appointment(
                val(r, "AppointmentID", "apptID", "id"),
                val(r, "patientID", "PatientID", "pid"),
                did,
                java.time.LocalDateTime.of(d, t),
                val(r, "Status", "status", "apptStatus"),
                val(r, "ReasonForVisit", "reason", "Reason")
            ));
        }
    } catch (Exception ignored) {}

    if (!appt.isEmpty()) {
        appt.sort(java.util.Comparator.comparing(a -> a.dateTime,
                java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())));
        return;
    }

    // ===== Fixed-position fallback (no header) =====
    // ---------- No-header fallback (fixed positions) ----------
java.util.List<String> lines = store.readFile(FN_APPOINTMENT);
for (String line : lines) {
    if (isHeaderLine(line, "appointmentid", "patientid")) continue;
    if (line == null || line.isBlank() || line.startsWith("#")) continue;

    String[] a = line.split("\\|", -1);

    String apptId = tok(a, 0);
    String pid    = tok(a, 1);
    String did    = tok(a, 2);   // S001 (staff/doctor id in your file)
    String dname  = tok(a, 3);   // "John Smith"
    String date   = tok(a, 4);   // YYYY-MM-DD
    String time   = tok(a, 5);   // HH:mm (may be blank)
    String status = tok(a, 6);
    String reason = tok(a, 7);
    status = sessionApptStatus.getOrDefault(apptId, status);
    status = sessionStatus(apptId, status);    // <- overlay session value


    // keep only this doctor's rows (by id OR by display name)
    if (!allDoctors()) {
        boolean byId    = eq(did, doctorId);
        boolean byName  = eq(dname, myName);     // myName you computed above
        if (!byId && !byName) continue;
    }

    try {
        java.time.LocalDate d = java.time.LocalDate.parse(date, APPT_DATE);
        java.time.LocalTime t =
                (time == null || time.isBlank())
                        ? java.time.LocalTime.MIDNIGHT
                        : java.time.LocalTime.parse(time, APPT_TIME);

        appt.add(new Appointment(apptId, pid, did,
                java.time.LocalDateTime.of(d, t), status, reason));
    } catch (Exception ignored) { /* skip bad rows safely */ }
}

appt.sort(java.util.Comparator.comparing(a -> a.dateTime,
        java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())));
    }






    private void loadMedicalRecords() {
    // Detect header or fallback
    java.util.List<String> raw = store.readFile(FN_MEDICAL_RECORD);
    if (raw.isEmpty()) return;

    boolean hasHeader = raw.get(0).toLowerCase().contains("patient") ||
                        raw.get(0).toLowerCase().contains("doctor");

    java.util.List<java.util.Map<String,String>> rows;
    if (hasHeader) {
        rows = store.readFileAsTable(FN_MEDICAL_RECORD, DELIM);
    } else {
        rows = new java.util.ArrayList<>();
        for (String ln : raw) {
            if (ln == null || ln.isBlank()) continue;
            String[] a = ln.split("\\|", -1);
            if (a.length < 11) continue; // recordId..recordStatus (11+ cols)
            java.util.Map<String,String> r = new java.util.LinkedHashMap<>();
            r.put("recordID",          a[0]);
            r.put("patientID",         a[1]);
            r.put("date",              a[2]);
            r.put("diagnosis",         a[3]);
            r.put("doctorNote",        a[4]);
            r.put("doctorID",          a[5]);
            r.put("treatmentPlan",     a[6]);
            r.put("followUpRequired",  a[7]);
            r.put("labTestsRequired",  a[8]);
            r.put("referralNeeded",    a[9]);
            r.put("recordStatus",     (a.length>10 ? a[10] : ""));
            rows.add(r);
        }
    }

    DateTimeFormatter df = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    for (java.util.Map<String,String> r : rows) {
        String did = val(r, "doctorID", "DoctorID");
        //if (!doctorId.equalsIgnoreCase(did)) continue;    // keep only this doctor’s

        LocalDate d = parseDate(val(r, "date", "Date"), df);
        record.add(new MedicalRecord(
                val(r, "recordID","RecordID"),
                val(r, "patientID","PatientID"),
                d,
                val(r, "diagnosis","Diagnosis"),
                val(r, "doctorNote","DoctorNote"),
                did,
                val(r, "treatmentPlan","TreatmentPlan"),
                val(r, "followUpRequired","FollowUpRequired"),
                val(r, "labTestsRequired","LabTestsRequired"),
                val(r, "referralNeeded","ReferralNeeded"),
                val(r, "recordStatus","RecordStatus")
        ));
    }
    record.sort(java.util.Comparator.comparing(r -> r.date,
            java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())));
}



    private void loadPrescriptions() {
    java.util.List<String> raw = store.readFile(FN_PRESCRIPTION);
    if (raw.isEmpty()) return;

    boolean hasHeader = raw.get(0).toLowerCase().contains("patient") ||
                        raw.get(0).toLowerCase().contains("doctor");

    java.util.List<java.util.Map<String,String>> rows;
    if (hasHeader) {
        rows = store.readFileAsTable(FN_PRESCRIPTION, DELIM);
    } else {
        rows = new java.util.ArrayList<>();
        for (String ln : raw) {
            if (ln == null || ln.isBlank()) continue;
            String[] a = ln.split("\\|", -1);
            if (a.length < 13) continue; // preId..therapyStatus
            java.util.Map<String,String> r = new java.util.LinkedHashMap<>();
            r.put("preID",          a[0]);
            r.put("itemID",         a[1]);
            r.put("patientID",      a[2]);
            r.put("doctorID",       a[3]);
            r.put("preDate",        a[4]);
            r.put("startDate",      a[5]);
            r.put("endDate",        a[6]);
            r.put("frequency",      a[7]);
            r.put("dosage",         a[8]);
            r.put("quantity",       a[9]);
            r.put("instructions",   a[10]);
            r.put("dispenseStatus", a[11]);
            r.put("therapyStatus",  a[12]);
            rows.add(r);
        }
    }

    for (java.util.Map<String,String> r : rows) {
        String did = val(r,"doctorID","DoctorID");
        //if (!doctorId.equalsIgnoreCase(did)) continue;

        Prescription rx = new Prescription();
        rx.preId          = val(r,"preID","PreID");
        rx.itemId         = val(r,"itemID","ItemID");
        rx.patientId      = val(r,"patientID","PatientID");
        rx.doctorId       = did;
        rx.preDate        = val(r,"preDate","PreDate");
        rx.startDate      = val(r,"startDate","StartDate");
        rx.endDate        = val(r,"endDate","EndDate");
        rx.frequency      = val(r,"frequency","Frequency");
        rx.dosage         = val(r,"dosage","Dosage");
        rx.quantity       = val(r,"quantity","Quantity");
        rx.instructions   = val(r,"instructions","Instructions");
        rx.dispenseStatus = val(r,"dispenseStatus","DispenseStatus");
        rx.therapyStatus  = val(r,"therapyStatus","TherapyStatus");
        prescription.add(rx);
    }
}



    /* ---------- Queries (used by frames) ---------- */

    public Optional<Appointment> nextAppointmentFrom(LocalDate from) {
        LocalDateTime start = from == null ? LocalDateTime.now() : from.atStartOfDay();
        return appt.stream()
            .filter(a -> !"Cancelled".equalsIgnoreCase(a.status))
            .filter(a -> !a.dateTime.isBefore(start))
            .min(Comparator.comparing(a -> a.dateTime));
    }

    public long pendingApprovalsCount() {
        return prescription.stream()
            .filter(p -> "PENDING".equalsIgnoreCase(p.dispenseStatus))
            .count();
    }

    public Patient findPatient(String key) {
        if (key == null) return null;
    key = key.trim();
    if (key.isEmpty()) return null;

    // Fast path: if you store patients by id in the map, use it.
    Patient byId = patient.get(key);
    if (byId != null) return byId;

    // Fallback: search by name
    for (Patient p : patient.values()) {
        if (safe(p.name).equalsIgnoreCase(key)) return p;
    }
    return null;
    }
    // ===== Records =====
public MedicalRecord findRecord( String patientId) {
    if (patientId == null || patientId.isBlank()) return null;
    return latestMedicalRecord(patientId);

}

// ===== Prescriptions =====
public Prescription findPrescription( String patientId) {
    if (patientId == null || patientId.isBlank()) return null;
    return latestPrescription(patientId);

}

    public void updatePatient(Patient p) {
    if (p == null || p.id == null || p.id.isEmpty()) return;

    // update in-memory cache
    patient.put(p.id, p);

    // write back to disk
    savePatientToFile(p);
}
    private void savePatientToFile(Patient p) {
    try {
        java.util.List<String> lines = store.readFile(FN_PATIENT);
        if (lines == null || lines.isEmpty()) {
            lines = new ArrayList<>();
    lines.add("patientID|fullName|gender|DOB|contact_no|chronicConditions|allergies");
        }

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
        return record.stream()
            .filter(r -> patientId.equalsIgnoreCase(r.patientId))
            .max(Comparator.comparing(r -> r.date, Comparator.nullsFirst(Comparator.naturalOrder())))
            .orElse(null);
    }

    public Prescription latestPrescription(String patientId) {
        return prescription.stream()
            .filter(r -> patientId.equalsIgnoreCase(r.patientId))
            .max(Comparator.comparing(r -> parseDateSafe(r.preDate)))
            .orElse(null);
    }

    public String patientName(String patientId) {
        Patient p = patient.get(patientId);
        return p == null ? patientId : p.name;
    }

    /* ---------- Writing prescriptions ---------- */

    public void saveOrUpdatePrescription(Prescription rx) {
        // upsert by (patientId, itemId)
        for (int i=0; i<prescription.size(); i++) {
            Prescription p = prescription.get(i);
            if (eq(p.patientId, rx.patientId) && eq(p.itemId, rx.itemId)) {
                prescription.set(i, rx);
                persistPrescriptions();
                return;
            }
        }
        // new
        if (isEmpty(rx.preId)) rx.preId = nextPreId();
        prescription.add(rx);
        persistPrescriptions();
    }

    private void persistPrescriptions() {
        List<String> lines = new ArrayList<>();
        // header
        lines.add("preID|itemID|patientID|doctorID|preDate|startDate|endDate|frequency|dosage|quantity|instructions|dispenseStatus|therapyStatus");
        // rows
        for (Prescription r : prescription) lines.add(rxToLine(r));
        store.writeFile(FN_PRESCRIPTION, lines);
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
        for (Prescription p : prescription) {
            String n = p.preId == null ? "" : p.preId.replaceAll("\\D+", "");
            try { max = Math.max(max, Integer.parseInt(n)); } catch (Exception ignore) {}
        }
        return "PR" + String.format("%04d", max+1);
    }


    private static String get(String[] row, String[] header, String... keys) {
    for (String k : keys) {
        for (int i = 0; i < header.length; i++) {
            if (k.equalsIgnoreCase(header[i])) {
                return i < row.length ? row[i] : "";
            }
        }
    }
    return "";
}
    
    private static String safe(String s){ return s==null? "" : s; }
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
    public static boolean updateAppointmentStatus(String apptId, String newStatus) {
    if (apptId == null || apptId.isBlank()) return false;
    setSessionStatus(apptId, normalizeStatus(newStatus));
    return true;
}




private static String normalizeStatus(String s) {
    if (s == null) return "";
    s = s.trim();
    if (s.equalsIgnoreCase("confirmed")) return "CONFIRMED";
    if (s.equalsIgnoreCase("completed")) return "COMPLETED";
    if (s.equalsIgnoreCase("pending"))   return "PENDING";
    return s;
}

    public java.util.List<Appointment> listAppointments() {
    if (appt.isEmpty()) loadAppointments();
    return new java.util.ArrayList<>(appt);
}

public java.util.List<Appointment> listAppointments(
        java.time.LocalDate from, java.time.LocalDate to) {
    if (appt.isEmpty()) loadAppointments();

    return appt.stream()
        .filter(a -> a != null && a.dateTime != null)
        .filter(a -> from == null || !a.dateTime.toLocalDate().isBefore(from))
        .filter(a -> to   == null || !a.dateTime.toLocalDate().isAfter(to))
        .sorted(java.util.Comparator.comparing(x -> x.dateTime))
        .collect(java.util.stream.Collectors.toList());
}


public java.util.List<java.time.LocalDate> listAppointmentDates() {
    if (appt.isEmpty()) loadAppointments(); // make sure cache is filled

    return appt.stream()
        .map(a -> a.dateTime == null ? null : a.dateTime.toLocalDate())
        .filter(java.util.Objects::nonNull)
        .distinct()
        .sorted()
        .collect(java.util.stream.Collectors.toList());
}


// inside Doctor.java
public String getPatientName(String patientId) {
    if (patientId == null || patientId.isBlank()) return "-";
    return store.getPatientName(patientId);   // 'store' is your File_Handling_Doctor
}
// In Doctor.java
public java.util.List<java.time.LocalDate> distinctAppointmentDates() {
    if (appt.isEmpty()) loadAppointments();
    return appt.stream()
            .map(a -> a.dateTime == null ? null : a.dateTime.toLocalDate())
            .filter(java.util.Objects::nonNull)
            .distinct()
            .sorted()
            .collect(java.util.stream.Collectors.toList());
}
public void applySessionOverlayToMemory(String apptId) {
    for (Appointment a : appt) {
        if (a.id != null && a.id.equals(apptId)) {
            a.status = sessionStatus(a.id, a.status);
            break;
        }
    }
}

    private static String sessionStatus(String apptId, String fileStatus) {
    String s = sessionApptStatus.get(apptId);
    return (s == null || s.isBlank()) ? fileStatus : s;
}
    public static void setSessionStatus(String apptId, String status) {
    if (apptId == null || apptId.isBlank()) return;
    if (status == null || status.isBlank()) sessionApptStatus.remove(apptId);
    else sessionApptStatus.put(apptId, status);
}
    public static synchronized void clearSessionOnStartup() {
    if (sessionCleared) return;
    sessionApptStatus.clear();   // your existing map
    sessionCleared = true;
}


    public static void clearSessionApptStatus() {
    sessionApptStatus.clear();
}





    private void debugDumpFirstLines() {
    String[] fns = { FN_PATIENT, FN_APPOINTMENT, FN_MEDICAL_RECORD, FN_PRESCRIPTION, FN_SUPPLIES };
    for (String fn : fns) {
        java.util.List<String> lines = store.readFile(fn);
        System.out.println("[DEBUG] " + fn + " lines=" + lines.size());
        if (!lines.isEmpty()) System.out.println("[DEBUG] " + fn + " header=" + lines.get(0));
    }
}
    // ===== no-header helpers =====
private static String tok(String[] a, int i) {
    return (a != null && i >= 0 && i < a.length) ? a[i].trim() : "";
}
private static boolean looksLikeHeader(java.util.List<java.util.Map<String,String>> rows, String mustHaveKey) {
    return !rows.isEmpty() && rows.get(0).containsKey(mustHaveKey);
}
private static boolean isHeaderLine(String line, String... hints) {
    String x = line == null ? "" : line.toLowerCase();
    for (String h : hints) if (x.contains(h.toLowerCase())) return true;
    return false;
}
private static String sniffDoctorId(String[] a) {
    for (String s : a) {
        if (s != null && s.matches("D\\d+")) return s.trim();
    }
    return "";
}

// Latest medical record for a patient (by date)
public MedicalRecord findLatestRecordForPatient(String patientId) {
    return record.stream()
        .filter(r -> eq(r.patientId, patientId))
        .max(Comparator.comparing(r -> r.date,
               Comparator.nullsLast(Comparator.naturalOrder())))
        .orElse(null);
}

// Latest prescription for a patient (by preDate)
public Prescription findLatestPrescriptionForPatient(String patientId) {
    return prescription.stream()
        .filter(rx -> eq(rx.patientId, patientId))
        .max(Comparator.comparing(rx -> parseDateSafe(rx.preDate)))
        .orElse(null);
}
// in Doctor.java
public java.util.List<Patient> listPatients() {
    // Patient is the nested class Doctor.Patient
    return new java.util.ArrayList<>(patient.values());
}
// Doctor.java
public java.util.List<String> listMedicineNames() {
    return itemNameById.values().stream()
            .sorted(String.CASE_INSENSITIVE_ORDER)
            .toList();
}

public String findItemIdByName(String name) {
    for (var e : itemNameById.entrySet()) {
        if (e.getValue().equalsIgnoreCase(name)) return e.getKey();
    }
    return ""; // not found
}
private java.time.LocalDateTime parseApptDateTime(java.util.Map<String,String> r) {
    String dt = val(r, "dateTime", "datetime", "appointmentDateTime");
    if (!isBlank(dt)) {
        try { return java.time.LocalDateTime.parse(dt, APPT_DT_ISO); } catch (Exception ignore) {}
        try { return java.time.LocalDateTime.parse(dt, APPT_DT_SPACE); } catch (Exception ignore) {}
    }

    String d = val(r, "date", "apptDate", "appointmentDate");
    String t = val(r, "time", "apptTime", "slot");
    java.time.LocalDate ld = null;
    java.time.LocalTime lt = null;
    try { if (!isBlank(d)) ld = java.time.LocalDate.parse(d, APPT_DATE); } catch (Exception ignore) {}
    try { if (!isBlank(t)) lt = java.time.LocalTime.parse(t, APPT_TIME); } catch (Exception ignore) {}

    if (ld != null) return java.time.LocalDateTime.of(ld, lt != null ? lt : java.time.LocalTime.MIDNIGHT);
    return null;
}
public static final class ReportRow{
    public String patientId, name, gender, region, diagnosis, date;
}
// Doctor.java (or File_Handling_Doctor.java — pick ONE place)
private static String guessRegion(String address) {
    if (address == null) return "";
    String s = address.trim();
    if (s.isEmpty()) return "";
    // take the part after the last comma (or | if you want to support both)
    int idx = Math.max(s.lastIndexOf(','), s.lastIndexOf('|'));
    return (idx >= 0 && idx + 1 < s.length())
            ? s.substring(idx + 1).trim()
            : s;
}

public java.util.List<ReportRow> buildReportRows() {
    if (record.isEmpty()) loadMedicalRecords();
    if (patient.isEmpty()) loadPatients();

    java.util.List<ReportRow> out = new java.util.ArrayList<>();
    for (var mr : record) { // mr: your MedicalRecord model
        ReportRow r = new ReportRow();
        r.patientId = mr.patientId;
        var p = patient.get(mr.patientId);

        r.name   = (p == null ? getPatientName(mr.patientId) : p.name);
        r.gender = (p == null ? "" : (p.gender == null ? "" : p.gender));
        r.region = patientRegion(mr.patientId); 
        r.diagnosis = (mr.diagnosis == null ? "" : mr.diagnosis);
        r.date = (mr.date == null ? "" : mr.date.toString()); // adapt if your model holds a String already

        out.add(r);
    }
    return out;
}
public java.util.SortedSet<String> distinctGenders() {
    java.util.TreeSet<String> s = new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    for (var r : buildReportRows()) if (!r.gender.isBlank()) s.add(r.gender);
    return s;
}
public java.util.SortedSet<String> distinctDiseases() {
    java.util.SortedSet<String> out =
        new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    try {
        for (java.util.Map<String,String> r :
                store.readFileAsTable(FN_MEDICAL_RECORD, DELIM)) {
            String d = val(r, "Diagnosis", "diagnosis");
            if (d != null && !d.isBlank()) out.add(d.trim());
        }
    } catch (Exception ignored) {}
    return out;
}

// Distinct regions (derived from patients' address/region)
public java.util.SortedSet<String> distinctRegions() {
    java.util.SortedSet<String> out =
        new java.util.TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    try {
        for (java.util.Map<String,String> r :
                store.readFileAsTable(FN_PATIENT, DELIM)) {
            String pid = val(r, "PatientID", "patientID", "pid", "ID");
            if (pid == null || pid.isBlank()) continue;
            String reg = patientRegion(pid);        // your existing helper
            if (reg != null && !reg.isBlank()) out.add(reg);
        }
    } catch (Exception ignored) {}
    return out;
}
public java.util.List<ReportRow> filterReport(String disease, String gender, String region) {
    boolean allD = disease == null || disease.equalsIgnoreCase("All");
    boolean allG = gender  == null || gender.equalsIgnoreCase("All");
    boolean allR = region  == null || region.equalsIgnoreCase("All");

    java.util.List<ReportRow> out = new java.util.ArrayList<>();
    for (var r : buildReportRows()) {
        if (!allD && !r.diagnosis.equalsIgnoreCase(disease)) continue;
        if (!allG && !r.gender.equalsIgnoreCase(gender))       continue;
        if (!allR && !r.region.equalsIgnoreCase(region))       continue;
        out.add(r);
    }
    return out;
}
// Normalize a free-form address/region, keep last comma part if present
private static String normalizeRegion(String s) {
    if (s == null) return "";
    s = s.trim();
    int idx = s.lastIndexOf(',');
    if (idx >= 0 && idx + 1 < s.length()) s = s.substring(idx + 1).trim();
    return s;
}

/** Return a patient's region/state/city from the patients file, regardless of column name. */
public String patientRegion(String patientId) {
    try {
        // Read as table so we can fetch by header names the file actually has
        for (java.util.Map<String,String> r : store.readFileAsTable(FN_PATIENT, DELIM)) {
            String pid = val(r, "PatientID", "patientID", "pid", "ID");
            if (!eq(pid, patientId)) continue;

            // Try common header names in your data; keep the first non-blank
            String raw = val(r,
                    "Region", "region",
                    "State", "state",
                    "City",  "city",
                    "Address", "address", "AddressLine", "location", "Location");

            return normalizeRegion(raw);
        }
    } catch (Exception ignored) {}
    return "";
}
private ReportRow makeRow(MedicalRecord mr) {
    ReportRow r = new ReportRow();
    r.patientId = mr.patientId;
    r.name      = getPatientName(mr.patientId);
    r.gender = patientGender(r.patientId);
    var p       = findPatientRow(mr.patientId);     // your helper that reads patient row
    String addr = val(p, "Address", "address");     // use your actual field/key
    r.region    = guessRegion(addr);
    r.diagnosis = mr.diagnosis;
    r.date      = (mr.date == null) ? "" : mr.date.toString();
    return r;
}
// in Doctor.java
public String patientGender(String pid) {
    var p = patient.get(pid);     // your existing Map<String, Patient> patient
    return (p == null) ? "" : p.gender;   // use the actual field name in Patient
}



private static String guessRegionFromAddress(String address) {
    if (address == null) return "";
    String a = address.trim();
    if (a.isEmpty()) return "";
    String[] parts = a.split("[,|]");
    return parts[parts.length - 1].trim();
}
// keep your match(...) helper as-is
private boolean match(String filter, String value) {
    if (filter == null || filter.equalsIgnoreCase("All")) return true;
    return value != null && value.equalsIgnoreCase(filter);
}
// locate the patient row by id in the patients file
private java.util.Map<String,String> findPatientRow(String patientId) {
    try {
        for (java.util.Map<String,String> r : store.readFileAsTable(FN_PATIENT, DELIM)) {
            String pid = val(r, "PatientID", "patientID", "pid", "ID");
            if (pid != null && pid.equalsIgnoreCase(patientId)) return r;
        }
    } catch (Exception ignored) {}
    return null;
}


}










    


