package cr.ac.ucr.motofix.repository;

import cr.ac.ucr.motofix.model.UserAccount;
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
public class UserRepository {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<UserAccount> mapper = (rs, rowNum) -> {
        UserAccount user = new UserAccount();
        user.setId(rs.getLong("id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRoleName(rs.getString("role_name"));
        user.setActive(rs.getBoolean("active"));
        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return user;
    };

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<UserAccount> findAll() {
        String sql = "SELECT u.id, u.full_name, u.email, u.password_hash, r.name role_name, u.active, u.created_at " +
                "FROM users u JOIN roles r ON r.id=u.role_id ORDER BY u.full_name";
        return jdbcTemplate.query(sql, mapper);
    }

    public List<UserAccount> findActiveMechanics() {
        String sql = "SELECT u.id, u.full_name, u.email, u.password_hash, r.name role_name, u.active, u.created_at " +
                "FROM users u JOIN roles r ON r.id=u.role_id WHERE u.active=TRUE AND r.name IN ('MECHANIC','VENDOR') ORDER BY u.full_name";
        return jdbcTemplate.query(sql, mapper);
    }

    public Optional<UserAccount> findById(Long id) {
        String sql = "SELECT u.id, u.full_name, u.email, u.password_hash, r.name role_name, u.active, u.created_at " +
                "FROM users u JOIN roles r ON r.id=u.role_id WHERE u.id=?";
        return jdbcTemplate.query(sql, mapper, id).stream().findFirst();
    }

    public Optional<UserAccount> findByEmail(String email) {
        String sql = "SELECT u.id, u.full_name, u.email, u.password_hash, r.name role_name, u.active, u.created_at " +
                "FROM users u JOIN roles r ON r.id=u.role_id WHERE LOWER(u.email)=LOWER(?)";
        return jdbcTemplate.query(sql, mapper, email).stream().findFirst();
    }

    public long countByRole(String roleName) {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users u JOIN roles r ON r.id=u.role_id WHERE r.name=? AND u.active=TRUE",
                Long.class, roleName);
        return count == null ? 0L : count;
    }

    public Long save(UserAccount user) {
        String sql = "INSERT INTO users(full_name,email,password_hash,role_id,active) " +
                "VALUES(?,?,?,(SELECT id FROM roles WHERE name=?),?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail().toLowerCase());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getRoleName());
            ps.setBoolean(5, user.isActive());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public void update(UserAccount user) {
        String sql = "UPDATE users SET full_name=?, email=?, role_id=(SELECT id FROM roles WHERE name=?), active=? WHERE id=?";
        jdbcTemplate.update(sql, user.getFullName(), user.getEmail().toLowerCase(), user.getRoleName(), user.isActive(), user.getId());
    }

    public void updatePassword(Long id, String passwordHash) {
        jdbcTemplate.update("UPDATE users SET password_hash=? WHERE id=?", passwordHash, id);
    }

    public void setActive(Long id, boolean active) {
        jdbcTemplate.update("UPDATE users SET active=? WHERE id=?", active, id);
    }
}
