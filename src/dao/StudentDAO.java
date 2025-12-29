package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import model.Student;
import util.DBConnection;

public class StudentDAO {

    public boolean addStudent(Student s) {
        String sql = """
                INSERT INTO students(student_no, name, surname, department, class_year)
                VALUES(?,?,?,?,?)
                """;
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, s.getStudentNo());
            ps.setString(2, s.getAd());
            ps.setString(3, s.getSoyad());
            ps.setString(4, s.getBolum());
            ps.setInt(5, s.getSinif());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();

        String sql = """
                SELECT id, student_no, name, surname, department, class_year
                FROM students
                ORDER BY student_no
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Student s = new Student();
                s.setId(rs.getInt("id"));
                s.setStudentNo(rs.getString("student_no"));
                s.setAd(rs.getString("name"));
                s.setSoyad(rs.getString("surname"));
                s.setBolum(rs.getString("department"));
                s.setSinif(rs.getInt("class_year"));
                list.add(s);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean updateStudent(Student s) {
        String sql = """
                UPDATE students
                SET name=?,
                    surname=?,
                    department=?,
                    class_year=?
                WHERE student_no=?
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, s.getAd());
            ps.setString(2, s.getSoyad());
            ps.setString(3, s.getBolum());
            ps.setInt(4, s.getSinif());
            ps.setString(5, s.getStudentNo());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteStudent(String studentNo) {
        String sql = "DELETE FROM students WHERE student_no=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, studentNo);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean studentNoExists(String studentNo) {
        String sql = "SELECT 1 FROM students WHERE student_no=? LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, studentNo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public String findStudentNoByUsername(String username) {
        return null;
    }
}
