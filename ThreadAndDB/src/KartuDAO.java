import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KartuDAO {

    // READ: Menggunakan Connection, PreparedStatement, dan ResultSet
    public List<Kartu> getAllKartu() throws SQLException {
        List<Kartu> daftar = new ArrayList<>();
        String sql = "SELECT id, nama_kartu, harga, stok FROM kartu_pokemon ORDER BY id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(new Kartu(
                    rs.getInt("id"),
                    rs.getString("nama_kartu"),
                    rs.getInt("harga"),
                    rs.getInt("stok")
                ));
            }
        }
        return daftar;
    }

    // CREATE: Menggunakan PreparedStatement + Transaction
    public void insertKartu(Kartu kartu) throws SQLException {
        String sql = "INSERT INTO kartu_pokemon (nama_kartu, harga, stok) VALUES (?, ?, ?)";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false); // Mulai transaksi

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, kartu.getNamaKartu());
                ps.setInt(2, kartu.getHarga());
                ps.setInt(3, kartu.getStok());
                ps.executeUpdate();
            }

            conn.commit(); // Simpan permanen jika sukses
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback(); // Batalkan semua perubahan jika gagal
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    // UPDATE: Menggunakan PreparedStatement + Transaction
    public void updateKartu(Kartu kartu) throws SQLException {
        String sql = "UPDATE kartu_pokemon SET nama_kartu = ?, harga = ?, stok = ? WHERE id = ?";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, kartu.getNamaKartu());
                ps.setInt(2, kartu.getHarga());
                ps.setInt(3, kartu.getStok());
                ps.setInt(4, kartu.getId());
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    // DELETE: Menggunakan PreparedStatement + Transaction
    public void deleteKartu(int id) throws SQLException {
        String sql = "DELETE FROM kartu_pokemon WHERE id = ?";
        Connection conn = null;

        try {
            conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
}