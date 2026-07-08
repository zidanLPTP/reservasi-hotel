import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CheckOut extends JPanel {
    private JTable table;
    private DefaultTableModel model;
    private String selectedIdTamu = "";
    private String selectedNoKamar = "";
    private String tglCheckIn = "";
    private double hargaPerMalam = 0;

    public CheckOut() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JLabel title = new JLabel("Proses Check-Out (Tamu Aktif)", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(new Color(34, 139, 34));
        add(title, BorderLayout.NORTH);

        String[] cols = {"ID", "Nama Tamu", "Kamar", "Tgl Masuk", "Rencana Keluar", "Harga/Malam"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        table.setRowHeight(30);

        JScrollPane sp = new JScrollPane(table);
        add(sp, BorderLayout.CENTER);

        JButton btnProses = new JButton("PROSES CHECK-OUT SEKARANG");
        btnProses.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnProses.setBackground(new Color(218, 165, 32));
        btnProses.setForeground(Color.WHITE);
        btnProses.setPreferredSize(new Dimension(200, 50));
        add(btnProses, BorderLayout.SOUTH);

        loadActiveGuests();

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                selectedIdTamu = model.getValueAt(row, 0).toString();
                selectedNoKamar = model.getValueAt(row, 2).toString();
                tglCheckIn = model.getValueAt(row, 3).toString();

                try {
                    String hargaStr = model.getValueAt(row, 5).toString();
                    hargaStr = hargaStr.replace("Rp", "").replace(".", "").trim();

                    if (hargaStr.contains(",")) {
                        hargaStr = hargaStr.split(",")[0];
                    }

                    hargaPerMalam = Double.parseDouble(hargaStr);
                    System.out.println("Harga Terdeteksi: " + hargaPerMalam);
                } catch (Exception ex) {
                    hargaPerMalam = 0;
                    System.out.println("Gagal parsing harga: " + ex.getMessage());
                }
            }
        });

        btnProses.addActionListener(e -> logicSmartCheckOut());
    }

    private void loadActiveGuests() {
        model.setRowCount(0);
        try {
            Connection conn = KoneksiDB.configDB();
            String sql = "SELECT t.id, t.nama, t.no_kamar, t.check_in, t.check_out, k.harga " +
                    "FROM tamu t JOIN kamar k ON t.no_kamar = k.no_kamar " +
                    "WHERE k.status = 'Terisi'";

            ResultSet rs = conn.createStatement().executeQuery(sql);
            NumberFormat rp = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("id"),
                        rs.getString("nama"),
                        rs.getString("no_kamar"),
                        rs.getString("check_in"),
                        rs.getString("check_out"),
                        rp.format(rs.getDouble("harga"))
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void logicSmartCheckOut() {
        if (selectedIdTamu.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih tamu dari tabel dulu!"); return;
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date dateIn = sdf.parse(tglCheckIn);
            Date dateNow = new Date();

            String tglPulangReal = sdf.format(dateNow);

            long diff = dateNow.getTime() - dateIn.getTime();
            int durasiReal = (int) (diff / (1000 * 60 * 60 * 24));

            if (durasiReal < 1) durasiReal = 1;

            double totalTagihan = durasiReal * hargaPerMalam;
            NumberFormat rp = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

            String pesan = "Konfirmasi Check-Out:\n" +
                    "Tgl Masuk: " + tglCheckIn + "\n" +
                    "Tgl Pulang (Real): " + tglPulangReal + "\n" +
                    "Durasi Inap: " + durasiReal + " Malam\n\n" +
                    "TOTAL TAGIHAN: " + rp.format(totalTagihan);

            int jawab = JOptionPane.showConfirmDialog(this, pesan, "Konfirmasi Pembayaran", JOptionPane.YES_NO_OPTION);

            if (jawab == JOptionPane.YES_OPTION) {
                Connection conn = KoneksiDB.configDB();

                String sqlTamu = "UPDATE tamu SET check_out=?, durasi=?, total_biaya=? WHERE id=?";
                PreparedStatement ps1 = conn.prepareStatement(sqlTamu);
                ps1.setString(1, tglPulangReal);
                ps1.setInt(2, durasiReal);
                ps1.setDouble(3, totalTagihan);
                ps1.setString(4, selectedIdTamu);
                ps1.executeUpdate();

                String sqlKamar = "UPDATE kamar SET status='Kotor' WHERE no_kamar=?";
                PreparedStatement ps2 = conn.prepareStatement(sqlKamar);
                ps2.setString(1, selectedNoKamar);
                ps2.executeUpdate();

                JOptionPane.showMessageDialog(this, "Check-out Berhasil! Kamar " + selectedNoKamar + " sekarang statusnya KOTOR.");
                loadActiveGuests();
                selectedIdTamu = "";
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}