import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Housekeeping extends JPanel {
    private JTable table;
    private DefaultTableModel model;

    public Housekeeping() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JLabel title = new JLabel("Housekeeping & Kebersihan", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(new Color(255, 140, 0));
        add(title, BorderLayout.NORTH);

        String[] cols = {"No. Kamar", "Tipe", "Status"};
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        table.setRowHeight(30);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton btnBersih = new JButton("SET KAMAR JADI BERSIH (READY)");
        btnBersih.setBackground(new Color(34, 139, 34)); // Hijau
        btnBersih.setForeground(Color.WHITE);
        btnBersih.setPreferredSize(new Dimension(200, 50));
        add(btnBersih, BorderLayout.SOUTH);

        loadDirtyRooms();

        // Aksi Tombol
        btnBersih.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih kamar kotor dulu!"); return;
            }
            String noKamar = model.getValueAt(row, 0).toString();
            setClean(noKamar);
        });
    }

    private void loadDirtyRooms() {
        model.setRowCount(0);
        try {
            Connection conn = KoneksiDB.configDB();
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM kamar WHERE status='Kotor'");
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("no_kamar"),
                        rs.getString("tipe_kamar"),
                        rs.getString("status")
                });
            }
        } catch (Exception e) {}
    }

    private void setClean(String noKamar) {
        try {
            Connection conn = KoneksiDB.configDB();
            PreparedStatement ps = conn.prepareStatement("UPDATE kamar SET status='Kosong' WHERE no_kamar=?");
            ps.setString(1, noKamar);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Kamar " + noKamar + " sudah bersih & siap dijual!");
            loadDirtyRooms();
        } catch (Exception e) {}
    }
}