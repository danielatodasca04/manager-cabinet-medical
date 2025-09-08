package proiectp3;
import javax.swing.*;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;


class ButtonEditor extends DefaultCellEditor {
    private JButton button;
    private String label;
    private boolean isPushed;
    private String username;

    public ButtonEditor(JCheckBox checkBox, String username) {
        super(checkBox);
        this.username = username;
        button = new JButton();
        button.setOpaque(true);
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fireEditingStopped();
            }
        });
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        label = (value == null) ? "" : value.toString();
        button.setText(label);
        isPushed = true;
        return button;
    }

    @Override
    public Object getCellEditorValue() {
        if (isPushed) {
            int row = ((JTable) button.getParent()).getSelectedRow();
            String data = ((JTable) button.getParent()).getValueAt(row, 0).toString();
            String ora = ((JTable) button.getParent()).getValueAt(row, 1).toString();
            if (isAppointmentInFuture(data, ora)) {
                int confirm = JOptionPane.showConfirmDialog(button, "Sigur doriți să anulați programarea de la " + data + " ora " + ora + "?", "Confirmare", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    cancelAppointment(data, ora, username);
                }
            } else {
                JOptionPane.showMessageDialog(button, "Programarea poate fi anulată doar dacă este în viitor.");
            }
        }
        isPushed = false;
        return label;
    }

    private boolean isAppointmentInFuture(String data, String ora) {
        try {
            LocalDate appointmentDate = LocalDate.parse(data, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            LocalTime appointmentTime = LocalTime.parse(ora, DateTimeFormatter.ofPattern("HH:mm:ss"));

            LocalDate currentDate = LocalDate.now();
            LocalTime currentTime = LocalTime.now();

            return appointmentDate.isAfter(currentDate) || (appointmentDate.isEqual(currentDate) && appointmentTime.isAfter(currentTime));
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private void cancelAppointment(String data, String ora, String username) {
        String query = "DELETE FROM programari WHERE pacient_username = ? AND data = ? AND ora = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, data);
            stmt.setString(3, ora);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                JOptionPane.showMessageDialog(button, "Programarea a fost anulată cu succes.");
            } else {
                JOptionPane.showMessageDialog(button, "Eroare: Programarea nu a putut fi anulată.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(button, "Eroare la conectarea cu baza de date.");
        }
    }

    @Override
    public boolean stopCellEditing() {
        isPushed = false;
        return super.stopCellEditing();
    }

    @Override
    protected void fireEditingStopped() {
        super.fireEditingStopped();
    }
}
