package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import util.DBConnection;

public class TeacherDAO {

    /* =========================
       ADD (boş ID doldurur + username/full_name/password destekli)
       ========================= */
    public boolean addTeacher(String ad, String soyad, String unvan, String brans) {

        int newId = getNextAvailableTeacherId();            // ✅ boş kalan en küçük ID
        String username = generateUniqueUsername(ad, soyad); // ✅ username NOT NULL
        String fullName = buildFullName(unvan, ad, soyad);   // ✅ full_name NOT NULL

        boolean hasPassword = hasColumn("teachers", "password");
        boolean hasFullName = hasColumn("teachers", "full_name");

        String defaultPassword = "12345";

        String sql;
        if (hasPassword && hasFullName) {
            sql = "INSERT INTO teachers (id, ad, soyad, unvan, brans, username, full_name, password) " +
                  "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        } else if (hasPassword) {
            sql = "INSERT INTO teachers (id, ad, soyad, unvan, brans, username, password) " +
                  "VALUES (?, ?, ?, ?, ?, ?, ?)";
        } else if (hasFullName) {
            sql = "INSERT INTO teachers (id, ad, soyad, unvan, brans, username, full_name) " +
                  "VALUES (?, ?, ?, ?, ?, ?, ?)";
        } else {
            sql = "INSERT INTO teachers (id, ad, soyad, unvan, brans, username) " +
                  "VALUES (?, ?, ?, ?, ?, ?)";
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int idx = 1;
            ps.setInt(idx++, newId);
            ps.setString(idx++, ad);
            ps.setString(idx++, soyad);
            ps.setString(idx++, unvan);
            ps.setString(idx++, brans);
            ps.setString(idx++, username);

            if (hasFullName) ps.setString(idx++, fullName);
            if (hasPassword) ps.setString(idx++, defaultPassword);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    // UI uyumu için overloadlar
    public boolean addTeacher(String ad, String soyad, String unvan, String brans, String extra) {
        return addTeacher(ad, soyad, unvan, brans);
    }

    public boolean addTeacher(int id, String ad, String soyad, String unvan, String brans) {
        // id’yi UI gönderse bile biz boş id mantığını kullanıyoruz
        return addTeacher(ad, soyad, unvan, brans);
    }

    /* =========================
       UPDATE (full_name kolonu varsa günceller)
       ========================= */
    public boolean updateTeacher(int id, String ad, String soyad, String unvan, String brans) {

        boolean hasFullName = hasColumn("teachers", "full_name");
        String fullName = buildFullName(unvan, ad, soyad);

        String sql = hasFullName
                ? "UPDATE teachers SET ad=?, soyad=?, unvan=?, brans=?, full_name=? WHERE id=?"
                : "UPDATE teachers SET ad=?, soyad=?, unvan=?, brans=? WHERE id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, ad);
            ps.setString(2, soyad);
            ps.setString(3, unvan);
            ps.setString(4, brans);

            if (hasFullName) {
                ps.setString(5, fullName);
                ps.setInt(6, id);
            } else {
                ps.setInt(5, id);
            }

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    /* =========================
       DELETE
       ========================= */
    public boolean deleteTeacher(int id) {
        String sql = "DELETE FROM teachers WHERE id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    /* =========================
       LIST (ComboBox)
       ========================= */
    public List<String> listTeacherOptions() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT id, unvan, ad, soyad FROM teachers ORDER BY ad ASC, soyad ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String unvan = rs.getString("unvan");
                String ad = rs.getString("ad");
                String soyad = rs.getString("soyad");

                String text = id + " - "
                        + (unvan != null && !unvan.isBlank() ? unvan + " " : "")
                        + (ad != null ? ad : "") + " "
                        + (soyad != null ? soyad : "");

                list.add(text.trim());
            }

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }

        return list;
    }

    /* =========================
       LIST (JTable)  ✅ ID küçükten büyüğe
       ========================= */
    public List<String[]> listTeachersTable() {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT id, ad, soyad, unvan, brans FROM teachers ORDER BY id ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rows.add(new String[]{
                        String.valueOf(rs.getInt("id")),
                        rs.getString("ad"),
                        rs.getString("soyad"),
                        rs.getString("unvan"),
                        rs.getString("brans")
                });
            }

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }

        return rows;
    }

    /* =========================================================
       ID BOŞLUK DOLDURMA (en küçük eksik ID)
       ========================================================= */
    private int getNextAvailableTeacherId() {
        String sql = "SELECT id FROM teachers ORDER BY id ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int expected = 1;
            while (rs.next()) {
                int current = rs.getInt("id");
                if (current > expected) {
                    return expected; // boşluk bulundu
                }
                if (current == expected) expected++;
            }
            return expected; // boşluk yoksa son+1

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    /* =========================================================
       HELPERS
       ========================================================= */
    private String buildFullName(String unvan, String ad, String soyad) {
        String u = (unvan == null) ? "" : unvan.trim();
        String a = (ad == null) ? "" : ad.trim();
        String s = (soyad == null) ? "" : soyad.trim();

        String full = (u.isEmpty() ? "" : u + " ") + a + " " + s;
        return full.trim();
    }

    private String generateUniqueUsername(String ad, String soyad) {
        // username kolonu yoksa üretmenin anlamı yok; ama sende NOT NULL olduğu için var.
        String base = normalize(ad) + "." + normalize(soyad);
        if (base.equals(".")) base = "teacher";

        String candidate = base;
        int i = 1;
        while (usernameExists(candidate)) {
            i++;
            candidate = base + i;
        }
        return candidate;
    }

    private String normalize(String s) {
        if (s == null) return "";
        String x = s.trim().toLowerCase();

        x = x.replace("ç", "c")
             .replace("ğ", "g")
             .replace("ı", "i")
             .replace("ö", "o")
             .replace("ş", "s")
             .replace("ü", "u");

        x = x.replaceAll("\\s+", "");
        x = x.replaceAll("[^a-z0-9]", "");
        return x;
    }

    private boolean usernameExists(String username) {
        if (!hasColumn("teachers", "username")) return false;

        String sql = "SELECT 1 FROM teachers WHERE username=? LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (Exception e) {
            return false;
        }
    }

    private boolean hasColumn(String table, String column) {
        String sql = "PRAGMA table_info(" + table + ")";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String name = rs.getString("name");
                if (column.equalsIgnoreCase(name)) return true;
            }
            return false;

        } catch (Exception e) {
            return false;
        }
    }
}
