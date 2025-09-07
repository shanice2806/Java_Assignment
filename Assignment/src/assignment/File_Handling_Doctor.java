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
    public List<Map<String, String>> readFileAsTable(String fileName, String delimiterRegex) {
        List<String> lines = readFile(fileName);
        List<Map<String, String>> rows = new ArrayList<>();
        if (lines.isEmpty()) return rows;

        String[] cols = lines.get(0).split(delimiterRegex, -1); // header
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line == null || line.isBlank()) continue;
            String[] vals = line.split(delimiterRegex, -1);
            Map<String, String> row = new LinkedHashMap<>();
            for (int j = 0; j < cols.length && j < vals.length; j++) {
                row.put(cols[j].trim(), vals[j].trim());
            }
            rows.add(row);
        }
        return rows;
    }
    public String getPatientName(String patientId) {
        List<Map<String,String>> patients =
            readFileAsTable("patient.txt", "\\|");
        for (Map<String,String> p : patients) {
            if (patientId.equalsIgnoreCase(p.getOrDefault("patientID",""))) {
                return p.getOrDefault("fullName", patientId);
            }
        }
        return patientId;
    }

    public String getMedicineName(String itemId) {
        List<Map<String,String>> supplies =
            readFileAsTable("supplies.txt", "\\|");
        for (Map<String,String> s : supplies) {
            if (itemId.equalsIgnoreCase(s.getOrDefault("itemID",""))) {
                return s.getOrDefault("name", itemId);
            }
        }
        return itemId;
    }
    // Find a doctor row by id (doctorID/DoctorID)
public Map<String,String> findDoctor(String doctorId) {
    List<Map<String,String>> rows = readFileAsTable("doctor.txt", "\\|");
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

}
