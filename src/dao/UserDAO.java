package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import model.User;
import util.DBConnection;

public class UserDAO {

    // ===================== LOGIN =====================
    public User login(String username, String password, String role) {
        String sql = "SELECT id, username, password, role FROM users WHERE username=? AND password=? AND role=?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                User u = new User();
                u.setId(rs.getInt("id"));
                u.setUsername(rs.getString("username"));
                u.setPassword(rs.getString("password"));
                u.setRole(rs.getString("role"));

                // ✅ Teacher login olunca teachers kaydı yoksa aç (TeacherCourseDAO username->teachers.id için şart)
                if ("TEACHER".equalsIgnoreCase(u.getRole())) {
                    try { ensureTeacherRow(c, u.getUsername(), password, u.getUsername()); }
                    catch (Exception ignore) {}
                }

                return u;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ===================== CREATE USER =====================
    public boolean createUser(String username, String password, String role) {
        try {
            createUserOrThrow(username, password, role, null);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean createUser(String username, String password, String role, String fullName) {
        try {
            createUserOrThrow(username, password, role, fullName);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public void createUserOrThrow(String username, String password, String role) throws SQLException {
        createUserOrThrow(username, password, role, null);
    }

    public void createUserOrThrow(String username, String password, String role, String fullName) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {

            boolean usersHasFullName = columnExists(c, "users", "full_name");

            String finalFullName = (fullName == null || fullName.trim().isEmpty())
                    ? username
                    : fullName.trim();

            String sql = usersHasFullName
                    ? "INSERT INTO users(username, password, role, full_name) VALUES(?,?,?,?)"
                    : "INSERT INTO users(username, password, role) VALUES(?,?,?)";

            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, password);
                ps.setString(3, role);
                if (usersHasFullName) ps.setString(4, finalFullName);

                int affected = ps.executeUpdate();
                if (affected <= 0) throw new SQLException("INSERT başarısız (affected=0)");
            }

            if ("TEACHER".equalsIgnoreCase(role)) {
                ensureTeacherRow(c, username, password, finalFullName);
            }
        }
    }

    // teachers satırı yoksa ekle
    private void ensureTeacherRow(Connection c, String username, String password, String fullName) throws SQLException {

        try (PreparedStatement chk = c.prepareStatement("SELECT 1 FROM teachers WHERE lower(username)=lower(?)")) {
            chk.setString(1, username);
            try (ResultSet rs = chk.executeQuery()) {
                if (rs.next()) return;
            }
        }

        boolean tHasFullName = columnExists(c, "teachers", "full_name");
        boolean tHasPassword = columnExists(c, "teachers", "password");

        String finalTeacherFullName = (fullName == null || fullName.trim().isEmpty())
                ? username
                : fullName.trim();

        if (tHasFullName && tHasPassword) {
            try (PreparedStatement ins = c.prepareStatement(
                    "INSERT INTO teachers(username, full_name, password) VALUES(?,?,?)")) {
                ins.setString(1, username.toLowerCase());
                ins.setString(2, finalTeacherFullName);
                ins.setString(3, password);
                ins.executeUpdate();
            }
        } else if (tHasFullName) {
            try (PreparedStatement ins = c.prepareStatement(
                    "INSERT INTO teachers(username, full_name) VALUES(?,?)")) {
                ins.setString(1, username.toLowerCase());
                ins.setString(2, finalTeacherFullName);
                ins.executeUpdate();
            }
        } else {
            try (PreparedStatement ins = c.prepareStatement(
                    "INSERT INTO teachers(username) VALUES(?)")) {
                ins.setString(1, username.toLowerCase());
                ins.executeUpdate();
            }
        }
    }

    private boolean columnExists(Connection c, String table, String column) throws SQLException {
        Set<String> cols = new HashSet<>();
        try (PreparedStatement ps = c.prepareStatement("PRAGMA table_info(" + table + ")");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) cols.add(rs.getString("name"));
        }
        return cols.contains(column);
    }

    // ===================== USERNAME EXISTS =====================
    public boolean usernameExists(String username) {
        String sql = "SELECT 1 FROM users WHERE username=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return true;
        }
    }

    // ===================== LIST BY ROLE =====================
    public List<User> getUsersByRole(String role) {
        String sql = "SELECT id, username, password, role FROM users WHERE role=? ORDER BY username";
        List<User> list = new ArrayList<>();

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, role);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    User u = new User();
                    u.setId(rs.getInt("id"));
                    u.setUsername(rs.getString("username"));
                    u.setPassword(rs.getString("password"));
                    u.setRole(rs.getString("role"));
                    list.add(u);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean updatePassword(String username, String newPassword) {
        String sql = "UPDATE users SET password=? WHERE username=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setString(2, username);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateRole(String username, String newRole) {
        String sql = "UPDATE users SET role=? WHERE username=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, newRole);
            ps.setString(2, username);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteUser(String username) {
        String sql = "DELETE FROM users WHERE username=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
