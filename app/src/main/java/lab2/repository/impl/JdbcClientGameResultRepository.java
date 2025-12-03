package lab2.repository.impl;

import lab2.model.Game;
import lab2.model.GameResult;
import lab2.model.Team;
import lab2.repository.GameResultRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JdbcClientGameResultRepository implements GameResultRepository {

    private final JdbcClient jdbcClient;

    public JdbcClientGameResultRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public List<GameResult> findAll() {
        String sql = """
            SELECT gr.id, gr.home_score, gr.away_score, gr.game_id,
                   g.date_time,
                   ht.id as home_team_id, ht.name as home_team_name,
                   at.id as away_team_id, at.name as away_team_name
            FROM game_results gr
            JOIN games g ON gr.game_id = g.id
            JOIN teams ht ON g.home_team_id = ht.id
            JOIN teams at ON g.away_team_id = at.id
            ORDER BY g.date_time DESC
            """;

        return jdbcClient.sql(sql)
                .query((rs, rowNum) -> mapToGameResult(rs))
                .list();
    }

    @Override
    public Optional<GameResult> findById(Long id) {
        String sql = """
            SELECT gr.id, gr.home_score, gr.away_score, gr.game_id,
                   g.date_time,
                   ht.id as home_team_id, ht.name as home_team_name,
                   at.id as away_team_id, at.name as away_team_name
            FROM game_results gr
            JOIN games g ON gr.game_id = g.id
            JOIN teams ht ON g.home_team_id = ht.id
            JOIN teams at ON g.away_team_id = at.id
            WHERE gr.id = :id
            """;

        return jdbcClient.sql(sql)
                .param("id", id)
                .query((rs, rowNum) -> mapToGameResult(rs))
                .optional();
    }

    @Override
    public Optional<GameResult> findByGameId(Long gameId) {
        String sql = """
            SELECT gr.id, gr.home_score, gr.away_score, gr.game_id,
                   g.date_time,
                   ht.id as home_team_id, ht.name as home_team_name,
                   at.id as away_team_id, at.name as away_team_name
            FROM game_results gr
            JOIN games g ON gr.game_id = g.id
            JOIN teams ht ON g.home_team_id = ht.id
            JOIN teams at ON g.away_team_id = at.id
            WHERE gr.game_id = :gameId
            """;

        return jdbcClient.sql(sql)
                .param("gameId", gameId)
                .query((rs, rowNum) -> mapToGameResult(rs))
                .optional();
    }

    public List<GameResult> findByTeamId(Long teamId) {
        String sql = """
            SELECT gr.id, gr.home_score, gr.away_score, gr.game_id,
                   g.date_time,
                   ht.id as home_team_id, ht.name as home_team_name,
                   at.id as away_team_id, at.name as away_team_name
            FROM game_results gr
            JOIN games g ON gr.game_id = g.id
            JOIN teams ht ON g.home_team_id = ht.id
            JOIN teams at ON g.away_team_id = at.id
            WHERE g.home_team_id = :teamId OR g.away_team_id = :teamId
            ORDER BY g.date_time DESC
            """;

        return jdbcClient.sql(sql)
                .param("teamId", teamId)
                .query((rs, rowNum) -> mapToGameResult(rs))
                .list();
    }

    public List<GameResult> findByScoreType(Boolean homeWins) {
        String condition;
        if (homeWins == null) {
            condition = "gr.home_score = gr.away_score";
        } else if (homeWins) {
            condition = "gr.home_score > gr.away_score";
        } else {
            condition = "gr.home_score < gr.away_score";
        }

        String sql = """
            SELECT gr.id, gr.home_score, gr.away_score, gr.game_id,
                   g.date_time,
                   ht.id as home_team_id, ht.name as home_team_name,
                   at.id as away_team_id, at.name as away_team_name
            FROM game_results gr
            JOIN games g ON gr.game_id = g.id
            JOIN teams ht ON g.home_team_id = ht.id
            JOIN teams at ON g.away_team_id = at.id
            WHERE """ + condition + """
            ORDER BY g.date_time DESC
            """;

        return jdbcClient.sql(sql)
                .query((rs, rowNum) -> mapToGameResult(rs))
                .list();
    }

    @Override
    public GameResult save(GameResult result) {
        if (result.getId() == null) {
            return insert(result);
        } else {
            return update(result);
        }
    }

    private GameResult insert(GameResult result) {
        String sql = "INSERT INTO game_results (game_id, home_score, away_score) VALUES (:gameId, :homeScore, :awayScore)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcClient.sql(sql)
                .param("gameId", result.getGame().getId())
                .param("homeScore", result.getHomeScore())
                .param("awayScore", result.getAwayScore())
                .update(keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId != null) {
            result.setId(generatedId.longValue());
        }
        
        return result;
    }

    private GameResult update(GameResult result) {
        String sql = "UPDATE game_results SET game_id = :gameId, home_score = :homeScore, away_score = :awayScore WHERE id = :id";
        
        jdbcClient.sql(sql)
                .param("gameId", result.getGame().getId())
                .param("homeScore", result.getHomeScore())
                .param("awayScore", result.getAwayScore())
                .param("id", result.getId())
                .update();

        return result;
    }

    @Override
    public void deleteById(Long id) {
        jdbcClient.sql("DELETE FROM game_results WHERE id = :id")
                .param("id", id)
                .update();
    }

    public void deleteByGameId(Long gameId) {
        jdbcClient.sql("DELETE FROM game_results WHERE game_id = :gameId")
                .param("gameId", gameId)
                .update();
    }

    public boolean existsByGameId(Long gameId) {
        return jdbcClient.sql("SELECT COUNT(*) FROM game_results WHERE game_id = :gameId")
                .param("gameId", gameId)
                .query(Integer.class)
                .optional()
                .orElse(0) > 0;
    }

    public long count() {
        return jdbcClient.sql("SELECT COUNT(*) FROM game_results")
                .query(Long.class)
                .optional()
                .orElse(0L);
    }

    private GameResult mapToGameResult(java.sql.ResultSet rs) throws java.sql.SQLException {
        GameResult result = new GameResult();
        result.setId(rs.getLong("id"));
        result.setHomeScore(rs.getInt("home_score"));
        result.setAwayScore(rs.getInt("away_score"));

        Game game = new Game();
        game.setId(rs.getLong("game_id"));
        
        Timestamp timestamp = rs.getTimestamp("date_time");
        if (timestamp != null) {
            game.setDateTime(timestamp.toLocalDateTime());
        }

        Team homeTeam = new Team();
        homeTeam.setId(rs.getLong("home_team_id"));
        homeTeam.setName(rs.getString("home_team_name"));
        game.setHomeTeam(homeTeam);

        Team awayTeam = new Team();
        awayTeam.setId(rs.getLong("away_team_id"));
        awayTeam.setName(rs.getString("away_team_name"));
        game.setAwayTeam(awayTeam);

        result.setGame(game);
        return result;
    }
}
