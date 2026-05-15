package vue;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import dao.*;
import projet.*;

public class AdherentMainFrame extends JFrame implements Rafraichissable {

    private Adherent adherent;
    private JTable tableDocs;
    private DefaultTableModel docsModel;
    private JTable tableMesEmprunts;
    private DefaultTableModel empruntsModel;
    private JTextField txtRecherche;
    private JComboBox<String> cboTypeFiltre;
    private JLabel lblStatus;

    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");

    public AdherentMainFrame(Adherent a) {
        this.adherent = a;
        setTitle("Bibliothèque — Adhérent : " + a.getUsername());
        setSize(900, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(43, 75, 140));
        topBar.setPreferredSize(new Dimension(900, 50));

        JPanel userInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        userInfo.setBackground(new Color(43, 75, 140));
        JLabel lblNom = new JLabel(adherent.getUsername());
        lblNom.setForeground(Color.WHITE);
        lblNom.setFont(new Font("SansSerif", Font.BOLD, 14));
        JLabel lblAge = new JLabel("Âge : " + adherent.getAge());
        lblAge.setForeground(new Color(200, 220, 255));
        lblAge.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JLabel lblStatut = new JLabel("Statut : " + adherent.getStatut());
        lblStatut.setForeground(new Color(200, 255, 200));
        lblStatut.setFont(new Font("SansSerif", Font.PLAIN, 12));
        userInfo.add(lblNom); userInfo.add(lblAge); userInfo.add(lblStatut);

        JButton btnDeco = new JButton("Déconnexion");
        btnDeco.setBackground(new Color(200, 60, 60));
        btnDeco.setForeground(Color.WHITE);
        btnDeco.setFocusPainted(false);
        btnDeco.setFont(new Font("SansSerif", Font.PLAIN, 11));
        btnDeco.setBorder(new EmptyBorder(4, 10, 4, 10));
        btnDeco.addActionListener(e -> { new LoginFrame().setVisible(true); dispose(); });
        JPanel decoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        decoPanel.setBackground(new Color(43, 75, 140));
        decoPanel.add(btnDeco);

        topBar.add(userInfo, BorderLayout.WEST);
        topBar.add(decoPanel, BorderLayout.EAST);
        mainPanel.add(topBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabs.addTab("  Catalogue des documents  ", buildCataloguePanel());
        tabs.addTab("  Mes emprunts  ",            buildMesEmpruntsPanel());
        mainPanel.add(tabs, BorderLayout.CENTER);

        lblStatus = new JLabel("  Connecté en tant qu'adhérent : " + adherent.getUsername());
        lblStatus.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblStatus.setForeground(new Color(80, 80, 80));
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(235, 235, 235));
        statusBar.setBorder(new MatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        statusBar.add(lblStatus, BorderLayout.WEST);
        mainPanel.add(statusBar, BorderLayout.SOUTH);

        add(mainPanel);
        chargerDocuments();
        chargerMesEmprunts();
    }

    private JPanel buildCataloguePanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        panel.setBackground(Color.WHITE);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.add(new JLabel("Rechercher :"));
        txtRecherche = new JTextField(22);
        searchPanel.add(txtRecherche);
        cboTypeFiltre = new JComboBox<>(new String[]{
            "Tous", "LivreFiction", "LivresLitteraires", "LivreDocumentaire",
            "LivreEnfant", "LivreScolaire", "Dictionnaire"});
        searchPanel.add(new JLabel("Type :"));
        searchPanel.add(cboTypeFiltre);
        JButton btnSearch = btn("Rechercher", new Color(43, 75, 140));
        JButton btnReset  = btn("Tout afficher", new Color(100, 100, 100));
        searchPanel.add(btnSearch); searchPanel.add(btnReset);
        btnSearch.addActionListener(e -> rechercherDocuments());
        btnReset.addActionListener(e -> chargerDocuments());

        docsModel = new DefaultTableModel(
            new String[]{"ISBN", "Titre", "Type", "Stock", "Mot clé", "Disponibilité"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableDocs = new JTable(docsModel);
        styleTable(tableDocs);

        tableDocs.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    int stock = Integer.parseInt(docsModel.getValueAt(row, 3).toString());
                    c.setBackground(stock > 0 ? new Color(220, 255, 220) : new Color(255, 220, 220));
                }
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(tableDocs);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        btnPanel.setBackground(Color.WHITE);
        JButton btnEmprunter = btn("Emprunter le document sélectionné", new Color(43, 75, 140));
        JButton btnFermer    = btn("Fermer", new Color(100, 100, 100));
        btnPanel.add(btnEmprunter); btnPanel.add(btnFermer);
        btnEmprunter.addActionListener(e -> emprunterDocument());
        btnFermer.addActionListener(e -> { new LoginFrame().setVisible(true); dispose(); });

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scroll,      BorderLayout.CENTER);
        panel.add(btnPanel,    BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildMesEmpruntsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        panel.setBackground(Color.WHITE);

        empruntsModel = new DefaultTableModel(
            new String[]{"ID Prêt", "ISBN", "Date prêt", "Date retour prévue", "Statut"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableMesEmprunts = new JTable(empruntsModel);
        styleTable(tableMesEmprunts);

        tableMesEmprunts.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    String statut = empruntsModel.getValueAt(row, 4).toString();
                    c.setBackground("En retard".equals(statut)
                        ? new Color(255, 220, 220) : new Color(220, 255, 220));
                }
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(tableMesEmprunts);

        JLabel hint = new JLabel("  Vert = dans les délais   |   Rouge = en retard");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hint.setForeground(new Color(100, 100, 100));

        panel.add(hint,   BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void chargerDocuments() {
        docsModel.setRowCount(0);
        try {
            addDocs(new LivreFictiondao().lister(),       "LivreFiction");
            addDocs(new LivresLitterairesdao().lister(),  "LivresLitteraires");
            addDocs(new LivreDocumentairedao().lister(),  "LivreDocumentaire");
            addDocs(new LivreEnfantdao().lister(),        "LivreEnfant");
            addDocs(new LivreScolairedao().lister(),      "LivreScolaire");
            addDocs(new Dictionnairedao().lister(),       "Dictionnaire");
            if (lblStatus != null)
                lblStatus.setText("  " + docsModel.getRowCount() + " document(s) disponible(s)");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addDocs(List<? extends projet.Document> list, String type) {
        for (projet.Document d : list)
            docsModel.addRow(new Object[]{
                d.getISBN(), d.getTitre(), type, d.getStock(), d.getMotCle(),
                d.getStock() > 0 ? "Disponible" : "Indisponible"
            });
    }

    private void rechercherDocuments() {
        String q    = txtRecherche.getText().trim().toLowerCase();
        String type = (String) cboTypeFiltre.getSelectedItem();
        chargerDocuments();
        if (q.isEmpty() && "Tous".equals(type)) return;
        int n = docsModel.getRowCount();
        for (int i = n - 1; i >= 0; i--) {
            boolean matchType  = "Tous".equals(type) || docsModel.getValueAt(i, 2).toString().equals(type);
            boolean matchQuery = q.isEmpty()
                || docsModel.getValueAt(i, 1).toString().toLowerCase().contains(q)
                || docsModel.getValueAt(i, 4).toString().toLowerCase().contains(q);
            if (!matchType || !matchQuery) docsModel.removeRow(i);
        }
        if (lblStatus != null)
            lblStatus.setText("  " + docsModel.getRowCount() + " résultat(s)");
    }

    private void chargerMesEmprunts() {
        empruntsModel.setRowCount(0);
        try {
            List<Emprunt> list = new Empruntdao().listerEmprunts();
            Date today = new Date();
            for (Emprunt e : list) {
                if (e.getAdherentId() != adherent.getId()) continue;
                String statut = (e.getDatefin() != null && e.getDatefin().before(today))
                    ? "En retard" : "En cours";
                empruntsModel.addRow(new Object[]{
                    e.getIdPret(), e.getIsbn(),
                    e.getDatePret() != null ? SDF.format(e.getDatePret()) : "",
                    e.getDatefin()  != null ? SDF.format(e.getDatefin())  : "",
                    statut
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void emprunterDocument() {
        int row = tableDocs.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un document dans le catalogue.",
                "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int stock = Integer.parseInt(docsModel.getValueAt(row, 3).toString());
        if (stock <= 0) {
            JOptionPane.showMessageDialog(this, "Ce document est indisponible.",
                "Indisponible", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int isbn       = Integer.parseInt(docsModel.getValueAt(row, 0).toString());
        String titre   = docsModel.getValueAt(row, 1).toString();

        String dateRetourStr = SDF.format(new Date(System.currentTimeMillis() + 14L * 86400000));

        JLabel lblDateRetour = new JLabel(dateRetourStr);
        lblDateRetour.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblDateRetour.setForeground(new Color(43, 75, 140));

        JPanel dlg = new JPanel(new GridLayout(2, 2, 8, 8));
        dlg.add(new JLabel("Document :"));       dlg.add(new JLabel(titre));
        dlg.add(new JLabel("Date retour prévue :")); dlg.add(lblDateRetour);

        int res = JOptionPane.showConfirmDialog(this, dlg, "Confirmer l'emprunt",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            Date datePret   = new Date();
            Date dateRetour = SDF.parse(dateRetourStr);

            Adherent a = new Adherent(); a.setId(adherent.getId());
            Bibliothecaire b = new Bibliothecaire(); b.setId(1);

            Emprunt e = new Emprunt(0, datePret, dateRetour, null, a, b);
            e.setIsbn(isbn);

            new Empruntdao().enregistrerEmprunt(e);
            JOptionPane.showMessageDialog(this, "Emprunt enregistré avec succès !",
                "Succès", JOptionPane.INFORMATION_MESSAGE);
            chargerDocuments();
            chargerMesEmprunts();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void rafraichir() {
        chargerDocuments();
    }
    @Override
    public void rafraichirTout() {
        chargerDocuments();
        chargerMesEmprunts();
    }

    private void styleTable(JTable t) {
        t.setRowHeight(24);
        t.setFont(new Font("SansSerif", Font.PLAIN, 12));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setBackground(new Color(43, 75, 140));
        t.getTableHeader().setForeground(Color.WHITE);
        t.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        t.setGridColor(new Color(220, 220, 220));
        t.setSelectionBackground(new Color(173, 214, 255));
    }

    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(6, 14, 6, 14));
        return b;
    }
}