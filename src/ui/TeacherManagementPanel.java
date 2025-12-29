package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import dao.TeacherDAO;

public class TeacherManagementPanel extends JPanel {

    private final TeacherDAO teacherDAO;

    private JTable table;
    private DefaultTableModel tableModel;

    private JTextField tfId;
    private JTextField tfAd;
    private JTextField tfSoyad;
    private JTextField tfUnvan;
    private JTextField tfBrans;

    private JLabel lblStatus; // ✅ hata/mesaj göstermek için

    public TeacherManagementPanel() {
        this.teacherDAO = new TeacherDAO();

        initUI();

        // ✅ Panel açılırken patlamasın diye güvenli yenile
        safeRefreshTable();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));

        // ====== TABLO ======
        tableModel = new DefaultTableModel(new Object[]{"ID", "Ad", "Soyad", "Ünvan", "Branş"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillFormFromSelectedRow();
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        // ====== SAĞ PANEL ======
        JPanel right = new JPanel(new BorderLayout(10, 10));
        right.setPreferredSize(new Dimension(320, 10));

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));

        tfId = new JTextField();
        tfId.setEnabled(false);

        tfAd = new JTextField();
        tfSoyad = new JTextField();
        tfUnvan = new JTextField();
        tfBrans = new JTextField();

        form.add(labeled("ID", tfId));
        form.add(labeled("Ad", tfAd));
        form.add(labeled("Soyad", tfSoyad));
        form.add(labeled("Ünvan", tfUnvan));
        form.add(labeled("Branş", tfBrans));

        right.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new GridLayout(0, 1, 6, 6));
        JButton btnAdd = new JButton("Ekle");
        JButton btnUpdate = new JButton("Güncelle");
        JButton btnDelete = new JButton("Sil");
        JButton btnClear = new JButton("Temizle");
        JButton btnRefresh = new JButton("Yenile");

        btnAdd.addActionListener(e -> onAdd());
        btnUpdate.addActionListener(e -> onUpdate());
        btnDelete.addActionListener(e -> onDelete());
        btnClear.addActionListener(e -> clearForm());
        btnRefresh.addActionListener(e -> safeRefreshTable()); // ✅

        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);
        buttons.add(btnRefresh);

        right.add(buttons, BorderLayout.SOUTH);

        add(right, BorderLayout.EAST);

        // ✅ Status alanı
        lblStatus = new JLabel(" ");
        lblStatus.setForeground(new Color(120, 0, 0));
        add(lblStatus, BorderLayout.SOUTH);
    }

    private JPanel labeled(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.add(new JLabel(label), BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    // ✅ Eski refreshTable aynen kaldı ama artık içeriden çağırmıyoruz
    private void refreshTable() {
        tableModel.setRowCount(0);

        // TeacherDAO -> List<String[]>
        List<String[]> rows = teacherDAO.listTeachersTable();

        for (String[] r : rows) {
            tableModel.addRow(new Object[]{ r[0], r[1], r[2], r[3], r[4] });
        }
    }

    // ✅ Patlamayı engeller: panel her zaman açılır
    private void safeRefreshTable() {
        try {
            lblStatus.setText(" ");
            refreshTable();
        } catch (RuntimeException ex) {
            lblStatus.setText("Veri çekilemedi: " + ex.getMessage());
            // İstersen popup da:
            JOptionPane.showMessageDialog(this,
                    "Öğretmen listesi çekilemedi:\n" + ex.getMessage(),
                    "SQL Hatası",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        tfId.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        tfAd.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        tfSoyad.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        tfUnvan.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        tfBrans.setText(String.valueOf(tableModel.getValueAt(row, 4)));
    }

    private void onAdd() {
        String ad = tfAd.getText().trim();
        String soyad = tfSoyad.getText().trim();
        String unvan = tfUnvan.getText().trim();
        String brans = tfBrans.getText().trim();

        if (ad.isEmpty() || soyad.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ad ve Soyad zorunlu!", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            boolean ok = teacherDAO.addTeacher(ad, soyad, unvan, brans);

            if (ok) {
                JOptionPane.showMessageDialog(this, "Öğretmen eklendi.");
                clearForm();
                safeRefreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Ekleme başarısız.", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Ekleme başarısız: " + ex.getMessage(), "SQL Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onUpdate() {
        String idText = tfId.getText().trim();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Güncellemek için tablodan öğretmen seç.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID hatalı.", "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String ad = tfAd.getText().trim();
        String soyad = tfSoyad.getText().trim();
        String unvan = tfUnvan.getText().trim();
        String brans = tfBrans.getText().trim();

        if (ad.isEmpty() || soyad.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ad ve Soyad zorunlu!", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            boolean ok = teacherDAO.updateTeacher(id, ad, soyad, unvan, brans);

            if (ok) {
                JOptionPane.showMessageDialog(this, "Öğretmen güncellendi.");
                clearForm();
                safeRefreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Güncelleme başarısız.", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Güncelleme başarısız: " + ex.getMessage(), "SQL Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onDelete() {
        String idText = tfId.getText().trim();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Silmek için tablodan öğretmen seç.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id;
        try {
            id = Integer.parseInt(idText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID hatalı.", "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Seçili öğretmen silinsin mi?", "Onay", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            boolean ok = teacherDAO.deleteTeacher(id);

            if (ok) {
                JOptionPane.showMessageDialog(this, "Öğretmen silindi.");
                clearForm();
                safeRefreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "Silme başarısız.", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Silme başarısız: " + ex.getMessage(), "SQL Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        tfId.setText("");
        tfAd.setText("");
        tfSoyad.setText("");
        tfUnvan.setText("");
        tfBrans.setText("");
        table.clearSelection();
    }
}
