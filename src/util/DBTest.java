package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class DBTest {
    public static void main(String[] args) throws Exception {

        try (Connection con = DBConnection.getConnection()) {

            // ✅ 0) USERS TABLOSUNU YAZDIR (en kritik)
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT id, username, role FROM users ORDER BY id")) {

                System.out.println("==== USERS ====");
                while (rs.next()) {
                    System.out.println(
                            rs.getInt("id") + " | " +
                            rs.getString("username") + " | " +
                            rs.getString("role")
                    );
                }
                System.out.println("===============");
            }

            // 1) Öğretmen id + ders teacher_id kontrol
            int teacherId = 0;
            String teacherUsername = "Kayhan"; // <-- burada giriş yaptığın öğretmenin username'i EXACT

            // ⚠️ SQLite Türkçe karakterde lower/upper sorun çıkarabilir.
            // Şimdilik direkt eşleştirme daha sağlıklı:
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id FROM users WHERE username = ?")) {
                ps.setString(1, teacherUsername);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) teacherId = rs.getInt("id");
                }
            }

            System.out.println("Teacher LOGIN -> username=" + teacherUsername + " users.id=" + teacherId);

            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id, course_code, course_name, teacher_id FROM courses WHERE teacher_id=?")) {
                ps.setInt(1, teacherId);
                try (ResultSet rs = ps.executeQuery()) {
                    System.out.println("Courses of teacher:");
                    while (rs.next()) {
                        System.out.println("  courseId=" + rs.getInt("id") +
                                " " + rs.getString("course_code") + " " + rs.getString("course_name") +
                                " teacher_id=" + rs.getInt("teacher_id"));
                    }
                }
            }

            // 2) enrollments tablosunda bu courseId için kayıt var mı?
            int courseId = 0;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id FROM courses WHERE teacher_id=? LIMIT 1")) {
                ps.setInt(1, teacherId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) courseId = rs.getInt("id");
                }
            }
            System.out.println("Sample courseId=" + courseId);

            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id, student_id, course_id FROM enrollments WHERE course_id=?")) {
                ps.setInt(1, courseId);
                try (ResultSet rs = ps.executeQuery()) {
                    System.out.println("Enrollments for course:");
                    while (rs.next()) {
                        System.out.println("  enrollmentId=" + rs.getInt("id") +
                                " student_id=" + rs.getInt("student_id") +
                                " course_id=" + rs.getInt("course_id"));
                    }
                }
            }

            // 3) ASIL JOIN TEST: students ile birleşiyor mu?
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT e.student_id, s.id, s.student_no, s.name, s.surname " +
                            "FROM enrollments e LEFT JOIN students s ON s.id=e.student_id " +
                            "WHERE e.course_id=?")) {
                ps.setInt(1, courseId);
                try (ResultSet rs = ps.executeQuery()) {
                    System.out.println("JOIN test (LEFT):");
                    while (rs.next()) {
                        System.out.println("  e.student_id=" + rs.getInt(1) +
                                " s.id=" + rs.getString(2) +
                                " s.no=" + rs.getString(3) +
                                " name=" + rs.getString(4) +
                                " surname=" + rs.getString(5));
                    }
                }
            }
        }
    }
}
