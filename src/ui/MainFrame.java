package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import dao.StudentDAO;
import model.Student;

public class MainFrame extends JFrame {

    private final JFrame previousFrame;

    private JTextField txtNo, txtAd, txtSoyad, txtBolum, txtSinif;
    private JTable table;
    private DefaultTableModel model;

    private final StudentDAO dao = new StudentDAO();

    public MainFrame(JFrame previousFrame) {
        this.previousFrame = previousFrame;

        setTitle("Öğrenci Yönetimi");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ÜST: Geri
        JButton btnBack = new JButton("← Geri");
        btnBack.addActionListener(e -> {
            previousFrame.setVisible(true);
            dispose();
        });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(btnBack);

        // FORM
        JPanel form = new JPanel(new GridLayout(2, 5, 10, 5));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        txtNo = new JTextField();
        txtAd = new JTextField();
        txtSoyad = new JTextField();
        txtBolum = new JTextField();
        txtSinif = new JTextField();

        form.add(new JLabel("Öğrenci No"));
        form.add(new JLabel("Ad"));
        form.add(new JLabel("Soyad"));
        form.add(new JLabel("Bölüm"));
        form.add(new JLabel("Sınıf"));

        form.add(txtNo);
        form.add(txtAd);
        form.add(txtSoyad);
        form.add(txtBolum);
        form.add(txtSinif);

        // TABLO
        model = new DefaultTableModel(new Object[]{"No", "Ad", "Soyad", "Bölüm", "Sınıf"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        JScrollPane sp = new JScrollPane(table);

        // BUTONLAR
        JButton btnEkle = new JButton("Ekle");
        JButton btnGuncelle = new JButton("Güncelle");
        JButton btnSil = new JButton("Sil");

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttons.add(btnEkle);
        buttons.add(btnGuncelle);
        buttons.add(btnSil);

        // LAYOUT
        JPanel center = new JPanel(new BorderLayout());
        center.add(form, BorderLayout.NORTH);
        center.add(sp, BorderLayout.CENTER);
        center.add(buttons, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        // TABLO SEÇİLİNCE FORM DOLSUN
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = table.getSelectedRow();
            if (row < 0) return;

            txtNo.setText(model.getValueAt(row, 0).toString());
            txtAd.setText(model.getValueAt(row, 1).toString());
            txtSoyad.setText(model.getValueAt(row, 2).toString());
            txtBolum.setText(model.getValueAt(row, 3).toString());
            txtSinif.setText(model.getValueAt(row, 4).toString());
        });

        // BUTON İŞLEMLERİ
        btnEkle.addActionListener(e -> ekle());
        btnGuncelle.addActionListener(e -> guncelle());
        btnSil.addActionListener(e -> sil());

        // tabloyu yükle
        try {
            refreshTable();
        } catch (Throwable ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Tablo yüklenemedi!\n" +
                            ex.getClass().getSimpleName() + ": " + ex.getMessage(),
                    "Hata",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void refreshTable() {
        model.setRowCount(0);

        try {
            List<Student> list = dao.getAllStudents();
            if (list == null) return;

            for (Student s : list) {
                model.addRow(new Object[]{
                        s.getStudentNo(),
                        s.getFirstName(),
                        s.getLastName(),
                        s.getDepartment(),
                        s.getClassLevel()
                });
            }

        } catch (Exception ex) { // ✅ SQLException değil
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Listeleme hatası: " + ex.getMessage());
        }
    }

    private void ekle() {
        try {
            Student s = readForm();
            boolean ok = dao.addStudent(s);
            if (ok) {
                JOptionPane.showMessageDialog(this, "✅ Öğrenci eklendi");
                refreshTable();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Eklenemedi (öğrenci no zaten var olabilir)");
            }
        } catch (Throwable ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Ekleme hatası: " + ex.getMessage());
        }
    }

    private void guncelle() {
        try {
            Student s = readForm();
            boolean ok = dao.updateStudent(s);
            if (ok) {
                JOptionPane.showMessageDialog(this, "✅ Güncellendi");
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Güncellenemedi");
            }
        } catch (Throwable ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Güncelleme hatası: " + ex.getMessage());
        }
    }

    private void sil() {
        try {
            String no = txtNo.getText().trim();
            if (no.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Silmek için öğrenci no gir!");
                return;
            }
            boolean ok = dao.deleteStudent(no);
            if (ok) {
                JOptionPane.showMessageDialog(this, "✅ Silindi");
                refreshTable();
                clearForm();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Silinemedi");
            }
        } catch (Throwable ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Silme hatası: " + ex.getMessage());
        }
    }

    private Student readForm() {
        String no = txtNo.getText().trim();
        String ad = txtAd.getText().trim();
        String soyad = txtSoyad.getText().trim();
        String bolum = txtBolum.getText().trim();
        String sinifStr = txtSinif.getText().trim();

        if (no.isEmpty() || ad.isEmpty() || soyad.isEmpty() || bolum.isEmpty() || sinifStr.isEmpty()) {
            throw new IllegalArgumentException("Tüm alanları doldur!");
        }

        int sinif;
        try {
            sinif = Integer.parseInt(sinifStr);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Sınıf sayı olmalı!");
        }

        return new Student(no, ad, soyad, bolum, sinif);
    }

    private void clearForm() {
        txtNo.setText("");
        txtAd.setText("");
        txtSoyad.setText("");
        txtBolum.setText("");
        txtSinif.setText("");
        table.clearSelection();
    }
}
