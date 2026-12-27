package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.Book;
import lms.model.LibraryItem;
import lms.model.Member;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Library {
    private final Repository<LibraryItem> items = new Repository<>(LibraryItem::getId);
    private final Repository<Member> members = new Repository<>(Member::getMemberId);

    public void addItem(LibraryItem item) {
        items.add(item);
    }

    public void addMember(Member member) {
        members.add(member);
    }

    public boolean hasItem(String id) {
        return items.exists(id);
    }

    public LibraryItem findItemById(String id) {
        return items.findById(id).orElse(null);
    }

    public Member findMemberById(String id) throws MemberNotFoundException {
        return members.findById(id)
                .orElseThrow(() -> new MemberNotFoundException("Member not found: " + id));
    }

    public void loanItem(String itemId, String memberId)
            throws ItemNotAvailableException, MemberNotFoundException {
        LibraryItem item = items.findById(itemId)
                .orElseThrow(() -> new ItemNotAvailableException("Item not found: " + itemId));
        Member member = findMemberById(memberId);
        item.loan(member);
    }

    public void borrowItem(String itemId, String memberId)
            throws ItemNotAvailableException, MemberNotFoundException {
        loanItem(itemId, memberId);
    }

    public void returnItem(String itemId) throws ItemNotAvailableException {
        LibraryItem item = items.findById(itemId)
                .orElseThrow(() -> new ItemNotAvailableException("Item not found: " + itemId));
        item.returnItem();
    }

    public List<LibraryItem> getItems() {
        return items.findAll();
    }

    public List<Member> getMembers() {
        return members.findAll();
    }

    public List<LibraryItem> search(String text) {
        String query = text.toLowerCase();
        return items.search(item ->
                item.getId().toLowerCase().contains(query)
                        || item.getTitle().toLowerCase().contains(query)
                        || (item instanceof Book book && book.getAuthor().toLowerCase().contains(query))
        );
    }

    public Map<String, Long> loansPerMember() {
        return items.findAll().stream()
                .filter(LibraryItem::isBorrowed)
                .collect(Collectors.groupingBy(
                        item -> item.getBorrower().getName(),
                        TreeMap::new,
                        Collectors.counting()
                ));
    }

    public List<LibraryItem> availableItems() {
        return items.findAll().stream()
                .filter(item -> !item.isBorrowed())
                .sorted(Comparator.comparing(LibraryItem::getTitle))
                .toList();
    }

    public List<String> borrowedBookTitles() {
        return items.findAll().stream()
                .filter(item -> item.isBorrowed() && item instanceof Book)
                .map(LibraryItem::getTitle)
                .sorted()
                .toList();
    }
}