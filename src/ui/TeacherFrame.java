package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import model.User;

public class TeacherFrame extends JFrame {

    private final User teacher;
    private final JFrame previousFrame;

    public TeacherFrame(User teacher, JFrame previousFrame) {
        System.out.println("TEACHER LOGIN -> username=" + teacher.getUsername() + " users.id=" + teacher.getId());

        this.teacher = teacher;
        this.previousFrame = previousFrame;

        setTitle("Öğretmen Paneli - " + teacher.getUsername());
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JButton btnBack = new JButton("← Geri");
        btnBack.addActionListener(e -> {
            previousFrame.setVisible(true);
            dispose();
        });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(btnBack);

        JTabbedPane tabs = new JTabbedPane();

        // ✅ Duyuru paneli
        tabs.addTab("Duyurular", new TeacherAnnouncementPanel(teacher));

        // ✅ Dersler sekmesi
        tabs.addTab("Derslerim", new TeacherCoursesPanel(teacher));

        // ✅ NOTLAR sekmesi (senin projende TeacherGradePanel.java var)
        tabs.addTab("Notlar", new TeacherGradePanel(teacher));

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }
}
