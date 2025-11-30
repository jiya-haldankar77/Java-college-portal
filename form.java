import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.io.*;
import java.sql.*;

// ================== STYLES ==================
class AppStyle {
    // Color Palette
    public static final Color PRIMARY = new Color(51, 122, 183);    // Blue
    public static final Color SECONDARY = new Color(92, 184, 92);   // Green
    public static final Color DANGER = new Color(217, 83, 79);      // Red
    public static final Color WARNING = new Color(240, 173, 78);    // Orange
    public static final Color LIGHT_BG = new Color(245, 245, 245);  // Light Gray
    public static final Color DARK_TEXT = new Color(51, 51, 51);    // Dark Gray
    
    // Fonts
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font NORMAL_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    
    // Button Styles
    public static JButton createPrimaryButton(String text) {
        return createButton(text, PRIMARY, Color.WHITE);
    }
    
    public static JButton createSecondaryButton(String text) {
        return createButton(text, SECONDARY, Color.WHITE);
    }
    
    private static JButton createButton(String text, Color bg, Color fg) {
        JButton button = new JButton(text);
        button.setFont(NORMAL_FONT);
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFocusPainted(false);
        button.setBorderPainted(true);
        button.setBorder(new LineBorder(bg.darker(), 1));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        
        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bg.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bg);
            }
        });
        return button;
    }
    
    // Panel Styles
    public static JPanel createPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(LIGHT_BG);
        return panel;
    }
    
    public static JPanel createBorderedPanel(String title) {
        JPanel panel = createPanel();
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(PRIMARY, 1),
            title,
            TitledBorder.LEFT,
            TitledBorder.TOP,
            HEADER_FONT,
            PRIMARY
        ));
        return panel;
    }
    
    // Label Styles
    public static JLabel createTitleLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(PRIMARY);
        return label;
    }
    
    // Text Field Styles
    public static JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(NORMAL_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(204, 204, 204)),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        return field;
    }
    
    // Password Field Styles
    public static JPasswordField createPasswordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        field.setFont(NORMAL_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(204, 204, 204)),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        return field;
    }
}

public class form {
    // Shared data for events and workshops
    public static ArrayList<String> upcomingEvents = new ArrayList<>();
    public static ArrayList<String> upcomingWorkshops = new ArrayList<>();
    private static final String DATA_FILE = "portal_data.ser";

    // Load data from file
    @SuppressWarnings("unchecked")
    private static void loadData() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            HashMap<String, ArrayList<String>> data = (HashMap<String, ArrayList<String>>) ois.readObject();
            upcomingEvents = data.getOrDefault("events", new ArrayList<>());
            upcomingWorkshops = data.getOrDefault("workshops", new ArrayList<>());
        } catch (FileNotFoundException e) {
            // First run - initialize with default data
            upcomingEvents.add("Hackathon");
            upcomingWorkshops.add("AI Workshop");
            saveData();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Save data to file
    public static void saveData() {
        HashMap<String, ArrayList<String>> data = new HashMap<>();
        data.put("events", upcomingEvents);
        data.put("workshops", upcomingWorkshops);
        
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(data);
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error saving data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        loadData();  // Load data when application starts
        // Start with the portal selection screen
        new PortalSelection();
    }
}

// ---------------- PORTAL SELECTION -------------------
class PortalSelection extends JFrame implements ActionListener {
    JButton studentBtn, adminBtn;

    PortalSelection() {
        setTitle("PCCE Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(AppStyle.LIGHT_BG);
        
        // Header Panel
        JPanel headerPanel = AppStyle.createPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));
        
        JLabel titleLabel = AppStyle.createTitleLabel("Welcome to PCCE Portal");
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subTitle = new JLabel("Please select your role to continue");
        subTitle.setFont(AppStyle.HEADER_FONT);
        subTitle.setForeground(AppStyle.DARK_TEXT);
        subTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        headerPanel.add(subTitle);
        
        // Button Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 100, 20, 100));
        
        studentBtn = AppStyle.createPrimaryButton("Student Portal");
        studentBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        studentBtn.setMaximumSize(new Dimension(200, 40));
        
        adminBtn = AppStyle.createPrimaryButton("Admin Portal");
        adminBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        adminBtn.setMaximumSize(new Dimension(200, 40));
        
        studentBtn.addActionListener(this);
        adminBtn.addActionListener(this);
        
        buttonPanel.add(studentBtn);
        buttonPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        buttonPanel.add(adminBtn);
        
        // Add panels to frame
        add(headerPanel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
        
        // Center the window
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == studentBtn) {
            new LoginForm(); // Open student login
        } else if (e.getSource() == adminBtn) {
            new AdminLoginForm(); // Open admin login
        }
        this.dispose(); // Close the selection window
    }
}

// ---------------- ADMIN LOGIN FORM -------------------
class AdminLoginForm extends JFrame implements ActionListener {
    JTextField adminIdField;
    JPasswordField passwordField;
    JButton submitButton, backButton, forgotPasswordButton;

