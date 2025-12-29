package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import util.DBConnection;

public class TeacherAnnouncementDAO {

    // ✅ UI bunu çağırıyor: add(courseId, title, content, createdAt)
    public boolean add(int courseId, String title, String content, String createdAt) {
        String sql = "INSERT INTO announcements(course_id, title, content, created_at) VALUES(?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, courseId);
            ps.setString(2, title);
            ps.setString(3, content);
            ps.setString(4, createdAt);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ✅ UI bunu çağırıyor: listByCourseId(courseId)
    // Dönüş formatı: [id, title, content, created_at]
    public List<String[]> listByCourseId(int courseId) {
        List<String[]> list = new ArrayList<>();

        String sql = """
                SELECT id, title, content, created_at
                FROM announcements
                WHERE course_id = ?
                ORDER BY id DESC
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, courseId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new String[]{
                            String.valueOf(rs.getInt("id")),
                            rs.getString("title"),
                            rs.getString("content"),
                            rs.getString("created_at")
                    });
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // (opsiyonel ama genelde lazım) duyuru sil
    public boolean deleteById(int announcementId) {
        String sql = "DELETE FROM announcements WHERE id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, announcementId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
