package vue;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import projet.Bibliothecaire;

public class BibliothécaireMainFrame extends JFrame implements Rafraichissable {

    private Bibliothecaire bibliothecaire;
    private JTabbedPane tabbedPane;
    private GestionPretsPanel pretsPanel;
    private GestionRetoursPanel retoursPanel;

    public BibliothécaireMainFrame(Bibliothecaire b) {
        this.bibliothecaire = b;
        setTitle("Bibliothèque — Bibliothécaire : " + b.getUsername());
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    @Override
    public void rafraichir() {
        int idx = tabbedPane.getSelectedIndex();
        if (idx == 1) pretsPanel.rafraichir();
        if (idx == 2) retoursPanel.rafraichir();
    }

    @Override
    public void rafraichirTout() {
        pretsPanel.rafraichir();
        retoursPanel.rafraichir();
    }

    private void initComponents() {
      

        JPanel mainPanel = new JPanel(new BorderLayout());

        // ── INFO BAR ──
        JPanel infoBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        infoBar.setBackground(new Color(43, 75, 140));
        JLabel lblUser = new JLabel("Connecté : " + bibliothecaire.getUsername()
            + "  |  Poste : " + bibliothecaire.getPoste());
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(new Font("SansSerif", Font.PLAIN, 13));
        infoBar.add(lblUser);
        JButton btnDeco = new JButton("Déconnexion");
        btnDeco.setFont(new Font("SansSerif", Font.PLAIN, 11));
        btnDeco.setBackground(new Color(200, 60, 60));
        btnDeco.setForeground(Color.WHITE);
        btnDeco.setFocusPainted(false);
        btnDeco.setBorder(new EmptyBorder(4, 10, 4, 10));
        btnDeco.addActionListener(e -> { new LoginFrame().setVisible(true); dispose(); });
        infoBar.add(btnDeco);
        mainPanel.add(infoBar, BorderLayout.NORTH);

        // ── TABS ──
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.PLAIN, 13));

        pretsPanel   = new GestionPretsPanel(this);
        retoursPanel = new GestionRetoursPanel(this);

        tabbedPane.addTab("  Documents  ", new GestionDocumentsPanel());
        tabbedPane.addTab("  Prêts  ",     pretsPanel);
        tabbedPane.addTab("  Retours  ",   retoursPanel);
        tabbedPane.addTab("  Adhérents  ", new GestionAdherentsPanel());

        // Rafraîchir automatiquement quand on change d'onglet
        tabbedPane.addChangeListener(e -> {
            int idx = tabbedPane.getSelectedIndex();
            if (idx == 1) pretsPanel.rafraichir();
            if (idx == 2) retoursPanel.rafraichir();
        });

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // ── STATUS BAR ──
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(235, 235, 235));
        statusBar.setBorder(new MatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        JLabel lblStatus = new JLabel(
            "  Système de gestion de bibliothèque — Profil : Bibliothécaire");
        lblStatus.setFont(new Font("SansSerif", Font.PLAIN, 11));
        statusBar.add(lblStatus, BorderLayout.WEST);
        mainPanel.add(statusBar, BorderLayout.SOUTH);

        add(mainPanel);
    }
}