package lms.model;

public class Member implements Comparable<Member> {
    private final String memberId;
    private final String name;
    private int borrowedCount;
    private final int maxBorrowLimit;

    public Member(String memberId, String name, int maxBorrowLimit) {
        if (memberId == null || memberId.isBlank()) {
            throw new IllegalArgumentException("Member ID cannot be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
        if (maxBorrowLimit <= 0) {
            throw new IllegalArgumentException("Borrow limit must be positive");
        }
        this.memberId = memberId;
        this.name = name;
        this.maxBorrowLimit = maxBorrowLimit;
        this.borrowedCount = 0;
    }

    public String getMemberId() { return memberId; }
    public String getName() { return name; }
    public int getBorrowedCount() { return borrowedCount; }
    public int getMaxBorrowLimit() { return maxBorrowLimit; }

    public void incrementBorrowedCount() {
        borrowedCount++;
    }

    public void decrementBorrowedCount() {
        if (borrowedCount > 0) {
            borrowedCount--;
        }
    }

    @Override
    public int compareTo(Member other) {
        return Integer.compare(other.borrowedCount, this.borrowedCount);
    }
}