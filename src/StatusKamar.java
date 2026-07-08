import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class StatusKamar extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    public StatusKamar() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        JLabel title = new JLabel("Status Okupansi Kamar", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(new Color(34, 139, 34));
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        add(title, BorderLayout.NORTH);

        String[] columns = {"No. Kamar", "Tipe Kamar", "Status"};
        model = new DefaultTableModel(columns, 0);

        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(34, 139, 34));
        table.getTableHeader().setForeground(Color.WHITE);


        table.setDefaultEditor(Object.class, null);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder(0, 50, 50, 50));
        sp.getViewport().setBackground(Color.WHITE);
        add(sp, BorderLayout.CENTER);
        loadData();
    }

    private void loadData() {
        model.setRowCount(0);

        try {
            Connection conn = KoneksiDB.configDB();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM kamar ORDER BY no_kamar ASC");

            while (rs.next()) {
                String status = rs.getString("status");
                String noKamar = rs.getString("no_kamar");
                String tipe = rs.getString("tipe_kamar");

                model.addRow(new Object[]{noKamar, tipe, status});
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}