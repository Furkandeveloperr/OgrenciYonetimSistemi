package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import dao.StudentDAO;
import model.User;

public class StudentFrame extends JFrame {

    private final User user;
    private final JFrame previousFrame;

    private final StudentDAO studentDAO = new StudentDAO();

    public StudentFrame(User user, JFrame previousFrame) {
        this.user = user;
        this.previousFrame = previousFrame;

        // ✅ Student panelde her zaman student_no ile işlem yap
        String studentNo = resolveStudentNo(user.getUsername());

        setTitle("Öğrenci Paneli - " + studentNo);
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JButton btnBack = new JButton("← Geri");
        btnBack.addActionListener(e -> {
            if (previousFrame != null) previousFrame.setVisible(true);
            dispose();
        });
  
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(btnBack);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Duyurular", new StudentAnnouncementsPanel(user.getUsername()));

        tabs.addTab("Notlarım", new StudentGradesPanel(studentNo));

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    private String resolveStudentNo(String username) {
        // 1) Eğer username zaten student_no ise direkt kullan
        if (studentDAO.studentNoExists(username)) return username;

        // 2) Değilse, users.username -> students.student_no eşlemesi bul
        // (bu metot sende null dönebilir; sorun değil)
        String no = studentDAO.findStudentNoByUsername(username);

        return (no == null || no.isBlank()) ? username : no;
    }
}
