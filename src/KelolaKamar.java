import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.NumberFormat;
import java.util.Locale;

public class KelolaKamar extends JPanel {
    private JTextField txtNoKamar, txtHarga;
    private JComboBox<String> cmbTipe;
    private JTable table;
    private DefaultTableModel model;

    public KelolaKamar() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JPanel panelInput = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 20));
        panelInput.setBackground(new Color(245, 255, 245));
        panelInput.setBorder(BorderFactory.createTitledBorder("Master Data Kamar & Harga"));

        panelInput.add(new JLabel("No. Kamar:"));
        txtNoKamar = new JTextField(8);
        panelInput.add(txtNoKamar);

        panelInput.add(new JLabel("Tipe:"));
        String[] tipe = {"Standard", "Superior", "Deluxe", "Suite", "Presidential"};
        cmbTipe = new JComboBox<>(tipe);
        panelInput.add(cmbTipe);

        panelInput.add(new JLabel("Harga/Malam (Rp):"));
        txtHarga = new JTextField(10);
        panelInput.add(txtHarga);


        JButton btnTambah = new JButton("Simpan Baru");
        btnTambah.setBackground(new Color(34, 139, 34));
        btnTambah.setForeground(Color.WHITE);
        panelInput.add(btnTambah);

        JButton btnUpdate = new JButton("Update Harga");
        btnUpdate.setBackground(new Color(30, 144, 255));
        btnUpdate.setForeground(Color.WHITE);
        panelInput.add(btnUpdate);

        JButton btnHapus = new JButton("Hapus");
        btnHapus.setBackground(new Color(178, 34, 34));
        btnHapus.setForeground(Color.WHITE);
        panelInput.add(btnHapus);

        add(panelInput, BorderLayout.NORTH);

        String[] columns = {"No. Kamar", "Tipe Kamar", "Harga Per Malam", "Status"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        table.setRowHeight(25);


        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                txtNoKamar.setText(model.getValueAt(row, 0).toString());
                cmbTipe.setSelectedItem(model.getValueAt(row, 1).toString());

                String hargaTabel = model.getValueAt(row, 2).toString()
                        .replace("Rp", "")
                        .replace(".", "")
                        .replace(",00", "")
                        .trim();
                txtHarga.setText(hargaTabel);
            }
        });

        JScrollPane sp = new JScrollPane(table);
        add(sp, BorderLayout.CENTER);

        loadData();

        btnTambah.addActionListener(e -> tambahKamar());
        btnUpdate.addActionListener(e -> updateKamar());
        btnHapus.addActionListener(e -> hapusKamar());
    }

    private void loadData() {
        model.setRowCount(0);
        try {
            Connection conn = KoneksiDB.configDB();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM kamar ORDER BY no_kamar ASC");

            NumberFormat kursIDR = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

            while (rs.next()) {
                double harga = rs.getDouble("harga");
                model.addRow(new Object[]{
                        rs.getString("no_kamar"),
                        rs.getString("tipe_kamar"),
                        kursIDR.format(harga),
                        rs.getString("status")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateKamar() {
        String no = txtNoKamar.getText();
        String hargaStr = txtHarga.getText();

        if (no.isEmpty() || hargaStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih kamar dan isi harganya dulu!");
            return;
        }

        try {
            Connection conn = KoneksiDB.configDB();
            String sql = "UPDATE kamar SET tipe_kamar=?, harga=? WHERE no_kamar=?";
            PreparedStatement ps = conn.prepareStatement(sql);

            ps.setString(1, cmbTipe.getSelectedItem().toString());
            ps.setDouble(2, Double.parseDouble(hargaStr));
            ps.setString(3, no); // WHERE no_kamar = ...

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Harga Kamar " + no + " Berhasil Diupdate!");
            loadData();

            txtNoKamar.setText("");
            txtHarga.setText("");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal Update (Pastikan harga angka): " + e.getMessage());
        }
    }

    private void tambahKamar() {
        String no = txtNoKamar.getText();
        if (no.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nomor kamar harus diisi!");
            return;
        }
        try {
            Connection conn = KoneksiDB.configDB();
            PreparedStatement psCek = conn.prepareStatement("SELECT * FROM kamar WHERE no_kamar = ?");
            psCek.setString(1, no);
            if (psCek.executeQuery().next()) {
                JOptionPane.showMessageDialog(this, "Nomor kamar " + no + " sudah ada! Gunakan tombol Update jika ingin mengubah.");
                return;
            }

            String sql = "INSERT INTO kamar (no_kamar, tipe_kamar, harga, status) VALUES (?, ?, ?, 'Kosong')";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, txtNoKamar.getText());
            ps.setString(2, cmbTipe.getSelectedItem().toString());
            ps.setDouble(3, Double.parseDouble(txtHarga.getText()));
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Berhasil menambah kamar!");
            loadData();
            txtNoKamar.setText(""); txtHarga.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void hapusKamar() {
        String no = txtNoKamar.getText();
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin hapus kamar " + no + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection conn = KoneksiDB.configDB();
                PreparedStatement ps = conn.prepareStatement("DELETE FROM kamar WHERE no_kamar=?");
                ps.setString(1, txtNoKamar.getText());
                ps.executeUpdate();
                loadData();
                txtNoKamar.setText(""); txtHarga.setText("");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal Hapus: " + e.getMessage());
            }
        }
    }
}