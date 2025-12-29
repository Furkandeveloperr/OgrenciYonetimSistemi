package ui;

import dao.AnnouncementDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class StudentAnnouncementsPanel extends JPanel {

    private final String studentNo;
    private final AnnouncementDAO announcementDAO = new AnnouncementDAO();

    // İlk sütun ID (gizli tutacağız)
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Başlık", "Tarih"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(model);
    private final JLabel lblInfo = new JLabel(" ");

    public StudentAnnouncementsPanel(String studentNo) {
        this.studentNo = studentNo;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JButton btnRefresh = new JButton("Yenile");
        btnRefresh.addActionListener(e -> loadAnnouncements());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(btnRefresh);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        lblInfo.setForeground(new Color(120, 0, 0));
        add(lblInfo, BorderLayout.SOUTH);

        // ID sütununu gizle
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        table.getColumnModel().getColumn(0).setWidth(0);

        // Çift tıkla -> detay popup
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openSelectedAnnouncement();
                }
            }
        });

        loadAnnouncements();
    }

    private void loadAnnouncements() {
        model.setRowCount(0);

        List<String[]> rows = announcementDAO.listAnnouncementsForStudent(studentNo);

        if (rows == null || rows.isEmpty()) {
            lblInfo.setText("Duyuru bulunamadı.");
            return;
        }

        for (String[] r : rows) {
            // r: [id, title, created_at]
            model.addRow(new Object[]{r[0], r[1], r[2]});
        }

        lblInfo.setText(" ");
    }

    private void openSelectedAnnouncement() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        int id;
        try {
            id = Integer.parseInt(model.getValueAt(row, 0).toString());
        } catch (Exception ex) {
            return;
        }

        String[] detail = announcementDAO.getAnnouncementDetail(id);
        if (detail == null) {
            JOptionPane.showMessageDialog(this, "Duyuru detayı bulunamadı.");
            return;
        }

        String title = detail[0];
        String content = detail[1];
        String date = detail[2];

        JTextArea area = new JTextArea(content == null ? "" : content);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);

        JScrollPane sp = new JScrollPane(area);
        sp.setPreferredSize(new Dimension(520, 260));

        JOptionPane.showMessageDialog(
                this,
                sp,
                (title == null ? "Duyuru" : title) + "  (" + (date == null ? "" : date) + ")",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
