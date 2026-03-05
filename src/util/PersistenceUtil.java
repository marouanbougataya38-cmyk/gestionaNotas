package util;

import model.Note;
import model.User;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility class for persisting data to JSON files.
 */
public class PersistenceUtil {
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + "/users.json";
    private static final String NOTES_DIR = DATA_DIR + "/notes";
    
    static {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
            Files.createDirectories(Paths.get(NOTES_DIR));
        } catch (IOException e) {
            System.err.println("Error creating data directories: " + e.getMessage());
        }
    }

    public static Map<String, User> loadUsers() {
        File file = new File(USERS_FILE);
        if (!file.exists()) {
            return new HashMap<>();
        }
        
        try {
            String content = new String(Files.readAllBytes(Paths.get(USERS_FILE)));
            return parseUsersJson(content);
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public static void saveUsers(Map<String, User> users) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE))) {
            writer.write(usersToJson(users));
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }

    public static boolean registerUser(String username, String passwordHash) {
        Map<String, User> users = loadUsers();
        
        if (users.containsKey(username)) {
            return false;
        }
        
        User newUser = new User(username, passwordHash);
        users.put(username, newUser);
        saveUsers(users);
        saveUserNotes(username, new ArrayList<>());
        
        return true;
    }

    public static User authenticateUser(String username, String passwordHash) {
        Map<String, User> users = loadUsers();
        User user = users.get(username);
        
        if (user != null && user.getPasswordHash().equals(passwordHash)) {
            List<Note> notes = loadUserNotes(username);
            user.setNotes(notes);
            return user;
        }
        
        return null;
    }

    public static boolean userExists(String username) {
        Map<String, User> users = loadUsers();
        return users.containsKey(username);
    }

    private static String getUserNotesFile(String username) {
        return NOTES_DIR + "/" + username + "_notes.json";
    }

    public static List<Note> loadUserNotes(String username) {
        String filePath = getUserNotesFile(username);
        File file = new File(filePath);
        
        if (!file.exists()) {
            return new ArrayList<>();
        }
        
        try {
            String content = new String(Files.readAllBytes(Paths.get(filePath)));
            return parseNotesJson(content);
        } catch (IOException e) {
            System.err.println("Error loading notes for user " + username + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public static void saveUserNotes(String username, List<Note> notes) {
        String filePath = getUserNotesFile(username);
        
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write(notesToJson(notes));
        } catch (IOException e) {
            System.err.println("Error saving notes for user " + username + ": " + e.getMessage());
        }
    }

    public static void updateUserNotes(User user, List<Note> notes) {
        saveUserNotes(user.getUsername(), notes);
        
        Map<String, User> users = loadUsers();
        if (users.containsKey(user.getUsername())) {
            users.get(user.getUsername()).setNotes(notes);
            saveUsers(users);
        }
    }

    public static String exportNotesToText(List<Note> notes) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Mis Notas ===\n\n");
        
        int index = 1;
        for (Note note : notes) {
            sb.append("--- Nota #").append(index).append(" ---\n");
            sb.append("Titulo: ").append(note.getTitle()).append("\n");
            sb.append("Contenido: ").append(note.getContent()).append("\n");
            sb.append("Creada: ").append(note.getCreatedAt()).append("\n");
            sb.append("Actualizada: ").append(note.getUpdatedAt()).append("\n\n");
            index++;
        }
        
        return sb.toString();
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
    
    private static String unescapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t");
    }
    
    private static String usersToJson(Map<String, User> users) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        int count = 0;
        for (Map.Entry<String, User> entry : users.entrySet()) {
            if (count > 0) sb.append(",\n");
            sb.append("  \"").append(escapeJson(entry.getKey())).append("\": ");
            sb.append(userToJson(entry.getValue()));
            count++;
        }
        sb.append("\n}");
        return sb.toString();
    }
    
    private static String userToJson(User user) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"username\": \"").append(escapeJson(user.getUsername())).append("\",\n");
        sb.append("  \"passwordHash\": \"").append(escapeJson(user.getPasswordHash())).append("\",\n");
        sb.append("  \"createdAt\": \"").append(escapeJson(user.getCreatedAt())).append("\"\n");
        sb.append("}");
        return sb.toString();
    }
    
    private static Map<String, User> parseUsersJson(String json) {
        Map<String, User> users = new HashMap<>();
        if (json == null || json.trim().isEmpty() || json.equals("{}")) {
            return users;
        }
        
        json = json.trim();
        if (!json.startsWith("{") || !json.endsWith("}")) {
            return users;
        }
        
        json = json.substring(1, json.length() - 1).trim();
        List<String> pairs = splitJsonPairs(json);
        
        for (String pair : pairs) {
            int colonIndex = findColonIndex(pair);
            if (colonIndex == -1) continue;
            
            String key = extractJsonValue(pair.substring(0, colonIndex));
            String value = pair.substring(colonIndex + 1).trim();
            
            if (key != null && value.startsWith("{") && value.endsWith("}")) {
                User user = parseUserJson(value);
                if (user != null) {
                    users.put(key, user);
                }
            }
        }
        
        return users;
    }
    
    private static User parseUserJson(String json) {
        json = json.trim();
        if (!json.startsWith("{") || !json.endsWith("}")) {
            return null;
        }
        
        json = json.substring(1, json.length() - 1).trim();
        List<String> pairs = splitJsonPairs(json);
        
        String username = null;
        String passwordHash = null;
        String createdAt = null;
        
        for (String pair : pairs) {
            int colonIndex = findColonIndex(pair);
            if (colonIndex == -1) continue;
            
            String key = extractJsonValue(pair.substring(0, colonIndex)).trim();
            String value = extractJsonValue(pair.substring(colonIndex + 1).trim());
            
            switch (key) {
                case "username": username = unescapeJson(value); break;
                case "passwordHash": passwordHash = unescapeJson(value); break;
                case "createdAt": createdAt = unescapeJson(value); break;
            }
        }
        
        if (username != null && passwordHash != null) {
            User user = new User(username, passwordHash);
            if (createdAt != null) {
                user.setCreatedAt(createdAt);
            }
            return user;
        }
        return null;
    }
    
    private static String notesToJson(List<Note> notes) {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");
        for (int i = 0; i < notes.size(); i++) {
            if (i > 0) sb.append(",\n");
            sb.append(noteToJson(notes.get(i)));
        }
        sb.append("\n]");
        return sb.toString();
    }
    
    private static String noteToJson(Note note) {
        StringBuilder sb = new StringBuilder();
        sb.append("  {\n");
        sb.append("    \"id\": \"").append(escapeJson(note.getId())).append("\",\n");
        sb.append("    \"title\": \"").append(escapeJson(note.getTitle())).append("\",\n");
        sb.append("    \"content\": \"").append(escapeJson(note.getContent())).append("\",\n");
        sb.append("    \"createdAt\": \"").append(escapeJson(note.getCreatedAt())).append("\",\n");
        sb.append("    \"updatedAt\": \"").append(escapeJson(note.getUpdatedAt())).append("\"\n");
        sb.append("  }");
        return sb.toString();
    }
    
    private static List<Note> parseNotesJson(String json) {
        List<Note> notes = new ArrayList<>();
        if (json == null || json.trim().isEmpty() || json.equals("[]")) {
            return notes;
        }
        
        json = json.trim();
        if (!json.startsWith("[") || !json.endsWith("]")) {
            return notes;
        }
        
        json = json.substring(1, json.length() - 1).trim();
        if (json.isEmpty()) return notes;
        
        List<String> objects = splitJsonObjects(json);
        for (String obj : objects) {
            Note note = parseNoteJson(obj);
            if (note != null) {
                notes.add(note);
            }
        }
        
        return notes;
    }
    
    private static Note parseNoteJson(String json) {
        json = json.trim();
        if (!json.startsWith("{") || !json.endsWith("}")) {
            return null;
        }
        
        json = json.substring(1, json.length() - 1).trim();
        List<String> pairs = splitJsonPairs(json);
        
        String id = null;
        String title = null;
        String content = null;
        String createdAt = null;
        String updatedAt = null;
        
        for (String pair : pairs) {
            int colonIndex = findColonIndex(pair);
            if (colonIndex == -1) continue;
            
            String key = extractJsonValue(pair.substring(0, colonIndex)).trim();
            String value = extractJsonValue(pair.substring(colonIndex + 1).trim());
            
            switch (key) {
                case "id": id = unescapeJson(value); break;
                case "title": title = unescapeJson(value); break;
                case "content": content = unescapeJson(value); break;
                case "createdAt": createdAt = unescapeJson(value); break;
                case "updatedAt": updatedAt = unescapeJson(value); break;
            }
        }
        
        if (id != null && title != null && content != null) {
            Note note = new Note(title, content);
            note.setId(id);
            if (createdAt != null) note.setCreatedAt(createdAt);
            if (updatedAt != null) note.setUpdatedAt(updatedAt);
            return note;
        }
        return null;
    }
    
    private static int findColonIndex(String s) {
        boolean inString = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' && (i == 0 || s.charAt(i - 1) != '\\')) {
                inString = !inString;
            } else if (c == ':' && !inString) {
                return i;
            }
        }
        return -1;
    }
    
    private static String extractJsonValue(String s) {
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"")) {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }
    
    private static List<String> splitJsonPairs(String json) {
        List<String> pairs = new ArrayList<>();
        int braceCount = 0;
        int bracketCount = 0;
        boolean inString = false;
        int start = 0;
        
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            
            if (c == '"' && (i == 0 || json.charAt(i - 1) != '\\')) {
                inString = !inString;
            }
            
            if (!inString) {
                if (c == '{') braceCount++;
                else if (c == '}') braceCount--;
                else if (c == '[') bracketCount++;
                else if (c == ']') bracketCount--;
                else if (c == ',' && braceCount == 0 && bracketCount == 0) {
                    pairs.add(json.substring(start, i).trim());
                    start = i + 1;
                }
            }
        }
        
        if (start < json.length()) {
            pairs.add(json.substring(start).trim());
        }
        
        return pairs;
    }
    
    private static List<String> splitJsonObjects(String json) {
        List<String> objects = new ArrayList<>();
        int braceCount = 0;
        boolean inString = false;
        int start = 0;
        
        for (int i = 0; i < json.length(); i++) {
            char c = json.charAt(i);
            
            if (c == '"' && (i == 0 || json.charAt(i - 1) != '\\')) {
                inString = !inString;
            }
            
            if (!inString) {
                if (c == '{') braceCount++;
                else if (c == '}') {
                    braceCount--;
                    if (braceCount == 0) {
                        objects.add(json.substring(start, i + 1).trim());
                        start = i + 1;
                        while (start < json.length() && (json.charAt(start) == ',' || json.charAt(start) == ' ' || json.charAt(start) == '\n' || json.charAt(start) == '\r' || json.charAt(start) == '\t')) {
                            start++;
                        }
                        i = start - 1;
                    }
                }
            }
        }
        
        return objects;
    }
}

