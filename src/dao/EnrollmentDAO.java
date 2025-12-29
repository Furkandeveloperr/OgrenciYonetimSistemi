package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import util.DBConnection;

public class EnrollmentDAO {

    // =========================
    // Combo: Dersler
    // Format: "ID - CODE - NAME"
    // =========================
    public List<String> listCoursesForCombo() {
        List<String> out = new ArrayList<>();
        String sql = "SELECT id, course_code, course_name FROM courses ORDER BY course_code";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String code = rs.getString("course_code");
                String name = rs.getString("course_name");
                out.add(id + " - " + code + " - " + name);
            }
            return out;

        } catch (Exception e) {
            throw new RuntimeException("listCoursesForCombo SQL: " + e.getMessage(), e);
        }
    }

    // =========================
    // Combo: Öğrenciler
    // Format: "ID - STUDENT_NO - NAME SURNAME"
    // =========================
    public List<String> listStudentsForCombo() {
        List<String> out = new ArrayList<>();
        String sql = "SELECT id, student_no, name, surname FROM students ORDER BY student_no";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String no = rs.getString("student_no");
                String name = rs.getString("name");
                String surname = rs.getString("surname");
                out.add(id + " - " + no + " - " + (name == null ? "" : name) + " " + (surname == null ? "" : surname));
            }
            return out;

        } catch (Exception e) {
            throw new RuntimeException("listStudentsForCombo SQL: " + e.getMessage(), e);
        }
    }

    // =========================
    // Öğrenciyi derse ata
    // enrollments(student_id, course_id)
    // Aynı atama varsa tekrar eklemesin
    // =========================
    public boolean assignStudentToCourse(int studentId, int courseId) {
        String check = "SELECT 1 FROM enrollments WHERE student_id=? AND course_id=?";
        String insert = "INSERT INTO enrollments(student_id, course_id) VALUES(?, ?)";

        try (Connection con = DBConnection.getConnection()) {
            // var mı kontrol
            try (PreparedStatement ps = con.prepareStatement(check)) {
                ps.setInt(1, studentId);
                ps.setInt(2, courseId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return true; // zaten var -> başarılı say
                }
            }

            // ekle
            try (PreparedStatement ps = con.prepareStatement(insert)) {
                ps.setInt(1, studentId);
                ps.setInt(2, courseId);
                return ps.executeUpdate() > 0;
            }

        } catch (Exception e) {
            throw new RuntimeException("assignStudentToCourse SQL: " + e.getMessage(), e);
        }
    }

    // =========================
    // Seçilen dersteki kayıtları listele (EnrollmentManagementPanel tablosu için)
    // Dönüş: [enrollment_id, student_no, course_text, avg]
    // avg burada boş (notlar GradeDAO'da)
    // =========================
    public List<String[]> listEnrollmentsByCourse(int courseId) {
        List<String[]> out = new ArrayList<>();

        String sql = """
                SELECT e.id AS enrollment_id,
                       s.student_no AS student_no,
                       c.course_code || ' - ' || c.course_name AS course_text
                FROM enrollments e
                JOIN students s ON s.id = e.student_id
                JOIN courses  c ON c.id = e.course_id
                WHERE e.course_id = ?
                ORDER BY s.student_no
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, courseId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new String[]{
                            String.valueOf(rs.getInt("enrollment_id")),
                            rs.getString("student_no"),
                            rs.getString("course_text"),
                            "" // ortalama burada boş
                    });
                }
            }

            return out;

        } catch (Exception e) {
            throw new RuntimeException("listEnrollmentsByCourse SQL: " + e.getMessage(), e);
        }
    }

    // =========================
    // Enrollment sil (id üzerinden)
    // =========================
    public boolean removeEnrollment(int enrollmentId) {
        String sql = "DELETE FROM enrollments WHERE id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, enrollmentId);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            throw new RuntimeException("removeEnrollment SQL: " + e.getMessage(), e);
        }
    }

    // ==========================================================
    // ✅ Öğretmene atanmış derslerdeki öğrencileri listele
    // Sende ilişki: courses.teacher_id = users.id
    // Dönüş: [course_id, course_text, student_id, student_no, name, surname]
    // ==========================================================
    public List<Object[]> listStudentsForTeacher(int teacherUserId) {
        List<Object[]> out = new ArrayList<>();

        String sql = """
                SELECT
                    c.id AS course_id,
                    (c.course_code || ' - ' || c.course_name) AS course_text,
                    s.id AS student_id,
                    s.student_no AS student_no,
                    s.name AS name,
                    s.surname AS surname
                FROM courses c
                JOIN enrollments e ON e.course_id = c.id
                JOIN students s ON s.id = e.student_id
                WHERE c.teacher_id = ?
                ORDER BY c.course_code, s.student_no
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, teacherUserId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new Object[]{
                            rs.getInt("course_id"),
                            rs.getString("course_text"),
                            rs.getInt("student_id"),
                            rs.getString("student_no"),
                            rs.getString("name"),
                            rs.getString("surname")
                    });
                }
            }

            return out;

        } catch (Exception e) {
            throw new RuntimeException("listStudentsForTeacher SQL: " + e.getMessage(), e);
        }
    }
}
