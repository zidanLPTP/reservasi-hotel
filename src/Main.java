import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Main extends JFrame {

    private JPanel contentPanel;
    private CardLayout cardLayout;

    public static void main(String[] args) {
        JWindow splash = new JWindow();

        JLabel label = new JLabel("HOTEL MANAGEMENT SYSTEM", SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 24));
        label.setBackground(new Color(34, 139, 34));
        label.setForeground(Color.WHITE);
        label.setOpaque(true);

        splash.getContentPane().add(label);
        splash.setSize(500, 300);
        splash.setLocationRelativeTo(null);
        splash.setVisible(true);

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        splash.dispose();
        new Main().showLogin();
    }

    public void showLogin() {
        JFrame loginFrame = new JFrame("Login Sistem Hotel");
        loginFrame.setSize(400, 250);
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setLayout(null);

        JLabel lblUser = new JLabel("Username:");
        lblUser.setBounds(50, 50, 100, 30);
        loginFrame.add(lblUser);
        JTextField txtUser = new JTextField();
        txtUser.setBounds(150, 50, 180, 30);
        loginFrame.add(txtUser);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setBounds(50, 100, 100, 30);
        loginFrame.add(lblPass);
        JPasswordField txtPass = new JPasswordField();
        txtPass.setBounds(150, 100, 180, 30);
        loginFrame.add(txtPass);

        JButton btnLogin = new JButton("LOGIN");
        btnLogin.setBounds(150, 150, 100, 35);
        loginFrame.add(btnLogin);

        btnLogin.addActionListener(e -> {
            try {
                Connection conn = KoneksiDB.configDB();
                String sql = "SELECT * FROM admin WHERE username=? AND password=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, txtUser.getText());
                ps.setString(2, new String(txtPass.getPassword()));
                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    loginFrame.dispose();
                    showMainMenu();
                } else {
                    JOptionPane.showMessageDialog(null, "Username atau Password Salah!");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(null, "Error Login: " + ex.getMessage());
            }
        });
        loginFrame.setVisible(true);
    }

    public void showMainMenu() {
        setTitle("Sistem Reservasi Hotel");
        setSize(1280, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(new Color(34, 139, 34));
        sidebar.setPreferredSize(new Dimension(230, 700));
        sidebar.setBorder(new EmptyBorder(20, 10, 20, 10));

        JPanel menuContainer = new JPanel(new GridLayout(0, 1, 0, 10)); // Grid ke bawah
        menuContainer.setBackground(new Color(34, 139, 34));

        JButton btnReservasi = createMenuButton("Reservasi");
        JButton btnCheckOut = createMenuButton("CheckOut");
        JButton btnStatus = createMenuButton("Status Kamar");
        JButton btnData = createMenuButton("Data Tamu");
        JButton btnHousekeeping = createMenuButton("Housekeeping");
        JButton btnKelola = createMenuButton("Edit Kamar");

        menuContainer.add(btnReservasi);
        menuContainer.add(btnCheckOut);
        menuContainer.add(btnStatus);
        menuContainer.add(btnHousekeeping);
        menuContainer.add(btnData);
        menuContainer.add(btnKelola);

        JButton btnLogout = new JButton("LOGOUT");
        btnLogout.setBackground(new Color(178, 34, 34));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnLogout.setPreferredSize(new Dimension(200, 45));
        btnLogout.setFocusPainted(false);

        sidebar.add(menuContainer, BorderLayout.NORTH);
        sidebar.add(btnLogout, BorderLayout.SOUTH);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        contentPanel.add(new Reservasi(), "reservasi");
        contentPanel.add(new CheckOut(), "checkout");
        contentPanel.add(new StatusKamar(), "status");
        contentPanel.add(new Housekeeping(), "housekeeping");
        contentPanel.add(new DataTamu(), "data");
        contentPanel.add(new KelolaKamar(), "kelola");

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        btnReservasi.addActionListener(e -> {
            contentPanel.add(new Reservasi(), "reservasi");
            cardLayout.show(contentPanel, "reservasi");
        });

        btnCheckOut.addActionListener(e -> {
            contentPanel.add(new CheckOut(), "checkout");
            cardLayout.show(contentPanel, "checkout");
        });

        btnStatus.addActionListener(e -> {
            contentPanel.add(new StatusKamar(), "status");
            cardLayout.show(contentPanel, "status");
        });

        btnHousekeeping.addActionListener(e -> {
            contentPanel.add(new Housekeeping(), "housekeeping");
            cardLayout.show(contentPanel, "housekeeping");
        });

        btnData.addActionListener(e -> {
            contentPanel.add(new DataTamu(), "data");
            cardLayout.show(contentPanel, "data");
        });

        btnKelola.addActionListener(e -> {
            contentPanel.add(new KelolaKamar(), "kelola");
            cardLayout.show(contentPanel, "kelola");
        });

        // Logika Logout
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Yakin ingin keluar aplikasi?", "Logout", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                showLogin();
            }
        });

        setVisible(true);
    }

    private JButton createMenuButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(Color.WHITE);
        btn.setForeground(new Color(34, 139, 34));
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(200, 40));
        return btn;
    }
}