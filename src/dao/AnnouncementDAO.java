package dao;

import util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class AnnouncementDAO {

    // Öğrencinin kayıtlı olduğu derslerin duyuruları:
    // Dönüş: [id, title, created_at]
    public List<String[]> listAnnouncementsForStudent(String studentNo) {
        List<String[]> out = new ArrayList<>();

        String sql =
                "SELECT a.id, a.title, a.created_at " +
                "FROM announcements a " +
                "JOIN enrollments e ON e.course_id = a.course_id " +
                "JOIN students s ON s.id = e.student_id " +
                "WHERE s.student_no = ? " +
                "ORDER BY a.id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, studentNo);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new String[]{
                            String.valueOf(rs.getInt("id")),
                            rs.getString("title"),
                            rs.getString("created_at")
                    });
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return out;
    }

    // Duyuru detayını id ile getir
    // Dönüş: [title, content, created_at]
    public String[] getAnnouncementDetail(int announcementId) {
        String sql =
                "SELECT title, content, created_at " +
                "FROM announcements " +
                "WHERE id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, announcementId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new String[]{
                            rs.getString("title"),
                            rs.getString("content"),
                            rs.getString("created_at")
                    };
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
