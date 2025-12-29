package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class AdminFrame extends JFrame {

    private final JFrame previousFrame;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);

    private final Map<String, Supplier<JPanel>> screens = new LinkedHashMap<>();

    public AdminFrame() { this(null); }

    public AdminFrame(JFrame previousFrame) {
        this.previousFrame = previousFrame;

        setTitle("Admin Paneli");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initScreens();
        initUI();

        showCard("Ders Yönetimi");
    }

    private void initScreens() {
        screens.put("Ders Yönetimi", CourseManagementPanel::new);
        screens.put("Öğrenci Yönetimi", StudentManagementPanel::new);
        screens.put("Öğretmen Yönetimi", TeacherManagementPanel::new);
        screens.put("Ders Atama", EnrollmentManagementPanel::new);
        screens.put("Şifre Sıfırlama", PasswordResetPanel::new);
    }

    private void initUI() {
        JPanel left = new JPanel(new GridLayout(0, 1, 8, 8));
        left.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        left.setPreferredSize(new Dimension(220, 10));

        JButton btnBack = new JButton("← Geri");
        btnBack.addActionListener(e -> {
            if (previousFrame != null) previousFrame.setVisible(true);
            dispose();
        });
        left.add(btnBack);

        for (String name : screens.keySet()) {
            JButton b = new JButton(name);
            b.addActionListener(e -> showCard(name));
            left.add(b);
        }

        cardPanel.removeAll();
        for (Map.Entry<String, Supplier<JPanel>> entry : screens.entrySet()) {
            cardPanel.add(entry.getValue().get(), entry.getKey());
        }

        setLayout(new BorderLayout(10, 10));
        add(left, BorderLayout.WEST);
        add(cardPanel, BorderLayout.CENTER);
    }

    private void showCard(String name) {
        cardLayout.show(cardPanel, name);
    }
}
