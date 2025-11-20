package com.expense.ui;

import com.expense.model.ReportSummary;
import com.expense.model.Transaction;
import com.expense.model.TransactionType;
import com.expense.service.ReportGenerator;
import com.expense.service.TransactionManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ExpenseTrackerUI extends JFrame {

    private final TransactionManager transactionManager = new TransactionManager();
    private final ReportGenerator reportGenerator = new ReportGenerator(transactionManager);

    private final JLabel balanceLabel = new JLabel("₹0.00");
    private final JLabel incomeLabel = new JLabel("₹0.00");
    private final JLabel expenseLabel = new JLabel("₹0.00");
    private final DefaultTableModel tableModel = createTableModel();
    private final JPanel reportCardsPanel = new JPanel();

    private JComboBox<TransactionType> typeCombo;
    private JComboBox<String> categoryCombo;
    private JTextField amountField;
    private JSpinner dateSpinner;
    private JTextArea noteArea;

    private final SimpleDateFormat dateFormatter = new SimpleDateFormat("dd MMM yyyy");
    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));

    public ExpenseTrackerUI() {
        super("Stylish Expense Tracker");
        configureLookAndFeel();
        initializeUi();
    }

    private void configureLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
    }

    private void initializeUi() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);

        refreshTable();
        refreshSummaries();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(34, 45, 65));
        header.setBorder(new EmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("Expense Tracker");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 28f));

        JLabel subtitle = new JLabel("Monitor your spending, stay on budget, and plan ahead.");
        subtitle.setForeground(new Color(200, 210, 225));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(subtitle);

        header.add(textPanel, BorderLayout.WEST);

        return header;
    }

    private JPanel buildContent() {
        JPanel content = new JPanel(new BorderLayout(20, 20));
        content.setBorder(new EmptyBorder(20, 30, 30, 30));
        content.setBackground(new Color(244, 246, 250));

        content.add(buildSummaryPanel(), BorderLayout.WEST);
        content.add(buildMainPanel(), BorderLayout.CENTER);

        return content;
    }

    private JPanel buildSummaryPanel() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(260, 0));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        panel.add(createStatCard("Current Balance", balanceLabel, new Color(52, 152, 219)));
        panel.add(Box.createVerticalStrut(20));
        panel.add(createStatCard("Total Income", incomeLabel, new Color(46, 204, 113)));
        panel.add(Box.createVerticalStrut(20));
        panel.add(createStatCard("Total Expenses", expenseLabel, new Color(231, 76, 60)));

        return panel;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(235, 235, 235)),
                new EmptyBorder(16, 16, 16, 16)
        ));

        JLabel cardTitle = new JLabel(title);
        cardTitle.setFont(cardTitle.getFont().deriveFont(Font.BOLD, 16f));
        cardTitle.setForeground(new Color(90, 98, 110));

        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 24f));
        valueLabel.setForeground(accentColor.darker());

        card.add(cardTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JPanel buildMainPanel() {
        JPanel wrapper = new JPanel(new BorderLayout(20, 20));
        wrapper.setOpaque(false);

        wrapper.add(buildFormPanel(), BorderLayout.NORTH);
        wrapper.add(buildTablePanel(), BorderLayout.CENTER);
        wrapper.add(buildReportPanel(), BorderLayout.SOUTH);

        return wrapper;
    }

    private JPanel buildFormPanel() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(235, 235, 235)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        typeCombo = new JComboBox<>(TransactionType.values());
        categoryCombo = new JComboBox<>(new DefaultComboBoxModel<>(new String[]{
                "Food", "Rent", "Entertainment", "Utilities", "Travel", "Shopping", "Other"
        }));
        amountField = new JTextField();

        SpinnerDateModel dateModel = new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH);
        dateSpinner = new JSpinner(dateModel);
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "dd MMM yyyy"));

        noteArea = new JTextArea(3, 20);
        noteArea.setLineWrap(true);
        noteArea.setWrapStyleWord(true);

        JButton addButton = new JButton("Add Transaction");
        addButton.setBackground(new Color(52, 152, 219));
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.addActionListener(e -> handleAddTransaction());

        int row = 0;
        addFormRow(formPanel, gbc, row++, "Type", typeCombo);
        addFormRow(formPanel, gbc, row++, "Category", categoryCombo);
        addFormRow(formPanel, gbc, row++, "Amount", amountField);
        addFormRow(formPanel, gbc, row++, "Date", dateSpinner);
        addFormRow(formPanel, gbc, row++, "Notes", new JScrollPane(noteArea));

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        formPanel.add(addButton, gbc);

        return formPanel;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String labelText, java.awt.Component component) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        JLabel label = new JLabel(labelText);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.gridy = row;
        panel.add(component, gbc);
    }

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(235, 235, 235)),
                new EmptyBorder(10, 10, 10, 10)
        ));

        JTable table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        panel.add(new JLabel("Transaction History"), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    private DefaultTableModel createTableModel() {
        return new DefaultTableModel(new Object[]{"Type", "Category", "Amount", "Date", "Notes"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel buildReportPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JPanel cardWrapper = new JPanel();
        cardWrapper.setBackground(Color.WHITE);
        cardWrapper.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(235, 235, 235)),
                new EmptyBorder(16, 16, 16, 16)
        ));
        cardWrapper.setLayout(new BorderLayout(10, 10));

        JLabel title = new JLabel("Reports");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));

        reportCardsPanel.setOpaque(false);
        reportCardsPanel.setLayout(new GridBagLayout());

        cardWrapper.add(title, BorderLayout.NORTH);
        cardWrapper.add(reportCardsPanel, BorderLayout.CENTER);

        panel.add(cardWrapper, BorderLayout.CENTER);

        return panel;
    }

    private void handleAddTransaction() {
        try {
            TransactionType type = (TransactionType) typeCombo.getSelectedItem();
            String category = (String) categoryCombo.getSelectedItem();
            BigDecimal amount = new BigDecimal(amountField.getText().trim());

            Date selectedDate = (Date) dateSpinner.getValue();
            LocalDate date = selectedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            String notes = noteArea.getText().trim();

            Transaction transaction = new Transaction(type, category, amount, date, notes);
            transactionManager.add(transaction);

            amountField.setText("");
            noteArea.setText("");

            refreshTable();
            refreshSummaries();
        } catch (NumberFormatException ex) {
            UIManager.getLookAndFeel().provideErrorFeedback(this);
        }
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Transaction> transactions = transactionManager.listAll();
        for (Transaction transaction : transactions) {
            tableModel.addRow(new Object[]{
                    transaction.getType(),
                    transaction.getCategory(),
                    currencyFormatter.format(transaction.getAmount()),
                    dateFormatter.format(Date.from(transaction.getDate().atStartOfDay(ZoneId.systemDefault()).toInstant())),
                    transaction.getNotes()
            });
        }
    }

    private void refreshSummaries() {
        BigDecimal balance = transactionManager.calculateBalance();
        balanceLabel.setText(currencyFormatter.format(balance));

        BigDecimal totalIncome = transactionManager.listAll().stream()
                .filter(t -> t.getType() == TransactionType.INCOME)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalExpense = transactionManager.listAll().stream()
                .filter(t -> t.getType() == TransactionType.EXPENSE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        incomeLabel.setText(currencyFormatter.format(totalIncome));
        expenseLabel.setText(currencyFormatter.format(totalExpense));

        updateReports();
    }

    private void updateReports() {
        reportCardsPanel.removeAll();
        List<ReportSummary> summaries = reportGenerator.buildPeriodReports(LocalDate.now());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        for (int i = 0; i < summaries.size(); i++) {
            gbc.gridx = i;
            gbc.gridy = 0;
            reportCardsPanel.add(createReportCard(summaries.get(i)), gbc);
        }

        reportCardsPanel.revalidate();
        reportCardsPanel.repaint();
    }

    private JPanel createReportCard(ReportSummary summary) {
        JPanel card = new JPanel();
        card.setPreferredSize(new Dimension(210, 130));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 225)),
                new EmptyBorder(12, 12, 12, 12)
        ));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel label = new JLabel(summary.getLabel());
        label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));

        JLabel period = new JLabel(dateFormatter.format(Date.from(summary.getFromDate().atStartOfDay(ZoneId.systemDefault()).toInstant())) +
                " - " +
                dateFormatter.format(Date.from(summary.getToDate().atStartOfDay(ZoneId.systemDefault()).toInstant())));
        period.setFont(period.getFont().deriveFont(11f));
        period.setForeground(new Color(120, 120, 130));

        JLabel incomeText = new JLabel("Income: " + currencyFormatter.format(summary.getTotalIncome()));
        JLabel expenseText = new JLabel("Expense: " + currencyFormatter.format(summary.getTotalExpense()));
        JLabel netText = new JLabel("Net: " + currencyFormatter.format(summary.getNet()));
        netText.setFont(netText.getFont().deriveFont(Font.BOLD));
        netText.setForeground(summary.getNet().signum() >= 0 ? new Color(39, 174, 96) : new Color(192, 57, 43));

        card.add(label);
        card.add(period);
        card.add(Box.createVerticalStrut(8));
        card.add(incomeText);
        card.add(expenseText);
        card.add(Box.createVerticalStrut(8));
        card.add(netText);

        return card;
    }

    public static void showUi() {
        SwingUtilities.invokeLater(() -> new ExpenseTrackerUI().setVisible(true));
    }
}

