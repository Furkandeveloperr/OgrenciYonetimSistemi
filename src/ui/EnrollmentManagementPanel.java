package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.lang.reflect.Method;
import java.util.ArrayList;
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

import dao.EnrollmentDAO;

public class EnrollmentManagementPanel extends JPanel {

    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();

    private JComboBox<String> cbCourses;
    private JComboBox<String> cbStudents;

    private DefaultTableModel model;
    private JTable table;

    public EnrollmentManagementPanel() {
        initUI();
        loadCombosSafe();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new GridLayout(2, 3, 10, 10));

        top.add(new JLabel("Ders Seç"));
        cbCourses = new JComboBox<>();
        top.add(cbCourses);
        JButton btnLoad = new JButton("Listele");
        top.add(btnLoad);

        top.add(new JLabel("Öğrenci Seç"));
        cbStudents = new JComboBox<>();
        top.add(cbStudents);
        JButton btnAssign = new JButton("Derse Ata");
        top.add(btnAssign);

        add(top, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"Enrollment ID", "Öğrenci No", "Ders", "Ortalama"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnRemove = new JButton("Seçili Kaydı Sil");
        bottom.add(btnRemove);
        add(bottom, BorderLayout.SOUTH);

        btnLoad.addActionListener(e -> loadEnrollmentsSafe());
        btnAssign.addActionListener(e -> assignSelectedSafe());
        btnRemove.addActionListener(e -> removeSelectedSafe());
    }

    private void loadCombosSafe() {
        try {
            cbCourses.removeAllItems();
            cbStudents.removeAllItems();

            // ✅ DAO hangi tip döndürürse döndürsün String'e çevir
            List<String> courses = normalizeComboList(invokeDAO("listCoursesForCombo"));
            for (String c : courses) cbCourses.addItem(c);

            List<String> students = normalizeComboList(invokeDAO("listStudentsForCombo"));
            for (String s : students) cbStudents.addItem(s);

            if (cbCourses.getItemCount() == 0) cbCourses.addItem("0 - (Ders yok)");
            if (cbStudents.getItemCount() == 0) cbStudents.addItem("0 - (Öğrenci yok)");

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Combo yüklenemedi:\n" + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadEnrollmentsSafe() {
        try {
            model.setRowCount(0);

            int courseId = parseLeadingId((String) cbCourses.getSelectedItem());
            if (courseId <= 0) return;

            List<String[]> rows = enrollmentDAO.listEnrollmentsByCourse(courseId);
            for (String[] r : rows) {
                model.addRow(new Object[]{r[0], r[1], r[2], r[3]});
            }

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Listeleme hatası:\n" + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void assignSelectedSafe() {
        try {
            int courseId = parseLeadingId((String) cbCourses.getSelectedItem());
            int studentId = parseLeadingId((String) cbStudents.getSelectedItem());

            if (courseId <= 0 || studentId <= 0) {
                JOptionPane.showMessageDialog(this, "Ders ve öğrenci seçmelisin!");
                return;
            }

            // ✅ Bazı projelerde imza (studentId, courseId), bazılarında (courseId, studentId)
            boolean ok = tryAssign(studentId, courseId);

            if (ok) {
                JOptionPane.showMessageDialog(this, "Öğrenci derse atandı.");
                loadEnrollmentsSafe();
            } else {
                JOptionPane.showMessageDialog(this, "Atama başarısız!");
            }

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Atama hatası:\n" + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean tryAssign(int studentId, int courseId) {
        // 1) assignStudentToCourse(int studentId, int courseId)
        try {
            Method m = enrollmentDAO.getClass().getMethod("assignStudentToCourse", int.class, int.class);
            Object r = m.invoke(enrollmentDAO, studentId, courseId);
            return (r instanceof Boolean) && (Boolean) r;
        } catch (Exception ignore) {}

        // 2) assignStudentToCourse(String studentNo, int courseId) gibi eski imzalar varsa burada olmaz
        // Senin panelin studentId ile çalışıyor, o yüzden false döndür.
        return false;
    }

    private void removeSelectedSafe() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Silmek için satır seç!");
            return;
        }

        int enrollmentId = Integer.parseInt(model.getValueAt(row, 0).toString());

        int confirm = JOptionPane.showConfirmDialog(this,
                "Seçili kaydı silmek istiyor musun?", "Onay", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            boolean ok = tryRemove(enrollmentId);

            if (ok) {
                JOptionPane.showMessageDialog(this, "Silindi.");
                loadEnrollmentsSafe();
            } else {
                JOptionPane.showMessageDialog(this, "Silinemedi! (DAO remove imzası farklı olabilir)");
            }

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Silme hatası:\n" + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean tryRemove(int enrollmentId) {
        // 1) removeEnrollment(int enrollmentId)
        try {
            Method m = enrollmentDAO.getClass().getMethod("removeEnrollment", int.class);
            Object r = m.invoke(enrollmentDAO, enrollmentId);
            return (r instanceof Boolean) && (Boolean) r;
        } catch (Exception ignore) {}

        return false;
    }

    private int parseLeadingId(String s) {
        if (s == null) return 0;
        String[] parts = s.split("-");
        if (parts.length == 0) return 0;
        try {
            return Integer.parseInt(parts[0].trim());
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * DAO'dan dönen combo listesini String listesine çevirir.
     * Kabul edilen dönüşler:
     * - List<String>
     * - List<String[]>
     * - null -> boş
     */
    @SuppressWarnings("unchecked")
    private List<String> normalizeComboList(Object daoReturn) {
        if (daoReturn == null) return new ArrayList<>();

        if (daoReturn instanceof List<?> list) {
            List<String> out = new ArrayList<>();
            for (Object item : list) {
                if (item == null) continue;
                if (item instanceof String s) out.add(s);
                else if (item instanceof String[] arr) {
                    // String[] -> "id - ..." gibi tek satır yap
                    out.add(String.join(" - ", arr));
                } else {
                    out.add(item.toString());
                }
            }
            return out;
        }

        throw new RuntimeException("Combo listesi beklenmeyen tip döndürdü: " + daoReturn.getClass());
    }

    /**
     * EnrollmentDAO'da parametresiz method çağırır: listCoursesForCombo / listStudentsForCombo
     */
    private Object invokeDAO(String methodName) {
        try {
            Method m = enrollmentDAO.getClass().getMethod(methodName);
            return m.invoke(enrollmentDAO);
        } catch (NoSuchMethodException e) {
            throw new RuntimeException("EnrollmentDAO içinde '" + methodName + "()' metodu yok.");
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }
}
