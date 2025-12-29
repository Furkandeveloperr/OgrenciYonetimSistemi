package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Announcement;
import util.DBConnection;

public class StudentAnnouncementDAO {

    public List<Announcement> getAnnouncementsForStudent(String studentKey) throws SQLException {
        List<Announcement> list = new ArrayList<>();

        String sql = """
            SELECT a.id, a.teacher_id, a.title, a.content, a.created_at
            FROM announcements a
            INNER JOIN student_announcements sa ON sa.announcement_id = a.id
            WHERE sa.student_key = ?
            ORDER BY a.id DESC
        """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, studentKey);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Announcement(
                            rs.getInt("id"),
                            rs.getInt("teacher_id"),
                            rs.getString("title"),
                            rs.getString("content"),
                            rs.getString("created_at")
                    ));
                }
            }
        }
        return list;
    }
}
