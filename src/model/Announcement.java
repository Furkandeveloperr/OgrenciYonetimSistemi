package model;

public class Announcement {
    private int id;
    private int teacherId;
    private String title;
    private String content;
    private String createdAt; // DB'den string gelir

    public Announcement() {}

    // ✅ TeacherAnnouncementDAO'nun istediği constructor
    public Announcement(int id, int teacherId, String title, String content, String createdAt) {
        this.id = id;
        this.teacherId = teacherId;
        this.title = title;
        this.content = content;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getTeacherId() { return teacherId; }
    public void setTeacherId(int teacherId) { this.teacherId = teacherId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
