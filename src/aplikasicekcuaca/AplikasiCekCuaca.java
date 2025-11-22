package aplikasicekcuaca;

import org.json.JSONObject;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;

public class FormCuaca extends javax.swing.JFrame {
    
    // API Key OpenWeatherMap
    private String apiKey = "MASUKKAN_API_KEY_ANDA"; // ganti dengan key milikmu
    
    public FormCuaca() {
        initComponents();
        setTitle("Aplikasi Cek Cuaca Sederhana");
        setLocationRelativeTo(null);
    }
    
    // ======================= METHOD UTAMA ============================
    private String ambilDataCuaca(String kota) {
        try {
            String urlString = "https://api.openweathermap.org/data/2.5/weather?q=" 
                    + kota + "&appid=" + apiKey + "&units=metric";
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            Scanner scanner = new Scanner(conn.getInputStream());
            StringBuilder response = new StringBuilder();
            while (scanner.hasNext()) {
                response.append(scanner.nextLine());
            }
            scanner.close();
            return response.toString();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mengambil data cuaca!");
            return null;
        }
    }
    
    private void tampilkanCuaca(String kota) {
        String response = ambilDataCuaca(kota);
        if (response == null) return;
        
        JSONObject obj = new JSONObject(response);
        double suhu = obj.getJSONObject("main").getDouble("temp");
        String kondisi = obj.getJSONArray("weather").getJSONObject(0).getString("main");
        
        lblHasil.setText("Suhu: " + suhu + "°C | Kondisi: " + kondisi);
        tampilkanGambarCuaca(kondisi);
    }
    
    private void tampilkanGambarCuaca(String kondisi) {
        String path = "/images/default.png";
        if (kondisi.toLowerCase().contains("clear")) path = "/images/sunny.png";
        else if (kondisi.toLowerCase().contains("cloud")) path = "/images/cloudy.png";
        else if (kondisi.toLowerCase().contains("rain")) path = "/images/rain.png";
        
        lblIcon.setIcon(new ImageIcon(getClass().getResource(path)));
    }
    
    // ======================= INISIALISASI GUI ============================
    @SuppressWarnings("unchecked")
    private void initComponents() {

        JLabel lblJudul = new JLabel("Aplikasi Cek Cuaca");
        cbKota = new JComboBox<>(new String[] { "Jakarta", "Bandung", "Surabaya", "Yogyakarta", "Medan" });
        btnCek = new JButton("Cek Cuaca");
        lblHasil = new JLabel("Hasil cuaca akan tampil di sini");
        lblIcon = new JLabel();
        btnSimpan = new JButton("Simpan ke CSV");
        btnMuat = new JButton("Muat Data");
        JScrollPane jScrollPane1 = new JScrollPane();
        tblData = new JTable(new DefaultTableModel(new Object[][]{}, new String[]{"Kota", "Keterangan"}));

        jScrollPane1.setViewportView(tblData);
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        // Layout manual sederhana
        setLayout(null);
        lblJudul.setBounds(130, 10, 200, 30);
        cbKota.setBounds(50, 60, 150, 25);
        btnCek.setBounds(210, 60, 120, 25);
        lblHasil.setBounds(50, 100, 280, 25);
        lblIcon.setBounds(340, 50, 100, 100);
        btnSimpan.setBounds(50, 140, 130, 25);
        btnMuat.setBounds(190, 140, 130, 25);
        jScrollPane1.setBounds(50, 180, 300, 120);

        add(lblJudul);
        add(cbKota);
        add(btnCek);
        add(lblHasil);
        add(lblIcon);
        add(btnSimpan);
        add(btnMuat);
        add(jScrollPane1);

        setSize(480, 350);

        // ======================= EVENT HANDLER ============================
        btnCek.addActionListener(e -> {
            String kota = cbKota.getSelectedItem().toString();
            tampilkanCuaca(kota);
        });

        btnSimpan.addActionListener(e -> simpanKeCSV());
        btnMuat.addActionListener(e -> muatDataCSV());
    }

    // ======================= FITUR TAMBAHAN ============================
    private void simpanKeCSV() {
        try (FileWriter fw = new FileWriter("data_cuaca.csv", true)) {
            fw.write(cbKota.getSelectedItem() + "," + lblHasil.getText() + "\n");
            JOptionPane.showMessageDialog(this, "Data disimpan ke data_cuaca.csv!");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void muatDataCSV() {
        try {
            DefaultTableModel model = (DefaultTableModel) tblData.getModel();
            model.setRowCount(0);
            BufferedReader br = new BufferedReader(new FileReader("data_cuaca.csv"));
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                model.addRow(data);
            }
            br.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ======================= VARIABEL KOMPONEN ============================
    private JComboBox<String> cbKota;
    private JButton btnCek, btnSimpan, btnMuat;
    private JLabel lblHasil, lblIcon;
    private JTable tblData;

    // ======================= MAIN METHOD ============================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormCuaca().setVisible(true));
    }
}

