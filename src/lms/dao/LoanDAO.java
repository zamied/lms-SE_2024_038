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
    private static final DateTimeFormatter SQL_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void recordLoan(String itemId, String memberId) {
        String sql = "INSERT INTO loans (item_id, member_id, borrowed_at) VALUES (?, ?, ?)";
        String now = LocalDateTime.now().format(SQL_FORMAT);

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, itemId);
            ps.setString(2, memberId);
            ps.setString(3, now);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to record loan for " + itemId, e);
        }
    }

    public void recordReturn(String itemId) {
        String sql = "UPDATE loans SET returned_at = ? WHERE item_id = ? AND returned_at IS NULL";
        String now = LocalDateTime.now().format(SQL_FORMAT);

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, now);
            ps.setString(2, itemId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to record return for " + itemId, e);
        }
    }

    public Map<String, String> findOpenLoans() {
        Map<String, String> loans = new LinkedHashMap<>();
        String sql = "SELECT item_id, member_id FROM loans WHERE returned_at IS NULL";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                loans.put(rs.getString("item_id"), rs.getString("member_id"));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load open loans", e);
        }
        return loans;
    }

    public List<String[]> history() {
        List<String[]> rows = new ArrayList<>();
        String sql = """
                SELECT l.borrowed_at, i.title, m.name, COALESCE(l.returned_at, 'On loan') AS returned_at
                FROM loans l
                JOIN items i ON l.item_id = i.id
                JOIN members m ON l.member_id = m.id
                ORDER BY l.borrowed_at DESC
                """;

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new String[]{
                        rs.getString("borrowed_at"),
                        rs.getString("title"),
                        rs.getString("name"),
                        rs.getString("returned_at")
                });
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to load loan history", e);
        }
        return rows;
    }

    public int countOverdue(int days) {
        String cutoff = LocalDateTime.now()
                .minusDays(days)
                .format(SQL_FORMAT);
        String sql = "SELECT COUNT(*) FROM loans WHERE returned_at IS NULL AND borrowed_at < ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cutoff);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to count overdue loans", e);
        }
    }
}