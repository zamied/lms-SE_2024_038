package lms.service;

import lms.dao.ItemDAO;
import lms.dao.LoanDAO;
import lms.dao.MemberDAO;
import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.model.Member;

import java.util.List;
import java.util.Map;

public class LibraryController {
    private final Library library;
    private final ItemDAO itemDAO;
    private final MemberDAO memberDAO;
    private final LoanDAO loanDAO;

    public LibraryController(Library library) {
        this.library = library;
        this.itemDAO = new ItemDAO();
        this.memberDAO = new MemberDAO();
        this.loanDAO = new LoanDAO();
    }

    public synchronized void addItem(String type, String id, String title, String detail) {
        String cleanId = id == null ? "" : id.trim();
        String cleanTitle = title == null ? "" : title.trim();
        String cleanDetail = detail == null ? "" : detail.trim();

        if (cleanId.isEmpty() || cleanTitle.isEmpty() || cleanDetail.isEmpty()) {
            throw new IllegalArgumentException("All fields are required.");
        }

        LibraryItem item;
        switch (type) {
            case "Book" -> item = new Book(cleanId, cleanTitle, cleanDetail);
            case "DVD" -> {
                try {
                    int duration = Integer.parseInt(cleanDetail);
                    if (duration <= 0) {
                        throw new IllegalArgumentException("Duration must be positive.");
                    }
                    item = new DVD(cleanId, cleanTitle, duration);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Duration must be a whole number.");
                }
            }
            case "Magazine" -> {
                try {
                    int issue = Integer.parseInt(cleanDetail);
                    if (issue <= 0) {
                        throw new IllegalArgumentException("Issue number must be positive.");
                    }
                    item = new Magazine(cleanId, cleanTitle, issue);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Issue number must be a whole number.");
                }
            }
            default -> throw new IllegalArgumentException("Unknown item type: " + type);
        }

        library.addItem(item);
        itemDAO.insert(item);
    }

    public synchronized void borrow(String itemId, String memberId)
            throws ItemNotAvailableException, MemberNotFoundException {
        library.loanItem(itemId, memberId);
        loanDAO.recordLoan(itemId, memberId);
    }

    public synchronized void giveBack(String itemId) throws ItemNotAvailableException {
        library.returnItem(itemId);
        loanDAO.recordReturn(itemId);
    }

    public synchronized int countOverdue() {
        int days = Integer.parseInt(System.getProperty("lms.loan.days", "14"));
        return loanDAO.countOverdue(days);
    }

    public synchronized List<LibraryItem> getItems() {
        return library.getItems();
    }

    public synchronized List<Member> getMembers() {
        return library.getMembers();
    }

    public synchronized List<LibraryItem> search(String text) {
        if (text == null || text.isBlank()) {
            return library.getItems();
        }
        return library.search(text.trim());
    }

    public synchronized String loanReport() {
        StringBuilder sb = new StringBuilder("Items currently on loan:\n");
        Map<String, Long> loans = library.loansPerMember();
        if (loans.isEmpty()) {
            sb.append("  None\n");
        } else {
            for (Map.Entry<String, Long> entry : loans.entrySet()) {
                sb.append("  ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
            }
        }
        sb.append("\nAvailable: ").append(library.availableItems().size());

        List<String> borrowedBooks = library.borrowedBookTitles();
        if (!borrowedBooks.isEmpty()) {
            sb.append("\n\nBorrowed books:\n");
            for (String title : borrowedBooks) {
                sb.append("  - ").append(title).append("\n");
            }
        }
        return sb.toString();
    }

    public synchronized String loanHistory() {
        List<String[]> rows = loanDAO.history();
        if (rows.isEmpty()) {
            return "No loan history yet.";
        }
        StringBuilder sb = new StringBuilder("Borrowed At | Title | Member | Returned At\n");
        for (String[] row : rows) {
            sb.append(String.join(" | ", row)).append("\n");
        }
        return sb.toString();
    }
}