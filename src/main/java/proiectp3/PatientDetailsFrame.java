package proiectp3;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class PatientDetailsFrame extends JFrame {
    private String username;
    private String doctorUsername;
    private String doctorSpecialization;
    private JTable medicalHistoryTable;

    public PatientDetailsFrame(String pacientUsername, String doctorUsername) {
        this.username = pacientUsername;
        this.doctorUsername = doctorUsername;
        this.doctorSpecialization = getDoctorSpecialization(doctorUsername);
        initializeUI();
        setLocationRelativeTo(null);
        loadPatientDetails();
        loadMedicalHistory();
    }


    private void initializeUI() {
        setTitle("Detalii Pacient");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 600);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout());
        JLabel usernameLabel = new JLabel("Pacient: " + username);
        topPanel.add(usernameLabel);

        JButton addHistoryButton = new JButton("Adaugă Istoric");
        addHistoryButton.addActionListener(e -> addMedicalHistory());
        topPanel.add(addHistoryButton);

        add(topPanel, BorderLayout.NORTH);

        medicalHistoryTable = new JTable();
        JScrollPane scrollPane = new JScrollPane(medicalHistoryTable);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void loadPatientDetails() {
    }

    private void loadMedicalHistory() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String querySpecialization = "SELECT specializare FROM medici WHERE username = ?";
            PreparedStatement stmtSpecialization = conn.prepareStatement(querySpecialization);
            stmtSpecialization.setString(1, doctorUsername);
            ResultSet rsSpecialization = stmtSpecialization.executeQuery();

            String doctorSpecialization = "";
            if (rsSpecialization.next()) {
                doctorSpecialization = rsSpecialization.getString("specializare");
            }


            String query = "SELECT im.detalii_consultatie, im.detalii_tratament, m.username " +
                    "FROM istoric_medical im " +
                    "JOIN medici m ON im.medic_id = m.id " +
                    "WHERE im.pacient_username = ? AND im.specializare = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, username);
            stmt.setString(2, doctorSpecialization);

            ResultSet rs = stmt.executeQuery();

            DefaultTableModel model = new DefaultTableModel(new String[]{"Nume Medic", "Detalii Consultație", "Detalii Tratament"}, 0);
            while (rs.next()) {
                model.addRow(new Object[] {
                        rs.getString("username"),
                        rs.getString("detalii_consultatie"),
                        rs.getString("detalii_tratament")
                });
            }
            medicalHistoryTable.setModel(model);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Eroare la încărcarea istoricului medical: " + ex.getMessage());
        }
    }




    private int getCurrentMedicId(String medicUsername) {
        int medicId = -1;
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT id FROM medici WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, medicUsername);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                medicId = rs.getInt("id");
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Eroare la obținerea ID-ului medicului: " + ex.getMessage());
        }
        return medicId;
    }

    private String getDoctorSpecialization(String doctorUsername) {
        String specialization = "";
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT specializare FROM medici WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, doctorUsername);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                specialization = rs.getString("specializare");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Eroare la obținerea specializării medicului: " + ex.getMessage());
        }
        return specialization;
    }

    private void addMedicalHistory() {
        String detaliiConsultatie = JOptionPane.showInputDialog(this, "Introduceți detaliile consultației:");
        String detaliiTratament = JOptionPane.showInputDialog(this, "Introduceți detaliile tratamentului:");

        if (detaliiConsultatie != null && detaliiTratament != null) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                int medicId = getCurrentMedicId(doctorUsername);
                if (medicId == -1) {
                    JOptionPane.showMessageDialog(this, "Eroare: ID-ul medicului nu a fost găsit.");
                    return;
                }

                String query = "INSERT INTO istoric_medical (pacient_username, medic_id, specializare, detalii_consultatie, detalii_tratament) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setString(1, username);
                stmt.setInt(2, medicId);
                stmt.setString(3, doctorSpecialization);
                stmt.setString(4, detaliiConsultatie);
                stmt.setString(5, detaliiTratament);
                stmt.executeUpdate();
                loadMedicalHistory();
                JOptionPane.showMessageDialog(this, "Intrare adăugată cu succes!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Eroare la adăugare: " + ex.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String pacientUsername = "test_user_pacient";
            String doctorUsername = "test_user";

            PatientDetailsFrame frame = new PatientDetailsFrame(pacientUsername, doctorUsername);
            frame.setVisible(true);
        });
    }
}
