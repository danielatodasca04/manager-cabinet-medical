package proiectp3;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class PatientAppointmentSystem {
    private JFrame frame;
    private String username;
    private static JFrame mainFrame;

    public PatientAppointmentSystem(String username) {
        this.username = username;
        showMainMenu();
    }

    private void showMainMenu() {
        frame = new JFrame("Programări Medicale");
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        frame.setSize((int) (screenSize.width * 0.5), (int) (screenSize.height * 0.5));
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLayout(new BorderLayout());
        frame.setLocationRelativeTo(null);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridy = 1;
        JButton viewAppointmentsButton = new JButton("Vizualizează Programările");
        viewAppointmentsButton.setPreferredSize(new Dimension(300, 50));
        JButton createAppointmentButton = new JButton("Crează Programare");
        createAppointmentButton.setPreferredSize(new Dimension(300, 50));
        JButton viewMedicalHistoryButton = new JButton("Vizualizează Istoricul Medical");
        viewMedicalHistoryButton.setPreferredSize(new Dimension(300, 50));
        JButton exitButton = new JButton("Ieși");
        exitButton.setPreferredSize(new Dimension(100, 50));

        buttonPanel.add(viewAppointmentsButton, gbc);
        gbc.gridy = 2;
        buttonPanel.add(createAppointmentButton, gbc);
        gbc.gridy = 3;
        buttonPanel.add(viewMedicalHistoryButton, gbc);
        gbc.gridy = 4;
        JButton editAccountDetailsButton = new JButton("Editează Detalii Cont");
        editAccountDetailsButton.setPreferredSize(new Dimension(300, 50));
        buttonPanel.add(editAccountDetailsButton, gbc);

        editAccountDetailsButton.addActionListener(e -> editAccountDetails());
        gbc.gridy = 5;

        buttonPanel.add(exitButton, gbc);
        frame.add(buttonPanel);

        frame.setVisible(true);

        viewAppointmentsButton.addActionListener(e -> showAppointments());
        createAppointmentButton.addActionListener(e -> openProgramariApp());
        viewMedicalHistoryButton.addActionListener(e -> showMedicalHistory());
        exitButton.addActionListener(e -> System.exit(0));
    }

    private void showAppointments() {
        frame.getContentPane().removeAll();

        JPanel panel = new JPanel(new BorderLayout());

        String[] columnNames = {"Data", "Ora", "Specializare", "Anulează"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);

        String appointments = getAppointmentsForUser(username);
        String[] lines = appointments.split("\n");

        for (String line : lines) {
            String[] parts = line.split(", ");
            if (parts.length == 3) {
                model.addRow(new Object[]{
                        parts[0].replace("Data: ", ""),
                        parts[1].replace("Ora: ", ""),
                        parts[2].replace("Specializare: ", ""),
                        "Anulează"
                });
            }
        }

        JTable appointmentsTable = new JTable(model) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3; // Doar coloana "Anulează" este editabilă
            }
        };

        appointmentsTable.getColumn("Anulează").setCellRenderer(new ButtonRenderer());
        appointmentsTable.getColumn("Anulează").setCellEditor(new ButtonEditor(new JCheckBox(), username));

        JScrollPane scrollPane = new JScrollPane(appointmentsTable);

        JButton backButton = new JButton("Înapoi");
        backButton.setPreferredSize(new Dimension(200, 50));
        backButton.addActionListener(e -> showMainMenu());

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(backButton, BorderLayout.SOUTH);

        frame.add(panel);
        frame.revalidate();
        frame.repaint();
    }
    private void editAccountDetails() {
        frame.getContentPane().removeAll();

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;
        gbc.gridy = 0;

        JLabel emailLabel = new JLabel("Email Nou:");
        JTextField emailField = new JTextField(20);
        JLabel phoneLabel = new JLabel("Număr de Telefon Nou:");
        JTextField phoneField = new JTextField(20);

        JButton saveButton = new JButton("Salvează");
        JButton backButton = new JButton("Înapoi");

        panel.add(emailLabel, gbc);
        gbc.gridx = 1;
        panel.add(emailField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(phoneLabel, gbc);
        gbc.gridx = 1;
        panel.add(phoneField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(saveButton, gbc);
        gbc.gridx = 1;
        panel.add(backButton, gbc);

        frame.add(panel);
        frame.revalidate();
        frame.repaint();

        // Listener pentru butonul de salvare
        saveButton.addActionListener(e -> {
            String newEmail = emailField.getText().trim();
            String newPhone = phoneField.getText().trim();

            if (updateAccountDetails(username, newEmail, newPhone)) {
                JOptionPane.showMessageDialog(frame, "Detalii actualizate cu succes!");
                showMainMenu();
            } else {
                JOptionPane.showMessageDialog(frame, "Eroare la actualizarea detaliilor.", "Eroare", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Listener pentru butonul Înapoi
        backButton.addActionListener(e -> showMainMenu());
    }
    private boolean updateAccountDetails(String username, String newEmail, String newPhone) {
        String query = "UPDATE pacienti SET email = ?, telefon = ? WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, newEmail);
            stmt.setString(2, newPhone);
            stmt.setString(3, username);

            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void openProgramariApp() {
        frame.dispose();
        ProgramariApp.showProgramariApp(username);
    }

    private String getAppointmentsForUser(String username) {
        StringBuilder appointments = new StringBuilder();
        String query = "SELECT p.data, p.ora, m.specializare, p.id " +
                "FROM programari p " +
                "JOIN medici m ON p.medic_id = m.id " +
                "WHERE p.pacient_username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String data = rs.getString("data");
                String ora = rs.getString("ora");
                String specializare = rs.getString("specializare");
                appointments.append("Data: ").append(data).append(", Ora: ").append(ora).append(", Specializare: ").append(specializare).append("\n");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Eroare la obținerea programărilor.";
        }
        return appointments.toString();
    }

    private void showMedicalHistory() {
        frame.getContentPane().removeAll();

        JPanel panel = new JPanel(new BorderLayout());
        JTable medicalHistoryTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(medicalHistoryTable);

        DefaultTableModel model = getMedicalHistoryForUser(username);
        medicalHistoryTable.setModel(model);

        JButton backButton = new JButton("Înapoi");
        backButton.setPreferredSize(new Dimension(200, 50));
        backButton.addActionListener(e -> showMainMenu());

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(backButton, BorderLayout.SOUTH);

        frame.add(panel);
        frame.revalidate();
        frame.repaint();
    }

    private DefaultTableModel getMedicalHistoryForUser(String username) {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Nume Medic", "Specializare", "Detalii Consultație", "Detalii Tratament"}, 0);
        String query = "SELECT m.username, m.specializare, im.detalii_consultatie, im.detalii_tratament " +
                "FROM istoric_medical im " +
                "JOIN medici m ON im.medic_id = m.id " +
                "WHERE im.pacient_username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[] {
                        rs.getString("username"),
                        rs.getString("specializare"),
                        rs.getString("detalii_consultatie"),
                        rs.getString("detalii_tratament")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return model;
    }

    public static void main(String[] args) {
        mainFrame = new JFrame("Patient Appointment System");
        mainFrame.setSize(800, 600);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setVisible(true);
    }

    public static JFrame getMainFrame() {
        return mainFrame;
    }
}
