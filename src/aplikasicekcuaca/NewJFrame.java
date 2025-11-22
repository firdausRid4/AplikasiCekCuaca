package aplikasicekcuaca;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import org.json.JSONObject;
import java.net.*;
import java.io.*;

public class FormCuaca extends JFrame {

    private JComboBox<String> cbKota;
    private JButton btnCek;
    private JLabel lblHasil, lblIcon;
    private String apiKey = "MASUKKAN_API_KEY_ANDA"; // ganti dengan API key OpenWeatherMap kamu

    public FormCuaca() {
        setTitle("Aplikasi Cek Cuaca Sederhana");
        setSize(400, 300);
        setLayout(new FlowLayout());
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        add(new JLabel("Pilih Kota:"));
        cbKota = new JComboBox<>(new String[]{"Jakarta", "Bandung", "Surabaya", "Yogyakarta"});
        add(cbKota);

        btnCek = new JButton("Cek Cuaca");
        add(btnCek);

        lblHasil = new JLabel("Belum ada data cuaca.");
        add(lblHasil);

        lblIcon = new JLabel();
        add(lblIcon);

        // --- Event Tombol ---
        btnCek.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String kota = cbKota.getSelectedItem().toString();
                tampilkanCuaca(kota);
            }
        });
    }

    // --- Method untuk Ambil Data dari API ---
    private String ambilDataCuaca(String kota) {
        try {
            String urlString = "https://api.openweathermap.org/data/2.5/weather?q=" 
                    + kota + "&appid=" + apiKey + "&units=metric";
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String inputLine;
            StringBuilder response = new StringBuilder();
            while ((inputLine = in.readLine()) != null) {
                response.append(inputLine);
            }
            in.close();
            return response.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // --- Method untuk Menampilkan Cuaca ---
    private void tampilkanCuaca(String kota) {
        String response = ambilDataCuaca(kota);
        if (response != null) {
            JSONObject obj = new JSONObject(response);
            double suhu = obj.getJSONObject("main").getDouble("temp");
            String kondisi = obj.getJSONArray("weather").getJSONObject(0).getString("main");

            lblHasil.setText("Suhu: " + suhu + "°C | Kondisi: " + kondisi);
            tampilkanGambarCuaca(kondisi);
        } else {
            lblHasil.setText("Gagal mengambil data cuaca!");
        }
    }

    // --- Method Ganti Gambar Berdasarkan Kondisi ---
    private void tampilkanGambarCuaca(String kondisi) {
        String path = "";
        if (kondisi.toLowerCase().contains("cloud")) {
            path = "☁️";
        } else if (kondisi.toLowerCase().contains("rain")) {
            path = "🌧️";
        } else if (kondisi.toLowerCase().contains("clear")) {
            path = "☀️";
        } else {
            path = "🌤️";
        }
        lblIcon.setText(path);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormCuaca().setVisible(true));
    }
}

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
