package lms;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.*;
import lms.service.Library;

public class Main {
    private static void attempt(Library library, String itemId, String memberId) {
        try {
            library.borrowItem(itemId, memberId);
        } catch (ItemNotAvailableException e) {
            System.out.println("Cannot borrow: " + e.getMessage());
        } catch (MemberNotFoundException e) {
            System.out.println("Unknown member: " + e.getMemberId());
        } finally {
            System.out.println("  (attempt finished: item " + itemId + ", member " + memberId + ")");
        }
    }

    public static void main(String[] args) {
        Library library = new Library();

        library.addItem(new Book("B001", "Clean Code", "Robert C. Martin"));
        library.addItem(new Book("B003", "Effective Java", "Joshua Bloch"));
        library.addItem(new Book("B004", "Head First Java", "Kathy Sierra"));
        library.addItem(new DVD("D001", "Introduction to Algorithms", 120));
        library.addItem(new Magazine("M001", "Software Weekly", 42));

        library.addMember(new Student("M001", "Nadeesha Perera"));
        library.addMember(new Staff("M002", "Mr. Kasun Silva"));

        System.out.println("1. Success");
        attempt(library, "B001", "M001");

        System.out.println("\n2. Already on loan (checked exception)");
        attempt(library, "B001", "M002");

        System.out.println("\n3. Unknown member (unchecked exception)");
        attempt(library, "D001", "M999");

        System.out.println("\n4. Unknown item");
        attempt(library, "X404", "M001");

        System.out.println("\n5. Returning something not on loan");
        try {
            library.returnItem("D001");
        } catch (ItemNotAvailableException e) {
            System.out.println("Cannot return: " + e.getMessage());
        }

        System.out.println("\n6. Bad data (IllegalArgumentException)");
        try {
            new Book("B002", "  ", "Someone");
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid book: " + e.getMessage());
        }

        System.out.println("\n7. Student limit of 3");
        attempt(library, "B003", "M001");
        attempt(library, "M001", "M001");
        attempt(library, "B004", "M001");

        System.out.println("\n8. Return frees a slot");
        try {
            library.returnItem("B001");
        } catch (ItemNotAvailableException e) {
            System.out.println("Cannot return: " + e.getMessage());
        }
        attempt(library, "B004", "M001");
    }
}