package system;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;

/**
 * Quick withdrawal screen with fixed-amount buttons.
 * Logs withdrawals to `transactions` table and updates balance in `bank`.
 */
public class FastCash extends JFrame implements ActionListener {

    private final String pin;
    private JButton rs100, rs500, rs1000, rs2000, rs5000, rs10000, backBtn;
    private JLabel title;
    private JLabel bgLabel;

    public FastCash(String pin) {
        this.pin = pin;
        initUI();
    }

    /* ---------------- UI ---------------- */
    private void initUI() {
        setLayout(null);
        setTitle("Fast Cash");

        bgLabel = buildBackgroundLabel();
        add(bgLabel);

        title = new JLabel("SELECT WITHDRAWAL AMOUNT");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("System", Font.BOLD, 16));
        title.setBounds(200, 300, 400, 35);
        bgLabel.add(title);

        rs100 = makeButton("Rs 100", 170, 380, "100");
        rs500 = makeButton("Rs 500", 390, 380, "500");
        rs1000 = makeButton("Rs 1000", 170, 425, "1000");
        rs2000 = makeButton("Rs 2000", 390, 425, "2000");
        rs5000 = makeButton("Rs 5000", 170, 470, "5000");
        rs10000 = makeButton("Rs 10000", 390, 470, "10000");
        backBtn = makeButton("BACK", 390, 515, "BACK");

        bgLabel.add(rs100);
        bgLabel.add(rs500);
        bgLabel.add(rs1000);
        bgLabel.add(rs2000);
        bgLabel.add(rs5000);
        bgLabel.add(rs10000);
        bgLabel.add(backBtn);

        setSize(960, 1080);
        setLocation(500, 0);
        setUndecorated(true);
        setVisible(true);
    }

    /** Helper to load and scale background ATM image safely */
    private JLabel buildBackgroundLabel() {
        java.net.URL imgURL = getClass().getResource("/icons/atm.jpg");
        System.out.println("Image URL = " + imgURL);

        JLabel lbl;
        if (imgURL != null) {
            ImageIcon raw = new ImageIcon(imgURL);
            Image scaled = raw.getImage().getScaledInstance(1000, 1180, Image.SCALE_SMOOTH);
            lbl = new JLabel(new ImageIcon(scaled));
        } else {
            System.err.println("ATM image NOT found! Using fallback color.");
            lbl = new JLabel();
            lbl.setOpaque(true);
            lbl.setBackground(Color.DARK_GRAY);
        }
        lbl.setBounds(0, 0, 960, 1080);
        lbl.setLayout(null);
        return lbl;
    }

    /** Build a styled button + attach action command */
    private JButton makeButton(String text, int x, int y, String cmd) {
        JButton b = new JButton(text);
        b.setBounds(x, y, 180, 35);
        b.setFont(new Font("System", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setActionCommand(cmd);
        b.addActionListener(this);
        return b;
    }

    /* ---------------- Actions ---------------- */
    @Override
    public void actionPerformed(ActionEvent e) {
        String cmd = e.getActionCommand();

        if ("BACK".equals(cmd)) {
            setVisible(false);
            new Transactions(pin).setVisible(true); // return to main menu
            return;
        }

        // All other commands are amounts as strings
        try {
            double amount = Double.parseDouble(cmd);
            withdrawAmount(amount);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid amount command: " + cmd);
        }
    }

    /**
     * Performs balance check, withdrawal, and transaction logging.
     * Uses legacy Conn helper (expects fields c:Connection).
     */
    private void withdrawAmount(double amount) {
        Conn conn = new Conn(); // your existing DB helper
        try {
            conn.c.setAutoCommit(false); // start transaction

            // 1. Check current balance
            double currentBal = 0.0;
            String balSql = "SELECT balance FROM bank WHERE pin = ?";
            try (PreparedStatement psBal = conn.c.prepareStatement(balSql)) {
                psBal.setString(1, pin);
                try (ResultSet rs = psBal.executeQuery()) {
                    if (rs.next()) {
                        currentBal = rs.getDouble("balance");
                    } else {
                        JOptionPane.showMessageDialog(this, "Account not found for this PIN.");
                        conn.c.rollback();
                        return;
                    }
                }
            }

            if (amount > currentBal) {
                JOptionPane.showMessageDialog(this, "Insufficient balance. Available: Rs. " + currentBal);
                conn.c.rollback();
                return;
            }

            // 2. Deduct balance
            String updSql = "UPDATE bank SET balance = balance - ? WHERE pin = ?";
            try (PreparedStatement psUpd = conn.c.prepareStatement(updSql)) {
                psUpd.setDouble(1, amount);
                psUpd.setString(2, pin);
                int rows = psUpd.executeUpdate();
                if (rows == 0) {
                    JOptionPane.showMessageDialog(this, "Withdrawal failed (no rows updated).");
                    conn.c.rollback();
                    return;
                }
            }

            // 3. Log transaction (mode=ATM, type=Withdraw)
            String logSql = "INSERT INTO transactions (pin, mode, type, amount) VALUES (?, ?, ?, ?)";
            try (PreparedStatement psLog = conn.c.prepareStatement(logSql)) {
                psLog.setString(1, pin);
                psLog.setString(2, "ATM");
                psLog.setString(3, "Withdraw");
                psLog.setDouble(4, amount);
                psLog.executeUpdate();
            }

            conn.c.commit();
            JOptionPane.showMessageDialog(this, "Rs. " + amount + " withdrawn successfully.");
            setVisible(false);
            new Transactions(pin).setVisible(true);

        } catch (Exception ex) {
            try {
                conn.c.rollback();
            } catch (Exception ignore) {
            }
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        } finally {
            try {
                conn.c.setAutoCommit(true);
            } catch (Exception ignore) {
            }
            try {
                conn.c.close();
            } catch (Exception ignore) {
            }
        }
    }

    public static void main(String[] args) {
        new FastCash("1234").setVisible(true);
    }
}
