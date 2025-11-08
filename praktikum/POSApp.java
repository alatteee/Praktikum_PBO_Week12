package praktikum;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;

public class POSApp extends JFrame {

    private static final String GARIS = "====================================="; // untuk warning S1192
    private double totalHarga = 0;
    private int totalPoin = 0;

    public POSApp() {
        setTitle("POIN Off-Sales - Java Swing");
        setSize(1000, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        initUI();
        setVisible(true);
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        add(mainPanel, BorderLayout.CENTER);

        // ================= PANEL KIRI =================
        JPanel panelKiri = buatPanelKiri();
        JPanel panelKanan = buatPanelKanan();

        mainPanel.add(panelKiri);
        mainPanel.add(panelKanan);
    }

    // 🔹 Dipisahkan agar mengurangi cognitive complexity (S3776)
    private JPanel buatPanelKiri() {
        JPanel panelKiri = new JPanel(new BorderLayout(5, 5));
        panelKiri.setBorder(BorderFactory.createTitledBorder("Produk"));

        String[] kolomProduk = { "ID", "Nama Produk", "Harga (Rp)" };
        Object[][] dataProduk = {
                { "P001", "Air Mineral 600ml", 3000 },
                { "P002", "Kopi Sachet", 5000 },
                { "P003", "Roti isi", 8000 },
                { "P004", "Snack Keripik", 6000 },
                { "P005", "Minuman Botol", 12000 }
        };

        DefaultTableModel modelProduk = new DefaultTableModel(dataProduk, kolomProduk) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabelProduk = new JTable(modelProduk);
        JScrollPane scrollProduk = new JScrollPane(tabelProduk);

        JPanel bawahKiri = new JPanel();
        bawahKiri.setLayout(new BoxLayout(bawahKiri, BoxLayout.Y_AXIS));

        JLabel instruksiLabel = new JLabel("Pilih produk dari tabel di kiri");
        instruksiLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        instruksiLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JLabel selectedProductLabel = new JLabel("");
        selectedProductLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        selectedProductLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 5, 5));
        selectedProductLabel.setForeground(new Color(0, 70, 140));

        JPanel qtyPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        qtyPanel.add(new JLabel("Qty:"));
        JTextField qtyField = new JTextField("1", 5);
        qtyPanel.add(qtyField);
        JButton addButton = new JButton("Add to Cart");
        qtyPanel.add(addButton);

        bawahKiri.add(instruksiLabel);
        bawahKiri.add(selectedProductLabel);
        bawahKiri.add(qtyPanel);

        panelKiri.add(scrollProduk, BorderLayout.CENTER);
        panelKiri.add(bawahKiri, BorderLayout.SOUTH);

        addButton.addActionListener(e -> tambahKeKeranjang(tabelProduk, selectedProductLabel, qtyField));

