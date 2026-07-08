import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DataTamu extends JPanel {
    private DefaultTableModel model;
    private JTable table;
    private JTextField txtCari;

    public DataTamu() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JLabel title = new JLabel("Riwayat Data Tamu", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(new Color(34, 139, 34));
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(title, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel();
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));

        searchPanel.add(new JLabel("Cari Nama Tamu: "));
        txtCari = new JTextField(20);
        searchPanel.add(txtCari);

        JButton btnCari = new JButton("Cari");
        btnCari.setBackground(new Color(218, 165, 32));
        btnCari.setForeground(Color.WHITE);
        searchPanel.add(btnCari);

        JButton btnRefresh = new JButton("Refresh / Tampilkan Semua");
        btnRefresh.setBackground(new Color(34, 139, 34));
        btnRefresh.setForeground(Color.WHITE);
        searchPanel.add(btnRefresh);

        add(searchPanel, BorderLayout.SOUTH);

        String[] columns = {"Nama Tamu", "No KTP", "Kamar", "Check-In", "Check-Out", "Durasi"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        table.setRowHeight(25);

        table.setDefaultEditor(Object.class, null);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder(0, 50, 0, 50));
        sp.getViewport().setBackground(Color.WHITE);
        add(sp, BorderLayout.CENTER);

        loadData("");

        btnCari.addActionListener(e -> {
            String keyword = txtCari.getText();
            loadData(keyword);
        });

        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            loadData("");
        });
    }

    private void loadData(String keyword) {
        model.setRowCount(0);
        try {
            Connection conn = KoneksiDB.configDB();
            String sql;
            PreparedStatement ps;

            if (keyword.isEmpty()) {
                sql = "SELECT * FROM tamu ORDER BY id DESC";
                ps = conn.prepareStatement(sql);
            } else {
                sql = "SELECT * FROM tamu WHERE nama LIKE ? ORDER BY id DESC";
                ps = conn.prepareStatement(sql);
                ps.setString(1, "%" + keyword + "%");
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("nama"),
                        rs.getString("no_ktp"),
                        rs.getString("no_kamar"),
                        rs.getString("check_in"),
                        rs.getString("check_out"),
                        rs.getInt("durasi") + " Malam" // Tambahkan teks "Malam" biar jelas
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}