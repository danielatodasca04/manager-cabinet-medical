package proiectp3;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ProgramariApp {

    public static void showProgramariApp(String username) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Programări Medicale");
            Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
            frame.setSize((int) (screenSize.width * 0.8), (int) (screenSize.height * 0.8));
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setLayout(new BorderLayout());
            frame.setLocationRelativeTo(null);

            JLabel label = new JLabel("Selectați specializarea:");
            frame.add(label, BorderLayout.NORTH);

            JPanel specializariPanel = new JPanel();
            specializariPanel.setLayout(new GridLayout(0, 3, 10, 10));
            List<String> specializari = getSpecializationsFromDatabase();

            for (String specializare : specializari) {
                JButton button = new JButton(specializare);
                button.setPreferredSize(new Dimension(150, 50));
                button.addActionListener(e -> showDoctorsPanel(frame, specializare, username));
                specializariPanel.add(button);
            }

            JScrollPane scrollPane = new JScrollPane(specializariPanel);
            frame.add(scrollPane, BorderLayout.CENTER);

            frame.setVisible(true);
        });
    }

    private static void showDoctorsPanel(JFrame parentFrame, String specializare, String username) {
        parentFrame.getContentPane().removeAll();
        parentFrame.setLayout(new BorderLayout());
        parentFrame.setSize(400,400);
        parentFrame.setLocationRelativeTo(null);
        JLabel label = new JLabel("Selectați medicul pentru specializarea: " + specializare);
        parentFrame.add(label, BorderLayout.NORTH);

        JPanel doctorsPanel = new JPanel();
        doctorsPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 10, 10);
        List<String> doctors = getDoctorsBySpecialization(specializare);

        for (String doctor : doctors) {
            gbc.gridy += 1;
            JButton button = new JButton(doctor);
            button.setPreferredSize(new Dimension(150, 50));
            button.addActionListener(e -> showDatesPanel(parentFrame, doctor, username));
            doctorsPanel.add(button,gbc);
        }

        parentFrame.add(new JScrollPane(doctorsPanel), BorderLayout.CENTER);
        parentFrame.revalidate();
        parentFrame.repaint();
    }

    private static void showDatesPanel(JFrame parentFrame, String doctor, String username) {
        parentFrame.getContentPane().removeAll();
        parentFrame.setLayout(new BorderLayout());
        parentFrame.setSize(400,400);
        parentFrame.setLocationRelativeTo(null);
        JLabel label = new JLabel("Selectați data pentru medicul: " + doctor);
        parentFrame.add(label, BorderLayout.NORTH);

        JPanel datesPanel = new JPanel();
        datesPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 10, 10, 10);
        List<String> availableDates = getAvailableDatesForDoctor(doctor);

        for (String date : availableDates) {
            JButton button = new JButton(date);
            gbc.gridy += 1;
            button.setPreferredSize(new Dimension(150, 50));
            button.addActionListener(e -> showAvailableTimesForDate(username, parentFrame, doctor, date));
            datesPanel.add(button,gbc);
        }

        parentFrame.add(new JScrollPane(datesPanel), BorderLayout.CENTER);
        parentFrame.revalidate();
        parentFrame.repaint();
    }

    private static void showAvailableTimesForDate(String username, JFrame parentFrame, String doctor, String date) {
        if (doctor == null || doctor.trim().isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Vă rugăm să selectați un medic.", "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (date == null || date.trim().isEmpty()) {
            JOptionPane.showMessageDialog(parentFrame, "Vă rugăm să selectați o dată.", "Eroare", JOptionPane.ERROR_MESSAGE);
            return;
        }


        DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("dd MMMM yyyy");
        DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate localDate = LocalDate.parse(date, inputFormatter);
        String formattedDate = localDate.format(outputFormatter);

        String query = "SELECT COUNT(*) FROM programari WHERE data = ? AND medic_id = (SELECT id FROM medici WHERE username = ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, formattedDate);
            stmt.setString(2, doctor);
            ResultSet rs = stmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(parentFrame, "Există deja programări pentru această dată.", "Informație", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        JFrame frame = new JFrame("Ore disponibile pentru " + date);
        frame.setLocationRelativeTo(null);
        frame.setSize(400, 400);
        frame.setLayout(new BorderLayout());

        JPanel dayPanel = new JPanel();
        dayPanel.setLayout(new GridLayout(0, 1));

        List<String> availableSlots = getAvailableTimesForDay(formattedDate, doctor);
        if (availableSlots.isEmpty()) {
            dayPanel.add(new JLabel("Nu există ore disponibile."));
        } else {
            for (String slot : availableSlots) {
                JButton slotButton = new JButton(slot);
                slotButton.setPreferredSize(new Dimension(150, 50));
                dayPanel.add(slotButton);

                slotButton.addActionListener(e -> {
                    saveAppointment(username, doctor, formattedDate, slot);
                    JOptionPane.showMessageDialog(frame, "Programare salvată cu succes!");
                    frame.dispose();
                    parentFrame.dispose();
                    new PatientAppointmentSystem(username);
                });
            }
        }

        frame.add(new JLabel("Selectați o oră disponibilă:"), BorderLayout.NORTH);
        frame.add(new JScrollPane(dayPanel), BorderLayout.CENTER);
        frame.setVisible(true);
    }


    private static List<String> getSpecializationsFromDatabase() {
        List<String> specializations = new ArrayList<>();
        String query = "SELECT DISTINCT specializare FROM medici";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                specializations.add(rs.getString("specializare"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return specializations;
    }

    private static List<String> getDoctorsBySpecialization(String specialization) {
        List<String> doctors = new ArrayList<>();
        String query = "SELECT username FROM medici WHERE specializare = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, specialization);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                doctors.add(rs.getString("username"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return doctors;
    }

    private static List<String> getAvailableDatesForDoctor(String doctor) {
        List<String> availableDates = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusWeeks(1);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy");

        for (LocalDate date = today; !date.isAfter(endDate); date = date.plusDays(1)) {
            if (date.getDayOfWeek() != DayOfWeek.SATURDAY && date.getDayOfWeek() != DayOfWeek.SUNDAY) {
                String formattedDate = date.format(formatter);
                if (!isDoctorUnavailableOnDate(date, doctor)) {
                    availableDates.add(formattedDate);
                }
            }
        }
        return availableDates;
    }

    private static List<String> getAvailableTimesForDay(String date, String doctor) {
        List<String> availableTimes = new ArrayList<>();
        LocalTime startTime = LocalTime.of(8, 0);
        LocalTime endTime = LocalTime.of(17, 0);
        LocalTime lunchBreakStart = LocalTime.of(13, 0);
        LocalTime lunchBreakEnd = LocalTime.of(14, 0);

        List<LocalTime> dailyTimes = generateDailyTimes(startTime, endTime, lunchBreakStart, lunchBreakEnd);

        for (LocalTime time : dailyTimes) {
            if (!isSlotReserved(date, time.toString(), doctor)) {
                availableTimes.add(time.toString());
            }
        }
        return availableTimes;
    }

    private static List<LocalTime> generateDailyTimes(LocalTime start, LocalTime end, LocalTime lunchStart, LocalTime lunchEnd) {
        List<LocalTime> times = new ArrayList<>();
        LocalTime current = start;
        while (current.isBefore(end)) {
            if (current.equals(lunchStart)) {
                current = lunchEnd;
                continue;
            }
            times.add(current);
            current = current.plusMinutes(30);
        }
        return times;
    }

    private static boolean isDoctorUnavailableOnDate(LocalDate date, String doctor) {
        String query = "SELECT COUNT(*) FROM programari WHERE data = ? AND medic_id = (SELECT id FROM medici WHERE username = ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, date.toString());
            stmt.setString(2, doctor);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private static boolean isSlotReserved(String date, String time, String doctor) {
        String query = "SELECT COUNT(*) FROM programari WHERE data = ? AND ora = ? AND medic_id = (SELECT id FROM medici WHERE username = ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, date);
            stmt.setString(2, time);
            stmt.setString(3, doctor);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private static void saveAppointment(String username, String doctor, String date, String time) {
        String getDoctorIdQuery = "SELECT id FROM medici WHERE username = ?";
        int doctorId = -1;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(getDoctorIdQuery)) {
            stmt.setString(1, doctor);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                doctorId = rs.getInt("id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (doctorId == -1) {
            JOptionPane.showMessageDialog(null,
                    "Eroare: Medic necunoscut!",
                    "Eroare",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        String checkQuery = "SELECT COUNT(*) FROM programari WHERE pacient_username = ? AND data = ? AND ora = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkQuery)) {

            checkStmt.setString(1, username);
            checkStmt.setString(2, date);
            checkStmt.setString(3, time);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next() && rs.getInt(1) > 0) {
                JOptionPane.showMessageDialog(null,
                        "Aveți deja o programare la această oră și dată.",
                        "Eroare",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }

        String insertQuery = "INSERT INTO programari (pacient_username, medic_id, data, ora) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement insertStmt = conn.prepareStatement(insertQuery)) {

            insertStmt.setString(1, username);
            insertStmt.setInt(2, doctorId);
            insertStmt.setString(3, date);
            insertStmt.setString(4, time);
            insertStmt.executeUpdate();

            JOptionPane.showMessageDialog(null,
                    "Programare salvată cu succes!",
                    "Succes",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



}
