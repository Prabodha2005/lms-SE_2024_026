package lms.ui;

import lms.exception.DataAccessException;
import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.*;
import lms.service.LibraryController;
import lms.service.OverdueChecker;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private final LibraryController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField idField = new JTextField(12);
    private final JTextField titleField = new JTextField(12);
    private final JTextField detailField = new JTextField(12);
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Book", "DVD", "Magazine"});
    private final JComboBox<String> memberBox = new JComboBox<>();
    private final JButton addButton = new JButton("Add Item");
    private final JButton newMemberButton = new JButton("New Member...");
    private final JButton reportButton = new JButton("Loan Report");
    private final JButton historyButton = new JButton("Loan History");
    private final JButton importButton = new JButton("Import Sample Books");
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JButton borrowButton = new JButton("Borrow");
    private final JButton returnButton = new JButton("Return");
    private final JTextField searchField = new JTextField(16);
    private final JButton searchButton = new JButton("Search");
    private final JLabel statusLabel = new JLabel(" Ready");
    private final JLabel overdueLabel = new JLabel("Overdue: checking...");

    public MainFrame(LibraryController controller) {
        super("Library Management System");
        this.controller = controller;

        String[] columns = {"ID", "Title", "Type", "Detail", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);
        table.getColumnModel().getColumn(4).setPreferredWidth(190);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 8));
        form.setBorder(BorderFactory.createTitledBorder("New item"));
        form.add(new JLabel("Type:"));   form.add(typeBox);
        form.add(new JLabel("ID:"));     form.add(idField);
        form.add(new JLabel("Title:"));  form.add(titleField);
        form.add(new JLabel("Detail:")); form.add(detailField);
        form.add(new JLabel(""));        form.add(addButton);

        JPanel libraryPanel = new JPanel(new GridLayout(0, 1, 0, 6));
        libraryPanel.setBorder(BorderFactory.createTitledBorder("Library"));
        libraryPanel.add(newMemberButton);
        libraryPanel.add(reportButton);
        libraryPanel.add(historyButton);
        libraryPanel.add(importButton);

        JPanel westStack = new JPanel(new BorderLayout(0, 10));
        westStack.add(form, BorderLayout.NORTH);
        westStack.add(libraryPanel, BorderLayout.CENTER);

        JPanel west = new JPanel(new BorderLayout());
        west.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 4));
        west.add(westStack, BorderLayout.NORTH);

        JLabel heading = new JLabel("Library Management System", SwingConstants.CENTER);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 20f));
        heading.setBorder(BorderFactory.createEmptyBorder(10, 0, 6, 0));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        searchBar.add(new JLabel("Search:"));
        searchBar.add(searchField);
        searchBar.add(searchButton);

        JPanel north = new JPanel(new BorderLayout());
        north.add(heading, BorderLayout.NORTH);
        north.add(searchBar, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        buttons.add(new JLabel("Member:"));
        buttons.add(memberBox);
        buttons.add(borrowButton);
        buttons.add(returnButton);

        progressBar.setStringPainted(true);
        progressBar.setVisible(false);
        JPanel middle = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 6));
        middle.add(overdueLabel);
        middle.add(progressBar);

        JPanel south = new JPanel(new BorderLayout());
        south.add(statusLabel, BorderLayout.WEST);
        south.add(middle, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.EAST);

        setLayout(new BorderLayout());
        add(north, BorderLayout.NORTH);
        add(west, BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        wireEvents();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 480);
        setLocationRelativeTo(null);

        loadMembers();
        refreshTable();

        OverdueChecker.start(controller, 3000, count ->
                SwingUtilities.invokeLater(() -> overdueLabel.setText(
                        "Overdue (>" + LibraryController.loanDays() + " days): " + count)));
    }

    private void wireEvents() {
        addButton.addActionListener(e -> onAdd());
        newMemberButton.addActionListener(e -> onNewMember());
        borrowButton.addActionListener(e -> onBorrow());
        returnButton.addActionListener(e -> onReturn());
        searchButton.addActionListener(e -> refreshTable());
        searchField.addActionListener(e -> refreshTable());
        reportButton.addActionListener(e -> onReport());
        historyButton.addActionListener(e -> onHistory());
        importButton.addActionListener(e -> onImport());
    }

    private void onAdd() {
        try {
            controller.addItem(
                    (String) typeBox.getSelectedItem(),
                    idField.getText().trim(),
                    titleField.getText(),
                    detailField.getText()
            );
            setStatus("Added " + titleField.getText().trim());
            idField.setText("");
            titleField.setText("");
            detailField.setText("");
            refreshTable();
        } catch (IllegalArgumentException | DataAccessException ex) {
            showError("Cannot add item", ex.getMessage());
        }
    }

    private void onNewMember() {
        JComboBox<String> memberTypeBox = new JComboBox<>(new String[]{"Student", "Staff"});
        JTextField memberIdField = new JTextField(12);
        JTextField memberNameField = new JTextField(12);

        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 8));
        panel.add(new JLabel("Type:")); panel.add(memberTypeBox);
        panel.add(new JLabel("ID:"));   panel.add(memberIdField);
        panel.add(new JLabel("Name:")); panel.add(memberNameField);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "New Member", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            String name = memberNameField.getText().trim();
            controller.addMember(
                    (String) memberTypeBox.getSelectedItem(),
                    memberIdField.getText().trim(),
                    name
            );
            loadMembers();
            setStatus("Added member " + name);
        } catch (IllegalArgumentException | DataAccessException ex) {
            showError("Cannot add member", ex.getMessage());
        }
    }

    private void onImport() {
        importButton.setEnabled(false);
        progressBar.setValue(0);
        progressBar.setString(null);
        progressBar.setVisible(true);
        new ImportWorker(controller, progressBar, () -> {
            importButton.setEnabled(true);
            refreshTable();
            setStatus("Import finished");
        }).execute();
    }

    private void onBorrow() {
        String itemId = selectedItemId();
        if (itemId == null) return;
        String memberId = ((String) memberBox.getSelectedItem()).split(" - ")[0];
        try {
            controller.borrow(itemId, memberId);
            setStatus(itemId + " borrowed by " + memberId);
            refreshTable();
        } catch (ItemNotAvailableException | DataAccessException ex) {
            showError("Cannot borrow", ex.getMessage());
        } catch (MemberNotFoundException ex) {
            showError("Unknown member", ex.getMessage());
        }
    }

    private void onReturn() {
        String itemId = selectedItemId();
        if (itemId == null) return;
        try {
            controller.giveBack(itemId);
            setStatus(itemId + " returned");
            refreshTable();
        } catch (ItemNotAvailableException | DataAccessException ex) {
            showError("Cannot return", ex.getMessage());
        }
    }

    private void onReport() {
        try {
            JOptionPane.showMessageDialog(
                    this, controller.loanReport(), "Loan report", JOptionPane.INFORMATION_MESSAGE);
        } catch (DataAccessException ex) {
            showError("Database error", ex.getMessage());
        }
    }

    private void onHistory() {
        try {
            String[] cols = {"Borrowed at", "Item", "Member", "Returned at"};
            DefaultTableModel historyModel = new DefaultTableModel(cols, 0) {
                @Override
                public boolean isCellEditable(int row, int col) {
                    return false;
                }
            };
            List<String[]> rows = controller.loanHistory();
            for (String[] row : rows) {
                historyModel.addRow(row);
            }
            JTable historyTable = new JTable(historyModel);
            historyTable.setRowHeight(22);
            JScrollPane scrollPane = new JScrollPane(historyTable);
            scrollPane.setPreferredSize(new Dimension(560, 220));
            JOptionPane.showMessageDialog(this, scrollPane, "Loan history", JOptionPane.PLAIN_MESSAGE);
        } catch (DataAccessException ex) {
            showError("Database error", ex.getMessage());
        }
    }

    private String selectedItemId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a row in the table first.",
                    "Nothing selected", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return (String) tableModel.getValueAt(row, 0);
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
        setStatus(title + ": " + message);
    }

    private void setStatus(String text) {
        statusLabel.setText(" " + text);
    }

    private void loadMembers() {
        memberBox.removeAllItems();
        for (Member m : controller.getMembers()) {
            memberBox.addItem(m.getMemberId() + " - " + m.getName());
        }
    }

    private void refreshTable() {
        try {
            tableModel.setRowCount(0);
            for (LibraryItem item : controller.search(searchField.getText())) {
                tableModel.addRow(new Object[]{
                        item.getId(),
                        item.getTitle(),
                        item.getClass().getSimpleName(),
                        detailOf(item),
                        item.isBorrowed() ? "On loan: " + item.getBorrower().getName() : "Available"
                });
            }
        } catch (DataAccessException ex) {
            showError("Database error", ex.getMessage());
        }
    }

    private String detailOf(LibraryItem item) {
        if (item instanceof Book b) return b.getAuthor();
        if (item instanceof DVD d) return d.getDurationMinutes() + " min";
        if (item instanceof Magazine m) return "Issue " + m.getIssueNumber();
        return "";
    }
}