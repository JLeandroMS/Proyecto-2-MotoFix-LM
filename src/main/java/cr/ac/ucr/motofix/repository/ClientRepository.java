package cr.ac.ucr.motofix.repository;

import cr.ac.ucr.motofix.model.Client;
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
public class ClientRepository {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Client> mapper = (rs, rowNum) -> {
        Client client = new Client();
        client.setId(rs.getLong("id"));
        client.setIdentification(rs.getString("identification"));
        client.setFullName(rs.getString("full_name"));
        client.setPhone(rs.getString("phone"));
        client.setEmail(rs.getString("email"));
        client.setAddress(rs.getString("address"));
        client.setActive(rs.getBoolean("active"));
        client.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return client;
    };

    public ClientRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Client> findAll(String search) {
        if (search == null || search.isBlank()) {
            return jdbcTemplate.query("SELECT * FROM clients ORDER BY active DESC, full_name", mapper);
        }
        String term = "%" + search.trim() + "%";
        return jdbcTemplate.query("SELECT * FROM clients WHERE identification LIKE ? OR full_name LIKE ? OR phone LIKE ? ORDER BY active DESC, full_name",
                mapper, term, term, term);
    }

    public List<Client> findActive() {
        return jdbcTemplate.query("SELECT * FROM clients WHERE active=TRUE ORDER BY full_name", mapper);
    }

    public Optional<Client> findById(Long id) {
        return jdbcTemplate.query("SELECT * FROM clients WHERE id=?", mapper, id).stream().findFirst();
    }

    public Long save(Client client) {
        String sql = "INSERT INTO clients(identification,full_name,phone,email,address,active) VALUES(?,?,?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, client.getIdentification());
            ps.setString(2, client.getFullName());
            ps.setString(3, client.getPhone());
            ps.setString(4, blankToNull(client.getEmail()));
            ps.setString(5, blankToNull(client.getAddress()));
            ps.setBoolean(6, client.isActive());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public void update(Client client) {
        jdbcTemplate.update("UPDATE clients SET identification=?,full_name=?,phone=?,email=?,address=?,active=? WHERE id=?",
                client.getIdentification(), client.getFullName(), client.getPhone(), blankToNull(client.getEmail()),
                blankToNull(client.getAddress()), client.isActive(), client.getId());
    }

    public void setActive(Long id, boolean active) {
        jdbcTemplate.update("UPDATE clients SET active=? WHERE id=?", active, id);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
