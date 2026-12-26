package payroll;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.BorderFactory;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginDialog extends JDialog {

    /**
	 * loignDialog 
	 */
	private static final long serialVersionUID = 1L;
	private static final Color PRIMARY = new Color(37, 99, 235);
    private static final Color DARK    = new Color(15, 23, 42);
    private static final Color BORDER  = new Color(203, 213, 225);
    private static final Color BG      = new Color(241, 245, 249);

    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private boolean authenticated = false;
    private String loggedUser = "";

    public LoginDialog(Frame parent) {
        super(parent, "Login", true);
        setSize(420, 340);
        setLocationRelativeTo(parent);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        root.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("PAYROLL SYSTEM LOGIN", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(DARK);

        JLabel sub = new JLabel("សូមចូលដោយគណនី Admin", SwingConstants.CENTER);
        sub.setFont(new Font("Khmer OS System", Font.PLAIN, 12));
        sub.setForeground(Color.GRAY);

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setOpaque(false);
        header.add(title);
        header.add(sub);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 4, 8, 4);
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; gc.weightx = 0;
        form.add(makeLabel("ឈ្មោះអ្នកប្រើ៖"), gc);
        gc.gridx = 1; gc.weightx = 1;
        styleField(usernameField);
        form.add(usernameField, gc);

        gc.gridx = 0; gc.gridy = 1; gc.weightx = 0;
        form.add(makeLabel("លេខសម្ងាត់៖"), gc);
        gc.gridx = 1; gc.weightx = 1;
        styleField(passwordField);
        form.add(passwordField, gc);

        JButton loginBtn = new JButton("LOGIN");
        loginBtn.setBackground(PRIMARY);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        loginBtn.setFocusPainted(false);
        loginBtn.setBorder(new EmptyBorder(10, 20, 10, 20));
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginBtn.setOpaque(true);
        loginBtn.setBorderPainted(false);
        loginBtn.addActionListener(this::onLogin);

        JButton cancelBtn = new JButton("CANCEL");
        cancelBtn.setBackground(Color.GRAY);
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setBorder(new EmptyBorder(10, 20, 10, 20));
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelBtn.setOpaque(true);
        cancelBtn.setBorderPainted(false);
        cancelBtn.addActionListener(e -> {
            authenticated = false;
            dispose();
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnPanel.setOpaque(false);
        btnPanel.add(loginBtn);
        btnPanel.add(cancelBtn);

        getRootPane().setDefaultButton(loginBtn);
        passwordField.addActionListener(this::onLogin);

        root.add(header, BorderLayout.NORTH);
        root.add(form, BorderLayout.CENTER);
        root.add(btnPanel, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void onLogin(ActionEvent e) {
        attemptLogin();
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Khmer OS System", Font.BOLD, 12));
        l.setForeground(DARK);
        return l;
    }

    private void styleField(JTextField f) {
        f.setPreferredSize(new Dimension(200, 32));
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER),
                new EmptyBorder(4, 8, 4, 8)));
    }

    private void attemptLogin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "សូមបញ្ចូលឈ្មោះអ្នកប្រើ និងលេខសម្ងាត់",
                    "ព្រមាន", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (checkAdminLogin(user, pass)) {
                authenticated = true;
                loggedUser = user;
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "ឈ្មោះអ្នកប្រើ ឬលេខសម្ងាត់មិនត្រឹមត្រូវ!\n(តែ Admin ទេដែលអាចចូលបាន)",
                        "បរាជ័យ", JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
                passwordField.requestFocus();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "មិនអាចភ្ជាប់ Database បាន: " + ex.getMessage(),
                    "កំហុស", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean checkAdminLogin(String username, String password) throws SQLException {
        String sql = "SELECT role FROM users WHERE username = ? AND password = ? AND role = 'Admin'";
        try (Connection conn = DBConnection.getNewConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean isAuthenticated() { return authenticated; }
    public String getLoggedUser()   { return loggedUser; }
}