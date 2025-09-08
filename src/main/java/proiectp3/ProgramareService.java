package proiectp3;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
public class ProgramareService {

    public void addAppointment(Component parent) {
        String pacientId = JOptionPane.showInputDialog(parent, "Introduceti ID-ul pacientului:");
        String medicId = JOptionPane.showInputDialog(parent, "Introduceti ID-ul medicului:");
        String date = JOptionPane.showInputDialog(parent, "Introduceti data programarii (YYYY-MM-DD):");
        String time = JOptionPane.showInputDialog(parent, "Introduceti ora programarii (HH:MM):");

       if (pacientId != null && medicId != null && date != null && time != null) {
            try (Connection conn = DatabaseConnection.getConnection()) {
                String query = "INSERT INTO programare (pacient_id, medic_id, data, ora) VALUES (?, ?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setInt(1, Integer.parseInt(pacientId));
                stmt.setInt(2, Integer.parseInt(medicId));
                stmt.setDate(3, Date.valueOf(date));
                stmt.setTime(4, Time.valueOf(time));
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(parent, "Programare adaugata cu succes!");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(parent, "Eroare: " + ex.getMessage());
            }
        }
    }

    public void viewAppointments(String pacientId, JTextArea resultArea) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT data, ora FROM programare WHERE pacient_id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, Integer.parseInt(pacientId));

            ResultSet rs = stmt.executeQuery();
            resultArea.setText("");
            while (rs.next()) {
                resultArea.append("Data: " + rs.getDate("data") + ", Ora: " + rs.getTime("ora") + "\n");
            }
        } catch (SQLException ex) {
            resultArea.setText("Eroare: " + ex.getMessage());
        }
    }
}
