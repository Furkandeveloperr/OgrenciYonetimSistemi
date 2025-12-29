package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import util.DBConnection;

public class StudentUserDAO {

    private final UserDAO userDAO = new UserDAO();

    /**
     * Hesap açılabilecek öğrencileri listeler:
     * "student_no - Ad Soyad"
     */
    public List<String> listStudentsForAccountCreate() {
        List<String> list = new ArrayList<>();

        String sql = """
                SELECT s.student_no, s.name, s.surname
                FROM students s
                ORDER BY s.student_no
                """;

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String no = rs.getString("student_no");
                String ad = rs.getString("name");
                String soyad = rs.getString("surname");
                list.add(no + " - " + ad + " " + soyad);
            }

        } catch (Exception e) {
            throw new RuntimeException("Öğrenciler okunamadı: " + e.getMessage(), e);
        }

        return list;
    }

    /**
     * Öğrenci için users tablosunda STUDENT hesabı açar.
     * Username = studentNo
     * Password = pass
     * full_name NOT NULL hatası yememek için fullName zorunlu doldurulur.
     */
    public boolean createStudentUser(String studentNo, String pass) {
        // users.username zaten varsa false dön
        if (userDAO.usernameExists(studentNo)) return false;

        // full_name için öğrencinin ad-soyadını çek
        String fullName = getStudentFullName(studentNo);
        if (fullName == null || fullName.isBlank()) fullName = studentNo;

        try {
            // UserDAO içindeki 4 parametreli fonksiyonu kullan
            userDAO.createUserOrThrow(studentNo, pass, "STUDENT", fullName);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Hesap oluşturulamadı: " + e.getMessage(), e);
        }
    }

    // İstersen overload (bazı yerlerde 3 param çağırıyorsan diye)
    public boolean createStudentUser(String studentNo, String pass, String fullName) {
        if (userDAO.usernameExists(studentNo)) return false;

        String fn = (fullName == null || fullName.isBlank()) ? studentNo : fullName.trim();
        try {
            userDAO.createUserOrThrow(studentNo, pass, "STUDENT", fn);
            return true;
        } catch (Exception e) {
            throw new RuntimeException("Hesap oluşturulamadı: " + e.getMessage(), e);
        }
    }

    private String getStudentFullName(String studentNo) {
        String sql = "SELECT name, surname FROM students WHERE student_no=?";

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, studentNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String ad = rs.getString("name");
                    String soyad = rs.getString("surname");
                    return (ad == null ? "" : ad) + " " + (soyad == null ? "" : soyad);
                }
            }
        } catch (Exception e) {
            // sessiz geçme, yukarıya null döndür
        }
        return null;
    }
}
