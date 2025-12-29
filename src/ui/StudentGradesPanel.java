package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import dao.GradeDAO;

public class StudentGradesPanel extends JPanel {

    private final String studentNo;
    private final GradeDAO gradeDAO = new GradeDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Ders Kodu", "Ders Adı", "Vize", "Final", "Ortalama"}, 0
    ) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    private final JTable table = new JTable(model);

    public StudentGradesPanel(String studentNo) {
        this.studentNo = studentNo;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton btnRefresh = new JButton("Yenile");
        btnRefresh.addActionListener(e -> load());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(btnRefresh);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        load();
    }

    private void load() {
        model.setRowCount(0);

        List<String[]> rows = gradeDAO.listGradesForStudent(studentNo);
        for (String[] r : rows) {
            model.addRow(new Object[]{r[0], r[1], r[2], r[3], r[4]});
        }
    }
}
