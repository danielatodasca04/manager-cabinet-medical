package proiectp3;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginApp {
    private static JFrame frame;
    private static String loggedInUsername;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LoginApp::showInitialScreen);
    }

    private static void showInitialScreen() {
        frame = new JFrame("Welcome");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        frame.setSize((int) (screenSize.width * 0.8), (int) (screenSize.height * 0.8));
        frame.setLocationRelativeTo(null);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel welcomeLabel = new JLabel("Selectați rolul:", SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 24));
        buttonPanel.add(welcomeLabel, gbc);

        gbc.gridy = 1;
        JButton medicButton = new JButton("Medic");
        medicButton.setPreferredSize(new Dimension(150, 40));
        JButton pacientButton = new JButton("Pacient");
        pacientButton.setPreferredSize(new Dimension(150, 40));

        buttonPanel.add(medicButton, gbc);

        gbc.gridy = 2;
        buttonPanel.add(pacientButton, gbc);

        frame.add(buttonPanel);

        medicButton.addActionListener(e -> showMedicOptions());
        pacientButton.addActionListener(e -> showLoginScreen("Pacient"));

        frame.setVisible(true);
    }

    private static void showMedicOptions() {
        frame.getContentPane().removeAll();
        frame.setLayout(new BorderLayout());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel medicLabel = new JLabel("Opțiuni pentru Medic:", SwingConstants.CENTER);
        medicLabel.setFont(new Font("Arial", Font.BOLD, 24));
        buttonPanel.add(medicLabel, gbc);

        gbc.gridy = 1;
        JButton loginButton = new JButton("Login");
        loginButton.setPreferredSize(new Dimension(150, 40));
        JButton signupButton = new JButton("Signup");
        signupButton.setPreferredSize(new Dimension(150, 40));

        buttonPanel.add(loginButton, gbc);

        gbc.gridy = 2;
        buttonPanel.add(signupButton, gbc);

        frame.add(buttonPanel, BorderLayout.CENTER);

        loginButton.addActionListener(e -> showLoginScreen("Medic"));
        signupButton.addActionListener(e -> showSignupScreen());

        frame.revalidate();
        frame.repaint();
    }

    private static void showLoginScreen(String role) {
        frame.getContentPane().removeAll();
        frame.setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel usernameLabel = new JLabel("Nume si Prenume:");
        JTextField usernameField = new JTextField(20);
        JLabel passwordLabel = new JLabel("Password:");
        JPasswordField passwordField = new JPasswordField(20);
        JButton loginButton = new JButton("Login");
        JButton changePasswordButton = new JButton("Schimbă Parola");

        inputPanel.add(usernameLabel, gbc);
        gbc.gridy = 1;
        inputPanel.add(usernameField, gbc);

        gbc.gridy = 2;
        inputPanel.add(passwordLabel, gbc);
        gbc.gridy = 3;
        inputPanel.add(passwordField, gbc);

        gbc.gridy = 4;
        inputPanel.add(loginButton, gbc);

        gbc.gridy = 5;
        inputPanel.add(changePasswordButton, gbc);

        frame.add(inputPanel, BorderLayout.CENTER);

        loginButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            if (authenticateUser(username, password, role)) {
                JOptionPane.showMessageDialog(frame, "Login reușit!", "Succes", JOptionPane.INFORMATION_MESSAGE);
                loggedInUsername = username;
                frame.dispose();

                if (role.equalsIgnoreCase("Medic")) {
                    String specialization = getSpecializationForMedic(username);
                    new MedicalManagementSystem(loggedInUsername, specialization).setVisible(true);
                } else if (role.equalsIgnoreCase("Pacient")) {
                    new PatientAppointmentSystem(username);
                }
            } else {
                JOptionPane.showMessageDialog(frame, "Login eșuat. Verificați datele introduse.", "Eroare", JOptionPane.ERROR_MESSAGE);
            }
        });


        changePasswordButton.addActionListener(e -> showChangePasswordScreen(usernameField.getText()));

        frame.revalidate();
        frame.repaint();
    }


    private static void showChangePasswordScreen(String username) {
        frame.getContentPane().removeAll();
        frame.setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel usernameLabel = new JLabel("Nume si Prenume:");
        JTextField usernameField = new JTextField(20);
        usernameField.setText(username);
        usernameField.setEditable(true);
        JLabel oldPasswordLabel = new JLabel("Parola veche:");
        JPasswordField oldPasswordField = new JPasswordField(20);
        JLabel newPasswordLabel = new JLabel("Parola nouă:");
        JPasswordField newPasswordField = new JPasswordField(20);
        JButton changePasswordButton = new JButton("Schimbă parola");

        inputPanel.add(usernameLabel, gbc);
        gbc.gridy = 1;
        inputPanel.add(usernameField, gbc);

        gbc.gridy = 2;
        inputPanel.add(oldPasswordLabel, gbc);
        gbc.gridy = 3;
        inputPanel.add(oldPasswordField, gbc);

        gbc.gridy = 4;
        inputPanel.add(newPasswordLabel, gbc);
        gbc.gridy = 5;
        inputPanel.add(newPasswordField, gbc);

        gbc.gridy = 6;
        inputPanel.add(changePasswordButton, gbc);

        frame.add(inputPanel, BorderLayout.CENTER);

        changePasswordButton.addActionListener(e -> {
            String usernameInput = usernameField.getText();
            String oldPassword = new String(oldPasswordField.getPassword());
            String newPassword = new String(newPasswordField.getPassword());
            if (changePassword(usernameInput, oldPassword, newPassword)) {
                JOptionPane.showMessageDialog(frame, "Parola a fost schimbată cu succes!", "Succes", JOptionPane.INFORMATION_MESSAGE);
                showLoginScreen("Pacient");
            } else {
                JOptionPane.showMessageDialog(frame, "Parola veche este incorectă sau altă eroare.", "Eroare", JOptionPane.ERROR_MESSAGE);
            }
        });

        frame.revalidate();
        frame.repaint();
    }


    private static boolean changePassword(String username, String oldPassword, String newPassword) {
        String query = "SELECT * FROM pacienti WHERE username = ? AND parola = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, oldPassword);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String updateQuery = "UPDATE pacienti SET parola = ? WHERE username = ?";
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                        updateStmt.setString(1, newPassword);
                        updateStmt.setString(2, username);
                        int rowsUpdated = updateStmt.executeUpdate();
                        if (rowsUpdated > 0) {
                            return true;
                        } else {
                            System.out.println("Eroare la actualizarea parolei. Nicio linie nu a fost actualizată.");
                        }
                    }
                } else {
                    System.out.println("Parola veche este incorectă sau utilizatorul nu există.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Eroare SQL: " + e.getMessage());
        }
        return false;
    }


    private static boolean authenticateUser(String username, String password, String role) {
        String table = role.equalsIgnoreCase("Medic") ? "medici" : "pacienti";
        String query = "SELECT * FROM " + table + " WHERE username = ? AND parola = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static boolean registerMedic(String username, String password) {
        String query = "INSERT INTO medici (username, parola) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static boolean registerPacient(String username, String password) {
        String query = "INSERT INTO pacienti (username, parola) VALUES (?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    private static void showSignupScreen() {
        frame.getContentPane().removeAll();
        frame.setLayout(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel usernameLabel = new JLabel("Username:");
        JTextField usernameField = new JTextField(20);
        JLabel passwordLabel = new JLabel("Password:");
        JPasswordField passwordField = new JPasswordField(20);
        JLabel specializationLabel = new JLabel("Specializare:");
        JTextField specializationField = new JTextField(20);
        JButton signupButton = new JButton("Signup");

        inputPanel.add(usernameLabel, gbc);
        gbc.gridy = 1;
        inputPanel.add(usernameField, gbc);

        gbc.gridy = 2;
        inputPanel.add(passwordLabel, gbc);
        gbc.gridy = 3;
        inputPanel.add(passwordField, gbc);

        gbc.gridy = 4;
        inputPanel.add(specializationLabel, gbc);
        gbc.gridy = 5;
        inputPanel.add(specializationField, gbc);

        gbc.gridy = 6;
        inputPanel.add(signupButton, gbc);

        frame.add(inputPanel, BorderLayout.CENTER);

        signupButton.addActionListener(e -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            String specialization = specializationField.getText();

            if (registerMedic(username, password, specialization)) {
                JOptionPane.showMessageDialog(frame, "Medic înregistrat cu succes!", "Succes", JOptionPane.INFORMATION_MESSAGE);
                showLoginScreen("Medic");
            } else {
                JOptionPane.showMessageDialog(frame, "Eroare la înregistrare. Încearcă din nou.", "Eroare", JOptionPane.ERROR_MESSAGE);
            }
        });

        frame.revalidate();
        frame.repaint();
    }

    private static boolean registerMedic(String username, String password, String specialization) {
        String query = "INSERT INTO medici (username, parola, specializare) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, specialization);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    private static String getSpecializationForMedic(String username) {
        String specialization = "";
        String query = "SELECT specializare FROM medici WHERE username = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    specialization = rs.getString("specializare");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return specialization;
    }

}
