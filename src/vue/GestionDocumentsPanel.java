package vue;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.SQLException;
import dao.*;
import projet.*;

public class GestionDocumentsPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtISBN, txtTitre, txtStock, txtAnnePub, txtMotCle, txtNbPage, txtSpecifique;
    private JComboBox<String> cboType;
    private JLabel lblSpecifique;
    private JTextField txtRecherche;
    private JLabel lblStatus;

    private static final String[] COLUMNS = {"ISBN", "Titre", "Type", "Stock", "Année pub.", "Mot clé", "Nb pages"};

    public GestionDocumentsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setBackground(Color.WHITE);
        initComponents();
        chargerDonnees();
    }

    private void initComponents() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(43, 75, 140), 1),
            "Informations du document", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("SansSerif", Font.BOLD, 12), new Color(43, 75, 140)));
        formPanel.setBackground(Color.WHITE);

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 8, 4, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridy = 0; g.gridx = 0; g.weightx = 0;
        formPanel.add(new JLabel("Type :"), g);
        g.gridx = 1; g.weightx = 0.4;
        cboType = new JComboBox<>(new String[]{
            "LivreFiction", "LivresLitteraires", "LivreDocumentaire",
            "LivreEnfant", "LivreScolaire", "Dictionnaire"});
        formPanel.add(cboType, g);
        g.gridx = 2; g.weightx = 0;
        formPanel.add(new JLabel("ISBN :"), g);
        g.gridx = 3; g.weightx = 0.4;
        txtISBN = new JTextField(14);
        txtISBN.setEditable(false);
        txtISBN.setBackground(new Color(240, 240, 240));
        formPanel.add(txtISBN, g);

        g.gridy = 1; g.gridx = 0; g.weightx = 0;
        formPanel.add(new JLabel("Titre :"), g);
        g.gridx = 1; g.weightx = 0.4;
        txtTitre = new JTextField();
        formPanel.add(txtTitre, g);
        g.gridx = 2; g.weightx = 0;
        formPanel.add(new JLabel("Stock :"), g);
        g.gridx = 3; g.weightx = 0.4;
        txtStock = new JTextField(6);
        formPanel.add(txtStock, g);

        g.gridy = 2; g.gridx = 0;
        formPanel.add(new JLabel("Année pub. :"), g);
        g.gridx = 1;
        txtAnnePub = new JTextField();
        txtAnnePub.setToolTipText("Entrez l'année uniquement (ex: 2023)");
        formPanel.add(txtAnnePub, g);
        g.gridx = 2;
        formPanel.add(new JLabel("Nb. pages :"), g);
        g.gridx = 3;
        txtNbPage = new JTextField(6);
        formPanel.add(txtNbPage, g);

        g.gridy = 3; g.gridx = 0;
        formPanel.add(new JLabel("Mot clé :"), g);
        g.gridx = 1;
        txtMotCle = new JTextField();
        formPanel.add(txtMotCle, g);
        g.gridx = 2;
        lblSpecifique = new JLabel("Genre/Auteur/Langue :");
        formPanel.add(lblSpecifique, g);
        g.gridx = 3;
        txtSpecifique = new JTextField();
        formPanel.add(txtSpecifique, g);

        cboType.addActionListener(e -> updateSpecifiqueLabel());
        updateSpecifiqueLabel();

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.add(new JLabel("Rechercher :"));
        txtRecherche = new JTextField(22);
        searchPanel.add(txtRecherche);
        JButton btnRecherche = createButton("Rechercher",   new Color(43, 75, 140));
        JButton btnReset     = createButton("Tout afficher", new Color(100, 100, 100));
        searchPanel.add(btnRecherche);
        searchPanel.add(btnReset);
        btnRecherche.addActionListener(e -> rechercherDocuments());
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
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) remplirFormulaire();
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        btnPanel.setBackground(Color.WHITE);
        JButton btnAjouter     = createButton("Ajouter",     new Color(43, 75, 140));
        JButton btnModifier    = createButton("Modifier",    new Color(180, 100, 0));
        JButton btnSupprimer   = createButton("Supprimer",   new Color(180, 30, 30));
        JButton btnEnregistrer = createButton("Enregistrer", new Color(30, 130, 70));
        JButton btnFermer      = createButton("Fermer",      new Color(100, 100, 100));
        btnPanel.add(btnAjouter); btnPanel.add(btnModifier);
        btnPanel.add(btnSupprimer); btnPanel.add(btnEnregistrer); btnPanel.add(btnFermer);

        btnAjouter.addActionListener(e    -> ajouterDocument());
        btnModifier.addActionListener(e   -> modifierDocument());
        btnSupprimer.addActionListener(e  -> supprimerDocument());
        btnEnregistrer.addActionListener(e-> enregistrerDocument());
        btnFermer.addActionListener(e -> {
            Window w = SwingUtilities.getWindowAncestor(this);
            if (w != null) w.dispose();
        });

        lblStatus = new JLabel("Prêt");
        lblStatus.setFont(new Font("SansSerif", Font.ITALIC, 11));
        lblStatus.setForeground(new Color(80, 80, 80));

        JPanel centrePanel = new JPanel(new BorderLayout(6, 6));
        centrePanel.setBackground(Color.WHITE);
        centrePanel.add(searchPanel, BorderLayout.NORTH);
        centrePanel.add(scrollPane,  BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(btnPanel,  BorderLayout.CENTER);
        bottomPanel.add(lblStatus, BorderLayout.SOUTH);

        add(formPanel,   BorderLayout.NORTH);
        add(centrePanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void updateSpecifiqueLabel() {
        String type = (String) cboType.getSelectedItem();
        switch (type) {
            case "LivreFiction":      lblSpecifique.setText("Genre / Auteur :"); break;
            case "LivresLitteraires": lblSpecifique.setText("Poète / Genre :"); break;
            case "LivreDocumentaire": lblSpecifique.setText("Domaine :"); break;
            case "LivreEnfant":       lblSpecifique.setText("Auteur :"); break;
            case "LivreScolaire":     lblSpecifique.setText("Année scolaire :"); break;
            case "Dictionnaire":      lblSpecifique.setText("Langue :"); break;
            default:                  lblSpecifique.setText("Spécifique :");
        }
    }

    private void chargerDonnees() {
        tableModel.setRowCount(0);
        try {
            for (LivreFiction d      : new LivreFictiondao().lister())
                tableModel.addRow(new Object[]{d.getISBN(), d.getTitre(), "LivreFiction",
                    d.getStock(), d.getAnnepub(), d.getMotCle(), d.getNbdepage()});

            for (LivresLitteraires d : new LivresLitterairesdao().lister())
                tableModel.addRow(new Object[]{d.getISBN(), d.getTitre(), "LivresLitteraires",
                    d.getStock(), d.getAnnepub(), d.getMotCle(), d.getNbdepage()});

            for (LivreDocumentaire d : new LivreDocumentairedao().lister())
                tableModel.addRow(new Object[]{d.getISBN(), d.getTitre(), "LivreDocumentaire",
                    d.getStock(), d.getAnnepub(), d.getMotCle(), d.getNbdepage()});

            for (LivreEnfant d       : new LivreEnfantdao().lister())
                tableModel.addRow(new Object[]{d.getISBN(), d.getTitre(), "LivreEnfant",
                    d.getStock(), d.getAnnepub(), d.getMotCle(), d.getNbdepage()});

            for (LivreScolaire d     : new LivreScolairedao().lister())
                tableModel.addRow(new Object[]{d.getISBN(), d.getTitre(), "LivreScolaire",
                    d.getStock(), d.getAnnepub(), d.getMotCle(), d.getNbdepage()});

            for (Dictionnaire d      : new Dictionnairedao().lister())
                tableModel.addRow(new Object[]{d.getISBN(), d.getTitre(), "Dictionnaire",
                    d.getStock(), d.getAnnepub(), d.getMotCle(), d.getNbdepage()});

            lblStatus.setText(tableModel.getRowCount() + " document(s) chargé(s)");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur lors du chargement : " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void rechercherDocuments() {
        String q = txtRecherche.getText().trim().toLowerCase();
        if (q.isEmpty()) { chargerDonnees(); return; }
        chargerDonnees(); // reload first, then filter
        for (int i = tableModel.getRowCount() - 1; i >= 0; i--) {
            String titre  = tableModel.getValueAt(i, 1).toString().toLowerCase();
            String type   = tableModel.getValueAt(i, 2).toString().toLowerCase();
            String motCle = tableModel.getValueAt(i, 5).toString().toLowerCase();
            if (!titre.contains(q) && !type.contains(q) && !motCle.contains(q))
                tableModel.removeRow(i);
        }
        lblStatus.setText(tableModel.getRowCount() + " résultat(s) pour : " + q);
    }

    private void remplirFormulaire() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        txtISBN.setText(tableModel.getValueAt(row, 0).toString());
        txtTitre.setText(tableModel.getValueAt(row, 1).toString());
        cboType.setSelectedItem(tableModel.getValueAt(row, 2).toString());
        txtStock.setText(tableModel.getValueAt(row, 3).toString());
        txtAnnePub.setText(tableModel.getValueAt(row, 4).toString()); // int → String direct
        txtMotCle.setText(tableModel.getValueAt(row, 5).toString());
        txtNbPage.setText(tableModel.getValueAt(row, 6).toString());
        txtSpecifique.setText("");
    }

    private void viderFormulaire() {
        txtISBN.setText(""); txtTitre.setText(""); txtStock.setText("");
        txtAnnePub.setText(""); txtMotCle.setText(""); txtNbPage.setText("");
        txtSpecifique.setText(""); table.clearSelection();
    }

    private boolean validerFormulaire() {
        if (txtTitre.getText().trim().isEmpty()
                || txtStock.getText().trim().isEmpty()
                || txtAnnePub.getText().trim().isEmpty()
                || txtNbPage.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Titre, Stock, Année et Nb.pages sont obligatoires.",
                "Validation", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void ajouterDocument() {
        viderFormulaire();
        lblStatus.setText("Mode ajout — remplissez le formulaire puis cliquez Enregistrer.");
    }

    private void modifierDocument() {
        if (table.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un document à modifier.",
                "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        lblStatus.setText("Mode modification — modifiez les champs puis cliquez Enregistrer.");
    }

    private void supprimerDocument() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un document à supprimer.",
                "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int isbn = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        if (JOptionPane.showConfirmDialog(this,
                "Supprimer le document ISBN " + isbn + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            try {
                new Documentdao().supprimerDocument(isbn);
                tableModel.removeRow(row);
                viderFormulaire();
                lblStatus.setText("Document supprimé.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void enregistrerDocument() {
        if (!validerFormulaire()) return;
        String type    = (String) cboType.getSelectedItem();
        String titre   = txtTitre.getText().trim();
        String motCle  = txtMotCle.getText().trim();
        String spec    = txtSpecifique.getText().trim();

        boolean modeModification = !txtISBN.getText().trim().isEmpty();

        try {
            int isbn   = modeModification ? Integer.parseInt(txtISBN.getText().trim()) : 0;
            int stock  = Integer.parseInt(txtStock.getText().trim());
            int annee  = Integer.parseInt(txtAnnePub.getText().trim());
            int nbPage = Integer.parseInt(txtNbPage.getText().trim());

            if (modeModification) {
                switch (type) {
                    case "LivreFiction": {
                        String[] parts = spec.split("/");
                        String genre  = parts.length > 0 ? parts[0].trim() : "";
                        String auteur = parts.length > 1 ? parts[1].trim() : "";
                        new LivreFictiondao().modifier(
                            new LivreFiction(isbn, titre, stock, annee, motCle, nbPage, genre, auteur));
                        break;
                    }
                    case "LivresLitteraires": {
                        String[] parts = spec.split("/");
                        String poete = parts.length > 0 ? parts[0].trim() : "";
                        String genre = parts.length > 1 ? parts[1].trim() : "";
                        new LivresLitterairesdao().modifier(
                            new LivresLitteraires(isbn, titre, stock, annee, motCle, nbPage, poete, genre));
                        break;
                    }
                    case "LivreDocumentaire":
                        new LivreDocumentairedao().modifier(
                            new LivreDocumentaire(isbn, titre, stock, annee, motCle, nbPage, spec));
                        break;
                    case "LivreEnfant":
                        new LivreEnfantdao().modifier(
                            new LivreEnfant(isbn, titre, stock, annee, motCle, nbPage, spec));
                        break;
                    case "LivreScolaire":
                        new LivreScolairedao().modifier(
                            new LivreScolaire(isbn, titre, stock, annee, motCle, nbPage, spec));
                        break;
                    case "Dictionnaire":
                        new Dictionnairedao().modifier(
                            new Dictionnaire(isbn, titre, stock, annee, motCle, nbPage, spec));
                        break;
                }
            } else {
                switch (type) {
                    case "LivreFiction": {
                        String[] parts = spec.split("/");
                        String genre  = parts.length > 0 ? parts[0].trim() : "";
                        String auteur = parts.length > 1 ? parts[1].trim() : "";
                        new LivreFictiondao().ajouter(
                            new LivreFiction(0, titre, stock, annee, motCle, nbPage, genre, auteur));
                        break;
                    }
                    case "LivresLitteraires": {
                        String[] parts = spec.split("/");
                        String poete = parts.length > 0 ? parts[0].trim() : "";
                        String genre = parts.length > 1 ? parts[1].trim() : "";
                        new LivresLitterairesdao().ajouter(
                            new LivresLitteraires(0, titre, stock, annee, motCle, nbPage, poete, genre));
                        break;
                    }
                    case "LivreDocumentaire":
                        new LivreDocumentairedao().ajouter(
                            new LivreDocumentaire(0, titre, stock, annee, motCle, nbPage, spec));
                        break;
                    case "LivreEnfant":
                        new LivreEnfantdao().ajouter(
                            new LivreEnfant(0, titre, stock, annee, motCle, nbPage, spec));
                        break;
                    case "LivreScolaire":
                        new LivreScolairedao().ajouter(
                            new LivreScolaire(0, titre, stock, annee, motCle, nbPage, spec));
                        break;
                    case "Dictionnaire":
                        new Dictionnairedao().ajouter(
                            new Dictionnaire(0, titre, stock, annee, motCle, nbPage, spec));
                        break;
                }
            }

            JOptionPane.showMessageDialog(this,
                modeModification ? "Document modifié avec succès." : "Document ajouté avec succès.",
                "Succès", JOptionPane.INFORMATION_MESSAGE);
            viderFormulaire();
            chargerDonnees();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Stock, Année et Nb.pages doivent être des nombres entiers.\nEx: Année → 2023",
                "Erreur de saisie", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur base de données : " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(6, 14, 6, 14));
        return btn;
    }
}