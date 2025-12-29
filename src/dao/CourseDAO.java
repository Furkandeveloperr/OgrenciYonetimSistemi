package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import util.DBConnection;

public class CourseDAO {

    // ===== Helpers =====
    private Set<String> getColumns(String table) {
        Set<String> cols = new HashSet<>();
        String sql = "PRAGMA table_info(" + table + ")";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) cols.add(rs.getString("name"));
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
        return cols;
    }

    private String pick(Set<String> cols, String... candidates) {
        for (String c : candidates) if (cols.contains(c)) return c;
        return null;
    }

    /**
     * UI: addCourse(ad, kod, kredi, teacherId)
     * courses tablosunda teacher_id yoksa, teacherId görmezden gelir (INSERT teacher_id olmadan yapılır).
     */
    public boolean addCourse(String ad, String kod, int kredi, int teacherId) {
        Set<String> cols = getColumns("courses");

        String cName = pick(cols, "course_name", "ad", "ders_adi", "name");
        String cCode = pick(cols, "course_code", "kod", "ders_kodu", "code");
        String cCredit = pick(cols, "credit", "kredi");
        String cTeacher = pick(cols, "teacher_id", "ogretmen_id", "teacherId");

        if (cName == null || cCode == null) {
            throw new RuntimeException("courses kolonları beklenenden farklı. Bulunanlar: " + cols);
        }

        // credit yoksa 0 ile geç ama kolon yoksa SQL'e koyma
        boolean hasCredit = (cCredit != null);
        boolean hasTeacher = (cTeacher != null);

        StringBuilder sb = new StringBuilder();
        sb.append("INSERT INTO courses (").append(cName).append(", ").append(cCode);

        if (hasCredit) sb.append(", ").append(cCredit);
        if (hasTeacher) sb.append(", ").append(cTeacher);

        sb.append(") VALUES (?, ?");

        if (hasCredit) sb.append(", ?");
        if (hasTeacher) sb.append(", ?");

        sb.append(")");

        String sql = sb.toString();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int i = 1;
            ps.setString(i++, ad);
            ps.setString(i++, kod);

            if (hasCredit) ps.setInt(i++, kredi);
            if (hasTeacher) ps.setInt(i++, teacherId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    /** JTable için: [id, course_code, course_name, credit, teacher_id] (yoksa "" gelir) */
    public List<String[]> listCourses() {
        Set<String> cols = getColumns("courses");

        String cId = pick(cols, "id");
        String cCode = pick(cols, "course_code", "kod", "ders_kodu", "code");
        String cName = pick(cols, "course_name", "ad", "ders_adi", "name");
        String cCredit = pick(cols, "credit", "kredi");
        String cTeacher = pick(cols, "teacher_id", "ogretmen_id", "teacherId");

        if (cId == null || cCode == null || cName == null) {
            throw new RuntimeException("courses kolonları beklenenden farklı. Bulunanlar: " + cols);
        }

        String sql =
                "SELECT " + cId + " AS id, " +
                        cCode + " AS code, " +
                        cName + " AS name" +
                        (cCredit != null ? (", " + cCredit + " AS credit") : ", '' AS credit") +
                        (cTeacher != null ? (", " + cTeacher + " AS teacher_id") : ", '' AS teacher_id") +
                        " FROM courses ORDER BY id ASC";

        List<String[]> out = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                out.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        rs.getString("code"),
                        rs.getString("name"),
                        rs.getString("credit"),
                        rs.getString("teacher_id")
                });
            }

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }

        return out;
    }

    public boolean deleteCourseById(int courseId) {
        String sql = "DELETE FROM courses WHERE id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
}
