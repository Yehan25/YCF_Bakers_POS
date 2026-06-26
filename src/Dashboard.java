import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.print.PrinterException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class Dashboard extends JFrame {
    DefaultTableModel model;
    JLabel totalLabel = new JLabel("Total: $0.00");
    JLabel dailyTotalSalesLabel = new JLabel("Daily Sales: $0.00");
    double total = 0;
    double dailyTotalAmount = 0;

    // Design Colors
    Color slateBlue = new Color(44, 62, 80);   
    Color logoutRed = new Color(192, 57, 43);  
    Color amberColor = new Color(255, 152, 0); 
    Color bgColor = new Color(242, 244, 244);

    public Dashboard(String username) {
        setTitle("RS Bakers POS - Dashboard");
        setSize(1300, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // --- SIDEBAR ---
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(260, 0));
        sidebar.setBackground(new Color(23, 32, 42)); 
        sidebar.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 30));

        JLabel userIcon = new JLabel("👤", SwingConstants.CENTER);
        userIcon.setFont(new Font("Segoe UI", Font.PLAIN, 70));
        userIcon.setForeground(Color.WHITE);
        sidebar.add(userIcon);

        JLabel userTxt = new JLabel(username.toUpperCase());
        userTxt.setForeground(Color.WHITE);
        userTxt.setFont(new Font("Segoe UI", Font.BOLD, 18));
        userTxt.setHorizontalAlignment(SwingConstants.CENTER);
        userTxt.setPreferredSize(new Dimension(260, 30));
        sidebar.add(userTxt);

        dailyTotalSalesLabel.setForeground(new Color(46, 204, 113)); 
        dailyTotalSalesLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        dailyTotalSalesLabel.setHorizontalAlignment(SwingConstants.CENTER);
        dailyTotalSalesLabel.setPreferredSize(new Dimension(260, 30));
        sidebar.add(dailyTotalSalesLabel);

        JButton invBtn = createSidebarBtn("Manage Inventory", slateBlue);
        invBtn.addActionListener(e -> new ManageItemsFrame(this));
        sidebar.add(invBtn);

        JButton logout = createSidebarBtn("Logout System", logoutRed);
        logout.addActionListener(e -> {
            new LoginFrame();
            this.dispose();
        });
        sidebar.add(logout);
        add(sidebar, BorderLayout.WEST);

        // --- PRODUCT GRID ---
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(bgColor);

        JPanel productGrid = new JPanel(new GridLayout(0, 4, 15, 15));
        productGrid.setBackground(bgColor);
        productGrid.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        
        loadProducts(productGrid);
        
        JScrollPane scrollPane = new JScrollPane(productGrid);
        scrollPane.setBorder(null);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // --- BILLING PANEL (Added Qty column) ---
        JPanel billPanel = new JPanel(new BorderLayout());
        billPanel.setPreferredSize(new Dimension(400, 0));
        billPanel.setBackground(Color.WHITE);
        billPanel.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(200, 200, 200)));

        model = new DefaultTableModel(new String[]{"Item Name", "Price", "Qty", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        JTable table = new JTable(model);
        table.setRowHeight(35);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));
        header.setBackground(new Color(236, 240, 241));
        header.setForeground(Color.BLACK);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row != -1) {
                        double subtotalToRemove = Double.parseDouble(model.getValueAt(row, 3).toString());
                        total -= subtotalToRemove;
                        model.removeRow(row);
                        totalLabel.setText("Total: $" + String.format("%.2f", total));
                    }
                }
            }
        });

        billPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel footerPanel = new JPanel(new BorderLayout(10, 10));
        footerPanel.setBackground(Color.WHITE);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        totalLabel.setForeground(slateBlue);
        totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        
        JButton orderBtn = new JButton("PLACE ORDER");
        orderBtn.setPreferredSize(new Dimension(0, 65));
        orderBtn.setBackground(amberColor); 
        orderBtn.setForeground(Color.WHITE); 
        orderBtn.setFont(new Font("Segoe UI", Font.BOLD, 22));
        orderBtn.setFocusPainted(false);
        orderBtn.setBorderPainted(false); 
        orderBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        orderBtn.addActionListener(e -> {
            if (model.getRowCount() > 0) {
                processOrder(username); // Changed to include cash logic
            } else {
                JOptionPane.showMessageDialog(this, "Please add items to the bill!");
            }
        });

        footerPanel.add(totalLabel, BorderLayout.NORTH);
        footerPanel.add(orderBtn, BorderLayout.SOUTH);
        billPanel.add(footerPanel, BorderLayout.SOUTH);

        add(billPanel, BorderLayout.EAST);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // --- NEW FUNCTION: Process Cash and Balance ---
    private void processOrder(String cashier) {
        String cashInput = JOptionPane.showInputDialog(this, "Total is $" + String.format("%.2f", total) + "\nEnter Cash Amount Received:", "Payment", JOptionPane.QUESTION_MESSAGE);
        
        if (cashInput != null && !cashInput.isEmpty()) {
            try {
                double cashReceived = Double.parseDouble(cashInput);
                if (cashReceived >= total) {
                    double balance = cashReceived - total;
                    showReceiptGUI(cashier, cashReceived, balance);
                } else {
                    JOptionPane.showMessageDialog(this, "Insufficient Cash Received!");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid Cash Amount!");
            }
        }
    }

    private void showReceiptGUI(String cashier, double cash, double balance) {
        JDialog receiptDialog = new JDialog(this, "Customer Receipt", true);
        receiptDialog.setSize(420, 700);
        receiptDialog.setLayout(new BorderLayout());

        JTextArea receiptArea = new JTextArea();
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        receiptArea.setEditable(false);
        receiptArea.setBackground(new Color(255, 255, 245)); 
        receiptArea.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
        StringBuilder billText = new StringBuilder();
        billText.append("      YCF BAKERS - OFFICIAL RECEIPT     \n");
        billText.append("========================================\n");
        billText.append("Date:    ").append(dtf.format(LocalDateTime.now())).append("\n");
        billText.append("Cashier: ").append(cashier.toUpperCase()).append("\n");
        billText.append("----------------------------------------\n");
        billText.append(String.format("%-18s %-5s %-7s %-8s\n", "Item", "Qty", "Price", "Total"));
        billText.append("----------------------------------------\n");

        for (int i = 0; i < model.getRowCount(); i++) {
            billText.append(String.format("%-18.18s %-5s %-7s %-8s\n", 
                model.getValueAt(i, 0), model.getValueAt(i, 2), model.getValueAt(i, 1), model.getValueAt(i, 3)));
        }

        billText.append("----------------------------------------\n");
        billText.append(String.format("%-25s %10.2f\n", "NET TOTAL:", total));
        billText.append(String.format("%-25s %10.2f\n", "CASH RECEIVED:", cash));
        billText.append(String.format("%-25s %10.2f\n", "BALANCE DUE:", balance));
        billText.append("========================================\n");
        billText.append("       THANK YOU! PLEASE COME AGAIN      \n");
        billText.append("========================================\n");

        receiptArea.setText(billText.toString());
        receiptDialog.add(new JScrollPane(receiptArea), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton printBtn = new JButton("PRINT BILL");
        printBtn.setPreferredSize(new Dimension(0, 50));
        printBtn.setBackground(new Color(39, 174, 96)); 
        printBtn.setForeground(Color.WHITE);
        printBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        printBtn.setFocusPainted(false);
        printBtn.setBorderPainted(false);

        JButton closeBtn = new JButton("CLOSE");
        closeBtn.setBackground(new Color(52, 73, 94)); 
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        closeBtn.setFocusPainted(false);
        closeBtn.setBorderPainted(false);

        printBtn.addActionListener(e -> {
            try {
                receiptArea.print();
                updateDailyTotal();
                receiptDialog.dispose();
                clearBill();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(receiptDialog, "Printing Failed: " + ex.getMessage());
            }
        });

        closeBtn.addActionListener(e -> {
            updateDailyTotal();
            receiptDialog.dispose();
            clearBill();
        });

        btnPanel.add(printBtn);
        btnPanel.add(closeBtn);
        receiptDialog.add(btnPanel, BorderLayout.SOUTH);

        receiptDialog.setLocationRelativeTo(this);
        receiptDialog.setVisible(true);
    }

    private void updateDailyTotal() {
        dailyTotalAmount += total;
        dailyTotalSalesLabel.setText("Daily Sales: $" + String.format("%.2f", dailyTotalAmount));
    }

    private void clearBill() {
        model.setRowCount(0);
        total = 0;
        totalLabel.setText("Total: $0.00");
    }

    private JButton createSidebarBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(220, 50));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void loadProducts(JPanel panel) {
        try (Connection conn = Database.connect()) {
            ResultSet rs = conn.createStatement().executeQuery("SELECT * FROM items");
            while (rs.next()) {
                String name = rs.getString("item_name");
                double price = rs.getDouble("price");

                JButton card = new JButton();
                card.setLayout(new BorderLayout());
                card.setBackground(slateBlue); 
                card.setBorderPainted(false);  
                card.setCursor(new Cursor(Cursor.HAND_CURSOR));
                card.setFocusPainted(false);

                JLabel nameLbl = new JLabel(name.toUpperCase(), SwingConstants.CENTER);
                nameLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                nameLbl.setForeground(Color.WHITE); 
                nameLbl.setBorder(BorderFactory.createEmptyBorder(12, 5, 0, 5));

                JLabel priceLbl = new JLabel("$" + String.format("%.2f", price), SwingConstants.CENTER);
                priceLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
                priceLbl.setForeground(new Color(46, 204, 113)); 
                priceLbl.setBorder(BorderFactory.createEmptyBorder(0, 5, 12, 5));

                card.add(nameLbl, BorderLayout.NORTH);
                card.add(priceLbl, BorderLayout.SOUTH);

                card.addActionListener(e -> {
                    // --- NEW FUNCTION: Qty Input on Click ---
                    String qtyInput = JOptionPane.showInputDialog(this, "Enter Quantity for " + name + ":", "1");
                    if (qtyInput != null && !qtyInput.isEmpty()) {
                        try {
                            int qty = Integer.parseInt(qtyInput);
                            double subtotal = price * qty;
                            model.addRow(new Object[]{name, String.format("%.2f", price), qty, String.format("%.2f", subtotal)});
                            total += subtotal;
                            totalLabel.setText("Total: $" + String.format("%.2f", total));
                        } catch (NumberFormatException ex) {
                            JOptionPane.showMessageDialog(this, "Invalid Quantity!");
                        }
                    }
                });

                panel.add(card);
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void refreshProducts() {
        Component[] components = getContentPane().getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel && ((JPanel) comp).getLayout() instanceof BorderLayout) {
                JPanel center = (JPanel) comp;
                for (Component subComp : center.getComponents()) {
                    if (subComp instanceof JScrollPane) {
                        JPanel grid = (JPanel) ((JScrollPane) subComp).getViewport().getView();
                        grid.removeAll();
                        loadProducts(grid);
                        grid.revalidate();
                        grid.repaint();
                    }
                }
            }
        }
    }
}