package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import dao.CourseDAO;
import dao.TeacherCourseDAO;

public class CourseManagementPanel extends JPanel {

    private final CourseDAO courseDAO = new CourseDAO();
    private final TeacherCourseDAO teacherCourseDAO = new TeacherCourseDAO();

    private JTextField txtCourseName;
    private JTextField txtCourseCode;
    private JTextField txtCredit;

    // ✅ öğretmen username ile atama
    private JTextField txtTeacherUsername;

    private JTable table;
    private DefaultTableModel model;

    private JLabel lblInfo;

    public CourseManagementPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));

        form.add(new JLabel("Ders Adı"));
        txtCourseName = new JTextField();
        form.add(txtCourseName);

        form.add(new JLabel("Ders Kodu"));
        txtCourseCode = new JTextField();
        form.add(txtCourseCode);

        form.add(new JLabel("Kredi"));
        txtCredit = new JTextField();
        form.add(txtCredit);

        form.add(new JLabel("Öğretmen Username"));
        txtTeacherUsername = new JTextField();
        form.add(txtTeacherUsername);

        JButton btnAdd = new JButton("Ders Ekle");
        JButton btnDelete = new JButton("Seçili Dersi Sil");
        JButton btnAssign = new JButton("Seçili Derse Öğretmen Ata");
        JButton btnClear = new JButton("Atamayı Kaldır");
        JButton btnRefresh = new JButton("Yenile");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(btnAdd);
        buttons.add(btnDelete);
        buttons.add(btnAssign);
        buttons.add(btnClear);
        buttons.add(btnRefresh);

        JPanel north = new JPanel(new BorderLayout(8, 8));
        north.add(form, BorderLayout.CENTER);
        north.add(buttons, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"ID", "Ders Kodu", "Ders Adı", "Kredi", "Teacher ID"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        lblInfo = new JLabel(" ");
        lblInfo.setForeground(new Color(120, 0, 0));
        add(lblInfo, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addCourseSafe());
        btnDelete.addActionListener(e -> deleteSelectedSafe());
        btnAssign.addActionListener(e -> assignTeacherToSelectedCourse());
        btnClear.addActionListener(e -> clearTeacherFromSelectedCourse());
        btnRefresh.addActionListener(e -> refreshTableSafe());

        refreshTableSafe();
    }

    private void addCourseSafe() {
        String name = txtCourseName.getText().trim();
        String code = txtCourseCode.getText().trim();
        String creditStr = txtCredit.getText().trim();

        if (name.isEmpty() || code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ders adı ve ders kodu boş olamaz!");
            return;
        }

        int credit = 0;
        if (!creditStr.isEmpty()) {
            try { credit = Integer.parseInt(creditStr); }
            catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Kredi sayı olmalı!");
                return;
            }
        }

        boolean ok = courseDAO.addCourse(name, code, credit, 0);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Ders eklendi.");
            txtCourseName.setText("");
            txtCourseCode.setText("");
            txtCredit.setText("");
            refreshTableSafe();
        } else {
            JOptionPane.showMessageDialog(this, "Ders eklenemedi!");
        }
    }

    private void deleteSelectedSafe() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Silmek için tablodan ders seç!");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        int confirm = JOptionPane.showConfirmDialog(this, "Seçili dersi silmek istiyor musun?",
                "Onay", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        boolean ok = courseDAO.deleteCourseById(id);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Silindi.");
            refreshTableSafe();
        } else {
            JOptionPane.showMessageDialog(this, "Silinemedi!");
        }
    }

    private void assignTeacherToSelectedCourse() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Atama için tablodan ders seç!");
            return;
        }

        int courseId = Integer.parseInt(model.getValueAt(row, 0).toString());
        String teacherUsername = txtTeacherUsername.getText().trim();

        if (teacherUsername.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Öğretmen username boş olamaz!");
            return;
        }

        boolean ok = teacherCourseDAO.assignTeacherToCourseByUsername(courseId, teacherUsername);

        if (ok) {
            JOptionPane.showMessageDialog(this, "Öğretmen derse atandı.");
            refreshTableSafe();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Atama başarısız!\nBu username teachers tablosunda yok.\n" +
                    "Çözüm: teachers.username ile users.username aynı olmalı.");
        }
    }

    private void clearTeacherFromSelectedCourse() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Atama kaldırmak için ders seç!");
            return;
        }

        int courseId = Integer.parseInt(model.getValueAt(row, 0).toString());
        boolean ok = teacherCourseDAO.clearTeacherFromCourse(courseId);

        if (ok) {
            JOptionPane.showMessageDialog(this, "Atama kaldırıldı.");
            refreshTableSafe();
        } else {
            JOptionPane.showMessageDialog(this, "Atama kaldırılamadı!");
        }
    }

    private void refreshTableSafe() {
        lblInfo.setText(" ");
        model.setRowCount(0);

        List<String[]> rows = courseDAO.listCourses();
        for (String[] r : rows) {
            model.addRow(new Object[]{ r[0], r[1], r[2], r[3], r[4] });
        }
    }
}
