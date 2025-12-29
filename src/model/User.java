package model;

public class User {
    private int id;
    private String username;
    private String password;
    private String role;

    // opsiyonel isim alanları (TeacherFrame bunu isteyebilir)
    private String name;
    private String surname;

    public User() {}

    public User(int id, String username, String password, String role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }

    public void setId(int id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }

    // ✅ TeacherFrame için
    public String getFullName() {
        String n = (name == null) ? "" : name.trim();
        String s = (surname == null) ? "" : surname.trim();
        String full = (n + " " + s).trim();
        return full.isEmpty() ? username : full;
    }
}
