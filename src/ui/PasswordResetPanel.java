package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import dao.UserDAO;
import model.User;
import util.DBConnection;

public class PasswordResetPanel extends JPanel {

    private final UserDAO userDAO = new UserDAO();

    private final JComboBox<String> cmbRoleFilter = new JComboBox<>(new String[]{"ADMIN", "TEACHER", "STUDENT"});
    private final JButton btnList = new JButton("Listele");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"Username", "Ad Soyad", "Rol"}, 0
    ) {
        @Override public boolean isCellEditable(int row, int col) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    private final JTextField txtNewPassword = new JTextField();
    private final JButton btnChangePassword = new JButton("Seçili Kullanıcının Şifresini Değiştir");

    private final JComboBox<String> cmbNewRole = new JComboBox<>(new String[]{"ADMIN", "TEACHER", "STUDENT"});
    private final JButton btnChangeRole = new JButton("Seçili Kullanıcının Rolünü Değiştir");

    private final JButton btnDeleteUser = new JButton("Seçili Kullanıcıyı Sil");

    private final JTextField txtNewTeacherUsername = new JTextField();
    private final JPasswordField txtNewTeacherPassword = new JPasswordField();
    private final JTextField txtNewTeacherFullName = new JTextField(); // ✅ eklendi
    private final JButton btnAddTeacher = new JButton("Öğretmen Ekle");

    public PasswordResetPanel() {
        setLayout(new BorderLayout(10, 10));

        try { DBConnection.initDatabase(); } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "DB başlatılamadı!\n" + ex.getMessage());
        }

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        top.add(new JLabel("Rol Seç:"));
        top.add(cmbRoleFilter);
        top.add(btnList);
        add(top, BorderLayout.NORTH);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(4, 1, 8, 8));

        JPanel p1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        p1.add(new JLabel("Yeni Şifre:"));
        txtNewPassword.setColumns(18);
        p1.add(txtNewPassword);
        p1.add(btnChangePassword);

        JPanel p2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        p2.add(new JLabel("Yeni Rol:"));
        p2.add(cmbNewRole);
        p2.add(btnChangeRole);

        JPanel p3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        p3.add(btnDeleteUser);

        JPanel p4 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        p4.add(new JLabel("Yeni Öğretmen Username:"));
        txtNewTeacherUsername.setColumns(10);
        p4.add(txtNewTeacherUsername);

        p4.add(new JLabel("Ad Soyad:")); // ✅ eklendi
        txtNewTeacherFullName.setColumns(14);
        p4.add(txtNewTeacherFullName);

        p4.add(new JLabel("Şifre:"));
        txtNewTeacherPassword.setColumns(10);
        p4.add(txtNewTeacherPassword);

        p4.add(btnAddTeacher);

        bottom.add(p1);
        bottom.add(p2);
        bottom.add(p3);
        bottom.add(p4);

        add(bottom, BorderLayout.SOUTH);

        btnList.addActionListener(e -> refreshTable());
        btnChangePassword.addActionListener(e -> changePassword());
        btnChangeRole.addActionListener(e -> changeRole());
        btnDeleteUser.addActionListener(e -> deleteUser());
        btnAddTeacher.addActionListener(e -> addTeacher());

        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);

        String role = cmbRoleFilter.getSelectedItem().toString();
        List<User> list = userDAO.getUsersByRole(role);

        for (User u : list) {
            tableModel.addRow(new Object[]{ u.getUsername(), "-", u.getRole() });
        }
    }

    private String getSelectedUsername() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        return tableModel.getValueAt(row, 0).toString();
    }

    private void changePassword() {
        String username = getSelectedUsername();
        if (username == null) {
            JOptionPane.showMessageDialog(this, "Önce tablodan bir kullanıcı seç.");
            return;
        }

        String newPass = txtNewPassword.getText().trim();
        if (newPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Yeni şifre boş olamaz.");
            return;
        }

        boolean ok = userDAO.updatePassword(username, newPass);
        JOptionPane.showMessageDialog(this, ok ? "Şifre güncellendi." : "Şifre güncellenemedi.");
        if (ok) txtNewPassword.setText("");
    }

    private void changeRole() {
        String username = getSelectedUsername();
        if (username == null) {
            JOptionPane.showMessageDialog(this, "Önce tablodan bir kullanıcı seç.");
            return;
        }

        String newRole = cmbNewRole.getSelectedItem().toString();
        boolean ok = userDAO.updateRole(username, newRole);

        JOptionPane.showMessageDialog(this, ok ? "Rol güncellendi." : "Rol güncellenemedi.");
        if (ok) refreshTable();
    }

    private void deleteUser() {
        String username = getSelectedUsername();
        if (username == null) {
            JOptionPane.showMessageDialog(this, "Önce tablodan bir kullanıcı seç.");
            return;
        }

        int ok = JOptionPane.showConfirmDialog(this,
                "Kullanıcı silinsin mi?\nusername: " + username,
                "Onay", JOptionPane.YES_NO_OPTION);

        if (ok != JOptionPane.YES_OPTION) return;

        boolean deleted = userDAO.deleteUser(username);
        JOptionPane.showMessageDialog(this, deleted ? "Kullanıcı silindi." : "Kullanıcı silinemedi.");
        if (deleted) refreshTable();
    }

    private void addTeacher() {
        String username = txtNewTeacherUsername.getText().trim();
        String password = new String(txtNewTeacherPassword.getPassword()).trim();
        String fullName = txtNewTeacherFullName.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username ve şifre boş olamaz.");
            return;
        }
        if (userDAO.usernameExists(username)) {
            JOptionPane.showMessageDialog(this, "Bu username zaten var: " + username);
            return;
        }

        try {
            // ✅ full_name NULL olamaz -> boşsa username yazılır
            userDAO.createUserOrThrow(username, password, "TEACHER", fullName);

            JOptionPane.showMessageDialog(this, "Öğretmen kullanıcı oluşturuldu.");
            txtNewTeacherUsername.setText("");
            txtNewTeacherPassword.setText("");
            txtNewTeacherFullName.setText("");

            if ("TEACHER".equals(cmbRoleFilter.getSelectedItem().toString())) refreshTable();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Öğretmen eklenemedi!\n" + ex.getMessage());
        }
    }
}
