package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.Book;
import lms.model.LibraryItem;
import lms.model.Member;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Library {
    private final List<LibraryItem> items = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final Map<String, String> activeLoans = new LinkedHashMap<>();

    public synchronized void addItem(LibraryItem item) {
        for (LibraryItem existing : items) {
            if (existing.getId().equalsIgnoreCase(item.getId())) {
                throw new IllegalArgumentException("Item ID already exists: " + item.getId());
            }
        }
        items.add(item);
    }

    public synchronized void addMember(Member member) {
        for (Member existing : members) {
            if (existing.getMemberId().equalsIgnoreCase(member.getMemberId())) {
                throw new IllegalArgumentException("Member ID already exists: " + member.getMemberId());
            }
        }
        members.add(member);
    }

    public synchronized LibraryItem findItem(String itemId) {
        for (LibraryItem item : items) {
            if (item.getId().equalsIgnoreCase(itemId)) {
                return item;
            }
        }
        return null;
    }

    public synchronized Member findMember(String memberId) {
        for (Member member : members) {
            if (member.getMemberId().equalsIgnoreCase(memberId)) {
                return member;
            }
        }
        return null;
    }

    public synchronized void borrowItem(String itemId, String memberId)
            throws ItemNotAvailableException, MemberNotFoundException {
        loanItem(itemId, memberId);
    }

    public synchronized void loanItem(String itemId, String memberId)
            throws ItemNotAvailableException, MemberNotFoundException {
        LibraryItem item = findItem(itemId);
        if (item == null) {
            throw new ItemNotAvailableException("Item not found: " + itemId);
        }
        Member member = findMember(memberId);
        if (member == null) {
            throw new MemberNotFoundException("Member not found: " + memberId);
        }
        if (activeLoans.containsKey(itemId)) {
            throw new ItemNotAvailableException("Item is already on loan: " + itemId);
        }

        item.loan(member);
        activeLoans.put(itemId, memberId);
    }

    public synchronized void returnItem(String itemId) throws ItemNotAvailableException {
        LibraryItem item = findItem(itemId);
        if (item == null) {
            throw new ItemNotAvailableException("Item not found: " + itemId);
        }
        if (!activeLoans.containsKey(itemId)) {
            throw new ItemNotAvailableException("Item is not currently on loan: " + itemId);
        }

        item.returnItem();
        activeLoans.remove(itemId);
    }

    public synchronized List<LibraryItem> getItems() {
        return new ArrayList<>(items);
    }

    public synchronized List<Member> getMembers() {
        return new ArrayList<>(members);
    }

    public synchronized List<LibraryItem> search(String text) {
        String q = text.toLowerCase();
        List<LibraryItem> results = new ArrayList<>();
        for (LibraryItem item : items) {
            if (item.getId().toLowerCase().contains(q)
                    || item.getTitle().toLowerCase().contains(q)) {
                results.add(item);
            }
        }
        return results;
    }

    public synchronized Map<String, Long> loansPerMember() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String memberId : activeLoans.values()) {
            Member member = findMember(memberId);
            String label = member != null ? member.getName() : memberId;
            counts.put(label, counts.getOrDefault(label, 0L) + 1L);
        }
        return counts;
    }

    public synchronized List<LibraryItem> availableItems() {
        List<LibraryItem> available = new ArrayList<>();
        for (LibraryItem item : items) {
            if (!activeLoans.containsKey(item.getId())) {
                available.add(item);
            }
        }
        return available;
    }

    public synchronized List<String> borrowedBookTitles() {
        List<String> titles = new ArrayList<>();
        for (String itemId : activeLoans.keySet()) {
            LibraryItem item = findItem(itemId);
            if (item instanceof Book) {
                titles.add(item.getTitle());
            }
        }
        return titles;
    }

    public synchronized void listItems() {
        for (LibraryItem item : items) {
            System.out.println(item);
        }
    }

    public synchronized void listMembers() {
        for (Member member : members) {
            System.out.println(member);
        }
    }

    public synchronized void printAllLateFees(int days) {
        for (LibraryItem item : items) {
            System.out.println(item.getTitle() + ": " + item.calculateLateFee(days));
        }
    }
}