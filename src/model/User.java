package model;

import java.util.ArrayList;
import java.util.List;

/**
 * User model class representing a registered user in the system.
 */
public class User {
    private String username;
    private String passwordHash;
    private List<Note> notes;
    private String createdAt;

    public User(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.notes = new ArrayList<>();
        this.createdAt = java.time.LocalDateTime.now().toString();
    }

    // Getters
    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public List<Note> getNotes() {
        return notes;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    // Setters
    public void setUsername(String username) {
        this.username = username;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setNotes(List<Note> notes) {
        this.notes = notes;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    // Note management methods
    public void addNote(Note note) {
        this.notes.add(note);
    }

    public void removeNote(String noteId) {
        this.notes.removeIf(note -> note.getId().equals(noteId));
    }

    public Note getNoteById(String noteId) {
        return this.notes.stream()
                .filter(note -> note.getId().equals(noteId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public String toString() {
        return "User{" +
                "username='" + username + '\'' +
                ", notesCount=" + notes.size() +
                ", createdAt='" + createdAt + '\'' +
                '}';
    }
}