        tabelProduk.getSelectionModel().addListSelectionListener((ListSelectionEvent e) -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = tabelProduk.getSelectedRow();
                if (selectedRow != -1) {
                    String id = tabelProduk.getValueAt(selectedRow, 0).toString();
                    String nama = tabelProduk.getValueAt(selectedRow, 1).toString();
                    String harga = tabelProduk.getValueAt(selectedRow, 2).toString();
                    selectedProductLabel.setText("Dipilih: " + id + " - " + nama + " (Rp" + harga + ")");
                }
            }
        });

        return panelKiri;
    }

    private JPanel buatPanelKanan() {
        JPanel panelKanan = new JPanel(new BorderLayout(5, 5));
        panelKanan.setBorder(BorderFactory.createTitledBorder("Keranjang"));

        String[] kolomKeranjang = { "ID", "Nama Produk", "Qty", "Harga", "Subtotal" };
        DefaultTableModel modelKeranjang = new DefaultTableModel(kolomKeranjang, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable tabelKeranjang = new JTable(modelKeranjang);
        JScrollPane scrollKeranjang = new JScrollPane(tabelKeranjang);
        panelKanan.add(scrollKeranjang, BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new BorderLayout(5, 5));
        JPanel totalPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(4, 10, 4, 10);

        JLabel totalLabel = new JLabel("Total: Rp0,00");
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JLabel pointsLabel = new JLabel("Points: 0");

        JButton checkoutBtn = new JButton("Checkout");
        JButton cetakBtn = new JButton("Cetak");
        JLabel strukLabel = new JLabel("Struk:");

        gbc.gridx = 0;
        gbc.gridy = 0;
        totalPanel.add(totalLabel, gbc);
        gbc.gridy++;
        totalPanel.add(pointsLabel, gbc);
        gbc.gridy++;
        totalPanel.add(checkoutBtn, gbc);
        gbc.gridy++;
        totalPanel.add(cetakBtn, gbc);
        gbc.gridy++;
        totalPanel.add(strukLabel, gbc);

        JTextArea strukArea = new JTextArea(8, 25);
        JScrollPane scrollStruk = new JScrollPane(strukArea);
        strukArea.setEditable(false);
        strukArea.setFont(new Font("Consolas", Font.PLAIN, 12));

        panelBawah.add(totalPanel, BorderLayout.NORTH);
        panelBawah.add(scrollStruk, BorderLayout.CENTER);
        panelKanan.add(panelBawah, BorderLayout.SOUTH);

        checkoutBtn.addActionListener(e -> prosesCheckout(modelKeranjang, strukArea, totalLabel, pointsLabel));
        cetakBtn.addActionListener(e -> cetakStruk(strukArea));

        return panelKanan;
    }

    // 🔹 Tambahan fungsi untuk mengurangi kompleksitas
    private void tambahKeKeranjang(JTable tabelProduk, JTextField qtyField) {

        DefaultTableModel modelKeranjang = (DefaultTableModel) ((JTable) ((JScrollPane) ((JPanel) ((JPanel) ((JPanel) getContentPane()
                .getComponent(0))
                .getComponent(1)).getComponent(0)).getComponent(0))
                .getViewport().getView()).getModel();

        int selectedRow = tabelProduk.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(null, "Pilih produk terlebih dahulu!");
            return;
        }

        try {
            int qty = Integer.parseInt(qtyField.getText());
            if (qty <= 0)
                throw new NumberFormatException();

            String id = tabelProduk.getValueAt(selectedRow, 0).toString();
            String nama = tabelProduk.getValueAt(selectedRow, 1).toString();
            double harga = Double.parseDouble(tabelProduk.getValueAt(selectedRow, 2).toString());
            double subtotal = harga * qty;

            modelKeranjang.addRow(new Object[] { id, nama, qty, harga, subtotal });
            totalHarga += subtotal;
            totalPoin = (int) (totalHarga / 1000);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, "Masukkan jumlah (Qty) yang valid!");
        }
    }

    private void prosesCheckout(DefaultTableModel modelKeranjang, JTextArea strukArea, JLabel totalLabel,
            JLabel pointsLabel) {
        if (modelKeranjang.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "Keranjang masih kosong!");
            return;
        }

        StringBuilder struk = new StringBuilder();
        struk.append(String.format("===== POIN OFF-SALES =====%n"));
        struk.append(String.format("Toko: Demo Toko%n"));
        struk.append(GARIS).append(System.lineSeparator());
        struk.append(String.format("%-5s %-15s %-4s %-10s%n", "ID", "Nama", "Qty", "Subtotal"));

        for (int i = 0; i < modelKeranjang.getRowCount(); i++) {
            String id = modelKeranjang.getValueAt(i, 0).toString();
            String nama = modelKeranjang.getValueAt(i, 1).toString();
            int qty = Integer.parseInt(modelKeranjang.getValueAt(i, 2).toString());
            double subtotal = Double.parseDouble(modelKeranjang.getValueAt(i, 4).toString());
            struk.append(String.format("%-5s %-15s %-4d Rp%,.0f%n", id, nama, qty, subtotal).replace(',', '.'));
        }

        struk.append(GARIS).append(System.lineSeparator());
        struk.append(String.format("TOTAL: Rp%,.0f%n", totalHarga).replace(',', '.'));
        struk.append(String.format("POINTS DIDAPAT: %d (1 point per Rp 1000)%n", totalPoin));
        struk.append(GARIS).append(System.lineSeparator());
        struk.append("Terima kasih! Silakan kunjungi kembali.").append(System.lineSeparator());

        strukArea.setText(struk.toString());
        totalLabel.setText(String.format("Total: Rp%,.0f", totalHarga).replace(',', '.'));
        pointsLabel.setText("Points: " + totalPoin);
    }

    private void cetakStruk(JTextArea strukArea) {
        if (strukArea.getText().isEmpty()) {
            JOptionPane.showMessageDialog(null, "Belum ada struk untuk dicetak!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(null, "Apakah Anda ingin mencetak struk ini?",
                "Konfirmasi Cetak", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                PrinterJob job = PrinterJob.getPrinterJob();
                job.setJobName("Struk Penjualan");
                job.setPrintable(strukArea.getPrintable(null, null));

                if (job.printDialog()) {
                    job.print();
                    JOptionPane.showMessageDialog(null, "Struk berhasil dicetak atau disimpan sebagai PDF!",
                            "Cetak Berhasil", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(null, "Gagal mencetak: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public static void main(String[] args) {
        new POSApp();
    }
}
