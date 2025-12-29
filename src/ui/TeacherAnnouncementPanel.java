package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import dao.TeacherAnnouncementDAO;
import dao.TeacherCourseDAO;
import model.User;

public class TeacherAnnouncementPanel extends JPanel {

    private final User teacher;

    private final TeacherCourseDAO courseDAO = new TeacherCourseDAO();
    private final TeacherAnnouncementDAO annDAO = new TeacherAnnouncementDAO();

    private final JComboBox<CourseItem> cmbCourses = new JComboBox<>();
    private final JButton btnFetch = new JButton("Duyuruları Getir");

    private final DefaultTableModel model =
            new DefaultTableModel(new Object[]{"ID", "Başlık", "İçerik", "Tarih"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };

    private final JTable table = new JTable(model);

    private final JTextField txtTitle = new JTextField();
    private final JTextArea txtContent = new JTextArea(5, 20);

    private final JButton btnAdd = new JButton("Duyuru Ekle");
    private final JButton btnDelete = new JButton("Seçili Duyuruyu Sil");

    public TeacherAnnouncementPanel(User teacher) {
        this.teacher = teacher;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ========= TOP (ders seç + getir) =========
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(new JLabel("Öğretmen: " + teacher.getUsername()));
        top.add(new JLabel("  Ders Seç:"));
        top.add(cmbCourses);
        top.add(btnFetch);

        add(top, BorderLayout.NORTH);

        // ========= CENTER (tablo) =========
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ========= SOUTH (form + butonlar) =========
        JPanel south = new JPanel(new BorderLayout(8, 8));

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.add(new JLabel("Başlık:"));
        form.add(txtTitle);

        form.add(new JLabel("İçerik:"));
        txtContent.setLineWrap(true);
        txtContent.setWrapStyleWord(true);
        form.add(new JScrollPane(txtContent));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(btnDelete);
        actions.add(btnAdd);

        south.add(form, BorderLayout.CENTER);
        south.add(actions, BorderLayout.SOUTH);

        add(south, BorderLayout.SOUTH);

        // ========= events =========
        btnFetch.addActionListener(e -> loadAnnouncements());
        btnAdd.addActionListener(e -> addAnnouncement());
        btnDelete.addActionListener(e -> deleteSelected());

        // ========= init =========
        loadCoursesIntoCombo();
        // istersen açılışta otomatik getir:
        loadAnnouncements();
    }

    private void loadCoursesIntoCombo() {
        cmbCourses.removeAllItems();

        // ✅ öğretmenin derslerini getir
        List<String[]> courses = courseDAO.listCoursesByTeacherUsername(teacher.getUsername());
        for (String[] c : courses) {
            int courseId = Integer.parseInt(c[0]);
            String label = c[1];
            cmbCourses.addItem(new CourseItem(courseId, label));
        }

        if (cmbCourses.getItemCount() == 0) {
            cmbCourses.addItem(new CourseItem(-1, "(Ders yok)"));
        }
    }

    private void loadAnnouncements() {
        model.setRowCount(0);

        CourseItem selected = (CourseItem) cmbCourses.getSelectedItem();
        if (selected == null || selected.id <= 0) return;

        // ✅ duyuruları DB’den çek
        // Not: TeacherAnnouncementDAO'nda metot adı farklıysa söyle, uyarlayayım.
        List<String[]> rows = annDAO.listByCourseId(selected.id);

        for (String[] r : rows) {
            // r: [id, title, content, created_at]
            model.addRow(new Object[]{r[0], r[1], r[2], r[3]});
        }
    }

    private void addAnnouncement() {
        CourseItem selected = (CourseItem) cmbCourses.getSelectedItem();
        if (selected == null || selected.id <= 0) {
            JOptionPane.showMessageDialog(this, "Önce bir ders seç.");
            return;
        }

        String title = txtTitle.getText().trim();
        String content = txtContent.getText().trim();

        if (title.isEmpty() || content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Başlık ve içerik boş olamaz!");
            return;
        }

        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        boolean ok = annDAO.add(selected.id, title, content, now);
        if (ok) {
            txtTitle.setText("");
            txtContent.setText("");
            loadAnnouncements();
        } else {
            JOptionPane.showMessageDialog(this, "Duyuru eklenemedi!");
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Silmek için tablodan duyuru seç.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Seçili duyuru silinsin mi?", "Onay",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        int annId = Integer.parseInt(model.getValueAt(row, 0).toString());

        boolean ok = annDAO.deleteById(annId);
        if (ok) {
            loadAnnouncements();
        } else {
            JOptionPane.showMessageDialog(this, "Duyuru silinemedi!");
        }
    }

    // combobox item
    private static class CourseItem {
        final int id;
        final String label;

        CourseItem(int id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override public String toString() {
            return label;
        }
    }
}
