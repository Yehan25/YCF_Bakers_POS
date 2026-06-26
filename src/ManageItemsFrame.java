import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class ManageItemsFrame extends JFrame {
    private DefaultTableModel model;
    private JTable table;
    private JTextField nameField, priceField;
    private Dashboard parentDashboard;

    // UI Colors based on your images
    Color slateBlue = new Color(44, 62, 80);
    Color addGreen = new Color(46, 204, 113); 
    Color updateOrange = new Color(243, 156, 18); 
    Color deleteRed = new Color(192, 57, 43);   

    public ManageItemsFrame(Dashboard dashboard) {
        this.parentDashboard = dashboard;
        setTitle("Inventory Management - YCF Bakers");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // --- TOP PANEL (Inputs and Buttons) ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 30));
        topPanel.setBackground(new Color(236, 240, 241));
        topPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, slateBlue));

        nameField = new JTextField(15);
        priceField = new JTextField(8);
        
        topPanel.add(new JLabel("Item Name:"));
        topPanel.add(nameField);
        topPanel.add(new JLabel("Price ($):"));
        topPanel.add(priceField);

        // Buttons based on your UI design
        JButton addBtn = createStyledBtn("ADD ITEM", addGreen);
        JButton updateBtn = createStyledBtn("UPDATE PRICE", updateOrange);
        JButton deleteBtn = createStyledBtn("DELETE ITEM", deleteRed);

        topPanel.add(addBtn);
        topPanel.add(updateBtn);
        topPanel.add(deleteBtn);
        add(topPanel, BorderLayout.NORTH);

        // --- TABLE VIEW ---
        
        model = new DefaultTableModel(new String[]{"Item Name", "Price ($)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        table = new JTable(model);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Table Header Styling (Black Text for visibility)
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setForeground(Color.BLACK);

        // Mouse Listener
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int selectedRow = table.getSelectedRow();
                if (selectedRow != -1) {
                    nameField.setText(model.getValueAt(selectedRow, 0).toString());
                    priceField.setText(model.getValueAt(selectedRow, 1).toString());
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);

        // Button Action Listeners
        addBtn.addActionListener(e -> performAction("INSERT"));
        updateBtn.addActionListener(e -> performAction("UPDATE"));
        deleteBtn.addActionListener(e -> performAction("DELETE"));

        loadData(); 
        setLocationRelativeTo(null);
        setVisible(true);
    }

    
    private void loadData() {
        model.setRowCount(0);
        try (Connection conn = Database.connect()) {
            
            ResultSet rs = conn.createStatement().executeQuery("SELECT item_name, price FROM items ORDER BY item_name ASC");
            while (rs.next()) {
                model.addRow(new Object[]{rs.getString("item_name"), rs.getDouble("price")});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Data Loading Error: " + e.getMessage());
        }
    }

    private void performAction(String type) {
        String name = nameField.getText().trim();
        String priceText = priceField.getText().trim();

        if (name.isEmpty() || priceText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }

        try (Connection conn = Database.connect()) {
            double price = Double.parseDouble(priceText);

            if (type.equals("INSERT")) {
                PreparedStatement ps = conn.prepareStatement("INSERT INTO items (item_name, price) VALUES (?, ?)");
                ps.setString(1, name);
                ps.setDouble(2, price);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Item Added Successfully!");
            } else {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(this, "Select an item from the table first!");
                    return;
                }
                String oldName = model.getValueAt(selectedRow, 0).toString();

                if (type.equals("UPDATE")) {
                    PreparedStatement ps = conn.prepareStatement("UPDATE items SET item_name = ?, price = ? WHERE item_name = ?");
                    ps.setString(1, name);
                    ps.setDouble(2, price);
                    ps.setString(3, oldName);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Item Updated!");
                } else if (type.equals("DELETE")) {
                    int confirm = JOptionPane.showConfirmDialog(this, "Delete this item?", "Confirm", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        PreparedStatement ps = conn.prepareStatement("DELETE FROM items WHERE item_name = ?");
                        ps.setString(1, oldName);
                        ps.executeUpdate();
                    }
                }
            }
            
            clearFields();
            loadData();
            parentDashboard.refreshProducts(); 
            
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void clearFields() {
        nameField.setText("");
        priceField.setText("");
        table.clearSelection();
    }

    private JButton createStyledBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(160, 45));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}