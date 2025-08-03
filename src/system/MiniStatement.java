package system;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;

public class MiniStatement extends JFrame implements ActionListener {
    JButton b1;
    JLabel l1;

    MiniStatement(String pin) {
        super("Mini Statement");
        getContentPane().setBackground(Color.WHITE);
        setSize(400, 600);
        setLocation(20, 20);
        setLayout(null);

        l1 = new JLabel();
        add(l1);

        JLabel l2 = new JLabel("Indian Bank");
        l2.setBounds(150, 20, 200, 20);
        add(l2);

        JLabel l3 = new JLabel();
        l3.setBounds(20, 80, 300, 20);
        add(l3);

        JLabel l4 = new JLabel();
        l4.setBounds(20, 400, 300, 20);
        add(l4);

        // Fetch Card Number
        try {
            Conn c = new Conn();
            ResultSet rs = c.s.executeQuery("SELECT * FROM login WHERE pin = '" + pin + "'");
            while (rs.next()) {
                l3.setText("Card Number:    " + rs.getString("card_number").substring(0, 4) + "XXXXXXXX"
                        + rs.getString("card_number").substring(12));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Fetch Last 10 Transactions
        try {
            int balance = 0;
            Conn c1 = new Conn();
            ResultSet rs = c1.s
                    .executeQuery("SELECT * FROM transactions WHERE pin = '" + pin + "' ORDER BY date DESC LIMIT 10");
            StringBuilder statementHtml = new StringBuilder("<html>");

            while (rs.next()) {
                statementHtml.append(rs.getString("date"))
                        .append("&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;")
                        .append(rs.getString("type"))
                        .append("&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;")
                        .append(rs.getString("amount"))
                        .append("<br><br>");

                if (rs.getString("type").equalsIgnoreCase("Deposit")) {
                    balance += rs.getInt("amount");
                } else {
                    balance -= rs.getInt("amount");
                }
            }

            statementHtml.append("</html>");
            l1.setText(statementHtml.toString());
            l4.setText("Your total Balance is Rs " + balance);
        } catch (Exception e) {
            e.printStackTrace();
        }

        b1 = new JButton("Exit");
        b1.setBounds(20, 500, 100, 25);
        add(b1);

        b1.addActionListener(this);
        l1.setBounds(20, 140, 400, 200);
    }

    public void actionPerformed(ActionEvent ae) {
        this.setVisible(false);
    }

    public static void main(String[] args) {
        new MiniStatement("1234").setVisible(true);
    }
}
