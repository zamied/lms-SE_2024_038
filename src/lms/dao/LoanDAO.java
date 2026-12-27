package lms.dao;

import lms.exception.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LoanDAO {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private String now() {
        return LocalDateTime.now().format(FORMAT);
    }

    public void recordLoan(String itemId, String memberId) {
        String sql = "INSERT INTO loans (item_id, borrowed_at, member_id, returned_at) VALUES (?, ?, ?, NULL)";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, itemId);
            ps.setString(2, now());
            ps.setString(3, memberId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not record the loan of " + itemId, e);
        }
    }

    public void recordReturn(String itemId) {
        String sql = "UPDATE loans SET returned_at = ? WHERE item_id = ? AND returned_at IS NULL";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, now());
            ps.setString(2, itemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not record the return of " + itemId, e);
        }
    }

    public Map<String, String> findOpenLoans() {
        String sql = "SELECT item_id, member_id FROM loans WHERE returned_at IS NULL ORDER BY borrowed_at";
        Map<String, String> open = new LinkedHashMap<>();

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                open.put(rs.getString("item_id"), rs.getString("member_id"));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load open loans", e);
        }
        return open;
    }

    public List<String[]> history() {
        String sql = """
                SELECT l.borrowed_at, i.title, m.name, l.returned_at
                FROM loans l
                JOIN items i ON l.item_id = i.id
                JOIN members m ON l.member_id = m.id
                ORDER BY l.borrowed_at DESC
                """;
        List<String[]> rows = new ArrayList<>();

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String borrowedAt = rs.getString("borrowed_at");
                String title = rs.getString("title");
                String memberName = rs.getString("name");
                String returnedAt = rs.getString("returned_at");
                rows.add(new String[]{
                        borrowedAt,
                        title,
                        memberName,
                        returnedAt == null ? "(on loan)" : returnedAt
                });
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load loan history", e);
        }
        return rows;
    }
}