    AdminLoginForm() {
        setTitle("Admin Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 350);
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(AppStyle.LIGHT_BG);
        
        // Header Panel
        JPanel headerPanel = AppStyle.createPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        
        JLabel titleLabel = AppStyle.createTitleLabel("Admin Login");
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        headerPanel.add(titleLabel);
        
        // Form Panel
        JPanel formPanel = AppStyle.createBorderedPanel("Enter your credentials");
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Admin ID
        JLabel idLabel = new JLabel("Admin ID:");
        idLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(idLabel, gbc);
        
        adminIdField = AppStyle.createTextField(20);
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(adminIdField, gbc);
        
        // Password
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(passLabel, gbc);
        
        passwordField = AppStyle.createPasswordField(20);
        gbc.gridx = 1; gbc.gridy = 1;
        formPanel.add(passwordField, gbc);
        
        // Buttons Panel
        backButton = new JButton("Back");
        backButton.setFont(AppStyle.NORMAL_FONT);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> {
            this.dispose();
            new PortalSelection();
        });

        submitButton = AppStyle.createPrimaryButton("Login");
        submitButton.addActionListener(this);

        forgotPasswordButton = new JButton("Forgot Password?");
        forgotPasswordButton.setFont(AppStyle.NORMAL_FONT);
        forgotPasswordButton.setForeground(AppStyle.PRIMARY);
        forgotPasswordButton.setContentAreaFilled(false);
        forgotPasswordButton.setBorderPainted(false);
        forgotPasswordButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotPasswordButton.addActionListener(this);

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setOpaque(false);
        leftPanel.add(forgotPasswordButton);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(backButton);
        rightPanel.add(submitButton);

        JPanel fullButtonPanel = new JPanel(new BorderLayout());
        fullButtonPanel.setOpaque(false);
        fullButtonPanel.add(leftPanel, BorderLayout.WEST);
        fullButtonPanel.add(rightPanel, BorderLayout.EAST);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(fullButtonPanel, gbc);
        
        // Add panels to frame with padding
        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        
        // Center the window
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == forgotPasswordButton) {
            handleForgotPassword();
            return;
        }

        String adminId = adminIdField.getText();
        String password = new String(passwordField.getPassword());

        if (adminId.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Admin ID and Password.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT * FROM admin WHERE admin_id = ? AND password = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, adminId);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Welcome, Admin!");
                new AdminPanel();
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Admin ID or Password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleForgotPassword() {
        String adminId = JOptionPane.showInputDialog(this, "Please enter your Admin ID:");
        if (adminId == null || adminId.trim().isEmpty()) {
            return; // User cancelled or entered nothing
        }
        adminId = adminId.trim();

        try (Connection conn = DatabaseUtil.getConnection()) {
            // Check if admin ID exists
            String checkSql = "SELECT admin_id FROM admin WHERE admin_id = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, adminId);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                String newPassword = JOptionPane.showInputDialog(this, "Enter your new password:");
                if (newPassword == null || newPassword.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Password cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Update the password
                String updateSql = "UPDATE admin SET password = ? WHERE admin_id = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setString(1, newPassword);
                updateStmt.setString(2, adminId);
                int rowsAffected = updateStmt.executeUpdate();

                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this, "Password has been updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update password.", "Error", JOptionPane.ERROR_MESSAGE);
                }

            } else {
                JOptionPane.showMessageDialog(this, "No account found with that Admin ID.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// ---------------- LOGIN FORM -------------------
class LoginForm extends JFrame implements ActionListener {
    JTextField nameField, emailField;
    JPasswordField passwordField;
    JButton submitButton, backButton, forgotPasswordButton, registerButton;

    LoginForm() {
        setTitle("Student Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 450);
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(AppStyle.LIGHT_BG);
        
        // Header Panel
        JPanel headerPanel = AppStyle.createPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        
        JLabel titleLabel = AppStyle.createTitleLabel("Student Login");
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subTitle = new JLabel("Enter your details to continue");
        subTitle.setFont(AppStyle.HEADER_FONT);
        subTitle.setForeground(AppStyle.DARK_TEXT);
        subTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        headerPanel.add(subTitle);
        
        // Form Panel
        JPanel formPanel = AppStyle.createBorderedPanel("Student Information");
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Name Field
        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(nameLabel, gbc);
        
        nameField = AppStyle.createTextField(20);
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(nameField, gbc);
        
        // Email Field
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(emailLabel, gbc);
        
        emailField = AppStyle.createTextField(20);
        gbc.gridx = 1; gbc.gridy = 1;
        formPanel.add(emailField, gbc);
        
        // Password Field
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(passLabel, gbc);
        
        passwordField = AppStyle.createPasswordField(20);
        gbc.gridx = 1; gbc.gridy = 2;
        formPanel.add(passwordField, gbc);
        
        // Buttons Panel
        backButton = new JButton("Back");
        backButton.setFont(AppStyle.NORMAL_FONT);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.addActionListener(e -> {
            this.dispose();
            new PortalSelection();
        });

        submitButton = AppStyle.createPrimaryButton("Login");
        submitButton.addActionListener(this);

        forgotPasswordButton = new JButton("Forgot Password?");
        forgotPasswordButton.setFont(AppStyle.NORMAL_FONT);
        forgotPasswordButton.setForeground(AppStyle.PRIMARY);
        forgotPasswordButton.setContentAreaFilled(false);
        forgotPasswordButton.setBorderPainted(false);
        forgotPasswordButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotPasswordButton.addActionListener(this);

        registerButton = new JButton("Register");
        registerButton.setFont(AppStyle.NORMAL_FONT);
        registerButton.addActionListener(this);

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setOpaque(false);
        leftPanel.add(forgotPasswordButton);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(registerButton);
        rightPanel.add(backButton);
        rightPanel.add(submitButton);

        JPanel fullButtonPanel = new JPanel(new BorderLayout());
        fullButtonPanel.setOpaque(false);
        fullButtonPanel.add(leftPanel, BorderLayout.WEST);
        fullButtonPanel.add(rightPanel, BorderLayout.EAST);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(fullButtonPanel, gbc);
        
        // Add panels to frame
        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        
        // Center the window
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == forgotPasswordButton) {
            handleForgotPassword();
            return;
        } else if (e.getSource() == registerButton) {
            new RegistrationForm();
            this.dispose();
            return;
        }
        
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Email and Password.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT * FROM student WHERE email = ? AND password = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String studentName = rs.getString("name");
                JOptionPane.showMessageDialog(this, "Welcome, " + studentName + "!");
                new MainMenu();
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Email or Password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleForgotPassword() {
        String email = JOptionPane.showInputDialog(this, "Please enter your email address:");
        if (email == null || email.trim().isEmpty()) {
            return; // User cancelled or entered nothing
        }
        email = email.trim();

        try (Connection conn = DatabaseUtil.getConnection()) {
            // Check if email exists
            String checkSql = "SELECT name FROM student WHERE email = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, email);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                String newPassword = JOptionPane.showInputDialog(this, "Enter your new password:");
                if (newPassword == null || newPassword.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Password cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Update the password
                String updateSql = "UPDATE student SET password = ? WHERE email = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setString(1, newPassword);
                updateStmt.setString(2, email);
                int rowsAffected = updateStmt.executeUpdate();

                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this, "Password has been updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update password.", "Error", JOptionPane.ERROR_MESSAGE);
                }

            } else {
                JOptionPane.showMessageDialog(this, "No account found with that email address.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// ---------------- MAIN MENU FORM -------------------
class MainMenu extends JFrame implements ActionListener {
    JButton eventsBtn, workshopsBtn, admissionsBtn, financeBtn, logoutBtn;
    JLabel welcomeLabel;

    public MainMenu() {
        setTitle("Student Portal - Main Menu");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 500);
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(AppStyle.LIGHT_BG);
        
        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)));
        
        welcomeLabel = new JLabel("Welcome to Student Portal");
        welcomeLabel.setFont(AppStyle.TITLE_FONT);
        welcomeLabel.setForeground(AppStyle.DARK_TEXT);
        
        logoutBtn = new JButton("Logout");
        logoutBtn.setFont(AppStyle.NORMAL_FONT);
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setForeground(AppStyle.DANGER);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this, 
                "Are you sure you want to logout?", 
                "Confirm Logout", 
                JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                this.dispose();
                new PortalSelection();
            }
        });
        
        headerPanel.add(welcomeLabel, BorderLayout.WEST);
        headerPanel.add(logoutBtn, BorderLayout.EAST);
        
        // Main Content Panel
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(AppStyle.LIGHT_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 40, 40));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        
        // Create and style menu buttons
        eventsBtn = createMenuButton("Events", "📅");
        workshopsBtn = createMenuButton("Workshops", "🎓");
        admissionsBtn = createMenuButton("Admissions", "🏛️");
        financeBtn = createMenuButton("Finance", "💰");
        
