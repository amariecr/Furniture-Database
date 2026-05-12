package com.amarie.ui;

import com.amarie.dao.FurnitureDAO;
import com.amarie.model.Furniture;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class FurnitureAppFrame extends JFrame {

    private static final boolean DEBUG = true;   // turn off when you’re done testing

    private final FurnitureDAO dao = new FurnitureDAO();

    // Table
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Item Name", "Category", "Material", "Color", "Room Type", "Price", "Weight", "Assembled", "Stock", "Reorder"},
            0
    ) {
        // Prevent editing directly in the table (safer)
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);

    // Form fields
    private final JTextField txtId = new JTextField(); // read-only
    private final JTextField txtItemName = new JTextField();
    private final JComboBox<String> cmbCategory = new JComboBox<>(new String[]{
            "Seating","Table","Storage","Bed","Desk","Outdoor","Decor","Other"
    });
    private final JComboBox<String> cmbMaterial = new JComboBox<>(new String[]{
            "Wood","Metal","Plastic","Glass","Fabric","Leather","Mixed"
    });
    private final JTextField txtColor = new JTextField();
    private final JComboBox<String> cmbRoomType = new JComboBox<>(new String[]{
            "Living Room","Bedroom","Dining Room","Office","Outdoor","Bathroom","Other"
    });
    private final JTextField txtPrice = new JTextField();
    private final JTextField txtWeight = new JTextField();
    private final JCheckBox chkAssembled = new JCheckBox("Assembled");
    private final JTextField txtStock = new JTextField();
    private final JTextField txtReorder = new JTextField();

    // Buttons
    private final JButton btnAdd = new JButton("Add");
    private final JButton btnUpdate = new JButton("Update");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnClear = new JButton("Clear");
    private final JButton btnRefresh = new JButton("Refresh");

    // Used to reset field colors after highlighting errors
    private final Color defaultFieldBg = UIManager.getColor("TextField.background");
    private final Color errorBg = new Color(255, 220, 220);

    public FurnitureAppFrame() {
        super("Furniture Database App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 600);
        setLocationRelativeTo(null);

        txtId.setEditable(false);

        setLayout(new BorderLayout(10, 10));
        add(buildFormPanel(), BorderLayout.WEST);
        add(buildTablePanel(), BorderLayout.CENTER);

        wireEvents();
        setButtonsForSelection(false);
        loadTable();
    }

    private void debug(String msg) {
        if (DEBUG) System.out.println("[UI] " + msg);
    }

    private JPanel buildFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setPreferredSize(new Dimension(360, 600));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        int r = 0;

        addRow(panel, gbc, r++, "ID", txtId);
        addRow(panel, gbc, r++, "Item Name*", txtItemName);
        addRow(panel, gbc, r++, "Category", cmbCategory);
        addRow(panel, gbc, r++, "Material", cmbMaterial);
        addRow(panel, gbc, r++, "Color*", txtColor);
        addRow(panel, gbc, r++, "Room Type", cmbRoomType);
        addRow(panel, gbc, r++, "Price (e.g., 199.99)", txtPrice);
        addRow(panel, gbc, r++, "Weight (lbs, e.g., 55.0)", txtWeight);

        gbc.gridx = 0; gbc.gridy = r; gbc.gridwidth = 2;
        panel.add(chkAssembled, gbc);
        r++;

        addRow(panel, gbc, r++, "In Stock Qty", txtStock);
        addRow(panel, gbc, r++, "Reorder Level", txtReorder);

        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 8, 8));
        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);

        JPanel btnPanel2 = new JPanel(new GridLayout(1, 2, 8, 8));
        btnPanel2.add(btnClear);
        btnPanel2.add(btnRefresh);

        gbc.gridx = 0; gbc.gridy = r++; gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        gbc.gridx = 0; gbc.gridy = r; gbc.gridwidth = 2;
        panel.add(btnPanel2, gbc);

        return panel;
    }

    private JScrollPane buildTablePanel() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        return new JScrollPane(table);
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridwidth = 1;

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        panel.add(field, gbc);
    }

    private void wireEvents() {
        // Click row -> fill form
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int sel = table.getSelectedRow();
                boolean hasSelection = sel != -1;
                setButtonsForSelection(hasSelection);

                if (hasSelection) {
                    int row = sel;
                    txtId.setText(tableModel.getValueAt(row, 0).toString());
                    txtItemName.setText(tableModel.getValueAt(row, 1).toString());
                    cmbCategory.setSelectedItem(tableModel.getValueAt(row, 2).toString());
                    cmbMaterial.setSelectedItem(tableModel.getValueAt(row, 3).toString());
                    txtColor.setText(tableModel.getValueAt(row, 4).toString());
                    cmbRoomType.setSelectedItem(tableModel.getValueAt(row, 5).toString());
                    txtPrice.setText(tableModel.getValueAt(row, 6).toString());
                    txtWeight.setText(tableModel.getValueAt(row, 7).toString());
                    chkAssembled.setSelected(Boolean.parseBoolean(tableModel.getValueAt(row, 8).toString()));
                    txtStock.setText(tableModel.getValueAt(row, 9).toString());
                    txtReorder.setText(tableModel.getValueAt(row, 10).toString());
                }
            }
        });

        btnRefresh.addActionListener(e -> loadTable());

        btnClear.addActionListener(e -> {
            clearForm();
            setButtonsForSelection(false);
        });

        btnAdd.addActionListener(e -> {
            try {
                Furniture f = readFurnitureFromForm(false);
                debug("ADD submit: " + f);

                int newId = dao.addFurniture(f);
                loadTable();
                clearForm();

                JOptionPane.showMessageDialog(this,
                        "Added successfully! New ID: " + newId,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception ex) {
                showError(ex);
            }
        });

        btnUpdate.addActionListener(e -> {
            try {
                if (txtId.getText().isBlank()) {
                    throw new IllegalArgumentException("Select a row first to update.");
                }

                Furniture f = readFurnitureFromForm(true);
                debug("UPDATE submit: " + f);

                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Update ID " + f.getFurnitureId() + "?",
                        "Confirm Update",
                        JOptionPane.YES_NO_OPTION
                );
                if (confirm != JOptionPane.YES_OPTION) return;

                int rows = dao.updateFurniture(f);
                loadTable();

                JOptionPane.showMessageDialog(this,
                        "Updated rows: " + rows,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception ex) {
                showError(ex);
            }
        });

        btnDelete.addActionListener(e -> {
            try {
                if (txtId.getText().isBlank()) {
                    throw new IllegalArgumentException("Select a row first to delete.");
                }
                int id = Integer.parseInt(txtId.getText().trim());

                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        "Delete ID " + id + "?\nThis cannot be undone.",
                        "Confirm Delete",
                        JOptionPane.YES_NO_OPTION
                );
                if (confirm != JOptionPane.YES_OPTION) return;

                int rows = dao.deleteFurniture(id);
                loadTable();
                clearForm();
                setButtonsForSelection(false);

                JOptionPane.showMessageDialog(this,
                        "Deleted rows: " + rows,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);

            } catch (Exception ex) {
                showError(ex);
            }
        });
    }

    private void setButtonsForSelection(boolean selected) {
        btnUpdate.setEnabled(selected);
        btnDelete.setEnabled(selected);
    }

    // ---------- Input handling + validation ----------
    private Furniture readFurnitureFromForm(boolean requireId) {
        clearErrorHighlights();

        int id = 0;
        if (requireId) {
            if (txtId.getText().isBlank()) {
                highlightAndThrow(txtId, "Select a row first (ID is missing).");
            }
            id = parseIntStrict(txtId, "ID must be a number.");
        }

        String itemName = txtItemName.getText().trim();
        String category = (String) cmbCategory.getSelectedItem();
        String material = (String) cmbMaterial.getSelectedItem();
        String color = txtColor.getText().trim();
        String roomType = (String) cmbRoomType.getSelectedItem();

        if (itemName.isEmpty()) highlightAndThrow(txtItemName, "Item Name is required.");
        if (color.isEmpty()) highlightAndThrow(txtColor, "Color is required.");

        // Safer numeric parsing: allow blanks -> defaults
        BigDecimal price = parseBigDecimalOrDefault(txtPrice, BigDecimal.ZERO, "Price must be a number like 199.99");
        BigDecimal weight = parseBigDecimalOrDefault(txtWeight, BigDecimal.ZERO, "Weight must be a number like 55.0");
        int stock = parseIntOrDefault(txtStock, 0, "Stock must be a whole number like 10");
        int reorder = parseIntOrDefault(txtReorder, 5, "Reorder must be a whole number like 5");

        boolean assembled = chkAssembled.isSelected();

        Furniture f = new Furniture(itemName, category, material, color, roomType, price, weight, assembled, stock, reorder);
        if (requireId) f.setFurnitureId(id);

        // Use the model’s validation rules too (catches negatives, lengths, etc.)
        f.validateForSave(requireId);

        return f;
    }

    private void highlightAndThrow(JComponent comp, String message) {
        highlight(comp);
        throw new IllegalArgumentException(message);
    }

    private void highlight(JComponent comp) {
        if (comp instanceof JTextField tf) {
            tf.setBackground(errorBg);
            tf.requestFocusInWindow();
        }
    }

    private void clearErrorHighlights() {
        txtItemName.setBackground(defaultFieldBg);
        txtColor.setBackground(defaultFieldBg);
        txtPrice.setBackground(defaultFieldBg);
        txtWeight.setBackground(defaultFieldBg);
        txtStock.setBackground(defaultFieldBg);
        txtReorder.setBackground(defaultFieldBg);
        txtId.setBackground(defaultFieldBg);
    }

    private BigDecimal parseBigDecimalOrDefault(JTextField field, BigDecimal def, String errorMsg) {
        String s = field.getText().trim();
        if (s.isEmpty()) return def;
        // disallow currency symbols/commas
        s = s.replace("$", "").replace(",", "");
        try {
            return new BigDecimal(s);
        } catch (NumberFormatException nfe) {
            highlight(field);
            throw new IllegalArgumentException(errorMsg);
        }
    }

    private int parseIntOrDefault(JTextField field, int def, String errorMsg) {
        String s = field.getText().trim();
        if (s.isEmpty()) return def;
        s = s.replace(",", "");
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException nfe) {
            highlight(field);
            throw new IllegalArgumentException(errorMsg);
        }
    }

    private int parseIntStrict(JTextField field, String errorMsg) {
        String s = field.getText().trim();
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException nfe) {
            highlight(field);
            throw new IllegalArgumentException(errorMsg);
        }
    }

    // ---------- Table loading ----------
    private void loadTable() {
        try {
            tableModel.setRowCount(0);
            List<Furniture> list = dao.getAllFurniture();
            for (Furniture f : list) {
                tableModel.addRow(new Object[]{
                        f.getFurnitureId(),
                        f.getItemName(),
                        f.getCategory(),
                        f.getMaterial(),
                        f.getColor(),
                        f.getRoomType(),
                        f.getPrice(),
                        f.getWeightLbs(),
                        f.isAssembled(),
                        f.getInStockQty(),
                        f.getReorderLevel()
                });
            }
            debug("Table loaded. Rows=" + list.size());
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void clearForm() {
        clearErrorHighlights();

        txtId.setText("");
        txtItemName.setText("");
        cmbCategory.setSelectedIndex(0);
        cmbMaterial.setSelectedIndex(0);
        txtColor.setText("");
        cmbRoomType.setSelectedIndex(0);
        txtPrice.setText("0");
        txtWeight.setText("0");
        chkAssembled.setSelected(false);
        txtStock.setText("0");
        txtReorder.setText("5");
        table.clearSelection();
    }

    private void showError(Exception ex) {
    // Only print stack traces for non-validation errors
        if (DEBUG && !(ex instanceof IllegalArgumentException)) {
            ex.printStackTrace();
        }

        String msg = ex.getMessage();
        if (msg == null || msg.isBlank()) msg = "An unexpected error occurred.";

        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

}
