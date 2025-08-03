package system;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;
import java.util.Date;

public class Deposit extends JFrame implements ActionListener {
    private JTextField amountField;
    private JButton depositBtn, backBtn;
    private String pin;

    public Deposit(String pin) {
        this.pin = pin;

        // Background image
        ImageIcon i1 = new ImageIcon(ClassLoader.getSystemResource("icons/atm.jpg"));
        Image i2 = i1.getImage().getScaledInstance(1000, 1180, Image.SCALE_DEFAULT);
        JLabel bgLabel = new JLabel(new ImageIcon(i2));
        bgLabel.setBounds(0, 0, 960, 1080);
        add(bgLabel);

        JLabel l1 = new JLabel("ENTER AMOUNT YOU WANT TO DEPOSIT");
        l1.setForeground(Color.WHITE);
        l1.setFont(new Font("System", Font.BOLD, 16));
        l1.setBounds(190, 350, 400, 35);
        bgLabel.add(l1);

        amountField = new JTextField();
        amountField.setFont(new Font("Raleway", Font.BOLD, 25));
        amountField.setBounds(190, 400, 320, 30);
        bgLabel.add(amountField);

        depositBtn = new JButton("DEPOSIT");
        depositBtn.setBounds(390, 588, 150, 35);
        bgLabel.add(depositBtn);

        backBtn = new JButton("BACK");
        backBtn.setBounds(390, 633, 150, 35);
        bgLabel.add(backBtn);

        depositBtn.addActionListener(this);
        backBtn.addActionListener(this);

        setLayout(null);
        setSize(960, 1080);
        setLocation(500, 0);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent ae) {
        try {
            if (ae.getSource() == depositBtn) {
                String amtText = amountField.getText().trim();
                if (amtText.equals("") || !amtText.matches("\\d+")) {
                    JOptionPane.showMessageDialog(null, "Please enter a valid amount");
                    return;
                }

                double amount = Double.parseDouble(amtText);

                Conn conn = new Conn();
                String q1 = "UPDATE bank SET balance = balance + " + amount + " WHERE pin = '" + pin + "'";
                int rowsAffected = conn.s.executeUpdate(q1);

                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(null, "Rs. " + amount + " deposited successfully");
                    setVisible(false);
                    new Transactions(pin).setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(null, "Deposit failed! Invalid PIN.");
                }

            } else if (ae.getSource() == backBtn) {
                setVisible(false);
                new Transactions(pin).setVisible(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        new Deposit("1234").setVisible(true);
    }
}
