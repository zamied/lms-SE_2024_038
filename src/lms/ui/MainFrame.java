package lms.ui;

import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.service.Library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainFrame extends JFrame {
    private final Library library;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JComboBox<String> typeBox;
    private final JTextField idField;
    private final JTextField titleField;
    private final JTextField detailField;
    private final JButton addButton;
    private final JButton borrowButton;
    private final JButton returnButton;
    private final JLabel statusLabel;

    public MainFrame(Library library) {
        this.library = library;

        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 460);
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

        String[] columns = {"ID", "Title", "Type", "Detail", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBorder(BorderFactory.createEmptyBorder(4, 10, 8, 10));

        statusLabel = new JLabel("Ready");
        southPanel.add(statusLabel, BorderLayout.WEST);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        borrowButton = new JButton("Borrow");
        returnButton = new JButton("Return");
        buttonRow.add(borrowButton);
        buttonRow.add(returnButton);
        southPanel.add(buttonRow, BorderLayout.EAST);

        add(southPanel, BorderLayout.SOUTH);

        refreshTable();
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        for (LibraryItem item : library.getItems()) {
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

            String status = item.isBorrowed() ? "On loan" : "Available";
            tableModel.addRow(new Object[]{item.getId(), item.getTitle(), type, detail, status});
        }
    }
}