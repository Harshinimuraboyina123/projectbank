package system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class Withdrawl extends JFrame implements ActionListener {

    private final String pin;
    private JTextField amountField;
    private JButton withdrawBtn, backBtn;

    public Withdrawl(String pin) {
        this.pin = pin;
        initUI();
    }

    /** Initialize UI */
    private void initUI() {
        setTitle("Cash Withdrawal");
        setLayout(null);

        JLabel bgLabel = buildBackgroundLabel();
        add(bgLabel);

        JLabel titleLabel = new JLabel("PLEASE ENTER YOUR AMOUNT");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("System", Font.BOLD, 16));
        titleLabel.setBounds(220, 400, 400, 35);
        bgLabel.add(titleLabel);

        amountField = new JTextField();
        amountField.setFont(new Font("Raleway", Font.BOLD, 22));
        amountField.setBounds(220, 450, 300, 30);
        bgLabel.add(amountField);

        withdrawBtn = makeButton("WITHDRAW", 355, 500);
        backBtn = makeButton("BACK", 355, 545);

        bgLabel.add(withdrawBtn);
        bgLabel.add(backBtn);

        setSize(960, 700);
        setLocation(500, 100);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    /** Button helper */
    private JButton makeButton(String text, int x, int y) {
        JButton b = new JButton(text);
        b.setFont(new Font("System", Font.BOLD, 14));
        b.setBounds(x, y, 150, 30);
        b.addActionListener(this);
        return b;
    }

    /** Build background label (always returns valid JLabel) */
    private JLabel buildBackgroundLabel() {
        java.net.URL imgURL = getClass().getResource("/icons/atm.jpg");
        JLabel lbl = new JLabel();
        if (imgURL != null) {
            ImageIcon raw = new ImageIcon(imgURL);
            Image scaled = raw.getImage().getScaledInstance(1000, 1180, Image.SCALE_SMOOTH);
            lbl.setIcon(new ImageIcon(scaled));
        } else {
            lbl.setOpaque(true);
            lbl.setBackground(Color.DARK_GRAY);
        }
        lbl.setBounds(0, 0, 960, 700);
        lbl.setLayout(null);
        return lbl;
    }

    /** Withdraw logic */
    private void withdrawAmount(double amount) {
        try {
            Conn conn = new Conn();
            conn.c.setAutoCommit(false);

            double currentBal = 0.0;
            String balSql = "SELECT SUM(balance) AS balance FROM bank WHERE pin = ?";
            try (PreparedStatement psBal = conn.c.prepareStatement(balSql)) {
                psBal.setString(1, pin);
                try (ResultSet rs = psBal.executeQuery()) {
                    if (rs.next()) {
                        currentBal = rs.getDouble("balance");
                    }
                }
            }

            if (amount > currentBal) {
                JOptionPane.showMessageDialog(null, "Insufficient Balance");
                conn.c.rollback();
                return;
            }

            String updSql = "UPDATE bank SET balance = balance - ? WHERE pin = ?";
            try (PreparedStatement psUpd = conn.c.prepareStatement(updSql)) {
                psUpd.setDouble(1, amount);
                psUpd.setString(2, pin);
                psUpd.executeUpdate();
            }

            String logSql = "INSERT INTO transactions (pin, mode, type, amount, date) VALUES (?, ?, ?, ?, NOW())";
            try (PreparedStatement psLog = conn.c.prepareStatement(logSql)) {
                psLog.setString(1, pin);
                psLog.setString(2, "ATM");
                psLog.setString(3, "Withdraw");
                psLog.setDouble(4, amount);
                psLog.executeUpdate();
            }

            conn.c.commit();
            JOptionPane.showMessageDialog(null, "Rs. " + amount + " withdrawn successfully.");
            setVisible(false);
            new Transactions(pin).setVisible(true);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == withdrawBtn) {
            try {
                double amount = Double.parseDouble(amountField.getText().trim());
                withdrawAmount(amount);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Enter a valid amount");
            }
        } else if (e.getSource() == backBtn) {
            setVisible(false);
            new Transactions(pin).setVisible(true);
        }
    }

    /** Test main */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Withdrawl("1234"));
    }
}
