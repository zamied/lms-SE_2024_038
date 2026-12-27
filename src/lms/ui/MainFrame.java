package lms.ui;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.model.Member;
import lms.service.LibraryController;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private final LibraryController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JComboBox<String> typeBox;
    private final JTextField idField;
    private final JTextField titleField;
    private final JTextField detailField;
    private final JButton addButton;
    private final JTextField searchField;
    private final JButton searchButton;
    private final JComboBox<String> memberBox;
    private final JButton borrowButton;
    private final JButton returnButton;
    private final JButton reportButton;
    private final JLabel statusLabel;

    public MainFrame(LibraryController controller) {
        this.controller = controller;

        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 480);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel("Library Management System", SwingConstants.CENTER);
        heading.setFont(new Font("SansSerif", Font.BOLD, 20));
        heading.setBorder(BorderFactory.createEmptyBorder(10, 10, 4, 10));
        add(heading, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 6, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("New item"));

        typeBox = new JComboBox<>(new String[]{"Book", "DVD", "Magazine"});
        idField = new JTextField(12);
        titleField = new JTextField(12);
        detailField = new JTextField(12);
        addButton = new JButton("Add Item");

        formPanel.add(new JLabel("Type:"));
        formPanel.add(typeBox);
        formPanel.add(new JLabel("ID:"));
        formPanel.add(idField);
        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("Detail:"));
        formPanel.add(detailField);
        formPanel.add(new JLabel(""));
        formPanel.add(addButton);

        JPanel westWrapper = new JPanel(new BorderLayout());
        westWrapper.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        westWrapper.add(formPanel, BorderLayout.NORTH);
        add(westWrapper, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        searchField = new JTextField(18);
        searchButton = new JButton("Search");
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        String[] columns = {"ID", "Title", "Type", "Detail", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 4));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBorder(BorderFactory.createEmptyBorder(4, 10, 8, 10));

        statusLabel = new JLabel("Ready");
        southPanel.add(statusLabel, BorderLayout.WEST);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        memberBox = new JComboBox<>();
        for (Member m : controller.getMembers()) {
            memberBox.addItem(m.getMemberId() + " - " + m.getName());
        }
        borrowButton = new JButton("Borrow");
        returnButton = new JButton("Return");
        reportButton = new JButton("Loan Report");

        buttonRow.add(new JLabel("Member:"));
        buttonRow.add(memberBox);
        buttonRow.add(borrowButton);
        buttonRow.add(returnButton);
        buttonRow.add(reportButton);
        southPanel.add(buttonRow, BorderLayout.EAST);

        add(southPanel, BorderLayout.SOUTH);

        addButton.addActionListener(e -> onAdd());
        searchButton.addActionListener(e -> onSearch());
        searchField.addActionListener(e -> onSearch());
        borrowButton.addActionListener(e -> onBorrow());
        returnButton.addActionListener(e -> onReturn());
        reportButton.addActionListener(e -> onLoanReport());

        refreshTable();
    }

    private void onAdd() {
        String type = (String) typeBox.getSelectedItem();
        String id = idField.getText();
        String title = titleField.getText();
        String detail = detailField.getText();

        try {
            controller.addItem(type, id, title, detail);
            idField.setText("");
            titleField.setText("");
            detailField.setText("");
            refreshTable(controller.search(searchField.getText()));
            statusLabel.setText("Added " + id.trim());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.WARNING_MESSAGE);
            statusLabel.setText("Cannot add: " + ex.getMessage());
        }
    }

    private void onSearch() {
        List<LibraryItem> results = controller.search(searchField.getText());
        refreshTable(results);
        statusLabel.setText("Found " + results.size() + " item(s)");
    }

    private void onBorrow() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item row first.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String selectedMember = (String) memberBox.getSelectedItem();
        if (selectedMember == null) {
            JOptionPane.showMessageDialog(this, "No member selected.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String itemId = (String) tableModel.getValueAt(row, 0);
        String memberId = selectedMember.split(" - ")[0];

        try {
            controller.borrow(itemId, memberId);
            refreshTable(controller.search(searchField.getText()));
            statusLabel.setText(itemId + " borrowed by " + memberId);
        } catch (ItemNotAvailableException | MemberNotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Borrow", JOptionPane.WARNING_MESSAGE);
            statusLabel.setText("Cannot borrow: " + ex.getMessage());
        }
    }

    private void onReturn() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item row first.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String itemId = (String) tableModel.getValueAt(row, 0);

        try {
            controller.giveBack(itemId);
            refreshTable(controller.search(searchField.getText()));
            statusLabel.setText(itemId + " returned");
        } catch (ItemNotAvailableException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Return", JOptionPane.WARNING_MESSAGE);
            statusLabel.setText("Cannot return: " + ex.getMessage());
        }
    }

    private void onLoanReport() {
        JOptionPane.showMessageDialog(this, controller.loanReport(), "Loan Report", JOptionPane.INFORMATION_MESSAGE);
    }

    public void refreshTable() {
        refreshTable(controller.getItems());
    }

    private void refreshTable(List<LibraryItem> items) {
        tableModel.setRowCount(0);
        for (LibraryItem item : items) {
            String type;
            String detail;

            if (item instanceof Book book) {
                type = "Book";
                detail = book.getAuthor();
            } else if (item instanceof DVD dvd) {
                type = "DVD";
                detail = dvd.getDurationMinutes() + " min";
            } else if (item instanceof Magazine magazine) {
                type = "Magazine";
                detail = "Issue " + magazine.getIssueNumber();
            } else {
                type = "Item";
                detail = "";
            }

            String status = item.isBorrowed() && item.getBorrower() != null
                    ? "On loan: " + item.getBorrower().getName()
                    : "Available";

            tableModel.addRow(new Object[]{item.getId(), item.getTitle(), type, detail, status});
        }
    }
}