package lms.ui;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.model.Member;
import lms.service.ImportWorker;
import lms.service.LibraryController;
import lms.service.OverdueChecker;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

public class MainFrame extends JFrame {
    private final LibraryController controller;

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Title", "Type", "Detail", "Status"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable table = new JTable(tableModel);
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Book", "DVD", "Magazine"});
    private final JTextField idField = new JTextField(12);
    private final JTextField titleField = new JTextField(12);
    private final JTextField detailField = new JTextField(12);
    private final JComboBox<String> memberBox = new JComboBox<>();

    private final JButton importButton = new JButton("Import Sample Books");
    private final JProgressBar progressBar = new JProgressBar(0, 100);
    private final JLabel statusLabel = new JLabel("Ready");
    private final JLabel overdueLabel = new JLabel(
            "Overdue (>" + System.getProperty("lms.loan.days", "14") + " days): 0"
    );

    public MainFrame(LibraryController controller) {
        this.controller = controller;

        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JLabel header = new JLabel("Library Management System", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.setBorder(BorderFactory.createEmptyBorder(10, 0, 4, 0));
        add(header, BorderLayout.NORTH);

        add(buildLeftPanel(), BorderLayout.WEST);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        loadMembers();
        refreshTable();
        startOverdueChecker();
    }

    private JPanel buildLeftPanel() {
        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 4));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("New item"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Type:"), gbc);
        gbc.gridx = 1; form.add(typeBox, gbc);

        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; form.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; form.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1; form.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 3; form.add(new JLabel("Detail:"), gbc);
        gbc.gridx = 1; form.add(detailField, gbc);

        JButton addButton = new JButton("Add Item");
        addButton.addActionListener(e -> onAddItem());
        gbc.gridx = 1; gbc.gridy = 4;
        form.add(addButton, gbc);

        JPanel actions = new JPanel();
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        actions.setBorder(BorderFactory.createTitledBorder("Library"));

        JButton reportButton = new JButton("Loan Report");
        JButton historyButton = new JButton("Loan History");

        reportButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        historyButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        importButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        reportButton.addActionListener(e -> showTextDialog("Loan Report", controller.loanReport()));
        historyButton.addActionListener(e -> showTextDialog("Loan History", controller.loanHistory()));
        importButton.addActionListener(e -> onImport());

        actions.add(reportButton);
        actions.add(Box.createVerticalStrut(6));
        actions.add(historyButton);
        actions.add(Box.createVerticalStrut(6));
        actions.add(importButton);

        container.add(form);
        container.add(Box.createVerticalStrut(10));
        container.add(actions);
        return container;
    }

    private JPanel buildCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> refreshTable(controller.search(searchField.getText())));
        searchField.addActionListener(e -> refreshTable(controller.search(searchField.getText())));
        searchBar.add(new JLabel("Search:"));
        searchBar.add(searchField);
        searchBar.add(searchButton);

        table.setRowHeight(22);
        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBottomPanel() {
        JPanel bottom = new JPanel(new BorderLayout(10, 4));
        bottom.setBorder(BorderFactory.createEmptyBorder(4, 10, 8, 10));

        JPanel leftStatus = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        progressBar.setStringPainted(true);
        progressBar.setPreferredSize(new Dimension(160, 22));
        leftStatus.add(statusLabel);
        leftStatus.add(overdueLabel);
        leftStatus.add(progressBar);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton borrowButton = new JButton("Borrow");
        JButton returnButton = new JButton("Return");

        borrowButton.addActionListener(e -> onBorrow());
        returnButton.addActionListener(e -> onReturn());

        rightActions.add(new JLabel("Member:"));
        rightActions.add(memberBox);
        rightActions.add(borrowButton);
        rightActions.add(returnButton);

        bottom.add(leftStatus, BorderLayout.WEST);
        bottom.add(rightActions, BorderLayout.EAST);
        return bottom;
    }

    private void onAddItem() {
        try {
            String type = (String) typeBox.getSelectedItem();
            controller.addItem(type, idField.getText(), titleField.getText(), detailField.getText());
            idField.setText("");
            titleField.setText("");
            detailField.setText("");
            statusLabel.setText("Item added");
            refreshTable();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onBorrow() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an item first.");
            return;
        }
        String itemId = (String) tableModel.getValueAt(row, 0);
        String selectedMember = (String) memberBox.getSelectedItem();
        if (selectedMember == null) {
            return;
        }
        String memberId = selectedMember.split(" - ")[0];

        try {
            controller.borrow(itemId, memberId);
            statusLabel.setText(itemId + " borrowed by " + memberId);
            refreshTable();
        } catch (ItemNotAvailableException | MemberNotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Borrow", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onReturn() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select an item first.");
            return;
        }
        String itemId = (String) tableModel.getValueAt(row, 0);

        try {
            controller.giveBack(itemId);
            statusLabel.setText(itemId + " returned");
            refreshTable();
        } catch (ItemNotAvailableException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Return", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onImport() {
        importButton.setEnabled(false);
        progressBar.setValue(0);
        progressBar.setString("0%");
        statusLabel.setText("Importing...");
        new ImportWorker(controller, progressBar, importButton, statusLabel, this::refreshTable).execute();
    }

    private void loadMembers() {
        memberBox.removeAllItems();
        for (Member member : controller.getMembers()) {
            memberBox.addItem(member.getMemberId() + " - " + member.getName());
        }
    }

    private void refreshTable() {
        refreshTable(controller.getItems());
    }

    private void refreshTable(List<LibraryItem> items) {
        tableModel.setRowCount(0);
        for (LibraryItem item : items) {
            String type;
            String detail;
            if (item instanceof Book b) {
                type = "Book";
                detail = b.getAuthor();
            } else if (item instanceof DVD d) {
                type = "DVD";
                detail = d.getDurationMinutes() + " min";
            } else if (item instanceof Magazine m) {
                type = "Magazine";
                detail = "Issue " + m.getIssueNumber();
            } else {
                type = "Item";
                detail = "";
            }

            String status = item.isBorrowed()
                    ? (item.getBorrower() != null ? "On loan: " + item.getBorrower().getName() : "On loan")
                    : "Available";
            tableModel.addRow(new Object[]{item.getId(), item.getTitle(), type, detail, status});
        }
    }

    private void showTextDialog(String title, String content) {
        JTextArea area = new JTextArea(content, 16, 48);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(area), title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void startOverdueChecker() {
        Thread checkerThread = new Thread(
                new OverdueChecker(controller, 5000, count ->
                        SwingUtilities.invokeLater(() -> {
                            String days = System.getProperty("lms.loan.days", "14");
                            overdueLabel.setText("Overdue (>" + days + " days): " + count);
                        })
                ),
                "overdue-checker"
        );
        checkerThread.setDaemon(true);
        checkerThread.start();
    }
}