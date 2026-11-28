package me.matthew.rushhour.persistence;

import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
public class HighScoreRepository {

    private static final String JDBC_URL = "jdbc:h2:./rushhour_db;AUTO_SERVER=TRUE";

    public HighScoreRepository() {
        initSchema();
    }

    private void initSchema() {
        String sql = """
                CREATE TABLE IF NOT EXISTS high_scores (
                    player_name VARCHAR(100) PRIMARY KEY,
                    wins INT NOT NULL
                )
                """;
        try (Connection conn = DriverManager.getConnection(JDBC_URL, "sa", ""); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            log.error("Adatbázis séma inicializálási hiba", e);
        }
    }

    public void recordWin(String playerName) {
        String mergeSql = """
                MERGE INTO high_scores (player_name, wins)
                KEY (player_name)
                VALUES (?, COALESCE((SELECT wins FROM high_scores WHERE player_name = ?), 0) + 1)
                """;
        try (Connection conn = DriverManager.getConnection(JDBC_URL, "sa", ""); PreparedStatement ps = conn.prepareStatement(mergeSql)) {
            ps.setString(1, playerName);
            ps.setString(2, playerName);
            ps.executeUpdate();
        } catch (SQLException e) {
            log.error("Győzelem mentési hiba", e);
        }
    }

    public Map<String, Integer> getTopScores() {
        Map<String, Integer> scores = new LinkedHashMap<>();
        String query = "SELECT player_name, wins FROM high_scores ORDER BY wins DESC, player_name ASC";
        try (Connection conn = DriverManager.getConnection(JDBC_URL, "sa", "");
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                scores.put(rs.getString("player_name"), rs.getInt("wins"));
            }
        } catch (SQLException e) {
            log.error("High score lekérdezési hiba", e);
        }

        return scores;
    }
}
