import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PokemonAppGUI extends JFrame {

    private KartuDAO kartuDAO = new KartuDAO();

    // Komponen Form
    private JTextField textNama = new JTextField(15);
    private JTextField textHarga = new JTextField(10);
    private JTextField textStok = new JTextField(5);

    // Komponen Tombol & Status
    private JButton tombolSimpan = new JButton("Simpan");
    private JButton tombolUpdate = new JButton("Update");
    private JButton tombolHapus = new JButton("Hapus");
    private JButton tombolRefresh = new JButton("Refresh");
    private JLabel labelStatus = new JLabel("Status: Siap");

    // Komponen Tabel
    private DefaultTableModel tableModel;
    private JTable tabelKartu;
    private int selectedId = -1;

    public PokemonAppGUI() {
        super("Manajemen Stok Kartu Pokémon (JDBC + Thread)");
        setSize(720, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Panel Form Input
        JPanel panelForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelForm.add(new JLabel("Nama Kartu:"));
        panelForm.add(textNama);
        panelForm.add(new JLabel("Harga:"));
        panelForm.add(textHarga);
        panelForm.add(new JLabel("Stok:"));
        panelForm.add(textStok);

        // Panel Tombol
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelTombol.add(tombolSimpan);
        panelTombol.add(tombolUpdate);
        panelTombol.add(tombolHapus);
        panelTombol.add(tombolRefresh);

        JPanel panelAtas = new JPanel(new GridLayout(2, 1));
        panelAtas.add(panelForm);
        panelAtas.add(panelTombol);

        // Tabel Data
        String[] kolom = {"ID", "Nama Kartu", "Harga (Rp)", "Stok"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelKartu = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tabelKartu);

        // Panel Status Bawah
        JPanel panelStatus = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        labelStatus.setFont(new Font("Arial", Font.BOLD, 13));
        labelStatus.setForeground(new Color(0, 102, 204));
        panelStatus.add(labelStatus);

        add(panelAtas, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(panelStatus, BorderLayout.SOUTH);

        // Isi form otomatis saat baris tabel diklik
        tabelKartu.getSelectionModel().addListSelectionListener(e -> {
            int row = tabelKartu.getSelectedRow();
            if (row != -1) {
                selectedId = (int) tableModel.getValueAt(row, 0);
                textNama.setText(tableModel.getValueAt(row, 1).toString());
                textHarga.setText(tableModel.getValueAt(row, 2).toString());
                textStok.setText(tableModel.getValueAt(row, 3).toString());
            }
        });

        // Event Handling Tombol
        tombolSimpan.addActionListener(e -> simpanData());
        tombolUpdate.addActionListener(e -> updateData());
        tombolHapus.addActionListener(e -> hapusData());
        tombolRefresh.addActionListener(e -> loadDataAsync("Loading data..."));

        // Muat data awal saat aplikasi terbuka
        loadDataAsync("Loading data awal...");
    }

    // Helper untuk mengaktifkan/menonaktifkan seluruh tombol aksi
    private void setTombolAktif(boolean aktif) {
        tombolSimpan.setEnabled(aktif);
        tombolUpdate.setEnabled(aktif);
        tombolHapus.setEnabled(aktif);
        tombolRefresh.setEnabled(aktif);
    }

    private void resetForm() {
        selectedId = -1;
        textNama.setText("");
        textHarga.setText("");
        textStok.setText("");
        tabelKartu.clearSelection();
    }

    // --- PATTERN: Click > Disable Button > "Saving..." > Thread DB > invokeLater > Update UI ---
    private void simpanData() {
        String nama = textNama.getText().trim();
        int harga, stok;
        try {
            harga = Integer.parseInt(textHarga.getText().trim());
            stok = Integer.parseInt(textStok.getText().trim());
            if (nama.isEmpty()) throw new IllegalArgumentException("Nama kartu wajib diisi.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Input tidak valid! Pastikan nama terisi dan harga/stok berupa angka.");
            return;
        }

        // 1. Disable tombol & tampilkan status di EDT
        setTombolAktif(false);
        labelStatus.setText("Status: Saving...");

        // 2. Jalankan operasi Database di Background Thread
        new Thread(() -> {
            try {
                // Simulasi delay jaringan/DB agar tulisan "Saving..." & tombol disable terlihat jelas
                Thread.sleep(1000);

                kartuDAO.insertKartu(new Kartu(nama, harga, stok));
                List<Kartu> dataTerbaru = kartuDAO.getAllKartu();

                // 3. Kembali ke Event Dispatch Thread (EDT) untuk update GUI
                SwingUtilities.invokeLater(() -> {
                    isiTabel(dataTerbaru);
                    resetForm();
                    labelStatus.setText("Status: Data berhasil disimpan!");
                    setTombolAktif(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    labelStatus.setText("Status: Gagal menyimpan data.");
                    JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    setTombolAktif(true);
                });
            }
        }).start();
    }

    private void updateData() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel terlebih dahulu!");
            return;
        }
        String nama = textNama.getText().trim();
        int harga, stok;
        try {
            harga = Integer.parseInt(textHarga.getText().trim());
            stok = Integer.parseInt(textStok.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga dan stok harus berupa angka!");
            return;
        }

        setTombolAktif(false);
        labelStatus.setText("Status: Updating...");

        new Thread(() -> {
            try {
                Thread.sleep(800);
                kartuDAO.updateKartu(new Kartu(selectedId, nama, harga, stok));
                List<Kartu> dataTerbaru = kartuDAO.getAllKartu();

                SwingUtilities.invokeLater(() -> {
                    isiTabel(dataTerbaru);
                    resetForm();
                    labelStatus.setText("Status: Data berhasil diupdate!");
                    setTombolAktif(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    labelStatus.setText("Status: Gagal update.");
                    JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
                    setTombolAktif(true);
                });
            }
        }).start();
    }

    private void hapusData() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel yang ingin dihapus!");
            return;
        }

        setTombolAktif(false);
        labelStatus.setText("Status: Deleting...");

        new Thread(() -> {
            try {
                Thread.sleep(800);
                kartuDAO.deleteKartu(selectedId);
                List<Kartu> dataTerbaru = kartuDAO.getAllKartu();

                SwingUtilities.invokeLater(() -> {
                    isiTabel(dataTerbaru);
                    resetForm();
                    labelStatus.setText("Status: Data berhasil dihapus!");
                    setTombolAktif(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    labelStatus.setText("Status: Gagal menghapus.");
                    JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
                    setTombolAktif(true);
                });
            }
        }).start();
    }

    private void loadDataAsync(String pesanStatus) {
        setTombolAktif(false);
        labelStatus.setText("Status: " + pesanStatus);

        new Thread(() -> {
            try {
                List<Kartu> data = kartuDAO.getAllKartu();
                SwingUtilities.invokeLater(() -> {
                    isiTabel(data);
                    labelStatus.setText("Status: Siap (" + data.size() + " data dimuat)");
                    setTombolAktif(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    labelStatus.setText("Status: Gagal koneksi database.");
                    JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage());
                    setTombolAktif(true);
                });
            }
        }).start();
    }

    private void isiTabel(List<Kartu> daftar) {
        tableModel.setRowCount(0);
        for (Kartu k : daftar) {
            tableModel.addRow(new Object[]{k.getId(), k.getNamaKartu(), k.getHarga(), k.getStok()});
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PokemonAppGUI().setVisible(true));
    }
}