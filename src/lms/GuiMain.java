package lms;

import lms.dao.Database;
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
import lms.model.Staff;
import lms.model.Student;
import lms.service.Library;
import lms.service.LibraryController;
import lms.ui.MainFrame;

import javax.swing.SwingUtilities;
import java.util.List;
import java.util.Map;

public class GuiMain {
    public static void main(String[] args) {
        Database.init();

        ItemDAO itemDAO = new ItemDAO();
        MemberDAO memberDAO = new MemberDAO();
        LoanDAO loanDAO = new LoanDAO();

        List<LibraryItem> items = itemDAO.findAll();
        if (items.isEmpty()) {
            itemDAO.insert(new Book("B001", "Clean Code", "Robert C. Martin"));
            itemDAO.insert(new Book("B002", "Refactoring", "Martin Fowler"));
            itemDAO.insert(new DVD("D001", "Introduction to Algorithms", 120));
            itemDAO.insert(new Magazine("G001", "Software Weekly", 42));
            items = itemDAO.findAll();
        }

        List<Member> members = memberDAO.findAll();
        if (members.isEmpty()) {
            memberDAO.insert(new Student("M001", "Nadeesha Perera"));
            memberDAO.insert(new Staff("M002", "Mr. Kasun Silva"));
            members = memberDAO.findAll();
        }

        Library library = new Library();
        for (LibraryItem item : items) {
            library.addItem(item);
        }
        for (Member member : members) {
            library.addMember(member);
        }

        for (Map.Entry<String, String> entry : loanDAO.findOpenLoans().entrySet()) {
            try {
                library.loanItem(entry.getKey(), entry.getValue());
            } catch (ItemNotAvailableException | MemberNotFoundException e) {
                System.err.println("Skipping invalid loan record: " + entry.getKey() + " -> " + entry.getValue());
            }
        }

        SwingUtilities.invokeLater(() -> new MainFrame(new LibraryController(library)).setVisible(true));
    }
}