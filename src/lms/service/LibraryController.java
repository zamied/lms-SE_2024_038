package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.model.Member;

import java.util.List;

public class LibraryController {
    private final Library library;

    public LibraryController(Library library) {
        this.library = library;
    }

    public void addItem(String type, String id, String title, String detail) {
        String cleanId = id.trim();
        String cleanTitle = title.trim();
        String cleanDetail = detail.trim();

        if (cleanId.isEmpty() || cleanTitle.isEmpty() || cleanDetail.isEmpty()) {
            throw new IllegalArgumentException("All fields are required.");
        }
        if (library.hasItem(cleanId)) {
            throw new IllegalArgumentException("An item with ID " + cleanId + " already exists.");
        }

        switch (type) {
            case "Book" -> library.addItem(new Book(cleanId, cleanTitle, cleanDetail));
            case "DVD" -> {
                try {
                    int minutes = Integer.parseInt(cleanDetail);
                    library.addItem(new DVD(cleanId, cleanTitle, minutes));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Duration must be a whole number");
                }
            }
            case "Magazine" -> {
                try {
                    int issue = Integer.parseInt(cleanDetail);
                    library.addItem(new Magazine(cleanId, cleanTitle, issue));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Issue number must be a whole number");
                }
            }
            default -> throw new IllegalArgumentException("Unknown item type: " + type);
        }
    }

    public void borrow(String itemId, String memberId)
            throws ItemNotAvailableException, MemberNotFoundException {
        library.loanItem(itemId, memberId);
    }

    public void giveBack(String itemId) throws ItemNotAvailableException {
        library.returnItem(itemId);
    }

    public List<LibraryItem> getItems() {
        return library.getItems();
    }

    public List<Member> getMembers() {
        return library.getMembers();
    }
}