        // Add buttons to panel
        gbc.gridx = 0; gbc.gridy = 0;
        contentPanel.add(eventsBtn, gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        contentPanel.add(workshopsBtn, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        contentPanel.add(admissionsBtn, gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        contentPanel.add(financeBtn, gbc);
        
        // Add panels to frame
        add(headerPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);
        
        // Add action listeners
        eventsBtn.addActionListener(this);
        workshopsBtn.addActionListener(this);
        admissionsBtn.addActionListener(this);
        financeBtn.addActionListener(this);
        
        // Center the window
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    private JButton createMenuButton(String text, String icon) {
        JButton button = new JButton("<html><div style='text-align:center;'>" + 
                                   "<span style='font-size:24px;'>" + icon + "</span><br>" + 
                                   text + "</div>");
        button.setFont(AppStyle.HEADER_FONT);
        button.setBackground(Color.WHITE);
        button.setForeground(AppStyle.DARK_TEXT);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(30, 10, 30, 10)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(245, 245, 245));
                button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(AppStyle.PRIMARY),
                    BorderFactory.createEmptyBorder(30, 10, 30, 10)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(Color.WHITE);
                button.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(230, 230, 230)),
                    BorderFactory.createEmptyBorder(30, 10, 30, 10)
                ));
            }
        });
        
        return button;
    }

    private void stylePopupMenu(JPopupMenu menu) {
        menu.setBackground(Color.WHITE);
        menu.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(5, 0, 5, 0)
        ));
        
        // Apply styling to all menu items
        for (Component comp : menu.getComponents()) {
            if (comp instanceof JMenuItem) {
                JMenuItem item = (JMenuItem) comp;
                item.setFont(AppStyle.NORMAL_FONT);
                item.setBackground(Color.WHITE);
                item.setForeground(AppStyle.DARK_TEXT);
                item.setBorderPainted(false);
                item.setOpaque(true);
                
                // Add hover effect
                item.addMouseListener(new java.awt.event.MouseAdapter() {
                    public void mouseEntered(java.awt.event.MouseEvent evt) {
                        item.setBackground(new Color(240, 240, 240));
                    }
                    public void mouseExited(java.awt.event.MouseEvent evt) {
                        item.setBackground(Color.WHITE);
                    }
                });
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();

        if (source == eventsBtn) {
            JPopupMenu eventsMenu = new JPopupMenu();
            JMenu upcomingMenu = new JMenu("📅 Upcoming Events");
            
            if (form.upcomingEvents.isEmpty()) {
                JMenuItem noEvents = new JMenuItem("No events scheduled");
                noEvents.setEnabled(false);
                upcomingMenu.add(noEvents);
            } else {
                for (String eventName : form.upcomingEvents) {
                    JMenuItem eventItem = new JMenuItem("📌 " + eventName);
                    eventItem.addActionListener(ae -> new EventRegistrationForm());
                    upcomingMenu.add(eventItem);
                }
            }
            
            eventsMenu.add(upcomingMenu);
            stylePopupMenu(eventsMenu);
            eventsMenu.show(eventsBtn, 0, eventsBtn.getHeight());
            
        } else if (source == workshopsBtn) {
            JPopupMenu workshopsMenu = new JPopupMenu();
            JMenu upcomingWorkshops = new JMenu("🎓 Upcoming Workshops");
            
            if (form.upcomingWorkshops.isEmpty()) {
                JMenuItem noWorkshops = new JMenuItem("No workshops scheduled");
                noWorkshops.setEnabled(false);
                upcomingWorkshops.add(noWorkshops);
            } else {
                for (String workshopName : form.upcomingWorkshops) {
                    JMenuItem workshopItem = new JMenuItem("🔧 " + workshopName);
                    workshopItem.addActionListener(ae -> new WorkshopForm());
                    upcomingWorkshops.add(workshopItem);
                }
            }
            
            workshopsMenu.add(upcomingWorkshops);
            stylePopupMenu(workshopsMenu);
            workshopsMenu.show(workshopsBtn, 0, workshopsBtn.getHeight());
            
        } else if (source == admissionsBtn) {
            JPopupMenu admissionsMenu = new JPopupMenu();
            JMenu departmentsMenu = new JMenu("🏛️ Departments");
            
            // Department items
            JMenuItem compItem = new JMenuItem("💻 Computer Engineering");
            JMenuItem ecompItem = new JMenuItem("📱 Electronics & Communication");
            JMenuItem itItem = new JMenuItem("🌐 Information Technology");
            JMenuItem mechItem = new JMenuItem("⚙️ Mechanical Engineering");
            
            // Admission form item
            JMenuItem admissionFormItem = new JMenuItem("📝 Admission Form");
            
            ActionListener admissionListener = ae -> new AdmissionForm();
            compItem.addActionListener(admissionListener);
            ecompItem.addActionListener(admissionListener);
            itItem.addActionListener(admissionListener);
            mechItem.addActionListener(admissionListener);
            admissionFormItem.addActionListener(admissionListener);

            departmentsMenu.add(compItem);
            departmentsMenu.add(ecompItem);
            departmentsMenu.add(itItem);
            departmentsMenu.add(mechItem);
            
            admissionsMenu.add(departmentsMenu);
            admissionsMenu.addSeparator();
            admissionsMenu.add(admissionFormItem);
            
            stylePopupMenu(admissionsMenu);
            admissionsMenu.show(admissionsBtn, 0, admissionsBtn.getHeight());
            
        } else if (source == financeBtn) {
            new ExamFeesForm();
        }
    }
}

