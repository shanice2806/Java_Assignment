/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package assignment;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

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
}
