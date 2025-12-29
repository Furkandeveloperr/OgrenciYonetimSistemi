package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import util.DBConnection;

public class TeacherCourseDAO {

    // Öğretmenin dersleri: courses.teacher_id = users.id
    public List<String[]> listCoursesByTeacherUserId(int userId) {
        List<String[]> list = new ArrayList<>();

        String sql = """
                SELECT id, course_code, course_name
                FROM courses
                WHERE teacher_id = ?
                ORDER BY course_code
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{
                            String.valueOf(rs.getInt("id")),
                            rs.getString("course_code") + " - " + rs.getString("course_name")
                    });
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // Admin: teacher username -> users.id -> courses.teacher_id güncelle
    public boolean assignTeacherToCourseByUsername(int courseId, String teacherUsername) {
        Integer teacherUserId = getTeacherUserIdByUsername(teacherUsername);
        if (teacherUserId == null) return false;

        String sql = "UPDATE courses SET teacher_id = ? WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, teacherUserId);
            ps.setInt(2, courseId);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean clearTeacherFromCourse(int courseId) {
        String sql = "UPDATE courses SET teacher_id = 0 WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, courseId);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ✅ DÜZELTİLEN KISIM: lower(username)=lower(?) yerine trim + direkt eşleştirme
    // Türkçe karakterlerde lower/upper sorun çıkarabildiği için username'de lower kullanmıyoruz.
    private Integer getTeacherUserIdByUsername(String username) {
        String sql = """
                SELECT id
                FROM users
                WHERE trim(username) = trim(?)
                  AND upper(role) = 'TEACHER'
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // Eski yerler bozulmasın diye (istersen dursun)
    public List<String[]> listCoursesByTeacherUsername(String username) {
        Integer id = getTeacherUserIdByUsername(username);
        if (id == null) return new ArrayList<>();
        return listCoursesByTeacherUserId(id);
    }
}
