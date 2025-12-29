package ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import dao.StudentUserDAO;

public class StudentUserCreatePanel extends JPanel {

    private JComboBox<String> cmbStudent;
    private JTextField txtPass;

    private final StudentUserDAO dao = new StudentUserDAO();

    public StudentUserCreatePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createTop(), BorderLayout.NORTH);

        try {
            loadStudents();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Öğrenciler yüklenemedi:\n" + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createTop() {
        JPanel p = new JPanel(new GridLayout(3, 2, 8, 8));

        p.add(new JLabel("Öğrenci Seç:"));
        cmbStudent = new JComboBox<>();
        p.add(cmbStudent);

        p.add(new JLabel("Şifre:"));
        txtPass = new JTextField();
        p.add(txtPass);

        JButton btnCreate = new JButton("Hesap Oluştur");
        btnCreate.addActionListener(e -> createAccount());

        p.add(new JLabel());
        p.add(btnCreate);

        return p;
    }

    private void loadStudents() {
        cmbStudent.removeAllItems();
        List<String> list = dao.listStudentsForAccountCreate();

        for (String s : list) cmbStudent.addItem(s);

        if (cmbStudent.getItemCount() == 0) {
            cmbStudent.addItem("Kayıtlı öğrenci yok");
        }
    }

    private void createAccount() {
        if (cmbStudent.getSelectedItem() == null) return;

        String selected = cmbStudent.getSelectedItem().toString();
        String pass = txtPass.getText().trim();

        if (selected.equals("Kayıtlı öğrenci yok")) {
            JOptionPane.showMessageDialog(this, "Önce öğrenci eklemelisin!");
            return;
        }
        if (pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Şifre boş olamaz!");
            return;
        }

        // selected örnek: "2023001 - Ali Veli"
        String[] parts = selected.split("-", 2);
        String studentNo = parts[0].trim();
        String fullName = (parts.length > 1) ? parts[1].trim() : studentNo;

        try {
            boolean ok = dao.createStudentUser(studentNo, pass, fullName);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Hesap oluşturuldu.");
                txtPass.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Bu öğrenci için hesap zaten var!");
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Hata:\n" + ex.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }
}
