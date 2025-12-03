package lab2.repository.impl;

import lab2.model.Team;
import lab2.repository.TeamRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JdbcTemplateTeamRepository implements TeamRepository {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Team> teamRowMapper = (rs, rowNum) -> {
        Team team = new Team();
        team.setId(rs.getLong("id"));
        team.setName(rs.getString("name"));
        return team;
    };

    public JdbcTemplateTeamRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Team> findAll() {
        String sql = "SELECT id, name FROM teams ORDER BY name";
        return jdbcTemplate.query(sql, teamRowMapper);
    }

    @Override
    public Optional<Team> findById(Long id) {
        String sql = "SELECT id, name FROM teams WHERE id = ?";
        List<Team> results = jdbcTemplate.query(sql, teamRowMapper, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public List<Team> findByNameContaining(String name) {
        String sql = "SELECT id, name FROM teams WHERE LOWER(name) LIKE LOWER(?) ORDER BY name";
        return jdbcTemplate.query(sql, teamRowMapper, "%" + name + "%");
    }

    public Optional<Team> findByName(String name) {
        String sql = "SELECT id, name FROM teams WHERE name = ?";
        List<Team> results = jdbcTemplate.query(sql, teamRowMapper, name);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public Team save(Team team) {
        if (team.getId() == null) {
            return insert(team);
        } else {
            return update(team);
        }
    }

    private Team insert(Team team) {
        String sql = "INSERT INTO teams (name) VALUES (?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, team.getName());
            return ps;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId != null) {
            team.setId(generatedId.longValue());
        }
        return team;
    }

    private Team update(Team team) {
        String sql = "UPDATE teams SET name = ? WHERE id = ?";
        jdbcTemplate.update(sql, team.getName(), team.getId());
        return team;
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM teams WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    public boolean existsById(Long id) {
        String sql = "SELECT COUNT(*) FROM teams WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }

    public long count() {
        String sql = "SELECT COUNT(*) FROM teams";
        Long count = jdbcTemplate.queryForObject(sql, Long.class);
        return count != null ? count : 0;
    }
}
