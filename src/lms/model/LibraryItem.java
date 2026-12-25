package lms.model;

import lms.exception.ItemNotAvailableException;

public abstract class LibraryItem {
    private final String id;
    private final String title;
    private boolean borrowed;
    private Member borrower;

    public LibraryItem(String id, String title) {
        this.id = id;
        this.title = title;
        this.borrowed = false;
        this.borrower = null;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public boolean isBorrowed() {
        return borrowed;
    }

    public Member getBorrower() {
        return borrower;
    }

    public void loan(Member member) throws ItemNotAvailableException {
        if (borrowed) {
            throw new ItemNotAvailableException(title + " is already on loan.");
        }
        this.borrowed = true;
        this.borrower = member;
    }

    public void returnItem() throws ItemNotAvailableException {
        if (!borrowed) {
            throw new ItemNotAvailableException(title + " is not currently on loan.");
        }
        this.borrowed = false;
        this.borrower = null;
    }

    public abstract double calculateLateFee(int daysLate);
}