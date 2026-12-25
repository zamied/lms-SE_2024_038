package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.LibraryItem;
import lms.model.Member;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Library {
    private final List<LibraryItem> items = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();

    public void addItem(LibraryItem item) {
        items.add(item);
    }

    public void addMember(Member member) {
        members.add(member);
    }

    public boolean hasItem(String id) {
        for (LibraryItem item : items) {
            if (item.getId().equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }

    public LibraryItem findItemById(String id) {
        for (LibraryItem item : items) {
            if (item.getId().equalsIgnoreCase(id)) {
                return item;
            }
        }
        return null;
    }

    public Member findMemberById(String id) throws MemberNotFoundException {
        for (Member member : members) {
            if (member.getMemberId().equalsIgnoreCase(id)) {
                return member;
            }
        }
        throw new MemberNotFoundException("Member not found: " + id);
    }

    public void loanItem(String itemId, String memberId)
            throws ItemNotAvailableException, MemberNotFoundException {
        LibraryItem item = findItemById(itemId);
        if (item == null) {
            throw new ItemNotAvailableException("Item not found: " + itemId);
        }
        Member member = findMemberById(memberId);
        item.loan(member);
    }

    public void borrowItem(String itemId, String memberId)
            throws ItemNotAvailableException, MemberNotFoundException {
        loanItem(itemId, memberId);
    }

    public void returnItem(String itemId) throws ItemNotAvailableException {
        LibraryItem item = findItemById(itemId);
        if (item == null) {
            throw new ItemNotAvailableException("Item not found: " + itemId);
        }
        item.returnItem();
    }

    public List<LibraryItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public List<Member> getMembers() {
        return Collections.unmodifiableList(members);
    }
}