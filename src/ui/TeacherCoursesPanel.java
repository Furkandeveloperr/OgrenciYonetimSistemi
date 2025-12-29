package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import dao.TeacherCourseDAO;
import model.User;

public class TeacherCoursesPanel extends JPanel {

    private final User teacher;
    private final TeacherCourseDAO dao = new TeacherCourseDAO();

    private final DefaultTableModel model =
            new DefaultTableModel(new Object[]{"Course ID", "Ders"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };

    private final JTable table = new JTable(model);

    public TeacherCoursesPanel(User teacher) {
        this.teacher = teacher;

        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(15,15,15,15));

        JLabel lbl = new JLabel("Öğretmen: " + teacher.getUsername());
        JButton btnRefresh = new JButton("Yenile");
        btnRefresh.addActionListener(e -> load());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(lbl);
        top.add(btnRefresh);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        load();
    }

    private void load() {
        model.setRowCount(0);

        // ✅ tek doğru kaynak: users.id
        List<String[]> list = dao.listCoursesByTeacherUserId(teacher.getId());

        for (String[] row : list) {
            model.addRow(new Object[]{row[0], row[1]});
        }

        if (list.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Bu öğretmene atanmış ders yok!\n(Admin panelinden derse öğretmen atayın.)");
        }
    }
}
