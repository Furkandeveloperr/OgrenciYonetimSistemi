package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.Set;

public final class DBConnection {

    private static final String DB_URL =
            "jdbc:sqlite:C:/Users/furka/git/repository/OgrenciYonetimSistemi/ogrenci.db";

    private DBConnection() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initDatabase() {
        try (Connection con = getConnection(); Statement st = con.createStatement()) {

            // =========================
            // users
            // =========================
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS users (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "username TEXT NOT NULL UNIQUE," +
                            "password TEXT NOT NULL," +
                            "role TEXT NOT NULL," +
                            "full_name TEXT" +
                            ")"
            );
            ensureColumn(con, "users", "full_name", "TEXT");

            // =========================
            // students
            // =========================
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS students (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "student_no TEXT," +
                            "name TEXT," +
                            "surname TEXT," +
                            "department TEXT," +
                            "class_year INTEGER" +
                            ")"
            );
            ensureColumn(con, "students", "student_no", "TEXT");
            ensureColumn(con, "students", "name", "TEXT");
            ensureColumn(con, "students", "surname", "TEXT");
            ensureColumn(con, "students", "department", "TEXT");
            ensureColumn(con, "students", "class_year", "INTEGER");
            st.executeUpdate("CREATE UNIQUE INDEX IF NOT EXISTS idx_students_no ON students(student_no)");

            // =========================
            // teachers  (dursun; id karmaşası yaşamamak için courses.teacher_id = users.id yaptık)
            // =========================
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS teachers (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "username TEXT," +
                            "full_name TEXT," +
                            "password TEXT," +
                            "ad TEXT," +
                            "soyad TEXT," +
                            "unvan TEXT," +
                            "brans TEXT" +
                            ")"
            );
            ensureColumn(con, "teachers", "username", "TEXT");

            // =========================
            // courses
            // =========================
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS courses (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "course_code TEXT," +
                            "course_name TEXT," +
                            "credit INTEGER," +
                            "teacher_id INTEGER DEFAULT 0" +
                            ")"
            );
            ensureColumn(con, "courses", "course_code", "TEXT");
            ensureColumn(con, "courses", "course_name", "TEXT");
            ensureColumn(con, "courses", "credit", "INTEGER");
            ensureColumn(con, "courses", "teacher_id", "INTEGER");
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_courses_teacher_id ON courses(teacher_id)");

            // =========================
            // enrollments  ✅ (Öğrenci derse kayıt)
            // =========================
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS enrollments (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "student_id INTEGER NOT NULL," +
                            "course_id INTEGER NOT NULL" +
                            ")"
            );
            ensureColumn(con, "enrollments", "student_id", "INTEGER");
            ensureColumn(con, "enrollments", "course_id", "INTEGER");
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_enrollments_course ON enrollments(course_id)");
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_enrollments_student ON enrollments(student_id)");
            st.executeUpdate("CREATE UNIQUE INDEX IF NOT EXISTS idx_enrollments_unique ON enrollments(student_id, course_id)");

            // =========================
            // grades ✅ (Vize/Final/Ortalama)
            // Notlar enrollment üstünden tutulur -> enrollment_id
            // =========================
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS grades (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "enrollment_id INTEGER NOT NULL," +
                            "vize REAL DEFAULT 0," +
                            "final REAL DEFAULT 0," +
                            "average REAL DEFAULT 0" +
                            ")"
            );
            ensureColumn(con, "grades", "enrollment_id", "INTEGER");
            ensureColumn(con, "grades", "vize", "REAL");
            ensureColumn(con, "grades", "final", "REAL");
            ensureColumn(con, "grades", "average", "REAL");
            st.executeUpdate("CREATE UNIQUE INDEX IF NOT EXISTS idx_grades_enrollment_unique ON grades(enrollment_id)");

            // =========================
            // announcements
            // =========================
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS announcements (" +
                            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                            "course_id INTEGER," +
                            "title TEXT," +
                            "content TEXT," +
                            "created_at TEXT" +
                            ")"
            );
            ensureColumn(con, "announcements", "course_id", "INTEGER");
            ensureColumn(con, "announcements", "title", "TEXT");
            ensureColumn(con, "announcements", "content", "TEXT");
            ensureColumn(con, "announcements", "created_at", "TEXT");
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_announcements_course ON announcements(course_id)");

        } catch (Exception e) {
            throw new RuntimeException("Veritabanı başlatma hatası: " + e.getMessage(), e);
        }
    }

    private static void ensureColumn(Connection con, String table, String column, String type) throws SQLException {
        Set<String> cols = new HashSet<>();
        try (PreparedStatement ps = con.prepareStatement("PRAGMA table_info(" + table + ")");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) cols.add(rs.getString("name"));
        }

        // tablo yoksa PRAGMA boş dönebilir, o yüzden CREATE zaten üstte var.
        if (!cols.contains(column)) {
            try (Statement st = con.createStatement()) {
                st.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + column + " " + type);
            }
        }
    }
}
