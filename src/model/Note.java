package model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Note model class representing a note in the system.
 */
public class Note {
    private String id;
    private String title;
    private String content;
    private String createdAt;
    private String updatedAt;

    public Note(String title, String content) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.content = content;
        this.createdAt = LocalDateTime.now().toString();
        this.updatedAt = LocalDateTime.now().toString();
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    // Setters
    public void setTitle(String title) {
        this.title = title;
        this.updatedAt = LocalDateTime.now().toString();
    }

    public void setContent(String content) {
        this.content = content;
        this.updatedAt = LocalDateTime.now().toString();
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Helper method for display
    public String getDisplayTitle() {
        if (title == null || title.trim().isEmpty()) {
            return "Sin título";
        }
        return title.length() > 30 ? title.substring(0, 30) + "..." : title;
    }

    @Override
    public String toString() {
        return "Note{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", createdAt='" + createdAt + '\'' +
                ", updatedAt='" + updatedAt + '\'' +
                '}';
    }
}

