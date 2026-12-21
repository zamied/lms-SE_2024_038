package lms;

import lms.model.Book;
import lms.model.Member;
import lms.service.Library;

public class Main {
    public static void main(String[] args) {
        Library lib = new Library();

        lib.addBook(new Book("Clean Code", "Robert C. Martin", "978-0132350884"));
        lib.addBook(new Book("Effective Java", "Joshua Bloch", "978-0134685991"));
        lib.addBook(new Book("The Pragmatic Programmer", "Hunt & Thomas", "978-0135957059"));

        lib.addMember(new Member("M001", "Nadeesha Perera"));
        lib.addMember(new Member("M002", "Kasun Silva"));

        lib.listBooks();
        lib.listMembers();

        try {
            lib.addBook(new Book("", "Nobody", "000-0000000000"));
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected invalid book: " + e.getMessage());
        }
    }
}
