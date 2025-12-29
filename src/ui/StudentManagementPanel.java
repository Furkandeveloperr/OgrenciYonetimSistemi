package ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import dao.StudentDAO;
import model.Student;

public class StudentManagementPanel extends JPanel {

    private final StudentDAO studentDAO = new StudentDAO();

    private JTextField txtStudentNo;
    private JTextField txtFirstName;
    private JTextField txtLastName;
    private JTextField txtDepartment;
    private JTextField txtClassLevel;

    private JTable table;
    private DefaultTableModel model;

    public StudentManagementPanel() {
        setLayout(new BorderLayout(10, 10));

        // ===== FORM (NORTH) =====
        JPanel form = new JPanel(new GridLayout(2, 5, 8, 8));

        form.add(new JLabel("Öğrenci No"));
        txtStudentNo = new JTextField();
        form.add(txtStudentNo);

        form.add(new JLabel("Ad"));
        txtFirstName = new JTextField();
        form.add(txtFirstName);

        form.add(new JLabel("Soyad"));
        txtLastName = new JTextField();
        form.add(txtLastName);

        form.add(new JLabel("Bölüm"));
        txtDepartment = new JTextField();
        form.add(txtDepartment);

        form.add(new JLabel("Sınıf"));
        txtClassLevel = new JTextField();
        form.add(txtClassLevel);

        JButton btnAdd = new JButton("Ekle");
        JButton btnUpdate = new JButton("Güncelle");
        JButton btnDelete = new JButton("Sil");

        form.add(btnAdd);
        form.add(btnUpdate);
        form.add(btnDelete);

        add(form, BorderLayout.NORTH);

        // ===== TABLE (CENTER) =====
        model = new DefaultTableModel(new Object[]{"Öğrenci No", "Ad", "Soyad", "Bölüm", "Sınıf"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ===== INFO (SOUTH) =====
        add(new JLabel("Öğrenci Yönetimi (Admin)", SwingConstants.CENTER), BorderLayout.SOUTH);

        // ===== EVENTS =====
        btnAdd.addActionListener(e -> addStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillFormFromTable();
        });

        refreshTable();
    }

    private void refreshTable() {
        model.setRowCount(0);
        try {
            List<Student> students = studentDAO.getAllStudents();
            for (Student s : students) {
                model.addRow(new Object[]{
                        s.getStudentNo(),
                        s.getFirstName(),
                        s.getLastName(),
                        s.getDepartment(),
                        s.getClassLevel()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Öğrenciler getirilemedi!\n" + ex.getMessage());
        }
    }

    private void fillFormFromTable() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        txtStudentNo.setText(model.getValueAt(row, 0).toString());
        txtFirstName.setText(model.getValueAt(row, 1).toString());
        txtLastName.setText(model.getValueAt(row, 2).toString());
        txtDepartment.setText(model.getValueAt(row, 3).toString());
        txtClassLevel.setText(model.getValueAt(row, 4).toString());

        // Öğrenci no genelde PK gibi kullanılır, güncellemede değişmesin diye kilitle
        txtStudentNo.setEnabled(false);
    }

    private void addStudent() {
        String no = txtStudentNo.getText().trim();
        String ad = txtFirstName.getText().trim();
        String soyad = txtLastName.getText().trim();
        String bolum = txtDepartment.getText().trim();
        String sinifTxt = txtClassLevel.getText().trim();

        if (no.isEmpty() || ad.isEmpty() || soyad.isEmpty() || bolum.isEmpty() || sinifTxt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Boş alan bırakma.");
            return;
        }

        int sinif;
        try {
            sinif = Integer.parseInt(sinifTxt);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Sınıf sadece sayı olmalı.");
            return;
        }

        Student s = new Student(no, ad, soyad, bolum, sinif);

        try {
            boolean ok = studentDAO.addStudent(s);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Öğrenci eklendi.");
                clearForm();
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Ekleme başarısız.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ekleme hatası!\n" + ex.getMessage());
        }
    }

    private void updateStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Güncellemek için bir öğrenci seç.");
            return;
        }

        String no = txtStudentNo.getText().trim(); // disabled olsa da değer var
        String ad = txtFirstName.getText().trim();
        String soyad = txtLastName.getText().trim();
        String bolum = txtDepartment.getText().trim();
        String sinifTxt = txtClassLevel.getText().trim();

        if (no.isEmpty() || ad.isEmpty() || soyad.isEmpty() || bolum.isEmpty() || sinifTxt.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Boş alan bırakma.");
            return;
        }

        int sinif;
        try {
            sinif = Integer.parseInt(sinifTxt);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Sınıf sadece sayı olmalı.");
            return;
        }

        Student s = new Student(no, ad, soyad, bolum, sinif);

        try {
            boolean ok = studentDAO.updateStudent(s);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Öğrenci güncellendi.");
                clearForm();
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Güncelleme başarısız.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Güncelleme hatası!\n" + ex.getMessage());
        }
    }

    private void deleteStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Silmek için bir öğrenci seç.");
            return;
        }

        String studentNo = model.getValueAt(row, 0).toString();

        int ok = JOptionPane.showConfirmDialog(this,
                "Öğrenci silinsin mi?\nNo: " + studentNo,
                "Onay", JOptionPane.YES_NO_OPTION);

        if (ok != JOptionPane.YES_OPTION) return;

        try {
            boolean deleted = studentDAO.deleteStudent(studentNo);
            if (deleted) {
                JOptionPane.showMessageDialog(this, "Öğrenci silindi.");
                clearForm();
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Silme başarısız.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Silme hatası!\n" + ex.getMessage());
        }
    }

    private void clearForm() {
        txtStudentNo.setText("");
        txtFirstName.setText("");
        txtLastName.setText("");
        txtDepartment.setText("");
        txtClassLevel.setText("");
        txtStudentNo.setEnabled(true);
        table.clearSelection();
    }
}
