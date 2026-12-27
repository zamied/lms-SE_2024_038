package lms;

import lms.dao.Database;
import lms.dao.ItemDAO;
import lms.dao.LoanDAO;
import lms.dao.MemberDAO;
import lms.exception.DataAccessException;
import lms.model.Book;
import lms.model.LibraryItem;
import lms.model.Member;
import lms.model.Student;

public class DaoDemo {
    public static void main(String[] args) {
        Database.init();

        ItemDAO itemDAO = new ItemDAO();
        MemberDAO memberDAO = new MemberDAO();
        LoanDAO loanDAO = new LoanDAO();

        itemDAO.insert(new Book("B100", "Head First Java", "Kathy Sierra"));
        memberDAO.insert(new Student("M100", "Amal Fernando"));

        System.out.println("items: " + itemDAO.findAll().size());
        for (LibraryItem item : itemDAO.findAll()) {
            System.out.println("  " + item.getId() + " - " + item.getTitle());
        }

        System.out.println("members: " + memberDAO.findAll().size());
        for (Member member : memberDAO.findAll()) {
            System.out.println("  " + member.getMemberId() + " - " + member.getName());
        }

        loanDAO.recordLoan("B100", "M100");
        System.out.println("open loans: " + loanDAO.findOpenLoans().size());

        loanDAO.recordReturn("B100");
        System.out.println("open loans after return: " + loanDAO.findOpenLoans().size());

        System.out.println("history (JOIN)");
        for (String[] row : loanDAO.history()) {
            System.out.println(String.join(" | ", row));
        }

        System.out.println("foreign key check: loan for a member that does not exist");
        try {
            loanDAO.recordLoan("B100", "M999");
        } catch (DataAccessException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}