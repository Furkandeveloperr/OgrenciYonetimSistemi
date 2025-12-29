package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import dao.GradeDAO;
import dao.TeacherCourseDAO;
import model.User;

public class TeacherGradePanel extends JPanel {

    private final User teacher;

    private JComboBox<String> cmbCourse;
    private JTable table;
    private DefaultTableModel model;

    private final TeacherCourseDAO teacherCourseDAO = new TeacherCourseDAO();
    private final GradeDAO gradeDAO = new GradeDAO();

    // courses: [course_id, "CODE - NAME"]
    private List<String[]> courses;

    public TeacherGradePanel(User teacher) {
        this.teacher = teacher;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createTop(), BorderLayout.NORTH);
        add(createTable(), BorderLayout.CENTER);
        add(createBottom(), BorderLayout.SOUTH);

        loadCourses();
        loadStudents();
    }

    private JPanel createTop() {
        JPanel p = new JPanel(new BorderLayout(10, 10));

        cmbCourse = new JComboBox<>();
        JButton btnLoad = new JButton("Öğrencileri Getir");
        btnLoad.addActionListener(e -> loadStudents());

        p.add(new JLabel("Ders Seç:"), BorderLayout.WEST);

        JPanel mid = new JPanel(new BorderLayout(8, 8));
        mid.add(cmbCourse, BorderLayout.CENTER);
        mid.add(btnLoad, BorderLayout.EAST);

        p.add(mid, BorderLayout.CENTER);
        return p;
    }

    private JScrollPane createTable() {
        model = new DefaultTableModel(
                new String[]{"Öğrenci No", "Vize", "Final", "Ortalama"}, 0
        ) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return c == 1 || c == 2; // sadece vize & final
            }
        };
        table = new JTable(model);
        return new JScrollPane(table);
    }

    private JPanel createBottom() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton btnSave = new JButton("Seçili Satırı Kaydet");
        JButton btnSaveAll = new JButton("Tümünü Kaydet");

        btnSave.addActionListener(e -> saveSelected());
        btnSaveAll.addActionListener(e -> saveAll());

        p.add(btnSave);
        p.add(btnSaveAll);
        return p;
    }

    private void loadCourses() {
        cmbCourse.removeAllItems();

        // ✅ Öğretmenin kendi dersleri
        courses = teacherCourseDAO.listCoursesByTeacherUserId(teacher.getId());

        for (String[] c : courses) {
            cmbCourse.addItem(c[1]); // sadece görünen text
        }

        if (courses.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Bu öğretmene atanmış ders yok!\n(Admin panelinden derse öğretmen atayın.)");
        }
    }

    private Integer selectedCourseId() {
        int idx = cmbCourse.getSelectedIndex();
        if (idx < 0 || courses == null || courses.isEmpty()) return null;
        try {
            return Integer.parseInt(courses.get(idx)[0]);
        } catch (Exception e) {
            return null;
        }
    }

    private void loadStudents() {
        Integer courseId = selectedCourseId();
        if (courseId == null) return;

        model.setRowCount(0);

        List<String[]> rows = gradeDAO.listStudentsInCourseWithGrades(courseId);
        for (String[] r : rows) {
            model.addRow(new Object[]{r[0], r[1], r[2], r[3]});
        }
    }

    // =========================
    // 🔒 YETKİLİ KAYDET (TEK SATIR)
    // =========================
    private void saveSelected() {
        Integer courseId = selectedCourseId();
        if (courseId == null) return;

        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Kaydetmek için satır seç!");
            return;
        }

        String studentNo = model.getValueAt(row, 0).toString();
        double mid = parseDouble(model.getValueAt(row, 1));
        double fin = parseDouble(model.getValueAt(row, 2));

        boolean ok = gradeDAO.saveGradeForTeacher(
                teacher.getId(), studentNo, courseId, mid, fin
        );

        JOptionPane.showMessageDialog(this, ok ? "✅ Kaydedildi" : "❌ Yetkisiz / Hata");
        if (ok) loadStudents();
    }

    // =========================
    // 🔒 YETKİLİ KAYDET (TOPLU)
    // =========================
    private void saveAll() {
        Integer courseId = selectedCourseId();
        if (courseId == null) return;

        for (int i = 0; i < model.getRowCount(); i++) {
            String studentNo = model.getValueAt(i, 0).toString();
            double mid = parseDouble(model.getValueAt(i, 1));
            double fin = parseDouble(model.getValueAt(i, 2));

            gradeDAO.saveGradeForTeacher(
                    teacher.getId(), studentNo, courseId, mid, fin
            );
        }

        JOptionPane.showMessageDialog(this, "✅ Tümü kaydedildi");
        loadStudents();
    }

    private double parseDouble(Object v) {
        try {
            return Double.parseDouble(v.toString());
        } catch (Exception e) {
            return 0;
        }
    }
}
