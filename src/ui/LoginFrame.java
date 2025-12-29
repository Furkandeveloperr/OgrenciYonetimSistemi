package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import dao.AuthDAO;
import model.User;

public class LoginFrame extends JFrame {

	private final JTextField txtUsername = new JTextField();
	private final JPasswordField txtPassword = new JPasswordField();
	private final JComboBox<String> cmbRole = new JComboBox<>(new String[] { "ADMIN", "TEACHER", "STUDENT" });

	private final JButton btnLogin = new JButton("Giriş");
	private final JLabel lblStatus = new JLabel(" ");

	private final AuthDAO authDAO = new AuthDAO();

	public LoginFrame() {
		setTitle("Giriş");
		setSize(420, 300);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		JPanel root = new JPanel(new BorderLayout(10, 10));
		root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

		JLabel title = new JLabel("Öğrenci Yönetim Sistemi - Giriş", SwingConstants.CENTER);
		title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
		root.add(title, BorderLayout.NORTH);

		JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
		form.add(new JLabel("Kullanıcı Adı:"));
		form.add(txtUsername);

		form.add(new JLabel("Şifre:"));
		form.add(txtPassword);

		form.add(new JLabel("Rol:"));
		form.add(cmbRole);

		root.add(form, BorderLayout.CENTER);

		JPanel bottom = new JPanel(new BorderLayout(8, 8));
		bottom.add(btnLogin, BorderLayout.NORTH);

		lblStatus.setForeground(Color.RED);
		bottom.add(lblStatus, BorderLayout.CENTER);

		root.add(bottom, BorderLayout.SOUTH);

		setContentPane(root);

		btnLogin.addActionListener(e -> doLogin());
		getRootPane().setDefaultButton(btnLogin);
	}

	private void doLogin() {
		String username = txtUsername.getText().trim();
		String password = new String(txtPassword.getPassword()).trim();
		String role = (String) cmbRole.getSelectedItem();

		if (username.isEmpty() || password.isEmpty()) {
			lblStatus.setText("Kullanıcı adı ve şifre boş olamaz.");
			return;
		}

		User u = authDAO.login(username, password, role);

		if (u != null) {
			System.out.println(
					"LOGIN RESULT id=" + u.getId() + " username=[" + u.getUsername() + "] role=[" + u.getRole() + "]");
		} else {
			System.out.println("LOGIN RESULT u = null");
		}

		if (u == null) {
			lblStatus.setText("Hatalı kullanıcı adı / şifre / rol.");
			return;
		}

		setVisible(false);

		if ("ADMIN".equalsIgnoreCase(role)) {
			setVisible(false);
			new AdminFrame(this).setVisible(true);
		} else if ("TEACHER".equalsIgnoreCase(role)) {
			setVisible(false);
			new TeacherFrame(u, this).setVisible(true);
		} else {
			setVisible(false);
			new StudentFrame(u, this).setVisible(true);
		}

	}
}
