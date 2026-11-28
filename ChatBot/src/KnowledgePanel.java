import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;

/** View the training data, delete entries and teach the bot new question/answer pairs. */
public class KnowledgePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final ChatBot bot;
    private final Runnable onChanged;

    private final JTextField txtSearch = new JTextField();
    private final JComboBox<String> cmbCategory = new JComboBox<>();
    private final JTextArea txtQuestions = new JTextArea(3, 20);
    private final JTextArea txtAnswer = new JTextArea(4, 20);
    private final JLabel lblStatus = new JLabel(" ");

    private List<FaqEntry> rows = new ArrayList<>();
    private final AbstractTableModel model;
    private final JTable table;
    private final TableRowSorter<AbstractTableModel> sorter;

    public KnowledgePanel(ChatBot bot, Runnable onChanged) {
        this.bot = bot;
        this.onChanged = onChanged;
        setLayout(new BorderLayout(0, 10));
        setBackground(Theme.CARD);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        model = new AbstractTableModel() {
            private static final long serialVersionUID = 1L;
            private final String[] cols = {"Category", "Main question", "Answer"};
            public int getRowCount() { return rows.size(); }
            public int getColumnCount() { return 3; }
            public String getColumnName(int c) { return cols[c]; }
            public Object getValueAt(int r, int c) {
                FaqEntry e = rows.get(r);
                if (c == 0) return e.getCategory();
                if (c == 1) return e.getMainQuestion();
                return e.getAnswer().replace('\n', ' ');
            }
        };
        sorter = new TableRowSorter<>(model);

        table = new JTable(model);
        table.setRowSorter(sorter);
        table.setFont(Theme.SMALL);
        table.setRowHeight(26);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(Theme.SELECTION);
        table.setSelectionForeground(Theme.TEXT);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(Theme.BOLD);
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());
        table.setDefaultRenderer(Object.class, new CellRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);

        JPanel top = new JPanel(new BorderLayout(6, 0));
        top.setOpaque(false);
        JLabel searchLabel = new JLabel("Search:");
        searchLabel.setFont(Theme.BOLD);
        txtSearch.setFont(Theme.NORMAL);
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilter(); }
            public void removeUpdate(DocumentEvent e) { applyFilter(); }
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
        top.add(searchLabel, BorderLayout.WEST);
        top.add(txtSearch, BorderLayout.CENTER);
        FlatButton delete = new FlatButton("Delete", Theme.DANGER);
        delete.setPreferredSize(new Dimension(80, 28));
        delete.addActionListener(e -> deleteSelected());
        top.add(delete, BorderLayout.EAST);

        JPanel listPanel = new JPanel(new BorderLayout(0, 8));
        listPanel.setOpaque(false);
        listPanel.add(top, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        listPanel.add(scroll, BorderLayout.CENTER);
        add(listPanel, BorderLayout.CENTER);
        add(buildForm(), BorderLayout.SOUTH);
        refresh();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(0xF4F7FE));
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(2, 0, 2, 0);
        int row = 0;

        JLabel title = new JLabel("Teach the bot something new");
        title.setFont(Theme.HEADING);
        title.setForeground(Theme.PRIMARY);
        g.gridy = row++;
        form.add(title, g);

        g.gridy = row++;
        form.add(label("Category"), g);
        cmbCategory.setEditable(true);
        cmbCategory.setFont(Theme.NORMAL);
        g.gridy = row++;
        form.add(cmbCategory, g);

        g.gridy = row++;
        form.add(label("Question(s) - one per line (add different ways of asking)"), g);
        txtQuestions.setFont(Theme.NORMAL);
        txtQuestions.setLineWrap(true);
        txtQuestions.setWrapStyleWord(true);
        g.gridy = row++;
        form.add(new JScrollPane(txtQuestions), g);

        g.gridy = row++;
        form.add(label("Answer"), g);
        txtAnswer.setFont(Theme.NORMAL);
        txtAnswer.setLineWrap(true);
        txtAnswer.setWrapStyleWord(true);
        g.gridy = row++;
        form.add(new JScrollPane(txtAnswer), g);

        FlatButton add = new FlatButton("Add and Retrain", Theme.SUCCESS);
        add.setPreferredSize(new Dimension(150, 34));
        add.addActionListener(e -> addEntry());
        g.gridy = row++;
        g.fill = GridBagConstraints.NONE;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(8, 0, 2, 0);
        form.add(add, g);

        lblStatus.setFont(Theme.SMALL);
        lblStatus.setForeground(Theme.SUCCESS);
        g.gridy = row;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(2, 0, 0, 0);
        form.add(lblStatus, g);
        return form;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.SMALL);
        l.setForeground(Theme.TEXT_MUTED);
        return l;
    }

    // ------------------------------------------------------------- Behaviour

    public void refresh() {
        rows = new ArrayList<>(bot.getKnowledgeBase().getEntries());
        model.fireTableDataChanged();
        String current = (String) cmbCategory.getEditor().getItem();
        cmbCategory.setModel(new DefaultComboBoxModel<>(bot.getKnowledgeBase().getCategories().toArray(new String[0])));
        if (current != null && !current.isEmpty()) cmbCategory.setSelectedItem(current);
    }

    /** Used by the "Not helpful" flow: pre-fills the form with the question the bot failed on. */
    public void prefill(String question) {
        txtQuestions.setText(question);
        txtAnswer.setText("");
        lblStatus.setText(" ");
        txtAnswer.requestFocusInWindow();
    }

    private void applyFilter() {
        String t = txtSearch.getText().trim();
        sorter.setRowFilter(t.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(t)));
    }

    private void addEntry() {
        List<String> questions = new ArrayList<>();
        for (String line : txtQuestions.getText().split("\n")) {
            if (!line.trim().isEmpty()) questions.add(line.trim());
        }
        String answer = txtAnswer.getText().trim();
        String category = String.valueOf(cmbCategory.getEditor().getItem()).trim();
        if (questions.isEmpty() || answer.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter at least one question and an answer.",
                    "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            bot.teach(category, questions, answer);
            txtQuestions.setText("");
            txtAnswer.setText("");
            lblStatus.setForeground(Theme.SUCCESS);
            lblStatus.setText("Learned! The model was retrained with " + bot.getKnowledgeBase().size() + " answers.");
            refresh();
            onChanged.run();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save the knowledge base:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Select an entry in the table first.",
                    "Nothing selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        FaqEntry entry = rows.get(table.convertRowIndexToModel(viewRow));
        int choice = JOptionPane.showConfirmDialog(this, "Delete this answer?\n\n" + entry.getMainQuestion(),
                "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;
        try {
            bot.forget(entry);
            lblStatus.setForeground(Theme.WARNING);
            lblStatus.setText("Deleted. The model was retrained.");
            refresh();
            onChanged.run();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not save the knowledge base:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class CellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            setForeground(Theme.TEXT);
            if (!sel) setBackground(row % 2 == 0 ? Color.WHITE : Theme.STRIPE);
            setToolTipText(v == null ? null : "<html><body style='width:300px'>" + v + "</body></html>");
            return this;
        }
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            setBackground(Theme.NAVY);
            setForeground(Color.WHITE);
            setFont(Theme.BOLD);
            setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            return this;
        }
    }
}
