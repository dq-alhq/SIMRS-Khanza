
package rekammedis;

import fungsi.WarnaTable;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class DlgPilihPemeriksaan extends JDialog {

    private final String noRawat;
    private final PemeriksaanDao dao = new PemeriksaanDao();

    private widget.Table table;
    private PemeriksaanTableModel tableModel;
    private PilihPemeriksaan selectedItem;

    private widget.Button BtnPilih;
    private widget.Button BtnKeluar;

    private final SimpleDateFormat tglFmt =
            new SimpleDateFormat("dd-MM-yyyy");

    public DlgPilihPemeriksaan(Window owner, String noRawat) {
        super(
            owner,
            "Riwayat Pemeriksaan - " + noRawat,
            Dialog.ModalityType.APPLICATION_MODAL
        );

        this.noRawat = noRawat;

        initComponents();
        setupListeners();
        loadData();

        pack();
        setMinimumSize(new Dimension(900, 450));
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        setLayout(new BorderLayout(8, 8));

        // Header informasi
        JLabel lblInfo = new JLabel(
                "No. Rawat: " + noRawat
        );

        lblInfo.setBorder(
                BorderFactory.createEmptyBorder(8, 8, 0, 8)
        );

        add(lblInfo, BorderLayout.NORTH);

        // Table
        tableModel = new PemeriksaanTableModel();

        table = new widget.Table();
        table.setModel(tableModel);
        table.setRowHeight(28);
        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );
        table.setAutoResizeMode(
                JTable.AUTO_RESIZE_OFF
        );

        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(1100, 380));

        add(scroll, BorderLayout.CENTER);

        // Tombol
        BtnKeluar = new widget.Button();

        BtnKeluar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/exit.png"))); // NOI18N
        BtnKeluar.setMnemonic('K');
        BtnKeluar.setText("Keluar");
        BtnKeluar.setToolTipText("Alt+K");
        BtnKeluar.setName("BtnKeluar"); // NOI18N
        BtnKeluar.setPreferredSize(new java.awt.Dimension(100, 30));

        BtnPilih = new widget.Button();
        
        BtnPilih.setIcon(new javax.swing.ImageIcon(getClass().getResource("/picture/category.png")));
        BtnPilih.setText("Pilih");
        BtnPilih.setName("BtnPilih"); // NOI18N
        BtnPilih.setPreferredSize(new java.awt.Dimension(100, 30));

        JPanel panelBtn = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        panelBtn.add(BtnPilih);
        panelBtn.add(BtnKeluar);

        add(panelBtn, BorderLayout.SOUTH);

        // Double click untuk memilih data
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2) {
                    pilihData();
                }
            }
        });
    }

    private void loadData() {
        try {
            List<PilihPemeriksaan> list =
                    dao.getByNoRawat(noRawat);

            tableModel.setData(list);

            if (list.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Tidak ada data pemeriksaan untuk no_rawat: "
                                + noRawat,
                        "Informasi",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (HeadlessException | SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal load data: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );

        }
    }

    public PilihPemeriksaan getSelectedItem() {
        return selectedItem;
    }

    // ============================================================
    // TABLE MODEL
    // ============================================================

    class PemeriksaanTableModel extends AbstractTableModel {

        private final String[] cols = {
            "Jenis",
            "Tanggal",
            "Jam",
            "Suhu",
            "Tensi",
            "Nadi",
            "Resp",
            "Tinggi",
            "Berat",
            "SpO2",
            "GCS",
            "Kesadaran",
            "Keluhan",
            "Pemeriksaan",
            "Alergi",
            "Lingkar Perut",
            "RTL",
            "Penilaian",
            "Instruksi",
            "Evaluasi",
            "Petugas"
        };

        private List<PilihPemeriksaan> data =
                new ArrayList<>();

        public void setData(List<PilihPemeriksaan> data) {
            this.data = data;
            fireTableDataChanged();
        }

        public PilihPemeriksaan getAt(int row) {
            return data.get(row);
        }

        @Override
        public int getRowCount() {
            return data.size();
        }

        @Override
        public int getColumnCount() {
            return cols.length;
        }

        @Override
        public String getColumnName(int col) {
            return cols[col];
        }

        @Override
        public Object getValueAt(int row, int col) {
            PilihPemeriksaan p = data.get(row);

            return switch (col) {
                case 0 -> p.getJenisPemeriksaan();
                case 1 -> p.getTglPerawatan() == null
                    ? ""
                    : tglFmt.format(p.getTglPerawatan());
                case 2 -> p.getJamRawat();
                case 3 -> p.getSuhuTubuh();
                case 4 -> p.getTensi();
                case 5 -> p.getNadi();
                case 6 -> p.getRespirasi();
                case 7 -> p.getTinggi();
                case 8 -> p.getBerat();
                case 9 -> p.getSpo2();
                case 10 -> p.getGcs();
                case 11 -> p.getKesadaran();
                case 12 -> p.getKeluhan();
                case 13 -> p.getPemeriksaan();
                case 14 -> p.getAlergi();
                case 15 -> p.getLingkarPerut();
                case 16 -> p.getRtl();
                case 17 -> p.getPenilaian();
                case 18 -> p.getInstruksi();
                case 19 -> p.getEvaluasi();
                case 20 -> p.getNip();
                default -> null;
            };
        }
    }

    // ============================================================
    // TABLE STYLE
    // ============================================================

    private void styleTable(JTable table) {

        table.setRowHeight(28);
        table.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );

        table.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(
                new Color(230, 230, 230)
        );

        table.setIntercellSpacing(
                new Dimension(0, 1)
        );

        table.setFillsViewportHeight(true);

        // Zebra striping
        table.setDefaultRenderer(
                Object.class,
                new WarnaTable()
        );

        // Header
        JTableHeader header = table.getTableHeader();

        header.setFont(
                header.getFont().deriveFont(Font.BOLD)
        );

        header.setBackground(
                new Color(245, 245, 245)
        );

        header.setForeground(
                new Color(60, 60, 60)
        );

        header.setPreferredSize(
                new Dimension(0, 34)
        );

        header.setReorderingAllowed(false);

        // Lebar kolom
        int[] widths = {
            75, 90, 60, 60, 70, 55, 55,
            60, 60, 55, 80, 110, 200,
            200, 100, 100, 200, 200,
            200, 200, 120
        };

        for (int i = 0;
                i < widths.length && i < table.getColumnCount();
                i++) {

            table.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(widths[i]);
        }
    }

    // ============================================================
    // LISTENERS
    // ============================================================

    private void setupListeners() {

        // Enter untuk memilih data
        table.getInputMap(
                JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT
        ).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0),
                "pilihData"
        );

        table.getActionMap().put(
                "pilihData",
                new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        pilihData();
                    }
                }
        );

        // Tombol
        BtnPilih.addActionListener(
                (ActionEvent evt) -> pilihData()
        );

        BtnKeluar.addActionListener(
                (ActionEvent evt) -> dispose()
        );

        // ESC untuk menutup dialog
        getRootPane().registerKeyboardAction(
                e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }

    // ============================================================
    // PILIH DATA
    // ============================================================

    private void pilihData() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih dulu datanya...!!",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        int row = table.convertRowIndexToModel(selectedRow);

        selectedItem = tableModel.getAt(row);

        dispose();
    }
}
