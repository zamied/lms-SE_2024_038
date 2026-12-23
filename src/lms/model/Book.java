package lms.model;

public class Book extends LibraryItem implements Reservable {
    private String author;
    private Member reservedBy;

    public Book(String id, String title, String author) {
        super(id, title);
        setAuthor(author);
    }

    public String getAuthor() { return author; }

    public void setAuthor(String author) {
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Author cannot be blank");
        }
        this.author = author.trim();
    }

    @Override
    public double calculateLateFee(int daysLate) {
        return daysLate * 10.0;
    }

    @Override
    public void reserve(Member member) {
        if (isReserved()) {
            System.out.println(getTitle() + " is already reserved.");
            return;
        }
        this.reservedBy = member;
        System.out.println(getTitle() + " reserved for " + member.getName());
    }

    @Override
    public void cancelReservation() {
        this.reservedBy = null;
    }

    @Override
    public boolean isReserved() {
        return reservedBy != null;
    }

    public Member getReservedBy() { return reservedBy; }
}