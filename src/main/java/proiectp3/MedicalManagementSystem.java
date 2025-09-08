package proiectp3;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;
import java.security.SecureRandom;



public class MedicalManagementSystem extends JFrame {
    private String doctorUsername;
    private String doctorSpecialization;
    private JTextField searchField;
    private JButton addButton;
    private JTextArea resultArea;
    private DefaultListModel<String> patientListModel;
    private JList<String> patientList;

    public MedicalManagementSystem(String doctorUsername, String doctorSpecialization) {
        this.doctorUsername = doctorUsername;
        this.doctorSpecialization = doctorSpecialization;
        setTitle("Sistem de Gestionare Cabinet Medical");

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        setSize((int) (screenSize.width * 0.8), (int) (screenSize.height * 0.8));
        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());


        JPanel topPanel = new JPanel();
        topPanel.setLayout(new FlowLayout());

        searchField = new JTextField(20);
        addButton = new JButton("Adaugă Pacient");
        addButton.setPreferredSize(new Dimension(150, 40));

        topPanel.add(new JLabel("Căutare Pacient:"));
        topPanel.add(searchField);
        topPanel.add(addButton);


        patientListModel = new DefaultListModel<>();
        patientList = new JList<>(patientListModel);
        patientList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane listScrollPane = new JScrollPane(patientList);

        resultArea = new JTextArea();
        resultArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(resultArea);

        add(topPanel, BorderLayout.NORTH);
        add(listScrollPane, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.SOUTH);

        setupDynamicSearch();

        addButton.addActionListener(e -> addPatient());

        patientList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selectedPatient = patientList.getSelectedValue();
                if (selectedPatient != null) {
                    String username = selectedPatient.split(":")[2].trim();
                    openPatientDetails(username);
                }
            }
        });
    }

    private void setupDynamicSearch() {
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                searchPatient(searchField.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                searchPatient(searchField.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                searchPatient(searchField.getText());
            }
        });
    }

    private void searchPatient(String username) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            int medicId = getDoctorId(doctorUsername);
            if (medicId == -1) {
                resultArea.setText("Eroare: Nu s-a găsit medicul.");
                return;
            }

            String query = """
            SELECT DISTINCT p.id, p.username
            FROM pacienti p
            JOIN programari pr ON p.username = pr.pacient_username
            WHERE pr.medic_id = ? AND p.username LIKE ?
        """;
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, medicId);
            stmt.setString(2, "%" + username + "%");

            ResultSet rs = stmt.executeQuery();
            patientListModel.clear();
            while (rs.next()) {
                String patientInfo = "ID: " + rs.getInt("id") + ", Username: " + rs.getString("username");
                patientListModel.addElement(patientInfo);
            }
        } catch (SQLException ex) {
            resultArea.setText("Eroare: " + ex.getMessage());
        }
    }


    private int getDoctorId(String doctorUsername) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT id FROM medici WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, doctorUsername);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            } else {
                throw new SQLException("Nu s-a găsit medicul cu username-ul specificat.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Eroare: " + ex.getMessage());
            return -1;
        }
    }




    private void addPatient() {
        String username = JOptionPane.showInputDialog(this, "Introduceți username-ul pacientului:");
        if (username != null && !username.trim().isEmpty()) {
            String email = JOptionPane.showInputDialog(this, "Introduceți email-ul pacientului:");
            String telefon = JOptionPane.showInputDialog(this, "Introduceți telefonul pacientului:");

            if (email != null && !email.trim().isEmpty() &&
                    telefon != null && !telefon.trim().isEmpty()) {

                if (!isValidEmail(email)) {
                    JOptionPane.showMessageDialog(this, "Adresa de email nu este validă. Vă rugăm să introduceți o adresă corectă.");
                    return;
                }

                String password = generateRandomPassword(12);
                try (Connection conn = DatabaseConnection.getConnection()) {
                    String query = "INSERT INTO pacienti (username, parola, email, telefon) VALUES (?, ?, ?, ?)";
                    PreparedStatement stmt = conn.prepareStatement(query);
                    stmt.setString(1, username);
                    stmt.setString(2, password);
                    stmt.setString(3, email);
                    stmt.setString(4, telefon);
                    stmt.executeUpdate();

                    sendEmail(email, username, password);

                    JOptionPane.showMessageDialog(this, "Pacient adăugat cu succes! Parola a fost generată automat și trimisă pe email.");
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Eroare: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Toate câmpurile sunt obligatorii.");
            }
        }
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[\\w.%+-]+@[\\w.-]+\\.[a-zA-Z]{2,6}$";
        return email.matches(emailRegex);
    }


    private String generateRandomPassword(int length) {
        final String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()-_+=<>?";
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }
        return password.toString();
    }

    private void sendEmail(String to, String username, String password) {
        String from = "sistem.de.gestionare.medical@gmail.com";
        String host = "smtp.gmail.com";
        String smtpUsername = "sistem.de.gestionare.medical@gmail.com";
        String smtpPassword = "hhap cmqp etfi xpfu";

        Properties properties = System.getProperties();
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", "587");
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(smtpUsername, smtpPassword);
            }
        });

        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.addRecipient(Message.RecipientType.TO, new InternetAddress(to));
            message.setSubject("Detalii Cont Pacient");
            message.setText("Bună ziua,\n\nContul dumneavoastră a fost creat cu succes!\n\nUsername: " + username + "\nParola: " + password + "\n\nVă mulțumim!");

            Transport.send(message);
            System.out.println("Email trimis cu succes către: " + to);
        } catch (MessagingException mex) {
            mex.printStackTrace();
        }
    }

    private void openPatientDetails(String patientUsername) {
        PatientDetailsFrame detailsFrame = new PatientDetailsFrame(patientUsername, doctorUsername);
        detailsFrame.setVisible(true);
    }
}
