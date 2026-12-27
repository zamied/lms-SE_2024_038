package lms.dao;

import lms.exception.DataAccessException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemDAO {

    public void insert(LibraryItem item) {
        String sql = "INSERT INTO items (id, type, title, detail) VALUES (?, ?, ?, ?)";
        String type = item.getClass().getSimpleName();
        String detail;

        if (item instanceof Book book) {
            detail = book.getAuthor();
        } else if (item instanceof DVD dvd) {
            detail = String.valueOf(dvd.getDurationMinutes());
        } else if (item instanceof Magazine magazine) {
            detail = String.valueOf(magazine.getIssueNumber());
        } else {
            throw new IllegalArgumentException("Unsupported item type: " + type);
        }

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getId());
            ps.setString(2, type);
            ps.setString(3, item.getTitle());
            ps.setString(4, detail);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not insert item: " + item.getId(), e);
        }
    }

    public List<LibraryItem> findAll() {
        String sql = "SELECT id, type, title, detail FROM items ORDER BY rowid";
        List<LibraryItem> list = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("id");
                String type = rs.getString("type");
                String title = rs.getString("title");
                String detail = rs.getString("detail");

                LibraryItem item = switch (type) {
                    case "Book" -> new Book(id, title, detail);
                    case "DVD" -> new DVD(id, title, Integer.parseInt(detail));
                    case "Magazine" -> new Magazine(id, title, Integer.parseInt(detail));
                    default -> throw new DataAccessException("Unknown item type: " + type, null);
                };
                list.add(item);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load items from database", e);
        }
        return list;
    }
}