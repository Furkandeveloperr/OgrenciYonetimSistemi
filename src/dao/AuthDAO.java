package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import model.User;
import util.DBConnection;

public class AuthDAO {

    public User login(String username, String password, String role) {

        String sql = """
                SELECT id, username, full_name, role
                FROM users
                WHERE trim(username) = trim(?)
                  AND password = ?
                AND UPPER(role) = UPPER(?)
                """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);   // ✅ trim yanlış olabilir; şifreyi DB’de nasıl tuttuysan aynen kontrol et
            ps.setString(3, role);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();

                    // ✅ EN KRİTİK: id set
                    u.setId(rs.getInt("id"));

                    u.setUsername(rs.getString("username"));
                    u.setRole(rs.getString("role"));

                    // full_name varsa parçala (opsiyonel)
                    String fullName = rs.getString("full_name");
                    if (fullName != null && fullName.trim().contains(" ")) {
                        String[] parts = fullName.trim().split("\\s+", 2);
                        u.setName(parts[0]);
                        u.setSurname(parts[1]);
                    } else if (fullName != null) {
                        // tek kelime ise name'e yaz
                        u.setName(fullName.trim());
                    }

                    return u;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
