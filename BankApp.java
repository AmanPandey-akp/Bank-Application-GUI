package bankApplication;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;

class LocalDB {
    static final String FILE = "bank_users.dat";
    static HashMap<String, User> users = new HashMap<>();

    static void load() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE))) {
            users = (HashMap<String, User>) ois.readObject();
        } catch (Exception e) {
            users.put("aman", new User("aman", "1234", 5000));
            save();
        }
    }

    static void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE))) {
            oos.writeObject(users);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

class User implements Serializable {
    String username;
    String password;
    double balance;

    User(String u, String p, double b) {
        username = u;
        password = p;
        balance = b;
    }
}

// ================= MAIN =================
public class BankApp {
    public static void main(String[] args) {
        LocalDB.load();
        new LoginFrame();
    }
}

// ================= LOGIN FRAME =================
class LoginFrame extends JFrame {
    JTextField user = new JTextField();
    JPasswordField pass = new JPasswordField();
    JTextField captchaField = new JTextField();
    JLabel captchaLabel = new JLabel();
    String captcha;

    LoginFrame() {
        setTitle("Bank Login");
        setSize(350, 280);
        setLayout(new GridLayout(5,2,5,5));
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JButton refresh = new JButton("Refresh");
        JButton login = new JButton("Login");

        generateCaptcha();

        add(new JLabel("Username")); add(user);
        add(new JLabel("Password")); add(pass);
        add(captchaLabel); add(refresh);
        add(new JLabel("Enter Captcha")); add(captchaField);
        add(new JLabel()); add(login);

        refresh.addActionListener(e -> generateCaptcha());
        login.addActionListener(e -> login());

        setLocationRelativeTo(null);
        setVisible(true);
    }

    void generateCaptcha() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        Random r = new Random();
        StringBuilder sb = new StringBuilder();
        for(int i=0;i<5;i++) sb.append(chars.charAt(r.nextInt(chars.length())));
        captcha = sb.toString();
        captchaLabel.setText("Captcha: " + captcha);
    }

    void login() {
        if(!captcha.equals(captchaField.getText())) {
            JOptionPane.showMessageDialog(this,"Wrong Captcha");
            generateCaptcha();
            return;
        }

        User u = LocalDB.users.get(user.getText());
        if(u!=null && u.password.equals(new String(pass.getPassword()))) {
            dispose();
            new BankFrame(u);
        } else {
            JOptionPane.showMessageDialog(this,"Invalid Login");
        }
    }
}

class BankFrame extends JFrame {
    User user;
    JLabel balanceLabel = new JLabel();

    BankFrame(User u) {
        user = u;
        setTitle("Welcome " + u.username);
        setSize(400,300);
        setLayout(new GridLayout(5,1,10,10));
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        updateBalance();

        JButton deposit = new JButton("Deposit");
        JButton withdraw = new JButton("Withdraw");
        JButton check = new JButton("Check Balance");
        JButton exit = new JButton("Exit");

        add(balanceLabel);
        add(deposit);
        add(withdraw);
        add(check);
        add(exit);

        deposit.addActionListener(e->deposit());
        withdraw.addActionListener(e->withdraw());
        check.addActionListener(e->updateBalance());
        exit.addActionListener(e->System.exit(0));

        setLocationRelativeTo(null);
        setVisible(true);
    }

    void updateBalance() {
        balanceLabel.setText("Balance: ₹" + user.balance);
    }

    void deposit() {
        String s = JOptionPane.showInputDialog(this,"Enter amount");
        if(s==null) return;
        double amt = Double.parseDouble(s);
        user.balance += amt;
        LocalDB.save();
        updateBalance();
    }

    void withdraw() {
        String s = JOptionPane.showInputDialog(this,"Enter amount");
        if(s==null) return;
        double amt = Double.parseDouble(s);
        if(amt>user.balance) {
            JOptionPane.showMessageDialog(this,"Insufficient Balance");
            return;
        }
        user.balance -= amt;
        LocalDB.save();
        updateBalance();
    }
}