// ---------------- ADMIN PANEL -------------------
class AdminPanel extends JFrame implements ActionListener {
    JTextField eventField, workshopField;
    JButton addEventBtn, addWorkshopBtn, deleteEventBtn, deleteWorkshopBtn, viewDetailsBtn, logoutBtn;
    JTextArea eventsArea, workshopsArea;

    AdminPanel() {
        setTitle("Admin Panel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 600);
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(AppStyle.LIGHT_BG);

        JPanel headerPanel = AppStyle.createPanel();
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = AppStyle.createTitleLabel("Admin Panel");
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subTitle = new JLabel("Manage events and workshops");
        subTitle.setFont(AppStyle.HEADER_FONT);
        subTitle.setForeground(AppStyle.DARK_TEXT);
        subTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        titlePanel.add(titleLabel);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 8)));
        titlePanel.add(subTitle);

        logoutBtn = new JButton("Logout");
        logoutBtn.setFont(AppStyle.NORMAL_FONT);
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setForeground(AppStyle.DANGER);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this, 
                "Are you sure you want to logout?", 
                "Confirm Logout", 
                JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                this.dispose();
                new PortalSelection();
            }
        });

        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(logoutBtn, BorderLayout.EAST);

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        GridBagConstraints rootGbc = new GridBagConstraints();
        rootGbc.gridx = 0;
        rootGbc.weightx = 1.0;
        rootGbc.fill = GridBagConstraints.BOTH;
        rootGbc.insets = new Insets(0, 0, 15, 0);

        // --- View Details Button at Top ---
        viewDetailsBtn = new JButton("VIEW DETAILS");
        viewDetailsBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        viewDetailsBtn.setOpaque(true);
        viewDetailsBtn.setBackground(Color.WHITE); // White background
        viewDetailsBtn.setForeground(new Color(220, 53, 69)); // Red text
        viewDetailsBtn.setFocusPainted(false);
        viewDetailsBtn.setBorderPainted(false);
        viewDetailsBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewDetailsBtn.setPreferredSize(new Dimension(200, 50)); // Larger size
        viewDetailsBtn.setBorder(BorderFactory.createLineBorder(new Color(220, 53, 69), 3)); // Red border
        viewDetailsBtn.setContentAreaFilled(true); // Ensure content area is filled
        viewDetailsBtn.addActionListener(this);

        JPanel topButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        topButtonPanel.setOpaque(false);
        topButtonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0)); // Add padding
        topButtonPanel.add(viewDetailsBtn);

        rootGbc.gridy = 0;
        rootGbc.weighty = 0.05;
        contentPanel.add(topButtonPanel, rootGbc);

        // --- Event Panel ---
        JPanel eventPanel = AppStyle.createBorderedPanel("Manage Events");
        eventPanel.setLayout(new BorderLayout(10, 10));

        JPanel eventInputPanel = new JPanel(new GridBagLayout());
        eventInputPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel eventLabel = new JLabel("Event Name:");
        eventLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 0;
        eventInputPanel.add(eventLabel, gbc);

        eventField = AppStyle.createTextField(20);
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        eventInputPanel.add(eventField, gbc);

        addEventBtn = AppStyle.createPrimaryButton("Add Event");
        addEventBtn.addActionListener(this);
        gbc.gridx = 2; gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        eventInputPanel.add(addEventBtn, gbc);
        
        deleteEventBtn = new JButton("Delete Event");
        deleteEventBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        deleteEventBtn.setOpaque(true);
        deleteEventBtn.setBackground(new Color(220, 53, 69)); // Bright red
        deleteEventBtn.setForeground(Color.WHITE);
        deleteEventBtn.setFocusPainted(false);
        deleteEventBtn.setBorderPainted(false);
        deleteEventBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        deleteEventBtn.setContentAreaFilled(true);
        deleteEventBtn.addActionListener(this);
        gbc.gridx = 3; gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.fill = GridBagConstraints.NONE;
        eventInputPanel.add(deleteEventBtn, gbc);

        eventsArea = new JTextArea();
        eventsArea.setEditable(false);
        eventsArea.setFont(AppStyle.NORMAL_FONT);
        eventsArea.setLineWrap(true);
        eventsArea.setWrapStyleWord(true);
        JScrollPane eventsScroll = new JScrollPane(eventsArea);
        eventsScroll.setBorder(BorderFactory.createEmptyBorder());

        eventPanel.add(eventInputPanel, BorderLayout.NORTH);
        eventPanel.add(eventsScroll, BorderLayout.CENTER);

        rootGbc.gridy = 1;
        rootGbc.weighty = 0.45;
        contentPanel.add(eventPanel, rootGbc);

        // --- Workshop Panel ---
        JPanel workshopPanel = AppStyle.createBorderedPanel("Manage Workshops");
        workshopPanel.setLayout(new BorderLayout(10, 10));

        JPanel workshopInputPanel = new JPanel(new GridBagLayout());
        workshopInputPanel.setOpaque(false);
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(5, 5, 5, 5);
        gbc2.anchor = GridBagConstraints.WEST;

        JLabel workshopLabel = new JLabel("Workshop Name:");
        workshopLabel.setFont(AppStyle.NORMAL_FONT);
        gbc2.gridx = 0; gbc2.gridy = 0;
        workshopInputPanel.add(workshopLabel, gbc2);

        workshopField = AppStyle.createTextField(20);
        gbc2.gridx = 1; gbc2.gridy = 0;
        gbc2.weightx = 1.0;
        gbc2.fill = GridBagConstraints.HORIZONTAL;
        workshopInputPanel.add(workshopField, gbc2);

        addWorkshopBtn = AppStyle.createPrimaryButton("Add Workshop");
        addWorkshopBtn.addActionListener(this);
        gbc2.gridx = 2; gbc2.gridy = 0;
        gbc2.weightx = 0;
        gbc2.fill = GridBagConstraints.NONE;
        workshopInputPanel.add(addWorkshopBtn, gbc2);
        
        deleteWorkshopBtn = new JButton("Delete Workshop");
        deleteWorkshopBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        deleteWorkshopBtn.setOpaque(true);
        deleteWorkshopBtn.setBackground(new Color(220, 53, 69)); // Bright red
        deleteWorkshopBtn.setForeground(Color.WHITE);
        deleteWorkshopBtn.setFocusPainted(false);
        deleteWorkshopBtn.setBorderPainted(false);
        deleteWorkshopBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        deleteWorkshopBtn.setContentAreaFilled(true);
        deleteWorkshopBtn.addActionListener(this);
        gbc2.gridx = 3; gbc2.gridy = 0;
        gbc2.weightx = 0;
        gbc2.fill = GridBagConstraints.NONE;
        workshopInputPanel.add(deleteWorkshopBtn, gbc2);

        workshopsArea = new JTextArea();
        workshopsArea.setEditable(false);
        workshopsArea.setFont(AppStyle.NORMAL_FONT);
        workshopsArea.setLineWrap(true);
        workshopsArea.setWrapStyleWord(true);
        JScrollPane workshopsScroll = new JScrollPane(workshopsArea);
        workshopsScroll.setBorder(BorderFactory.createEmptyBorder());

        workshopPanel.add(workshopInputPanel, BorderLayout.NORTH);
        workshopPanel.add(workshopsScroll, BorderLayout.CENTER);

        rootGbc.gridy = 2;
        rootGbc.weighty = 0.45;
        contentPanel.add(workshopPanel, rootGbc);

        add(headerPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);

        updateLists();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void updateLists() {
        eventsArea.setText("");
        for (String event : form.upcomingEvents) {
            eventsArea.append(event + "\n");
        }
        workshopsArea.setText("");
        for (String workshop : form.upcomingWorkshops) {
            workshopsArea.append(workshop + "\n");
        }
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addEventBtn && !eventField.getText().isEmpty()) {
            form.upcomingEvents.add(eventField.getText());
            eventField.setText("");
            form.saveData();  // Save changes to file
            updateLists();
        } else if (e.getSource() == addWorkshopBtn && !workshopField.getText().isEmpty()) {
            form.upcomingWorkshops.add(workshopField.getText());
            workshopField.setText("");
            form.saveData();  // Save changes to file
            updateLists();
        } else if (e.getSource() == deleteEventBtn && !eventField.getText().isEmpty()) {
            // Delete from file storage
            form.upcomingEvents.remove(eventField.getText());
            eventField.setText("");
            form.saveData();  // Save changes to file
            updateLists();
            
            // Also delete from database
            try (Connection conn = DatabaseUtilStore.getConnection()) {
                String sql = "DELETE FROM event WHERE name = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, eventField.getText());
                int rowsDeleted = stmt.executeUpdate();
                if (rowsDeleted > 0) {
                    JOptionPane.showMessageDialog(this, "Event deleted successfully from database.", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (e.getSource() == deleteWorkshopBtn && !workshopField.getText().isEmpty()) {
            // Delete from file storage
            form.upcomingWorkshops.remove(workshopField.getText());
            workshopField.setText("");
            form.saveData();  // Save changes to file
            updateLists();
            
            // Also delete from database
            try (Connection conn = DatabaseUtilStore.getConnection()) {
                String sql = "DELETE FROM workshops WHERE workshop_topic = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, workshopField.getText());
                int rowsDeleted = stmt.executeUpdate();
                if (rowsDeleted > 0) {
                    JOptionPane.showMessageDialog(this, "Workshop deleted successfully from database.", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (e.getSource() == viewDetailsBtn) {
            new ViewDetailsPanel();
        }
    }
}

// ---------------- REGISTRATION FORM -------------------
class RegistrationForm extends JFrame implements ActionListener {
    JTextField nameField, emailField;
    JPasswordField passwordField;
    JButton registerButton, backButton;

    RegistrationForm() {
        setTitle("Student Registration");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 450);
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(AppStyle.LIGHT_BG);

        // Header Panel
        JPanel headerPanel = AppStyle.createPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

        JLabel titleLabel = AppStyle.createTitleLabel("New Student Registration");
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subTitle = new JLabel("Create your account");
        subTitle.setFont(AppStyle.HEADER_FONT);
        subTitle.setForeground(AppStyle.DARK_TEXT);
        subTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        headerPanel.add(subTitle);

        // Form Panel
        JPanel formPanel = AppStyle.createBorderedPanel("Enter Your Details");
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        // Name Field
        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(nameLabel, gbc);

        nameField = AppStyle.createTextField(20);
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(nameField, gbc);

        // Email Field
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(emailLabel, gbc);

        emailField = AppStyle.createTextField(20);
        gbc.gridx = 1; gbc.gridy = 1;
        formPanel.add(emailField, gbc);

        // Password Field
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(passLabel, gbc);

        passwordField = AppStyle.createPasswordField(20);
        gbc.gridx = 1; gbc.gridy = 2;
        formPanel.add(passwordField, gbc);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        backButton = new JButton("Back to Login");
        backButton.setFont(AppStyle.NORMAL_FONT);
        backButton.addActionListener(this);

        registerButton = AppStyle.createPrimaryButton("Register");
        registerButton.addActionListener(this);

        buttonPanel.add(backButton);
        buttonPanel.add(registerButton);

        gbc.gridx = 1; gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        formPanel.add(buttonPanel, gbc);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == backButton) {
            new LoginForm();
            this.dispose();
            return;
        }

        String name = nameField.getText();
        String email = emailField.getText();
        String password = new String(passwordField.getPassword());

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseUtil.getConnection()) {
            // Check for duplicate email
            String checkSql = "SELECT email FROM student WHERE email = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, email);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "An account with this email already exists.", "Registration Failed", JOptionPane.ERROR_MESSAGE);
            } else {
                // Insert new student
                String insertSql = "INSERT INTO student (name, email, password) VALUES (?, ?, ?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                insertStmt.setString(1, name);
                insertStmt.setString(2, email);
                insertStmt.setString(3, password);
                int rowsAffected = insertStmt.executeUpdate();

                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this, "Registration successful! You can now log in.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    new LoginForm();
                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Registration failed. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// ---------------- EVENT REGISTRATION FORM -------------------
class EventRegistrationForm extends JFrame implements ActionListener {
    JTextField name, dept, phone;
    JButton submit;

    EventRegistrationForm() {
        setTitle("Event Registration");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Close only this window
        setSize(450, 320);
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(AppStyle.LIGHT_BG);

        JPanel headerPanel = AppStyle.createPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

        JLabel titleLabel = AppStyle.createTitleLabel("Event Registration");
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subTitle = new JLabel("Enter your details to register");
        subTitle.setFont(AppStyle.HEADER_FONT);
        subTitle.setForeground(AppStyle.DARK_TEXT);
        subTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        headerPanel.add(subTitle);

        JPanel formPanel = AppStyle.createBorderedPanel("Participant Information");
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(nameLabel, gbc);

        name = AppStyle.createTextField(20);
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(name, gbc);

        JLabel deptLabel = new JLabel("Department:");
        deptLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(deptLabel, gbc);

        dept = AppStyle.createTextField(20);
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(dept, gbc);

        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(phoneLabel, gbc);

        phone = AppStyle.createTextField(20);
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(phone, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        submit = AppStyle.createPrimaryButton("Submit");
        submit.addActionListener(this);
        buttonPanel.add(submit);

        gbc.gridx = 1; gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(buttonPanel, gbc);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);

        setLocationRelativeTo(null); // Center the window
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (name.getText().trim().isEmpty() || dept.getText().trim().isEmpty() || phone.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Missing information", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseUtilStore.getConnection()) {
            String sql = "INSERT INTO event (name, department, phone) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name.getText().trim());
            stmt.setString(2, dept.getText().trim());
            stmt.setString(3, phone.getText().trim());
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(
                this,
                "Event Registered Successfully!\nName: " + name.getText().trim(),
                "Registration Complete",
                JOptionPane.INFORMATION_MESSAGE
            );
            this.dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// ---------------- WORKSHOP REGISTRATION FORM -------------------
class WorkshopForm extends JFrame implements ActionListener {
    JTextField name, topic, email;
    JButton submit;

    WorkshopForm() {
        setTitle("Workshop Registration");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(450, 320);
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(AppStyle.LIGHT_BG);

        JPanel headerPanel = AppStyle.createPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

        JLabel titleLabel = AppStyle.createTitleLabel("Workshop Registration");
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subTitle = new JLabel("Register for a workshop");
        subTitle.setFont(AppStyle.HEADER_FONT);
        subTitle.setForeground(AppStyle.DARK_TEXT);
        subTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        headerPanel.add(subTitle);

        JPanel formPanel = AppStyle.createBorderedPanel("Participant & Workshop Details");
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(nameLabel, gbc);

        name = AppStyle.createTextField(20);
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(name, gbc);

        JLabel topicLabel = new JLabel("Workshop Topic:");
        topicLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(topicLabel, gbc);

        topic = AppStyle.createTextField(20);
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(topic, gbc);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(emailLabel, gbc);

        email = AppStyle.createTextField(20);
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(email, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        submit = AppStyle.createPrimaryButton("Register");
        submit.addActionListener(this);
        buttonPanel.add(submit);

        gbc.gridx = 1; gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(buttonPanel, gbc);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);

        setLocationRelativeTo(null); // Center the window
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (name.getText().trim().isEmpty() || topic.getText().trim().isEmpty() || email.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Missing information", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseUtilStore.getConnection()) {
            String sql = "INSERT INTO workshops (name, workshop_topic, email) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name.getText().trim());
            stmt.setString(2, topic.getText().trim());
            stmt.setString(3, email.getText().trim());
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(
                this,
                "Workshop Registered!\nName: " + name.getText().trim(),
                "Registration Complete",
                JOptionPane.INFORMATION_MESSAGE
            );
            this.dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// ---------------- COLLEGE ADMISSION FORM -------------------
class AdmissionForm extends JFrame implements ActionListener {
    JTextField name, course, address;
    JButton apply;

    AdmissionForm() {
        setTitle("College Admission Form");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 340);
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(AppStyle.LIGHT_BG);

        JPanel headerPanel = AppStyle.createPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

        JLabel titleLabel = AppStyle.createTitleLabel("College Admission Form");
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subTitle = new JLabel("Enter applicant details");
        subTitle.setFont(AppStyle.HEADER_FONT);
        subTitle.setForeground(AppStyle.DARK_TEXT);
        subTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        headerPanel.add(subTitle);

        JPanel formPanel = AppStyle.createBorderedPanel("Applicant Information");
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(nameLabel, gbc);

        name = AppStyle.createTextField(20);
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(name, gbc);

        JLabel courseLabel = new JLabel("Course Applied:");
        courseLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(courseLabel, gbc);

        course = AppStyle.createTextField(20);
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(course, gbc);

        JLabel addressLabel = new JLabel("Address:");
        addressLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(addressLabel, gbc);

        address = AppStyle.createTextField(20);
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(address, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        apply = AppStyle.createPrimaryButton("Apply");
        apply.addActionListener(this);
        buttonPanel.add(apply);

        gbc.gridx = 1; gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(buttonPanel, gbc);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);

        setLocationRelativeTo(null); // Center the window
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (name.getText().trim().isEmpty() || course.getText().trim().isEmpty() || address.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Missing information", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseUtilStore.getConnection()) {
            String sql = "INSERT INTO admissions (full_name, course_applied, address) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name.getText().trim());
            stmt.setString(2, course.getText().trim());
            stmt.setString(3, address.getText().trim());
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(
                this,
                "Admission Form Submitted!\nApplicant: " + name.getText().trim(),
                "Application Submitted",
                JOptionPane.INFORMATION_MESSAGE
            );
            this.dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// ---------------- EXAM FEES PAYMENT FORM -------------------
class ExamFeesForm extends JFrame implements ActionListener {
    JTextField roll, sem, amount;
    JButton pay;

    ExamFeesForm() {
        setTitle("Exam Fees Form");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(450, 320);
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(AppStyle.LIGHT_BG);

        JPanel headerPanel = AppStyle.createPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

        JLabel titleLabel = AppStyle.createTitleLabel("Exam Fees Payment");
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subTitle = new JLabel("Enter payment details");
        subTitle.setFont(AppStyle.HEADER_FONT);
        subTitle.setForeground(AppStyle.DARK_TEXT);
        subTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        headerPanel.add(subTitle);

        JPanel formPanel = AppStyle.createBorderedPanel("Payment Details");
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel rollLabel = new JLabel("Roll Number:");
        rollLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(rollLabel, gbc);

        roll = AppStyle.createTextField(20);
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(roll, gbc);

        JLabel semLabel = new JLabel("Semester:");
        semLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(semLabel, gbc);

        sem = AppStyle.createTextField(20);
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(sem, gbc);

        JLabel amountLabel = new JLabel("Amount:");
        amountLabel.setFont(AppStyle.NORMAL_FONT);
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(amountLabel, gbc);

        amount = AppStyle.createTextField(20);
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(amount, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);

        pay = AppStyle.createPrimaryButton("Pay");
        pay.addActionListener(this);
        buttonPanel.add(pay);

        gbc.gridx = 1; gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(buttonPanel, gbc);

        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);

        setLocationRelativeTo(null); // Center the window
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        String rollText = roll.getText().trim();
        String semText = sem.getText().trim();
        String amountText = amount.getText().trim();

        if (rollText.isEmpty() || semText.isEmpty() || amountText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Missing information", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double value;
        try {
            value = Double.parseDouble(amountText);
            if (value <= 0) {
                JOptionPane.showMessageDialog(this, "Please enter a valid amount.", "Invalid amount", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Amount must be a number.", "Invalid amount", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try (Connection conn = DatabaseUtilStore.getConnection()) {
            String sql = "INSERT INTO finance (roll_number, semester, amount) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, rollText);
            stmt.setString(2, semText);
            stmt.setDouble(3, value);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(
                this,
                "Exam Fees Paid Successfully!\nRoll No: " + rollText + "\nAmount: " + value,
                "Payment Successful",
                JOptionPane.INFORMATION_MESSAGE
            );
            this.dispose();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

// ---------------- VIEW DETAILS PANEL -------------------
class ViewDetailsPanel extends JFrame {
    public ViewDetailsPanel() {
        setTitle("View Details");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 700);
        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(AppStyle.LIGHT_BG);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        headerPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)));

        JLabel titleLabel = AppStyle.createTitleLabel("Registration Details");
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        // Back Button
        JButton backButton = new JButton("← Back to Admin");
        backButton.setFont(new Font("SansSerif", Font.BOLD, 12));
        backButton.setOpaque(true); // Force opaque
        backButton.setBackground(new Color(220, 20, 60)); // Brighter red
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.setBorderPainted(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backButton.setPreferredSize(new Dimension(140, 35));
        backButton.setContentAreaFilled(true); // Ensure content area is filled
        backButton.addActionListener(e -> {
            this.dispose();
            new AdminPanel();
        });
        
        headerPanel.add(backButton, BorderLayout.EAST);

        // Main Content Panel
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(AppStyle.LIGHT_BG);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;

        // Event Summary Card
        gbc.gridx = 0; gbc.gridy = 0;
        contentPanel.add(createSummaryCard("Events Registered", "event", new String[]{"name", "department", "phone"}), gbc);

        // Workshop Summary Card
        gbc.gridx = 1; gbc.gridy = 0;
        contentPanel.add(createSummaryCard("Workshops Registered", "workshops", new String[]{"name", "workshop_topic", "email"}), gbc);

        // Admissions Summary Card
        gbc.gridx = 0; gbc.gridy = 1;
        contentPanel.add(createSummaryCard("Admission Applications", "admissions", new String[]{"full_name", "course_applied", "address"}), gbc);

        // Finance Summary Card
        gbc.gridx = 1; gbc.gridy = 1;
        contentPanel.add(createSummaryCard("Finance Records", "finance", new String[]{"roll_number", "semester", "amount"}), gbc);

        add(headerPanel, BorderLayout.NORTH);
        add(contentPanel, BorderLayout.CENTER);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel createSummaryCard(String title, String tableName, String[] columns) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            new EmptyBorder(15, 15, 15, 15)
        ));
        card.setPreferredSize(new Dimension(400, 280));

        // Title Panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(AppStyle.HEADER_FONT);
        titleLabel.setForeground(AppStyle.DARK_TEXT);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        // Delete All Button
        JButton deleteAllBtn = new JButton("Delete All");
        deleteAllBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
        deleteAllBtn.setOpaque(true);
        deleteAllBtn.setBackground(new Color(220, 53, 69)); // Red
        deleteAllBtn.setForeground(Color.WHITE);
        deleteAllBtn.setFocusPainted(false);
        deleteAllBtn.setBorderPainted(false);
        deleteAllBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        deleteAllBtn.setContentAreaFilled(true);
        deleteAllBtn.setPreferredSize(new Dimension(80, 25));
        deleteAllBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this, 
                "Are you sure you want to delete all records from " + title + "?", 
                "Confirm Delete", 
                JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection conn = DatabaseUtilStore.getConnection()) {
                    String sql = "DELETE FROM " + tableName;
                    PreparedStatement stmt = conn.prepareStatement(sql);
                    int rowsDeleted = stmt.executeUpdate();
                    JOptionPane.showMessageDialog(this, 
                        rowsDeleted + " records deleted successfully.", 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
                    // Refresh the card
                    card.getParent().remove(card);
                    card.getParent().add(createSummaryCard(title, tableName, columns));
                    card.getParent().revalidate();
                    card.getParent().repaint();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, 
                        "Database error: " + ex.getMessage(), 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        titlePanel.add(titleLabel, BorderLayout.WEST);
        titlePanel.add(deleteAllBtn, BorderLayout.EAST);

        // Data Panel with individual entries
        JPanel dataPanel = new JPanel();
        dataPanel.setLayout(new BoxLayout(dataPanel, BoxLayout.Y_AXIS));
        dataPanel.setBackground(new Color(248, 249, 250));
        
        JScrollPane scrollPane = new JScrollPane(dataPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setPreferredSize(new Dimension(350, 180));
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        // Fetch data from database
        try (Connection conn = DatabaseUtilStore.getConnection()) {
            String sql = "SELECT * FROM " + tableName;
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            int count = 0;
            while (rs.next()) {
                count++;
                
                // Create panel for each entry
                JPanel entryPanel = new JPanel(new BorderLayout());
                entryPanel.setBackground(Color.WHITE);
                entryPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
                    new EmptyBorder(10, 10, 10, 10)
                ));
                
                // Data text for this entry
                StringBuilder entryText = new StringBuilder();
                String idValue = rs.getString(columns[0]); // Get the identifier value
                for (String col : columns) {
                    String value = rs.getString(col);
                    entryText.append(col.substring(0, 1).toUpperCase())
                             .append(col.substring(1).replace("_", " "))
                             .append(": ")
                             .append(value)
                             .append("\n");
                }
                
                JTextArea entryArea = new JTextArea(entryText.toString().trim());
                entryArea.setEditable(false);
                entryArea.setFont(AppStyle.NORMAL_FONT);
                entryArea.setBackground(Color.WHITE);
                entryArea.setOpaque(false);
                
                // Delete button for this entry
                JButton deleteBtn = new JButton("Delete");
                deleteBtn.setFont(new Font("SansSerif", Font.BOLD, 10));
                deleteBtn.setOpaque(true);
                deleteBtn.setBackground(new Color(220, 53, 69));
                deleteBtn.setForeground(Color.WHITE);
                deleteBtn.setFocusPainted(false);
                deleteBtn.setBorderPainted(false);
                deleteBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                deleteBtn.setContentAreaFilled(true);
                deleteBtn.setPreferredSize(new Dimension(60, 25));
                deleteBtn.addActionListener(e -> {
                    int confirm = JOptionPane.showConfirmDialog(
                        this, 
                        "Delete this entry?", 
                        "Confirm Delete", 
                        JOptionPane.YES_NO_OPTION
                    );
                    if (confirm == JOptionPane.YES_OPTION) {
                        try (Connection conn2 = DatabaseUtilStore.getConnection()) {
                            String deleteSql = "DELETE FROM " + tableName + " WHERE " + columns[0] + " = ?";
                            PreparedStatement deleteStmt = conn2.prepareStatement(deleteSql);
                            deleteStmt.setString(1, idValue);
                            int rowsDeleted = deleteStmt.executeUpdate();
                            if (rowsDeleted > 0) {
                                JOptionPane.showMessageDialog(this, 
                                    "Entry deleted successfully.", 
                                    "Success", 
                                    JOptionPane.INFORMATION_MESSAGE);
                                // Refresh the card
                                card.getParent().remove(card);
                                card.getParent().add(createSummaryCard(title, tableName, columns));
                                card.getParent().revalidate();
                                card.getParent().repaint();
                            }
                        } catch (SQLException ex) {
                            ex.printStackTrace();
                            JOptionPane.showMessageDialog(this, 
                                "Database error: " + ex.getMessage(), 
                                "Error", 
                                JOptionPane.ERROR_MESSAGE);
                        }
                    }
                });
                
                entryPanel.add(entryArea, BorderLayout.CENTER);
                entryPanel.add(deleteBtn, BorderLayout.EAST);
                
                dataPanel.add(entryPanel);
            }
            
            if (count == 0) {
                JLabel noRecordsLabel = new JLabel("No records found.");
                noRecordsLabel.setFont(AppStyle.NORMAL_FONT);
                noRecordsLabel.setForeground(AppStyle.DARK_TEXT);
                noRecordsLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                dataPanel.add(noRecordsLabel);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JLabel errorLabel = new JLabel("Error loading data.");
            errorLabel.setFont(AppStyle.NORMAL_FONT);
            errorLabel.setForeground(Color.RED);
            errorLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            dataPanel.add(errorLabel);
        }

        card.add(titlePanel, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }
}
