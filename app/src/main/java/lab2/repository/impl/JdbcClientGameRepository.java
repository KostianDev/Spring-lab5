package lab2.repository.impl;

import lab2.model.Game;
import lab2.model.Team;
import lab2.repository.GameRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JdbcClientGameRepository implements GameRepository {

    private final JdbcClient jdbcClient;

    public JdbcClientGameRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public List<Game> findAll() {
        String sql = """
            SELECT g.id, g.date_time,
                   ht.id as home_team_id, ht.name as home_team_name,
                   at.id as away_team_id, at.name as away_team_name
            FROM games g
            JOIN teams ht ON g.home_team_id = ht.id
            JOIN teams at ON g.away_team_id = at.id
            ORDER BY g.date_time DESC
            """;

        return jdbcClient.sql(sql)
                .query((rs, rowNum) -> {
                    Game game = new Game();
                    game.setId(rs.getLong("id"));
                    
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

                    return game;
                })
                .list();
    }

    @Override
    public Optional<Game> findById(Long id) {
        String sql = """
            SELECT g.id, g.date_time,
                   ht.id as home_team_id, ht.name as home_team_name,
                   at.id as away_team_id, at.name as away_team_name
            FROM games g
            JOIN teams ht ON g.home_team_id = ht.id
            JOIN teams at ON g.away_team_id = at.id
            WHERE g.id = :id
            """;

        return jdbcClient.sql(sql)
                .param("id", id)
                .query((rs, rowNum) -> {
                    Game game = new Game();
                    game.setId(rs.getLong("id"));
                    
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

                    return game;
                })
                .optional();
    }

    @Override
    public List<Game> findByTeamName(String teamName) {
        String sql = """
            SELECT g.id, g.date_time,
                   ht.id as home_team_id, ht.name as home_team_name,
                   at.id as away_team_id, at.name as away_team_name
            FROM games g
            JOIN teams ht ON g.home_team_id = ht.id
            JOIN teams at ON g.away_team_id = at.id
            WHERE LOWER(ht.name) LIKE LOWER(:teamName)
               OR LOWER(at.name) LIKE LOWER(:teamName)
            ORDER BY g.date_time DESC
            """;

        return jdbcClient.sql(sql)
                .param("teamName", "%" + teamName + "%")
                .query((rs, rowNum) -> {
                    Game game = new Game();
                    game.setId(rs.getLong("id"));
                    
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

                    return game;
                })
                .list();
    }

    public List<Game> findByDate(LocalDateTime date) {
        String sql = """
            SELECT g.id, g.date_time,
                   ht.id as home_team_id, ht.name as home_team_name,
                   at.id as away_team_id, at.name as away_team_name
            FROM games g
            JOIN teams ht ON g.home_team_id = ht.id
            JOIN teams at ON g.away_team_id = at.id
            WHERE DATE(g.date_time) = DATE(:date)
            ORDER BY g.date_time
            """;

        return jdbcClient.sql(sql)
                .param("date", date)
                .query((rs, rowNum) -> {
                    Game game = new Game();
                    game.setId(rs.getLong("id"));
                    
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

                    return game;
                })
                .list();
    }

    @Override
    public Game save(Game game) {
        if (game.getId() == null) {
            return insert(game);
        } else {
            return update(game);
        }
    }

    private Game insert(Game game) {
        String sql = "INSERT INTO games (date_time, home_team_id, away_team_id) VALUES (:dateTime, :homeTeamId, :awayTeamId)";
        
        KeyHolder keyHolder = new GeneratedKeyHolder();
        
        jdbcClient.sql(sql)
                .param("dateTime", Timestamp.valueOf(game.getDateTime()))
                .param("homeTeamId", game.getHomeTeam().getId())
                .param("awayTeamId", game.getAwayTeam().getId())
                .update(keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId != null) {
            game.setId(generatedId.longValue());
        }
        
        return game;
    }

    private Game update(Game game) {
        String sql = "UPDATE games SET date_time = :dateTime, home_team_id = :homeTeamId, away_team_id = :awayTeamId WHERE id = :id";
        
        jdbcClient.sql(sql)
                .param("dateTime", Timestamp.valueOf(game.getDateTime()))
                .param("homeTeamId", game.getHomeTeam().getId())
                .param("awayTeamId", game.getAwayTeam().getId())
                .param("id", game.getId())
                .update();

        return game;
    }

    @Override
    public void deleteById(Long id) {
        jdbcClient.sql("DELETE FROM games WHERE id = :id")
                .param("id", id)
                .update();
    }

    public boolean existsById(Long id) {
        return jdbcClient.sql("SELECT COUNT(*) FROM games WHERE id = :id")
                .param("id", id)
                .query(Integer.class)
                .optional()
                .orElse(0) > 0;
    }

    public long count() {
        return jdbcClient.sql("SELECT COUNT(*) FROM games")
                .query(Long.class)
                .optional()
                .orElse(0L);
    }

    public List<Game> findByTeamId(Long teamId) {
        String sql = """
            SELECT g.id, g.date_time,
                   ht.id as home_team_id, ht.name as home_team_name,
                   at.id as away_team_id, at.name as away_team_name
            FROM games g
            JOIN teams ht ON g.home_team_id = ht.id
            JOIN teams at ON g.away_team_id = at.id
            WHERE g.home_team_id = :teamId OR g.away_team_id = :teamId
            ORDER BY g.date_time DESC
            """;

        return jdbcClient.sql(sql)
                .param("teamId", teamId)
                .query((rs, rowNum) -> {
                    Game game = new Game();
                    game.setId(rs.getLong("id"));
                    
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

                    return game;
                })
                .list();
    }
}
