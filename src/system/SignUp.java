
package system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class SignUp extends JFrame implements ActionListener {

    JButton back, submit;
    JTextField nameField, cardField;
    JPasswordField pinField;

    public SignUp() {
        setTitle("ATM - SIGN UP");
        setLayout(null);

        JLabel l1 = new JLabel("SIGN UP FORM");
        l1.setFont(new Font("Arial", Font.BOLD, 28));
        l1.setBounds(120, 30, 300, 40);
        add(l1);

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        nameLabel.setBounds(50, 100, 100, 30);
        add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(150, 100, 200, 30);
        add(nameField);

        JLabel cardLabel = new JLabel("Card No:");
        cardLabel.setFont(new Font("Arial", Font.BOLD, 16));
        cardLabel.setBounds(50, 150, 100, 30);
        add(cardLabel);

        cardField = new JTextField();
        cardField.setBounds(150, 150, 200, 30);
        add(cardField);

        JLabel pinLabel = new JLabel("PIN:");
        pinLabel.setFont(new Font("Arial", Font.BOLD, 16));
        pinLabel.setBounds(50, 200, 100, 30);
        add(pinLabel);

        pinField = new JPasswordField();
        pinField.setBounds(150, 200, 200, 30);
        add(pinField);

        submit = new JButton("Submit");
        submit.setBounds(80, 270, 100, 30);
        submit.addActionListener(this);
        add(submit);

        back = new JButton("Back");
        back.setBounds(200, 270, 100, 30);
        back.addActionListener(this);
        add(back);

        setSize(400, 400);
        setLocation(550, 250);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == back) {
            setVisible(false);
            new Login().setVisible(true);
        } else if (e.getSource() == submit) {
            String name = nameField.getText();
            String card = cardField.getText();
            String pin = new String(pinField.getPassword());

            JOptionPane.showMessageDialog(this,
                    "Registered Successfully!\nName: " + name + "\nCard: " + card + "\nPIN: " + pin);
            setVisible(false);
            new Login().setVisible(true);
        }
    }

    public static void main(String[] args) {
        new SignUp().setVisible(true);
    }
}
