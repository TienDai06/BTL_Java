package app;

import Course.KhoaHoc;
import Course.KhoaHocOffline;
import Course.KhoaHocOnline;
import management.IManagement;
import management.Management;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainSwing extends JFrame {
    private static final String CARD_ONLINE = "ONLINE";
    private static final String CARD_OFFLINE = "OFFLINE";

    private static final Color BG_PAGE = new Color(245, 247, 250);
    private static final Color BORDER_COLOR = new Color(205, 213, 224);
    private static final Color TEXT_DARK = new Color(30, 41, 59);
    private static final Color BTN_PRIMARY = new Color(37, 99, 235);
    private static final Color BTN_SUCCESS = new Color(22, 163, 74);
    private static final Color BTN_DANGER = new Color(220, 38, 38);
    private static final Color BTN_NEUTRAL = new Color(235, 240, 246);

    private final IManagement management;
    private final NumberFormat numberFormat = NumberFormat.getNumberInstance(Locale.of("vi", "VN"));

    private JLabel lblSummary;
    private JRadioButton rbOnline;
    private JRadioButton rbOffline;
    private CardLayout cardLayout;
    private JPanel cardPanel;

    private JTextField txtMa;
    private JTextField txtTen;
    private JTextField txtTinChi;
    private JTextField txtHocPhi;
    private JTextField txtNenTang;
    private JTextField txtGiamGia;
    private JTextField txtPhongHoc;
    private JTextField txtPhuPhi;

    private JTextField txtSearch;
    private JComboBox<String> cboFilter;
    private DefaultTableModel tableModel;
    private JTable courseTable;
    private JTextArea txtLog;

    public MainSwing() {
        this(new Management());
    }

    public MainSwing(IManagement management) {
        this.management = management;
        numberFormat.setMaximumFractionDigits(0);
        initUI();
        refreshView();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new MainSwing().setVisible(true);
        });
    }

    private void initUI() {
        setTitle("Quản Lý Khóa Học");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 660);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(new EmptyBorder(10, 10, 10, 10));
        root.setBackground(BG_PAGE);
        setContentPane(root);

        root.add(buildTopBar(), BorderLayout.NORTH);
        root.add(buildCenter(), BorderLayout.CENTER);
        root.add(buildLogPanel(), BorderLayout.SOUTH);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                new EmptyBorder(8, 12, 8, 12)
        ));

        JLabel title = new JLabel("QUẢN LÝ KHÓA HỌC");
        title.setFont(new Font("SansSerif", Font.BOLD, 17));
        title.setForeground(TEXT_DARK);
        bar.add(title, BorderLayout.WEST);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);

        JButton btnNew = makeButton("Nhập mới DS", BTN_NEUTRAL, TEXT_DARK);
        btnNew.addActionListener(e -> onNewList());

        JButton btnSave = makeButton("Lưu file", BTN_PRIMARY, Color.WHITE);
        btnSave.addActionListener(e -> onSaveFile());

        JButton btnLoad = makeButton("Tải file", BTN_SUCCESS, Color.WHITE);
        btnLoad.addActionListener(e -> onLoadFile());

        buttons.add(btnNew);
        buttons.add(btnSave);
        buttons.add(btnLoad);
        bar.add(buttons, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(10, 0));
        center.setOpaque(false);
        center.add(buildFormPanel(), BorderLayout.WEST);
        center.add(buildTablePanel(), BorderLayout.CENTER);
        return center;
    }

    private JPanel buildFormPanel() {
        JPanel container = new JPanel(new BorderLayout());
        container.setPreferredSize(new Dimension(310, 0));
        container.setBackground(Color.WHITE);
        container.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BORDER_COLOR), "Thêm Khóa Học"),
                new EmptyBorder(6, 10, 10, 10)
        ));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 2, 4, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        rbOnline = new JRadioButton("Online", true);
        rbOffline = new JRadioButton("Offline");
        rbOnline.setOpaque(false);
        rbOffline.setOpaque(false);
        ButtonGroup bg = new ButtonGroup();
        bg.add(rbOnline);
        bg.add(rbOffline);

        JPanel typeBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        typeBox.setOpaque(false);
        typeBox.add(rbOnline);
        typeBox.add(rbOffline);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        form.add(typeBox, gbc);

        gbc.gridwidth = 1;
        txtMa = new JTextField();
        txtTen = new JTextField();
        txtTinChi = new JTextField("3");
        txtHocPhi = new JTextField("3000000");

        addRow(form, gbc, 1, "Mã KH:", txtMa);
        addRow(form, gbc, 2, "Tên KH:", txtTen);
        addRow(form, gbc, 3, "Số tín chỉ:", txtTinChi);
        addRow(form, gbc, 4, "Học phí gốc:", txtHocPhi);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setOpaque(false);

        JPanel pOnline = new JPanel(new GridBagLayout());
        pOnline.setOpaque(false);
        GridBagConstraints g1 = new GridBagConstraints();
        g1.insets = new Insets(4, 2, 4, 2);
        g1.fill = GridBagConstraints.HORIZONTAL;
        txtNenTang = new JTextField("Zoom");
        txtGiamGia = new JTextField("0.2");
        addRow(pOnline, g1, 0, "Nền tảng:", txtNenTang);
        addRow(pOnline, g1, 1, "Giảm giá (0..1):", txtGiamGia);

        JPanel pOffline = new JPanel(new GridBagLayout());
        pOffline.setOpaque(false);
        GridBagConstraints g2 = new GridBagConstraints();
        g2.insets = new Insets(4, 2, 4, 2);
        g2.fill = GridBagConstraints.HORIZONTAL;
        txtPhongHoc = new JTextField("A2-301");
        txtPhuPhi = new JTextField("500000");
        addRow(pOffline, g2, 0, "Phòng học:", txtPhongHoc);
        addRow(pOffline, g2, 1, "Phụ phí CSVC:", txtPhuPhi);

        cardPanel.add(pOnline, CARD_ONLINE);
        cardPanel.add(pOffline, CARD_OFFLINE);
        rbOnline.addActionListener(e -> cardLayout.show(cardPanel, CARD_ONLINE));
        rbOffline.addActionListener(e -> cardLayout.show(cardPanel, CARD_OFFLINE));

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        form.add(cardPanel, gbc);

        JButton btnAdd = makeButton("+ Thêm khóa học", BTN_PRIMARY, Color.WHITE);
        btnAdd.addActionListener(e -> onAddCourse());

        JPanel btnWrap = new JPanel(new GridLayout(1, 1));
        btnWrap.setOpaque(false);
        btnWrap.setBorder(new EmptyBorder(8, 0, 0, 0));
        btnWrap.add(btnAdd);

        gbc.gridy = 6;
        form.add(btnWrap, gbc);

        container.add(form, BorderLayout.NORTH);
        return container;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        JLabel lbl = new JLabel(label);
        lbl.setPreferredSize(new Dimension(95, 24));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        field.setPreferredSize(new Dimension(150, 26));
        panel.add(field, gbc);
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BORDER_COLOR), "Danh Sách Khóa Học"),
                new EmptyBorder(6, 10, 10, 10)
        ));

        // Filter + summary bar
        JPanel topRow = new JPanel(new BorderLayout(8, 0));
        topRow.setOpaque(false);

        JPanel leftFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        leftFilter.setOpaque(false);
        leftFilter.add(new JLabel("Tìm:"));
        txtSearch = new JTextField(15);
        txtSearch.setPreferredSize(new Dimension(160, 26));
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshTable(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshTable(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });
        leftFilter.add(txtSearch);

        cboFilter = new JComboBox<>(new String[]{"Tất cả", "Online", "Offline"});
        cboFilter.addActionListener(e -> refreshTable());
        leftFilter.add(cboFilter);

        lblSummary = new JLabel("Tổng: 0 khóa | Tổng học phí: 0 VNĐ");
        lblSummary.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblSummary.setForeground(TEXT_DARK);

        topRow.add(leftFilter, BorderLayout.WEST);
        topRow.add(lblSummary, BorderLayout.EAST);

        // Table
        String[] cols = {"Mã KH", "Tên khóa học", "Loại", "Tín chỉ", "Học phí gốc", "Chi tiết", "Giảm giá / Phụ phí", "Học phí"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        courseTable = new JTable(tableModel);
        courseTable.setRowHeight(25);
        courseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        courseTable.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer right = new DefaultTableCellRenderer();
        right.setHorizontalAlignment(JLabel.RIGHT);
        courseTable.getColumnModel().getColumn(3).setCellRenderer(right);
        courseTable.getColumnModel().getColumn(4).setCellRenderer(right);
        courseTable.getColumnModel().getColumn(6).setCellRenderer(right);
        courseTable.getColumnModel().getColumn(7).setCellRenderer(right);

        int[] widths = {65, 175, 65, 55, 105, 110, 105, 105};
        for (int i = 0; i < widths.length; i++) {
            courseTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // Bottom actions (high-contrast buttons)
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actions.setOpaque(false);

        JButton btnStart = makeButton("Bắt đầu học", BTN_SUCCESS, Color.WHITE);
        btnStart.addActionListener(e -> onStartCourse());

        JButton btnFee = makeButton("Xem học phí", BTN_NEUTRAL, TEXT_DARK);
        btnFee.addActionListener(e -> onViewFee());

        JButton btnDiscount = makeButton("Đổi giảm giá", BTN_NEUTRAL, TEXT_DARK);
        btnDiscount.addActionListener(e -> onUpdateDiscount());

        JButton btnRoom = makeButton("Đổi phòng học", BTN_NEUTRAL, TEXT_DARK);
        btnRoom.addActionListener(e -> onChangeRoom());

        JButton btnDelete = makeButton("Xóa", BTN_DANGER, Color.WHITE);
        btnDelete.addActionListener(e -> onDeleteCourse());

        actions.add(btnStart);
        actions.add(btnFee);
        actions.add(btnDiscount);
        actions.add(btnRoom);
        actions.add(btnDelete);

        panel.add(topRow, BorderLayout.NORTH);
        panel.add(new JScrollPane(courseTable), BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildLogPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BORDER_COLOR), "Nhật Ký Hoạt Động"),
                new EmptyBorder(4, 10, 8, 10)
        ));

        txtLog = new JTextArea(4, 80);
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtLog.setBackground(new Color(248, 250, 252));
        panel.add(new JScrollPane(txtLog), BorderLayout.CENTER);
        return panel;
    }

    /**
     * Uses BasicButtonUI so Windows Look&Feel does not paint over custom button colors and hide white text.
     * Also adds hover and press darkening feedback.
     */
    private JButton makeButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setUI(new BasicButtonUI());
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        Color baseBorder = bg.equals(BTN_NEUTRAL) ? BORDER_COLOR : darken(bg, 0.85f);
        Color hoverBg = bg.equals(BTN_NEUTRAL) ? new Color(206, 216, 229) : darken(bg, 0.80f);
        Color pressBg = bg.equals(BTN_NEUTRAL) ? new Color(185, 198, 214) : darken(bg, 0.68f);

        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(baseBorder),
                new EmptyBorder(6, 12, 6, 12)
        ));

        btn.addMouseListener(new MouseAdapter() {
            private boolean inside = false;

            @Override
            public void mouseEntered(MouseEvent e) {
                inside = true;
                btn.setBackground(hoverBg);
                btn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(darken(hoverBg, 0.78f)),
                        new EmptyBorder(6, 12, 6, 12)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                inside = false;
                btn.setBackground(bg);
                btn.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(baseBorder),
                        new EmptyBorder(6, 12, 6, 12)
                ));
            }

            @Override
            public void mousePressed(MouseEvent e) {
                btn.setBackground(pressBg);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                btn.setBackground(inside ? hoverBg : bg);
            }
        });
        return btn;
    }

    private Color darken(Color c, float factor) {
        return new Color(
                Math.max(0, Math.round(c.getRed() * factor)),
                Math.max(0, Math.round(c.getGreen() * factor)),
                Math.max(0, Math.round(c.getBlue() * factor))
        );
    }

    // --- Actions ---

    private void onAddCourse() {
        try {
            String ma = txtMa.getText().trim();
            String ten = txtTen.getText().trim();
            int tinChi = Integer.parseInt(txtTinChi.getText().trim());
            double hocPhi = Double.parseDouble(txtHocPhi.getText().trim());

            KhoaHoc kh = rbOnline.isSelected()
                    ? new KhoaHocOnline(ma, ten, tinChi, hocPhi, txtNenTang.getText().trim(), Double.parseDouble(txtGiamGia.getText().trim()))
                    : new KhoaHocOffline(ma, ten, tinChi, hocPhi, txtPhongHoc.getText().trim(), Double.parseDouble(txtPhuPhi.getText().trim()));

            management.themPhanTu(kh);
            refreshView();
            log("Đã thêm khóa học: " + kh.getMaKhoaHoc() + " - " + kh.getTenKhoaHoc());
            txtMa.setText("");
            txtTen.setText("");
            txtMa.requestFocusInWindow();
        } catch (NumberFormatException ex) {
            showError("Số tín chỉ, học phí, giảm giá hoặc phụ phí phải là số hợp lệ.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void onNewList() {
        JDialog dialog = new JDialog(this, "Nhập mới danh sách khóa học", true);
        dialog.setSize(680, 470);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));
        ((JPanel) dialog.getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        List<KhoaHoc> newList = new ArrayList<>();
        DefaultTableModel tempModel = new DefaultTableModel(
                new String[]{"Mã KH", "Tên khóa học", "Loại", "Tín chỉ", "Học phí"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        // Top manual entry form inside the dialog
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(BORDER_COLOR), "Nhập khóa học bằng tay"),
                new EmptyBorder(6, 8, 8, 8)
        ));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 4, 3, 4);
        g.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<String> cboType = new JComboBox<>(new String[]{"Online", "Offline"});
        JTextField fMa = new JTextField();
        JTextField fTen = new JTextField();
        JTextField fTC = new JTextField("3");
        JTextField fFee = new JTextField("3000000");
        JTextField fExtra1 = new JTextField("Zoom");
        JTextField fExtra2 = new JTextField("0.2");
        JLabel lblExtra1 = new JLabel("Nền tảng:");
        JLabel lblExtra2 = new JLabel("Giảm giá (0..1):");

        cboType.addActionListener(ev -> {
            boolean isOn = cboType.getSelectedIndex() == 0;
            lblExtra1.setText(isOn ? "Nền tảng:" : "Phòng học:");
            lblExtra2.setText(isOn ? "Giảm giá (0..1):" : "Phụ phí CSVC:");
            fExtra1.setText(isOn ? "Zoom" : "A2-301");
            fExtra2.setText(isOn ? "0.2" : "500000");
        });

        g.gridy = 0;
        g.gridx = 0; g.weightx = 0; inputPanel.add(new JLabel("Loại:"), g);
        g.gridx = 1; g.weightx = 0.35; inputPanel.add(cboType, g);
        g.gridx = 2; g.weightx = 0; inputPanel.add(new JLabel("Mã KH:"), g);
        g.gridx = 3; g.weightx = 0.65; inputPanel.add(fMa, g);

        g.gridy = 1;
        g.gridx = 0; g.weightx = 0; inputPanel.add(new JLabel("Tên KH:"), g);
        g.gridx = 1; g.weightx = 0.35; inputPanel.add(fTen, g);
        g.gridx = 2; g.weightx = 0; inputPanel.add(new JLabel("Số tín chỉ:"), g);
        g.gridx = 3; g.weightx = 0.65; inputPanel.add(fTC, g);

        g.gridy = 2;
        g.gridx = 0; g.weightx = 0; inputPanel.add(new JLabel("Học phí gốc:"), g);
        g.gridx = 1; g.weightx = 0.35; inputPanel.add(fFee, g);
        g.gridx = 2; g.weightx = 0; inputPanel.add(lblExtra1, g);
        g.gridx = 3; g.weightx = 0.65; inputPanel.add(fExtra1, g);

        g.gridy = 3;
        g.gridx = 0; g.weightx = 0; inputPanel.add(lblExtra2, g);
        g.gridx = 1; g.weightx = 0.35; inputPanel.add(fExtra2, g);

        JButton btnAddRow = makeButton("+ Thêm vào DS mới", BTN_PRIMARY, Color.WHITE);
        g.gridx = 2; g.gridwidth = 2; g.weightx = 0.65;
        inputPanel.add(btnAddRow, g);

        btnAddRow.addActionListener(ev -> {
            try {
                String ma = fMa.getText().trim();
                for (KhoaHoc existing : newList) {
                    if (existing.getMaKhoaHoc().equalsIgnoreCase(ma)) {
                        throw new IllegalArgumentException("Mã khóa học bị trùng trong DS mới: " + ma);
                    }
                }
                String ten = fTen.getText().trim();
                int tc = Integer.parseInt(fTC.getText().trim());
                double fee = Double.parseDouble(fFee.getText().trim());
                KhoaHoc kh = cboType.getSelectedIndex() == 0
                        ? new KhoaHocOnline(ma, ten, tc, fee, fExtra1.getText().trim(), Double.parseDouble(fExtra2.getText().trim()))
                        : new KhoaHocOffline(ma, ten, tc, fee, fExtra1.getText().trim(), Double.parseDouble(fExtra2.getText().trim()));
                newList.add(kh);
                tempModel.addRow(new Object[]{
                        kh.getMaKhoaHoc(), kh.getTenKhoaHoc(),
                        (kh instanceof KhoaHocOnline ? "Online" : "Offline"),
                        kh.getSoTinChi(), formatMoney(kh.tinhHocPhi())
                });
                fMa.setText("");
                fTen.setText("");
                fMa.requestFocusInWindow();
            } catch (NumberFormatException ex) {
                showError("Giá trị số không hợp lệ.");
            } catch (IllegalArgumentException ex) {
                showError(ex.getMessage());
            }
        });

        // Center preview table
        JTable tempTable = new JTable(tempModel);
        tempTable.setRowHeight(24);
        JScrollPane scroll = new JScrollPane(tempTable);

        // Bottom actions
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnSample = makeButton("Nạp 2 khóa mẫu", BTN_NEUTRAL, TEXT_DARK);
        JButton btnClearTemp = makeButton("Xóa DS mới", BTN_NEUTRAL, TEXT_DARK);
        JButton btnApply = makeButton("Áp dụng thay thế DS", BTN_SUCCESS, Color.WHITE);
        JButton btnCancel = makeButton("Hủy", BTN_NEUTRAL, TEXT_DARK);

        btnSample.addActionListener(ev -> {
            newList.clear();
            tempModel.setRowCount(0);
            KhoaHoc k1 = new KhoaHocOnline("KH01", "Lập trình Java cơ bản", 3, 3000000, "Zoom", 0.2);
            KhoaHoc k2 = new KhoaHocOffline("KH02", "Cấu trúc dữ liệu & Giải thuật", 4, 4000000, "A2-301", 500000);
            newList.add(k1);
            newList.add(k2);
            for (KhoaHoc k : newList) {
                tempModel.addRow(new Object[]{k.getMaKhoaHoc(), k.getTenKhoaHoc(),
                        (k instanceof KhoaHocOnline ? "Online" : "Offline"), k.getSoTinChi(), formatMoney(k.tinhHocPhi())});
            }
        });

        btnClearTemp.addActionListener(ev -> {
            newList.clear();
            tempModel.setRowCount(0);
        });

        btnApply.addActionListener(ev -> {
            clearAllCourses();
            for (KhoaHoc kh : newList) {
                management.themPhanTu(kh);
            }
            refreshView();
            log("Đã nhập mới danh sách gồm " + newList.size() + " khóa học.");
            dialog.dispose();
        });

        btnCancel.addActionListener(ev -> dialog.dispose());

        bottom.add(btnSample);
        bottom.add(btnClearTemp);
        bottom.add(btnApply);
        bottom.add(btnCancel);

        dialog.add(inputPanel, BorderLayout.NORTH);
        dialog.add(scroll, BorderLayout.CENTER);
        dialog.add(bottom, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void clearAllCourses() {
        List<String> codes = new ArrayList<>();
        for (KhoaHoc kh : management.getDanhSach()) {
            codes.add(kh.getMaKhoaHoc());
        }
        for (String code : codes) {
            management.xoaPhanTu(code);
        }
    }

    private void onStartCourse() {
        String ma = getSelectedOrAskCode("Nhập mã khóa học cần bắt đầu:");
        if (ma == null) return;
        try {
            String out = captureStdout(() -> management.batDauHoc(ma)).trim();
            log(out);
            JOptionPane.showMessageDialog(this, out, "Bắt đầu học", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void onViewFee() {
        String ma = getSelectedOrAskCode("Nhập mã khóa học cần xem học phí:");
        if (ma == null) return;
        try {
            String msg = "Học phí khóa " + ma + ": " + formatMoney(management.xemHocPhi(ma));
            log(msg);
            JOptionPane.showMessageDialog(this, msg, "Xem học phí", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void onUpdateDiscount() {
        String ma = getSelectedOrAskCode("Nhập mã khóa học Online cần đổi giảm giá:");
        if (ma == null) return;
        String input = JOptionPane.showInputDialog(this, "Nhập tỷ lệ giảm giá mới (0..1):");
        if (input == null) return;
        try {
            double tyLe = Double.parseDouble(input.trim());
            management.capNhatGiamGiaOnline(ma, tyLe);
            refreshView();
            log(String.format("Cập nhật giảm giá %s -> %.0f%% (Học phí: %s)", ma, tyLe * 100, formatMoney(management.xemHocPhi(ma))));
        } catch (NumberFormatException ex) {
            showError("Tỷ lệ giảm giá phải là số hợp lệ.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void onChangeRoom() {
        String ma = getSelectedOrAskCode("Nhập mã khóa học Offline cần đổi phòng:");
        if (ma == null) return;
        String phong = JOptionPane.showInputDialog(this, "Nhập phòng học mới:");
        if (phong == null) return;
        try {
            management.doiPhongHocOffline(ma, phong);
            refreshView();
            log("Đã đổi phòng học " + ma + " -> " + phong.trim());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void onDeleteCourse() {
        String ma = getSelectedOrAskCode("Nhập mã khóa học cần xóa:");
        if (ma == null) return;
        if (JOptionPane.showConfirmDialog(this, "Xóa khóa học " + ma + "?", "Xác nhận", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (management.xoaPhanTu(ma)) {
                refreshView();
                log("Đã xóa khóa học: " + ma);
            } else {
                showError("Không tìm thấy khóa học: " + ma);
            }
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void onSaveFile() {
        JFileChooser chooser = createChooser("Lưu danh sách khóa học");
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            String path = chooser.getSelectedFile().getAbsolutePath();
            management.save(path);
            log("Đã lưu " + management.getDanhSach().size() + " khóa học ra file: " + path);
        } catch (Exception ex) {
            showError("Lỗi lưu file: " + ex.getMessage());
        }
    }

    private void onLoadFile() {
        JFileChooser chooser = createChooser("Tải danh sách khóa học");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            String path = chooser.getSelectedFile().getAbsolutePath();
            management.load(path);
            refreshView();
            log("Đã tải " + management.getDanhSach().size() + " khóa học từ file: " + path);
        } catch (Exception ex) {
            showError("Lỗi tải file: " + ex.getMessage());
        }
    }

    // --- Helpers ---

    private JFileChooser createChooser(String title) {
        File dir = new File("data").exists() ? new File("data") : new File(".");
        JFileChooser chooser = new JFileChooser(dir);
        chooser.setDialogTitle(title);
        chooser.setSelectedFile(new File(dir, "khoahoc.txt"));
        chooser.addChoosableFileFilter(new FileNameExtensionFilter("Text (*.txt)", "txt"));
        chooser.addChoosableFileFilter(new FileNameExtensionFilter("Binary (*.dat)", "dat"));
        return chooser;
    }

    private String getSelectedOrAskCode(String prompt) {
        int row = courseTable.getSelectedRow();
        if (row >= 0) {
            return String.valueOf(tableModel.getValueAt(row, 0));
        }
        String input = JOptionPane.showInputDialog(this, prompt);
        return (input == null || input.trim().isEmpty()) ? null : input.trim();
    }

    private void refreshView() {
        lblSummary.setText("Tổng: " + management.getDanhSach().size()
                + " khóa | Tổng học phí: " + formatMoney(management.tinhTongHocPhi()));
        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        String q = txtSearch.getText().trim().toLowerCase();
        String filter = String.valueOf(cboFilter.getSelectedItem());

        for (KhoaHoc kh : management.getDanhSach()) {
            boolean isOn = kh instanceof KhoaHocOnline;
            boolean isOff = kh instanceof KhoaHocOffline;
            if ("Online".equals(filter) && !isOn) continue;
            if ("Offline".equals(filter) && !isOff) continue;

            if (!q.isEmpty()
                    && !kh.getMaKhoaHoc().toLowerCase().contains(q)
                    && !kh.getTenKhoaHoc().toLowerCase().contains(q)) {
                continue;
            }

            String loai = isOn ? "Online" : (isOff ? "Offline" : "Cơ bản");
            String chiTiet = isOn ? ((KhoaHocOnline) kh).getNenTangHoc()
                    : (isOff ? "Phòng " + ((KhoaHocOffline) kh).getPhongHoc() : "-");
            String phuTro = isOn ? String.format("Giảm %.0f%%", ((KhoaHocOnline) kh).getTyLeGiamGia() * 100)
                    : (isOff ? "+" + formatMoney(((KhoaHocOffline) kh).getPhuPhiCSVC()) : "-");

            tableModel.addRow(new Object[]{
                    kh.getMaKhoaHoc(), kh.getTenKhoaHoc(), loai, kh.getSoTinChi(),
                    formatMoney(kh.getHocPhi()), chiTiet, phuTro, formatMoney(kh.tinhHocPhi())
            });
        }
    }

    private String formatMoney(double amount) {
        return numberFormat.format(Math.round(amount)) + " VNĐ";
    }

    private void log(String msg) {
        txtLog.append(msg + "\n");
        txtLog.setCaretPosition(txtLog.getDocument().getLength());
    }

    private void showError(String msg) {
        log("LỖI: " + msg);
        JOptionPane.showMessageDialog(this, msg, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    private String captureStdout(Runnable task) {
        PrintStream oldOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8)) {
            System.setOut(ps);
            task.run();
        } finally {
            System.setOut(oldOut);
        }
        return baos.toString(StandardCharsets.UTF_8);
    }
}
