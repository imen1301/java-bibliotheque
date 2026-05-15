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

public class GestionRetoursPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtIdPret, txtDateRetour, txtPenalite;
    private JComboBox<String> cboEtat;
    private JLabel lblStatus;
    private BibliothécaireMainFrame mainFrame;

    private static final String[] COLUMNS = {
        "ID Prêt", "Date prêt", "Date fin prévue", "ISBN", "ID Adhérent", "Jours retard", "Statut"
    };
    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");

    public GestionRetoursPanel(BibliothécaireMainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setBackground(Color.WHITE);
        initComponents();
        chargerRetours();
    }

    public void rafraichir() {
        chargerRetours();
    }

    private void initComponents() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(43, 75, 140)),
            "Validation du retour", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("SansSerif", Font.BOLD, 12), new Color(43, 75, 140)));
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridy = 0; g.gridx = 0; g.weightx = 0;
        formPanel.add(new JLabel("ID Prêt :"), g);
        g.gridx = 1; g.weightx = 0.3;
        txtIdPret = new JTextField(8);
        txtIdPret.setEditable(false);
        txtIdPret.setBackground(new Color(220, 220, 220));
        formPanel.add(txtIdPret, g);

        g.gridx = 2; g.weightx = 0;
        formPanel.add(new JLabel("Date retour réelle :"), g);
        g.gridx = 3; g.weightx = 0.3;
        txtDateRetour = new JTextField(SDF.format(new Date()), 12);
        formPanel.add(txtDateRetour, g);

        g.gridy = 1; g.gridx = 0; g.weightx = 0;
        formPanel.add(new JLabel("État document :"), g);
        g.gridx = 1; g.weightx = 0.3;
        cboEtat = new JComboBox<>(new String[]{"Bon état", "Abîmé", "Perdu"});
        cboEtat.addActionListener(e -> recalculerPenalite());
        formPanel.add(cboEtat, g);

        g.gridx = 2; g.weightx = 0;
        formPanel.add(new JLabel("Pénalité (DT) :"), g);
        g.gridx = 3; g.weightx = 0.3;
        txtPenalite = new JTextField("0.00", 8);
        formPanel.add(txtPenalite, g);

        g.gridy = 2; g.gridx = 0; g.gridwidth = 4; g.weightx = 1;
        JLabel hint = new JLabel(
            "  Sélectionnez un prêt dans la liste, choisissez l'état du document, puis cliquez 'Valider retour'.");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hint.setForeground(new Color(100, 100, 100));
        formPanel.add(hint, g);
        g.gridwidth = 1;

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
                    Object joursObj = tableModel.getValueAt(row, 5);
                    int jours = joursObj != null ? Integer.parseInt(joursObj.toString()) : 0;
                    c.setBackground(jours > 0
                        ? new Color(255, 220, 220)
                        : new Color(220, 255, 220));
                }
                return c;
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                txtIdPret.setText(tableModel.getValueAt(row, 0).toString());
                recalculerPenalite();
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        // ── BOUTONS ──
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        btnPanel.setBackground(Color.WHITE);
        JButton btnValider  = btn("Valider retour",   new Color(30, 130, 70));
        JButton btnPenalite = btn("Imposer pénalité", new Color(180, 80, 0));
        JButton btnFermer   = btn("Fermer",           new Color(100, 100, 100));
        btnPanel.add(btnValider);
        btnPanel.add(btnPenalite);
        btnPanel.add(btnFermer);

        btnValider.addActionListener(e -> validerRetour());
        btnPenalite.addActionListener(e -> imposerPenalite());
        btnFermer.addActionListener(e -> {
            Window w = SwingUtilities.getWindowAncestor(this);
            if (w != null) w.dispose();
        });

        lblStatus = new JLabel("Prêts en cours chargés.");
        lblStatus.setFont(new Font("SansSerif", Font.ITALIC, 11));

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(btnPanel, BorderLayout.CENTER);
        bottomPanel.add(lblStatus, BorderLayout.SOUTH);

        add(formPanel,   BorderLayout.NORTH);
        add(scroll,      BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void recalculerPenalite() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int jours = Integer.parseInt(tableModel.getValueAt(row, 5).toString());
        String etat = (String) cboEtat.getSelectedItem();
        double penalite = jours * 1.0;
        if ("Abîmé".equals(etat)) penalite += 20.0;
        if ("Perdu".equals(etat)) penalite += 50.0;
        txtPenalite.setText(String.format("%.2f", penalite));
    }

    private void chargerRetours() {
        tableModel.setRowCount(0);
        try {
            List<Emprunt> list = new Empruntdao().listerEmprunts();
            Date today = new Date();
            int enRetard = 0;
            for (Emprunt e : list) {
                long jours = 0;
                if (e.getDatefin() != null && e.getDatefin().before(today)) {
                    jours = (today.getTime() - e.getDatefin().getTime()) / (1000L * 60 * 60 * 24);
                    enRetard++;
                }
                tableModel.addRow(new Object[]{
                    e.getIdPret(),
                    e.getDatePret() != null ? SDF.format(e.getDatePret()) : "",
                    e.getDatefin()  != null ? SDF.format(e.getDatefin())  : "",
                    e.getIsbn(),
                    e.getAdherentId(),
                    jours,
                    jours > 0 ? "En retard" : "OK"
                });
            }
            lblStatus.setText(tableModel.getRowCount() + " prêt(s) actif(s) — " + enRetard + " en retard");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Erreur chargement : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void validerRetour() {
        String idStr = txtIdPret.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Sélectionnez un prêt dans la liste.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String etat     = (String) cboEtat.getSelectedItem();
        String penalite = txtPenalite.getText().trim();

        if ("Perdu".equals(etat)) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Le document est marqué comme PERDU.\n" +
                "Le stock ne sera PAS remis et une pénalité de " + penalite + " DT sera appliquée.\n\n" +
                "Confirmer ?",
                "Document perdu", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) return;
        }

        try {
            int idPret = Integer.parseInt(idStr);
            new Empruntdao().validerRetour(idPret, etat);

            String msg = "Retour du prêt #" + idPret + " validé.\n"
                + "État document : " + etat + "\n"
                + "Pénalité appliquée : " + penalite + " DT\n"
                + (!"Perdu".equals(etat)
                    ? "Stock du document remis à jour (+1)."
                    : "Stock NON remis (document perdu).");

            JOptionPane.showMessageDialog(this, msg, "Retour validé", JOptionPane.INFORMATION_MESSAGE);

            txtIdPret.setText("");
            txtPenalite.setText("0.00");
            cboEtat.setSelectedIndex(0);

            chargerRetours();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "ID Prêt invalide.", "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Nouvelle méthode : imposer une pénalité manuelle ──
    private void imposerPenalite() {
        String idStr = txtIdPret.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Sélectionnez un prêt dans la liste avant d'imposer une pénalité.",
                "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Vérifier / récupérer le montant saisi
        double montant;
        try {
            montant = Double.parseDouble(txtPenalite.getText().trim().replace(",", "."));
            if (montant < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Montant de pénalité invalide. Veuillez saisir un nombre positif.",
                "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Permettre de saisir un montant personnalisé
        String saisie = (String) JOptionPane.showInputDialog(
            this,
            "Montant de la pénalité à imposer pour le prêt #" + idStr + " (DT) :",
            "Imposer une pénalité",
            JOptionPane.PLAIN_MESSAGE,
            null, null,
            String.format("%.2f", montant));

        if (saisie == null) return; // annulé

        try {
            double montantFinal = Double.parseDouble(saisie.trim().replace(",", "."));
            if (montantFinal < 0) throw new NumberFormatException();

            int idPret = Integer.parseInt(idStr);

            // Appel DAO pour enregistrer la pénalité
            new Empruntdao().imposerPenalite(idPret, montantFinal);

            JOptionPane.showMessageDialog(this,
                "Pénalité de " + String.format("%.2f", montantFinal) + " DT imposée avec succès\n"
                + "pour le prêt #" + idPret + ".",
                "Pénalité imposée", JOptionPane.INFORMATION_MESSAGE);

            txtPenalite.setText(String.format("%.2f", montantFinal));
            lblStatus.setText("Pénalité de " + String.format("%.2f", montantFinal)
                + " DT imposée au prêt #" + idPret + ".");

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Montant invalide. Veuillez saisir un nombre positif.",
                "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                "Erreur lors de l'enregistrement de la pénalité : " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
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