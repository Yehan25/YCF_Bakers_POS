import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.sql.Connection;
import java.sql.PreparedStatement;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

public class LoginFrame extends JFrame {
    
    private JTextField userField = new JTextField();
    private JPasswordField passField = new JPasswordField();
    private JButton loginBtn = new JButton("LOGIN");
    private JButton registerBtn = new JButton("CREATE ACCOUNT");
    private JLabel forgotLabel = new JLabel("Forgot Password?");

    public LoginFrame() {
        setUndecorated(true);
        setSize(400, 500);
        setShape(new RoundRectangle2D.Double(0, 0, 400, 500, 30, 30));
        
        JPanel panel = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Gradient Background
                GradientPaint gp = new GradientPaint(0, 0, new Color(20, 30, 48), 0, getHeight(), new Color(36, 59, 85));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
            }
        };
        panel.setLayout(null);
        setContentPane(panel);

        JLabel title = new JLabel("RS BAKERS", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        title.setBounds(0, 50, 400, 50);
        panel.add(title);

        // --- User Input Fields ---
        JLabel uLabel = new JLabel("Username:");
        uLabel.setForeground(Color.WHITE);
        uLabel.setBounds(50, 130, 100, 20);
        panel.add(uLabel);

        
        userField.setBounds(50, 155, 300, 35);
        userField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        userField.setBackground(Color.WHITE); 
        userField.setForeground(Color.BLACK); 
        userField.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        panel.add(userField);

        JLabel pLabel = new JLabel("Password:");
        pLabel.setForeground(Color.WHITE);
        pLabel.setBounds(50, 205, 100, 20);
        panel.add(pLabel);

        passField.setBounds(50, 230, 300, 35);
        passField.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        passField.setBackground(Color.WHITE);
        passField.setForeground(Color.BLACK);
        passField.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        panel.add(passField);

        // Buttons
        loginBtn.setBounds(50, 310, 300, 45);
        styleButton(loginBtn, new Color(39, 174, 96));
        panel.add(loginBtn);

        registerBtn.setBounds(50, 370, 300, 45);
        styleButton(registerBtn, new Color(41, 128, 185));
        panel.add(registerBtn);

        forgotLabel.setBounds(0, 430, 400, 30);
        forgotLabel.setForeground(new Color(200, 200, 200));
        forgotLabel.setHorizontalAlignment(SwingConstants.CENTER);
        forgotLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        panel.add(forgotLabel);

        // Close Button
        JButton exit = new JButton("X");
        exit.setBounds(350, 15, 40, 30);
        exit.setForeground(Color.WHITE);
        exit.setContentAreaFilled(false);
        exit.setBorderPainted(false);
        exit.setFocusPainted(false);
        exit.addActionListener(e -> System.exit(0));
        panel.add(exit);

        // Actions
        loginBtn.addActionListener(e -> handleLogin());
        registerBtn.addActionListener(e -> handleRegister());
        forgotLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { handleForgot(); }
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void styleButton(JButton b, Color bg) {
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void handleLogin() {
        String u = userField.getText();
        String p = new String(passField.getPassword());
        if(u.isEmpty() || p.isEmpty()){
            JOptionPane.showMessageDialog(this, "Fields cannot be empty!");
            return;
        }
        try (Connection c = Database.connect()) {
            PreparedStatement ps = c.prepareStatement("SELECT * FROM users WHERE username=? AND password=?");
            ps.setString(1, u); ps.setString(2, p);
            if (ps.executeQuery().next()) {
                new Dashboard(u); 
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Username or Password!", "Login Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) { 
            JOptionPane.showMessageDialog(this, "Database Connection Error!");
        }
    }

    private void handleRegister() {
        String u = JOptionPane.showInputDialog(this, "New Username:");
        String p = JOptionPane.showInputDialog(this, "New Password:");
        if (u != null && p != null && !u.isEmpty() && !p.isEmpty()) {
            try (Connection c = Database.connect()) {
                PreparedStatement ps = c.prepareStatement("INSERT INTO users(username, password) VALUES(?,?)");
                ps.setString(1, u); ps.setString(2, p);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "User Created Successfully!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Username already exists!"); }
        }
    }

    private void handleForgot() {
        String u = JOptionPane.showInputDialog(this, "Enter Username to Reset Password:");
        if (u != null && !u.isEmpty()) {
            String p = JOptionPane.showInputDialog(this, "Enter New Password:");
            if (p != null && !p.isEmpty()) {
                try (Connection c = Database.connect()) {
                    PreparedStatement ps = c.prepareStatement("UPDATE users SET password=? WHERE username=?");
                    ps.setString(1, p); ps.setString(2, u);
                    if (ps.executeUpdate() > 0) {
                        JOptionPane.showMessageDialog(this, "Password Updated Successfully!");
                    } else {
                        JOptionPane.showMessageDialog(this, "Username not found!");
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        }
    }

    public static void main(String[] args) { 
        // Modern Look and Feel setup (Optional but recommended)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {}
        new LoginFrame(); 
    }
}