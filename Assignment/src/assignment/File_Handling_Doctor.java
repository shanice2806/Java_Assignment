/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignment;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.stream.Stream;



/**
 *
 * @author Amirul
 */


public class File_Handling_Doctor {
    private final String baseFolder;
    
    public File_Handling_Doctor(String baseFolder) {
        this.baseFolder = baseFolder;
    }
    
    public List<String> readFile(String fileName) {
        try {
            Path path = Paths.get(baseFolder, fileName);
            if (!Files.exists(path)) return new ArrayList<>();
            return Files.readAllLines(path);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public void writeFile(String fileName, List<String> lines) {
        try {
            Path path = Paths.get(baseFolder, fileName);
            Files.createDirectories(path.getParent());
            Files.write(path, lines,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public void appendFile(String fileName, String line) {
        try {
            Path path = Paths.get(baseFolder, fileName);
            Files.createDirectories(path.getParent());
            Files.writeString(path, line + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    private static final java.util.Map<String, String[]> SCHEMA = java.util.Map.of(
    // patient: already added
    "patient", new String[]{
        "patientID","userID","fullName","nationality","IC_passport","DOB","gender",
        "contact_no","email","address","emergency_contact_no","chronicConditions",
        "allergies","insurance_provider","blood_type"
    },
    // appointments (order that your Doctor.loadAppointments expects)
    "appointments", new String[]{
        "AppointmentID","PatientID","DoctorID","AppointmentDate","Time","Status","ReasonForVisit"
    },
    // medical_records (order your Doctor.loadMedicalRecords expects)
    "medical_records", new String[]{
        "recordID","patientID","doctorID","date","diagnosis","doctorNote",
        "treatmentPlan","followUpRequired","labTestsRequired","referralNeeded","recordStatus"
    },
    // prescription (order your Doctor.loadPrescriptions expects)
    "prescription", new String[]{
        "preID","itemID","patientID","doctorID","preDate","startDate","endDate",
        "frequency","dosage","quantity","instructions","dispenseStatus","therapyStatus"
    },
    // optional if you use them
    "supplies",   new String[]{"itemID","name","reorderLevel"},
    "inventory",  new String[]{"itemID","quantity"}
);

    public List<Map<String, String>> readFileAsTable(String fileName, String delimiterRegex) {
    List<String> lines = readFile(fileName);
    List<Map<String, String>> rows = new ArrayList<>();
    if (lines.isEmpty()) return rows;

    String first = lines.get(0);
    String[] firstSplit = first.split(delimiterRegex, -1);

    // Determine a short key for schema lookup (last path segment)
    String key = fileName.replace("\\", "/");
    int slash = key.lastIndexOf('/');
    if (slash >= 0) key = key.substring(slash + 1);

    // Heuristic: if first token looks like a column name we expect, treat as header,
    // otherwise fall back to known schema (headerless file).
    boolean looksLikeHeader =
            firstSplit[0].equalsIgnoreCase("patientID")  // patient file with header
         || firstSplit[0].equalsIgnoreCase("id")         // some variants we allow
         || firstSplit[0].equalsIgnoreCase("fullName");

    String[] cols;
    int startIdx;
    if (looksLikeHeader) {
        cols = firstSplit;   // header present
        startIdx = 1;        // data starts at line 2
    } else {
        // headerless: use known schema if we have it; otherwise generate c0..cN
        cols = SCHEMA.getOrDefault(key, defaultCols(firstSplit.length));
        startIdx = 0;        // data starts at line 1
    }

    for (int i = startIdx; i < lines.size(); i++) {
        String line = lines.get(i);
        if (line == null || line.isBlank()) continue;

        String[] vals = line.split(delimiterRegex, -1);
        Map<String, String> row = new LinkedHashMap<>();
        int max = Math.min(cols.length, vals.length);
        for (int j = 0; j < max; j++) {
            row.put(cols[j].trim(), vals[j].trim());
        }
        rows.add(row);
    }
    return rows;
}

private static String[] defaultCols(int n) {
    String[] a = new String[n];
    for (int i = 0; i < n; i++) a[i] = "c" + i;
    return a;
}

    public String getPatientName(String patientId) {
        List<Map<String,String>> patients =
            readFileAsTable("patient", "\\|");
        for (Map<String,String> p : patients) {
            if (patientId.equalsIgnoreCase(p.getOrDefault("patientID",""))) {
                return p.getOrDefault("fullName", patientId);
            }
        }
        return patientId;
    }

    public String getMedicineName(String itemId) {
        List<Map<String,String>> supplies =
            readFileAsTable("supplies", "\\|");
        for (Map<String,String> s : supplies) {
            if (itemId.equalsIgnoreCase(s.getOrDefault("itemID",""))) {
                return s.getOrDefault("name", itemId);
            }
        }
        return itemId;
    }
    // Find a doctor row by id (doctorID/DoctorID)
public Map<String,String> findDoctor(String doctorId) {
    List<Map<String,String>> rows = readFileAsTable("doctor", "\\|");
    for (Map<String,String> r : rows) {
        String id = r.getOrDefault("doctorID", r.getOrDefault("DoctorID", ""));
        if (doctorId.equalsIgnoreCase(id)) return r;
    }
    return java.util.Collections.emptyMap();
}

public String getDoctorName(String doctorId) {
    return findDoctor(doctorId).getOrDefault("doctorName", "");
}

public String getDoctorSpecialization(String doctorId) {
    // Your column seems to be "speciality"
    return findDoctor(doctorId).getOrDefault("speciality", "");
}

public String getBaseFolder() { return baseFolder; }
public void debugProbe(String fileName) {
    try {
        Path p = Paths.get(baseFolder, fileName);
        System.out.println("[DEBUG] path=" + p.toAbsolutePath()
                + " exists=" + Files.exists(p));

        if (Files.exists(p)) {
            // try-with-resources to close the stream and satisfy the compiler
            try (Stream<String> s = Files.lines(p)) {
                System.out.println("[DEBUG] lines=" + s.count());
            }
        }
    } catch (IOException e) {
        e.printStackTrace();
    }
}
// Very small heuristic: take the last comma-separated chunk of the address as the region
public static String guessRegion(String address) {
    if (address == null) return "";
    String a = address.trim();
    if (a.isEmpty()) return "";

    // Split by comma or pipe if you sometimes use '|' in your files
    String[] parts = a.split("[,|]");
    String last = parts[parts.length - 1].trim();

    // Optional normalization
    if (last.equalsIgnoreCase("Kuala Lumpur")) return "Kuala Lumpur";
    if (last.equalsIgnoreCase("Selangor"))      return "Selangor";
    // add more normalizations if you need them

    return last;
}

}



