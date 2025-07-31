package system;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Transactions extends JFrame implements ActionListener {

    private String pin;
    private JLabel bgLabel;
    private JButton depositBtn, withdrawBtn, fastCashBtn, miniStmtBtn, pinChangeBtn, balanceEnqBtn, exitBtn;

    public Transactions(String pin) {
        this.pin = pin;
        initUI();
    }

    private void initUI() {
        setTitle("Transaction Menu");
        setSize(960, 700);
        setLocation(250, 0);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        // Create background first
        bgLabel = buildBackgroundLabel();
        if (bgLabel == null) {
            System.out.println("bgLabel is null! Using fallback background.");
            bgLabel = new JLabel();
            bgLabel.setOpaque(true);
            bgLabel.setBackground(Color.DARK_GRAY);
            bgLabel.setBounds(0, 0, 960, 700);
            bgLabel.setLayout(null);
        }
        add(bgLabel);  // Always add bgLabel first

        // Add components to bgLabel, not to "this"
        JLabel title = new JLabel("Please Select Your Transaction");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("System", Font.BOLD, 20));
        title.setBounds(235, 290, 400, 35);
        bgLabel.add(title);

        depositBtn = new JButton("Deposit");
        depositBtn.setBounds(170, 406, 150, 30);
        depositBtn.addActionListener(this);
        bgLabel.add(depositBtn);

        withdrawBtn = new JButton("Cash Withdrawal");
        withdrawBtn.setBounds(355, 406, 150, 30);
        withdrawBtn.addActionListener(this);
        bgLabel.add(withdrawBtn);

        fastCashBtn = new JButton("Fast Cash");
        fastCashBtn.setBounds(170, 441, 150, 30);
        fastCashBtn.addActionListener(this);
        bgLabel.add(fastCashBtn);

        miniStmtBtn = new JButton("Mini Statement");
        miniStmtBtn.setBounds(355, 441, 150, 30);
        miniStmtBtn.addActionListener(this);
        bgLabel.add(miniStmtBtn);

        pinChangeBtn = new JButton("Pin Change");
        pinChangeBtn.setBounds(170, 476, 150, 30);
        pinChangeBtn.addActionListener(this);
        bgLabel.add(pinChangeBtn);

        balanceEnqBtn = new JButton("Balance Enquiry");
        balanceEnqBtn.setBounds(355, 476, 150, 30);
        balanceEnqBtn.addActionListener(this);
        bgLabel.add(balanceEnqBtn);

        exitBtn = new JButton("Exit");
        exitBtn.setBounds(355, 511, 150, 30);
        exitBtn.addActionListener(this);
        bgLabel.add(exitBtn);
    }

    private JLabel buildBackgroundLabel() {
        try {
            java.net.URL imageUrl = getClass().getResource("/icons/atm.jpg");
            if (imageUrl == null) {
                System.out.println("Image not found at /icons/atm.jpg");
                return null;
            }
            ImageIcon i1 = new ImageIcon(imageUrl);
            Image i2 = i1.getImage().getScaledInstance(960, 700, Image.SCALE_DEFAULT);
            ImageIcon i3 = new ImageIcon(i2);

            JLabel bg = new JLabel(i3);
            bg.setBounds(0, 0, 960, 700);
            bg.setLayout(null);
            System.out.println("Image URL = " + imageUrl);
            return bg;
        } catch (Exception e) {
            System.out.println("Error loading background image: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (ae.getSource() == depositBtn) {
            setVisible(false);
            new Deposit(pin).setVisible(true);
        } else if (ae.getSource() == withdrawBtn) {
            setVisible(false);
            new Withdrawl(pin).setVisible(true);
        } else if (ae.getSource() == fastCashBtn) {
            setVisible(false);
            new FastCash(pin).setVisible(true);
        } else if (ae.getSource() == miniStmtBtn) {
            new MiniStatement(pin).setVisible(true);
        } else if (ae.getSource() == pinChangeBtn) {
            setVisible(false);
            new Pin(pin).setVisible(true);
        } else if (ae.getSource() == balanceEnqBtn) {
            setVisible(false);
            new BalanceEnquiry(pin).setVisible(true);
        } else if (ae.getSource() == exitBtn) {
            System.exit(0);
        }
    }

    public static void main(String[] args) {
        new Transactions("").setVisible(true);
    }
}
