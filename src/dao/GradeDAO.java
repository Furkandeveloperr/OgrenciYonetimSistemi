package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import util.DBConnection;

public class GradeDAO {

    // =========================
    // TABLE INIT (DBConnection ile uyumlu)
    // grades(enrollment_id UNIQUE, vize, final, average)
    // =========================
    private void ensureGradesTable(Connection con) throws SQLException {
        try (Statement st = con.createStatement()) {
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS grades (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "enrollment_id INTEGER NOT NULL," +
                            "vize REAL DEFAULT 0," +
                            "\"final\" REAL DEFAULT 0," +
                            "average REAL DEFAULT 0" +
                            ")"
            );
            st.executeUpdate("CREATE UNIQUE INDEX IF NOT EXISTS idx_grades_enrollment_unique ON grades(enrollment_id)");
        }
    }

    private double calcAvg(double vize, double fin) {
        return (vize * 0.30) + (fin * 0.70);
    }

    

    // enrollment_id bul: öğrenciNo + courseId -> enrollments.id
    private int findEnrollmentId(Connection con, String studentNo, int courseId) throws SQLException {
        String sql = """
                SELECT e.id AS enrollment_id
                FROM enrollments e
                JOIN students s ON s.id = e.student_id
                WHERE s.student_no = ?
                  AND e.course_id = ?
                """;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, studentNo);
            ps.setInt(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("enrollment_id");
            }
        }
        return 0;
    }

    // =========================
    // TEACHER: Dersteki öğrenciler + notlar
    // returns: [student_no, vize, final, average]
    // =========================
    public List<String[]> listStudentsInCourseWithGrades(int courseId) {
        List<String[]> out = new ArrayList<>();

        String sql = """
                SELECT s.student_no AS student_no,
                       COALESCE(g.vize, 0) AS vize,
                       COALESCE(g."final", 0) AS final,
                       COALESCE(g.average, 0) AS average
                FROM enrollments e
                JOIN students s ON s.id = e.student_id
                LEFT JOIN grades g ON g.enrollment_id = e.id
                WHERE e.course_id = ?
                ORDER BY s.student_no
                """;

        try (Connection con = DBConnection.getConnection()) {
            ensureGradesTable(con);

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, courseId);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        out.add(new String[]{
                                rs.getString("student_no"),
                                String.valueOf(rs.getDouble("vize")),
                                String.valueOf(rs.getDouble("final")),
                                String.valueOf(rs.getDouble("average"))
                        });
                    }
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("[SQL] " + e.getMessage(), e);
        }

        return out;
    }

    // =========================
    // STUDENT: Öğrencinin notları
    // returns: [course_code, course_name, vize, final, average]
    // =========================
    public List<String[]> listGradesForStudent(String studentNo) {
        List<String[]> out = new ArrayList<>();

        String sql = """
                SELECT c.course_code,
                       c.course_name,
                       COALESCE(g.vize, 0) AS vize,
                       COALESCE(g."final", 0) AS final,
                       COALESCE(g.average, 0) AS average
                FROM enrollments e
                JOIN students s ON s.id = e.student_id
                JOIN courses  c ON c.id = e.course_id
                LEFT JOIN grades g ON g.enrollment_id = e.id
                WHERE s.student_no = ?
                ORDER BY c.course_code
                """;

        try (Connection con = DBConnection.getConnection()) {
            ensureGradesTable(con);

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, studentNo);

                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        out.add(new String[]{
                                rs.getString("course_code"),
                                rs.getString("course_name"),
                                String.valueOf(rs.getDouble("vize")),
                                String.valueOf(rs.getDouble("final")),
                                String.valueOf(rs.getDouble("average"))
                        });
                    }
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("[SQL] " + e.getMessage(), e);
        }

        return out;
    }

    // =========================
    // SAVE GRADE (enrollment_id üzerinden upsert)
    // =========================
    private boolean saveGradeByEnrollmentId(Connection con, int enrollmentId, double vize, double fin) throws SQLException {
        String upsert = """
                INSERT INTO grades(enrollment_id, vize, "final", average)
                VALUES(?,?,?,?)
                ON CONFLICT(enrollment_id) DO UPDATE SET
                    vize=excluded.vize,
                    "final"=excluded."final",
                    average=excluded.average
                """;

        double avg = calcAvg(vize, fin);

        try (PreparedStatement ps = con.prepareStatement(upsert)) {
            ps.setInt(1, enrollmentId);
            ps.setDouble(2, vize);
            ps.setDouble(3, fin);
            ps.setDouble(4, avg);
            return ps.executeUpdate() > 0;
        }
    }

    // Panelin çağırdığı: studentNo + courseId ile kaydet
    public boolean saveGrade(String studentNo, Integer courseId, double vize, double fin) {
        if (courseId == null) return false;

        try (Connection con = DBConnection.getConnection()) {
            ensureGradesTable(con);

            int enrollmentId = findEnrollmentId(con, studentNo, courseId);
            if (enrollmentId <= 0) return false; // öğrenci bu derse kayıtlı değil

            return saveGradeByEnrollmentId(con, enrollmentId, vize, fin);

        } catch (Exception e) {
            throw new RuntimeException("[SQL] " + e.getMessage(), e);
        }
    }

    public boolean saveGrade(String studentNo, Integer courseId, Double vize, Double fin) {
        return saveGrade(studentNo, courseId,
                vize == null ? 0 : vize,
                fin == null ? 0 : fin
        );
    }

    // Eski çağrılar için alias
    public List<String[]> listGradesForStudentNo(String studentNo) {
        return listGradesForStudent(studentNo);
    }
    
 // ✅ UI eski çağrıları bozulmasın diye alias
    public boolean saveGradeForTeacher(int teacherUserId, String studentNo, Integer courseId, double vize, double fin) {
        // teacherUserId şimdilik kullanılmıyor; istersen güvenlik için kontrol ekleriz.
        return saveGrade(studentNo, courseId, vize, fin);
    }

    public boolean saveGradeForTeacher(int teacherUserId, String studentNo, Integer courseId, Double vize, Double fin) {
        return saveGradeForTeacher(
                teacherUserId,
                studentNo,
                courseId,
                vize == null ? 0 : vize,
                fin == null ? 0 : fin
        );
    }

}
