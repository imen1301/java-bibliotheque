package vue;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import dao.Adherentdao;
import dao.Bibliothecairedao;
import projet.Adherent;
import projet.Bibliothecaire;

public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<String> cboType;
    private JButton btnConnexion;
    private JLabel lblMessage;

    public LoginFrame() {
        setTitle("Bibliothèque — Connexion");
        setSize(420, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);

        
        JPanel header = new JPanel(new GridBagLayout());
        header.setBackground(new Color(43, 75, 140));
        header.setPreferredSize(new Dimension(420, 110));
        JLabel lblTitre = new JLabel("Système de Bibliothèque");
        lblTitre.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblTitre.setForeground(Color.WHITE);
        JLabel lblSousTitre = new JLabel("Connectez-vous pour continuer");
        lblSousTitre.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSousTitre.setForeground(new Color(200, 220, 255));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(0, 0, 4, 0);
        header.add(lblTitre, gbc);
        gbc.gridy = 1; gbc.insets = new Insets(0, 0, 0, 0);
        header.add(lblSousTitre, gbc);

        
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(24, 48, 16, 48));
        GridBagConstraints f = new GridBagConstraints();
        f.fill = GridBagConstraints.HORIZONTAL;
        f.insets = new Insets(6, 4, 6, 4);

        f.gridx = 0; f.gridy = 0; f.weightx = 0.3;
        form.add(new JLabel("Nom d'utilisateur :"), f);
        f.gridx = 1; f.weightx = 0.7;
        txtUsername = new JTextField(16);
        form.add(txtUsername, f);

        f.gridx = 0; f.gridy = 1; f.weightx = 0.3;
        form.add(new JLabel("Mot de passe :"), f);
        f.gridx = 1; f.weightx = 0.7;
        txtPassword = new JPasswordField(16);
        form.add(txtPassword, f);

        f.gridx = 0; f.gridy = 2; f.weightx = 0.3;
        form.add(new JLabel("Type d'utilisateur :"), f);
        f.gridx = 1; f.weightx = 0.7;
        cboType = new JComboBox<>(new String[]{"Bibliothécaire", "Adhérent"});
        form.add(cboType, f);

        
        f.gridx = 0; f.gridy = 3; f.gridwidth = 2;
        f.insets = new Insets(16, 4, 4, 4);
        btnConnexion = new JButton("Se connecter");
        btnConnexion.setBackground(new Color(43, 75, 140));
        btnConnexion.setForeground(Color.WHITE);
        btnConnexion.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnConnexion.setFocusPainted(false);
        btnConnexion.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        form.add(btnConnexion, f);

        
        f.gridy = 4; f.insets = new Insets(6, 4, 4, 4);
        lblMessage = new JLabel(" ");
        lblMessage.setForeground(Color.RED);
        lblMessage.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblMessage.setHorizontalAlignment(SwingConstants.CENTER);
        form.add(lblMessage, f);

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(form, BorderLayout.CENTER);

        
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setBackground(new Color(235, 235, 235));
        statusBar.setBorder(new MatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        statusBar.add(new JLabel("Prêt"));
        mainPanel.add(statusBar, BorderLayout.SOUTH);

        add(mainPanel);

        
        btnConnexion.addActionListener(e -> connecter());
        txtPassword.addActionListener(e -> connecter());
    }

    private void connecter() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String type = (String) cboType.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            lblMessage.setText("Veuillez remplir tous les champs.");
            return;
        }

        try {
            if ("Bibliothécaire".equals(type)) {
                Bibliothecairedao dao = new Bibliothecairedao();
                Bibliothecaire b = dao.trouverParUsername(username, password);
                if (b != null) {
                    new BibliothécaireMainFrame(b).setVisible(true);
                    dispose();
                } else {
                    lblMessage.setText("Identifiants incorrects.");
                }
            } else {
                Adherentdao dao = new Adherentdao();
                Adherent a = dao.trouverParUsername(username, password);
                if (a != null) {
                    new AdherentMainFrame(a).setVisible(true);
                    dispose();
                } else {
                    lblMessage.setText("Identifiants incorrects.");
                }
            }
        } catch (SQLException ex) {
            lblMessage.setText("Erreur de connexion à la base.");
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}