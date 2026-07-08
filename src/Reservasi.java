import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Reservasi extends JPanel {
    JTextField txtCheckIn, txtCheckOut, txtNama, txtKTP, txtTelp, txtAlamat;
    JComboBox<String> cmbTipe, cmbNoKamar;
    JRadioButton rbPria, rbWanita, rbTunai, rbTransfer;
    ButtonGroup bgKelamin, bgBayar;

    public Reservasi() {
        setLayout(null);
        setBackground(Color.WHITE);

        JLabel title = new JLabel("Form Reservasi Kamar");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(new Color(34, 139, 34));
        title.setBounds(300, 20, 300, 30);
        add(title);

        addLabel("Check-in (yyyy-MM-dd)", 50, 70);
        txtCheckIn = addTextField(200, 70);

        addLabel("Check-out (yyyy-MM-dd)", 400, 70);
        txtCheckOut = addTextField(550, 70);

        addLabel("Nama Tamu:", 50, 120);
        txtNama = addTextField(200, 120);
        txtNama.setSize(400, 30);

        addLabel("Nomor KTP:", 50, 170);
        txtKTP = addTextField(200, 170);
        txtKTP.setSize(400, 30);

        addLabel("Jenis Kelamin:", 50, 220);
        rbPria = new JRadioButton("Pria");
        rbWanita = new JRadioButton("Wanita");
        rbPria.setBounds(200, 220, 80, 30);
        rbWanita.setBounds(300, 220, 80, 30);
        rbPria.setBackground(Color.WHITE);
        rbWanita.setBackground(Color.WHITE);

        bgKelamin = new ButtonGroup();
        bgKelamin.add(rbPria); bgKelamin.add(rbWanita);
        add(rbPria); add(rbWanita);

        addLabel("Nomor Telp:", 50, 270);
        txtTelp = addTextField(200, 270);
        txtTelp.setSize(400, 30);

        addLabel("Alamat Tamu:", 50, 320);
        txtAlamat = addTextField(200, 320);
        txtAlamat.setSize(400, 30);

        addLabel("Tipe Kamar", 50, 370);
        String[] tipe = {"Deluxe", "Superior", "Suite", "Standard", "Presidential"};
        cmbTipe = new JComboBox<>(tipe);
        cmbTipe.setBounds(50, 400, 150, 30);
        add(cmbTipe);

        addLabel("Pilih Kamar Kosong", 250, 370);
        cmbNoKamar = new JComboBox<>();
        cmbNoKamar.setBounds(250, 400, 150, 30);
        add(cmbNoKamar);

        cmbTipe.addActionListener(e -> loadKamarKosong());

        addLabel("Metode Pembayaran", 50, 450);
        rbTunai = new JRadioButton("Tunai");
        rbTransfer = new JRadioButton("Transfer / E-Wallet");
        rbTunai.setBounds(50, 480, 100, 30);
        rbTransfer.setBounds(160, 480, 200, 30);
        rbTunai.setBackground(Color.WHITE);
        rbTransfer.setBackground(Color.WHITE);
        bgBayar = new ButtonGroup();
        bgBayar.add(rbTunai); bgBayar.add(rbTransfer);
        add(rbTunai); add(rbTransfer);

        JButton btnSimpan = new JButton("Check In & Simpan");
        btnSimpan.setBounds(600, 550, 200, 40);
        btnSimpan.setBackground(new Color(218, 165, 32)); // Warna Emas
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.addActionListener(e -> prosesCheckIn());
        add(btnSimpan);

        loadKamarKosong();
    }

    private void addLabel(String text, int x, int y) {
        JLabel lbl = new JLabel(text);
        lbl.setBounds(x, y, 140, 30);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        add(lbl);
    }

    private JTextField addTextField(int x, int y) {
        JTextField txt = new JTextField();
        txt.setBounds(x, y, 150, 30);
        add(txt);
        return txt;
    }

    private void loadKamarKosong() {
        cmbNoKamar.removeAllItems();
        String tipeDipilih = cmbTipe.getSelectedItem().toString();
        try {
            Connection conn = KoneksiDB.configDB();

            PreparedStatement ps = conn.prepareStatement("SELECT no_kamar FROM kamar WHERE status='Kosong' AND tipe_kamar=?");
            ps.setString(1, tipeDipilih);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                cmbNoKamar.addItem(rs.getString("no_kamar"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void prosesCheckIn() {
        if (cmbNoKamar.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Tidak ada kamar kosong untuk tipe ini!");
            return;
        }

        try {
            Connection conn = KoneksiDB.configDB();

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date d1 = sdf.parse(txtCheckIn.getText());
            Date d2 = sdf.parse(txtCheckOut.getText());
            long diff = d2.getTime() - d1.getTime();
            int lamaInap = (int) (diff / (1000 * 60 * 60 * 24));

            if (lamaInap <= 0) {
                JOptionPane.showMessageDialog(this, "Tanggal Check-out harus lebih besar dari Check-in!");
                return;
            }

            String sqlTamu = "INSERT INTO tamu (nama, no_ktp, jenis_kelamin, no_telp, alamat, check_in, check_out, tipe_kamar, no_kamar, metode_bayar, durasi) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
            PreparedStatement ps = conn.prepareStatement(sqlTamu);
            ps.setString(1, txtNama.getText());
            ps.setString(2, txtKTP.getText());
            ps.setString(3, rbPria.isSelected() ? "Pria" : "Wanita");
            ps.setString(4, txtTelp.getText());
            ps.setString(5, txtAlamat.getText());
            ps.setString(6, txtCheckIn.getText());
            ps.setString(7, txtCheckOut.getText());
            ps.setString(8, cmbTipe.getSelectedItem().toString());
            ps.setString(9, cmbNoKamar.getSelectedItem().toString());
            ps.setString(10, rbTunai.isSelected() ? "Tunai" : "Transfer");
            ps.setInt(11, lamaInap);
            ps.executeUpdate();

            String sqlKamar = "UPDATE kamar SET status='Terisi' WHERE no_kamar=?";
            PreparedStatement psKamar = conn.prepareStatement(sqlKamar);
            psKamar.setString(1, cmbNoKamar.getSelectedItem().toString());
            psKamar.executeUpdate();

            JOptionPane.showMessageDialog(this, "Check-In Berhasil! Kamar " + cmbNoKamar.getSelectedItem() + " sekarang Terisi.");

            loadKamarKosong();

            txtNama.setText("");
            txtKTP.setText("");
            txtTelp.setText("");
            txtAlamat.setText("");
            txtCheckIn.setText("");
            txtCheckOut.setText("");
            bgKelamin.clearSelection();
            bgBayar.clearSelection();

            if (cmbNoKamar.getItemCount() > 0) {
                cmbNoKamar.setSelectedIndex(0);
            }

        } catch (java.text.ParseException e) {
            JOptionPane.showMessageDialog(this, "Format Tanggal Salah!\nGunakan format Tahun-Bulan-Tanggal (Contoh: 2024-12-31)");
        } catch (Exception e) {

            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal: " + e.getMessage());
        }
    }
}