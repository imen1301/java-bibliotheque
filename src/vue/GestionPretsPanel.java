package vue;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import dao.Empruntdao;
import projet.Emprunt;
import projet.Adherent;
import projet.Bibliothecaire;

public class GestionPretsPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtIdPret, txtDatePret, txtDateFin, txtISBN, txtIdAdherent, txtIdBib;
    private JLabel lblStatus;
    private BibliothécaireMainFrame mainFrame;

    private static final String[] COLUMNS = {
        "ID Prêt", "Date prêt", "Date fin", "ISBN", "ID Adhérent", "ID Bibliothécaire", "Statut"
    };
    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");

    public GestionPretsPanel(BibliothécaireMainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setBackground(Color.WHITE);
        initComponents();
        chargerDonnees();
    }

    public void rafraichir() {
        chargerDonnees();
    }

    private void initComponents() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(43, 75, 140)),
            "Nouveau prêt", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("SansSerif", Font.BOLD, 12), new Color(43, 75, 140)));
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 8, 4, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        String[] labels = {
            "ID Prêt :", "Date prêt (yyyy-MM-dd) :", "Date fin (yyyy-MM-dd) :",
            "ISBN document :", "ID Adhérent :", "ID Bibliothécaire :"
        };
        txtIdPret     = new JTextField(8);
        txtIdPret.setEditable(false);
        txtIdPret.setBackground(new Color(220, 220, 220));
        txtIdPret.setToolTipText("Rempli automatiquement à la sélection");
        txtDatePret   = new JTextField(12);
        txtDateFin    = new JTextField(12);
        txtISBN       = new JTextField(14);
        txtIdAdherent = new JTextField(8);
        txtIdBib      = new JTextField(8);
        JTextField[] fields = {txtIdPret, txtDatePret, txtDateFin, txtISBN, txtIdAdherent, txtIdBib};

        for (int i = 0; i < labels.length; i++) {
            int col = (i % 2) * 2;
            int row = i / 2;
            g.gridy = row; g.gridx = col; g.weightx = 0;
            formPanel.add(new JLabel(labels[i]), g);
            g.gridx = col + 1; g.weightx = 0.4;
            formPanel.add(fields[i], g);
        }

        txtDatePret.setText(SDF.format(new Date()));

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    String statut = tableModel.getValueAt(row, 6).toString();
                    if ("En retard".equals(statut))      c.setBackground(new Color(255, 230, 230));
                    else if ("En cours".equals(statut))  c.setBackground(new Color(255, 250, 220));
                    else                                  c.setBackground(Color.WHITE);
                }
                return c;
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) remplirFormulaire();
        });

        JScrollPane scroll = new JScrollPane(table);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 2));
        legend.setBackground(Color.WHITE);
        legend.add(legendLabel("En retard", new Color(255, 230, 230)));
        legend.add(legendLabel("En cours",  new Color(255, 250, 220)));
        legend.add(legendLabel("OK",        Color.WHITE));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        btnPanel.setBackground(Color.WHITE);
        JButton btnAjouter     = btn("Ajouter",     new Color(43, 75, 140));
        JButton btnModifier    = btn("Modifier",    new Color(180, 100, 0));
        JButton btnSupprimer   = btn("Supprimer",   new Color(180, 30, 30));
        JButton btnEnregistrer = btn("Enregistrer", new Color(30, 130, 70));
        JButton btnFermer      = btn("Fermer",      new Color(100, 100, 100));
        btnPanel.add(btnAjouter);
        btnPanel.add(btnModifier);
        btnPanel.add(btnSupprimer);
        btnPanel.add(btnEnregistrer);
        btnPanel.add(btnFermer);

        btnAjouter.addActionListener(e -> viderFormulaire());
        btnModifier.addActionListener(e -> modePret());
        btnSupprimer.addActionListener(e -> supprimerPret());
        btnEnregistrer.addActionListener(e -> enregistrerPret());
        btnFermer.addActionListener(e -> {
            Window w = SwingUtilities.getWindowAncestor(this);
            if (w != null) w.dispose();
        });

        lblStatus = new JLabel("Prêt");
        lblStatus.setFont(new Font("SansSerif", Font.ITALIC, 11));

        JPanel centrePanel = new JPanel(new BorderLayout(4, 4));
        centrePanel.setBackground(Color.WHITE);
        centrePanel.add(legend, BorderLayout.NORTH);
        centrePanel.add(scroll, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(btnPanel,  BorderLayout.CENTER);
        bottomPanel.add(lblStatus, BorderLayout.SOUTH);

        add(formPanel,   BorderLayout.NORTH);
        add(centrePanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JLabel legendLabel(String text, Color bg) {
        JLabel lbl = new JLabel("  " + text + "  ");
        lbl.setOpaque(true);
        lbl.setBackground(bg);
        lbl.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 11));
        return lbl;
    }

    private void chargerDonnees() {
        tableModel.setRowCount(0);
        try {
            List<Emprunt> emprunts = new Empruntdao().listerEmprunts();
            Date today = new Date();
            for (Emprunt e : emprunts) {
                String statut = (e.getDatefin() != null && e.getDatefin().before(today))
                    ? "En retard" : "En cours";
                tableModel.addRow(new Object[]{
                    e.getIdPret(),
                    e.getDatePret() != null ? SDF.format(e.getDatePret()) : "",
                    e.getDatefin()  != null ? SDF.format(e.getDatefin())  : "",
                    e.getIsbn(),
                    e.getAdherentId(),
                    e.getBibliothecaireId(),
                    statut
                });
            }
            lblStatus.setText(tableModel.getRowCount() + " prêt(s) chargé(s)");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void remplirFormulaire() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        txtIdPret.setText(tableModel.getValueAt(row, 0).toString());
        txtDatePret.setText(tableModel.getValueAt(row, 1).toString());
        txtDateFin.setText(tableModel.getValueAt(row, 2).toString());
        txtISBN.setText(tableModel.getValueAt(row, 3).toString());
        txtIdAdherent.setText(tableModel.getValueAt(row, 4).toString());
        txtIdBib.setText(tableModel.getValueAt(row, 5).toString());
    }

    private void viderFormulaire() {
        txtIdPret.setText("");
        txtDatePret.setText(SDF.format(new Date()));
        txtDateFin.setText("");
        txtISBN.setText("");
        txtIdAdherent.setText("");
        txtIdBib.setText("");
        table.clearSelection();
        lblStatus.setText("Mode ajout — remplissez et cliquez Enregistrer.");
    }

    private void modePret() {
        if (table.getSelectedRow() < 0)
            JOptionPane.showMessageDialog(this,
                "Sélectionnez un prêt.", "Info", JOptionPane.INFORMATION_MESSAGE);
        else
            lblStatus.setText("Mode modification — modifiez puis cliquez Enregistrer.");
    }

    private void supprimerPret() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                "Sélectionnez un prêt.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        if (JOptionPane.showConfirmDialog(this,
                "Supprimer le prêt #" + id + " ?\nLe stock du document sera remis à jour.",
                "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                new Empruntdao().supprimerEmprunt(id);
                viderFormulaire();
                lblStatus.setText("Prêt #" + id + " supprimé. Stock remis à jour.");
                mainFrame.rafraichirTout(); // ← rafraîchit les deux panels
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this,
                    "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void enregistrerPret() {
        try {
            Date datePret = SDF.parse(txtDatePret.getText().trim());
            Date dateFin  = SDF.parse(txtDateFin.getText().trim());
            int isbn  = Integer.parseInt(txtISBN.getText().trim());
            int idAdh = Integer.parseInt(txtIdAdherent.getText().trim());
            int idBib = Integer.parseInt(txtIdBib.getText().trim());

            if (!dateFin.after(datePret)) {
                JOptionPane.showMessageDialog(this,
                    "La date de fin doit être après la date de prêt.",
                    "Erreur de saisie", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Adherent a = new Adherent(); a.setId(idAdh);
            Bibliothecaire b = new Bibliothecaire(); b.setId(idBib);

            String idStr = txtIdPret.getText().trim();
            Empruntdao dao = new Empruntdao();

            if (!idStr.isEmpty()) {
                int idPret = Integer.parseInt(idStr);
                Emprunt e = new Emprunt(idPret, datePret, dateFin, null, a, b);
                e.setIsbn(isbn);
                dao.modifierEmprunt(e);
                JOptionPane.showMessageDialog(this,
                    "Prêt modifié avec succès.", "Succès", JOptionPane.INFORMATION_MESSAGE);
            } else {
                Emprunt e = new Emprunt(0, datePret, dateFin, null, a, b);
                e.setIsbn(isbn);
                dao.enregistrerEmprunt(e);
                JOptionPane.showMessageDialog(this,
                    "Prêt enregistré. Stock mis à jour (-1).", "Succès", JOptionPane.INFORMATION_MESSAGE);
            }

            viderFormulaire();
            mainFrame.rafraichirTout(); // ← rafraîchit les deux panels

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "ISBN, ID Adhérent et ID Bibliothécaire doivent être des nombres entiers.",
                "Erreur de saisie", JOptionPane.WARNING_MESSAGE);
        } catch (java.text.ParseException ex) {
            JOptionPane.showMessageDialog(this,
                "Format de date invalide. Utilisez : yyyy-MM-dd",
                "Erreur de saisie", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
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
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(6, 14, 6, 14));
        return b;
    }
}