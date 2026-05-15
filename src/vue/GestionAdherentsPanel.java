package vue;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import dao.Adherentdao;
import projet.Adherent;

public class GestionAdherentsPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtUsername, txtPassword, txtAge, txtRecherche;
    private JLabel lblStatus;

    private static final String[] COLUMNS = {"ID", "Nom d'utilisateur", "Âge"};

    public GestionAdherentsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setBackground(Color.WHITE);
        initComponents();
        chargerDonnees();
    }

    private void initComponents() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(43, 75, 140)),
            "Informations adhérent", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("SansSerif", Font.BOLD, 12), new Color(43, 75, 140)));
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridy = 0; g.gridx = 0; formPanel.add(new JLabel("Nom d'utilisateur :"), g);
        g.gridx = 1; g.weightx = 0.4;
        txtUsername = new JTextField(); formPanel.add(txtUsername, g);

        g.gridx = 2; g.weightx = 0; formPanel.add(new JLabel("Mot de passe :"), g);
        g.gridx = 3; g.weightx = 0.4;
        txtPassword = new JTextField(); formPanel.add(txtPassword, g);

        g.gridy = 1; g.gridx = 0; g.weightx = 0; formPanel.add(new JLabel("Âge :"), g);
        g.gridx = 1; g.weightx = 0.4;
        txtAge = new JTextField(); formPanel.add(txtAge, g);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.add(new JLabel("Rechercher :"));
        txtRecherche = new JTextField(22);
        searchPanel.add(txtRecherche);
        JButton btnSearch = btn("Rechercher", new Color(43, 75, 140));
        JButton btnReset  = btn("Tout afficher", new Color(100, 100, 100));
        searchPanel.add(btnSearch); searchPanel.add(btnReset);
        btnSearch.addActionListener(e -> rechercherAdherents());
        btnReset.addActionListener(e -> chargerDonnees());

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setBackground(new Color(43, 75, 140));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.setGridColor(new Color(220, 220, 220));
        table.setSelectionBackground(new Color(173, 214, 255));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    c.setBackground(Color.WHITE);
                }
                return c;
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) remplirFormulaire();
        });

        JScrollPane scroll = new JScrollPane(table);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        btnPanel.setBackground(Color.WHITE);
        JButton btnAjouter    = btn("Ajouter",      new Color(43, 75, 140));
        JButton btnModifier   = btn("Modifier",     new Color(180, 100, 0));
        JButton btnSupprimer  = btn("Supprimer",    new Color(180, 30, 30));
        JButton btnEnregistrer= btn("Enregistrer",  new Color(30, 130, 70));
        JButton btnFermer     = btn("Fermer",       new Color(100, 100, 100));
        btnPanel.add(btnAjouter); btnPanel.add(btnModifier);
        btnPanel.add(btnSupprimer); btnPanel.add(btnEnregistrer); btnPanel.add(btnFermer);

        btnAjouter.addActionListener(e -> viderFormulaire());
        btnModifier.addActionListener(e -> modeModif());
        btnSupprimer.addActionListener(e -> supprimerAdherent());
        btnEnregistrer.addActionListener(e -> enregistrerAdherent());
        btnFermer.addActionListener(e -> {
            Window w = SwingUtilities.getWindowAncestor(this);
            if (w != null) w.dispose();
        });

        lblStatus = new JLabel("Prêt");
        lblStatus.setFont(new Font("SansSerif", Font.ITALIC, 11));

        JPanel centrePanel = new JPanel(new BorderLayout(4, 4));
        centrePanel.setBackground(Color.WHITE);
        centrePanel.add(searchPanel, BorderLayout.NORTH);
        centrePanel.add(scroll,      BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(btnPanel,    BorderLayout.CENTER);
        bottomPanel.add(lblStatus,   BorderLayout.SOUTH);

        add(formPanel,   BorderLayout.NORTH);
        add(centrePanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void chargerDonnees() {
        tableModel.setRowCount(0);
        try {
            List<Adherent> list = Adherentdao.listerAdherents();
            for (Adherent a : list)
                tableModel.addRow(new Object[]{a.getId(), a.getUsername(), a.getAge()});
            lblStatus.setText(tableModel.getRowCount() + " adhérent(s) chargé(s)");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void rechercherAdherents() {
        String q = txtRecherche.getText().trim();
        try {
            List<Adherent> all = Adherentdao.listerAdherents();
            List<Adherent> filtre = Adherentdao.filtrerAdherents(all, q);
            tableModel.setRowCount(0);
            for (Adherent a : filtre)
                tableModel.addRow(new Object[]{a.getId(), a.getUsername(), a.getAge()});
            lblStatus.setText(filtre.size() + " résultat(s) pour : " + q);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void remplirFormulaire() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        txtUsername.setText(tableModel.getValueAt(row, 1).toString());
        txtAge.setText(tableModel.getValueAt(row, 2).toString());
        txtPassword.setText("");
    }

    private void viderFormulaire() {
        txtUsername.setText(""); txtPassword.setText("");
        txtAge.setText(""); 
        table.clearSelection();
        lblStatus.setText("Mode ajout — remplissez puis cliquez Enregistrer.");
    }

    private void modeModif() {
        if (table.getSelectedRow() < 0)
            JOptionPane.showMessageDialog(this, "Sélectionnez un adhérent.", "Info", JOptionPane.INFORMATION_MESSAGE);
        else lblStatus.setText("Mode modification.");
    }

    private void supprimerAdherent() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez un adhérent.", "Info", JOptionPane.INFORMATION_MESSAGE); return; }
        int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        if (JOptionPane.showConfirmDialog(this, "Supprimer l'adhérent #" + id + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                new Adherentdao().supprimerAdherent(id);
                tableModel.removeRow(row);
                viderFormulaire();
                lblStatus.setText("Adhérent supprimé.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void enregistrerAdherent() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();
        String ageStr   = txtAge.getText().trim();
        String statut   = "Actif"; 

        if (username.isEmpty() || ageStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nom d'utilisateur et âge obligatoires.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int age = Integer.parseInt(ageStr);
            int selectedRow = table.getSelectedRow();
            Adherentdao dao = new Adherentdao();

            if (selectedRow >= 0) {
                int id = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
                Adherent a = new Adherent(id, username, password.isEmpty() ? "unchanged" : password, age, statut);
                dao.modifierAdherent(a);
                JOptionPane.showMessageDialog(this, "Adhérent modifié.", "Succès", JOptionPane.INFORMATION_MESSAGE);
            } else {
                if (password.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Le mot de passe est obligatoire pour un nouvel adhérent.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                Adherent a = new Adherent(0, username, password, age, statut);
                dao.ajouterAdherent(a);
                JOptionPane.showMessageDialog(this, "Adhérent ajouté.", "Succès", JOptionPane.INFORMATION_MESSAGE);
            }
            viderFormulaire();
            chargerDonnees();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "L'âge doit être un nombre entier.", "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur BD : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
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