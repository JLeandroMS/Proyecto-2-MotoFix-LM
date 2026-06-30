package cr.ac.ucr.motofix.repository;

import cr.ac.ucr.motofix.model.Motorcycle;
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
public class MotorcycleRepository {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Motorcycle> mapper = (rs, rowNum) -> {
        Motorcycle motorcycle = new Motorcycle();
        motorcycle.setId(rs.getLong("id"));
        motorcycle.setClientId(rs.getLong("client_id"));
        motorcycle.setClientName(rs.getString("client_name"));
        motorcycle.setPlate(rs.getString("plate"));
        motorcycle.setBrand(rs.getString("brand"));
        motorcycle.setModel(rs.getString("model"));
        int year = rs.getInt("model_year");
        motorcycle.setModelYear(rs.wasNull() ? null : year);
        motorcycle.setColor(rs.getString("color"));
        motorcycle.setVin(rs.getString("vin"));
        motorcycle.setActive(rs.getBoolean("active"));
        motorcycle.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return motorcycle;
    };

    public MotorcycleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private String baseSelect() {
        return "SELECT m.*, c.full_name client_name FROM motorcycles m JOIN clients c ON c.id=m.client_id ";
    }

    public List<Motorcycle> findAll(String search) {
        if (search == null || search.isBlank()) {
            return jdbcTemplate.query(baseSelect() + "ORDER BY m.active DESC, m.plate", mapper);
        }
        String term = "%" + search.trim() + "%";
        return jdbcTemplate.query(baseSelect() +
                        "WHERE m.plate LIKE ? OR m.brand LIKE ? OR m.model LIKE ? OR c.full_name LIKE ? ORDER BY m.active DESC,m.plate",
                mapper, term, term, term, term);
    }

    public List<Motorcycle> findActive() {
        return jdbcTemplate.query(baseSelect() + "WHERE m.active=TRUE ORDER BY m.plate", mapper);
    }

    public List<Motorcycle> findActiveByClient(Long clientId) {
        return jdbcTemplate.query(baseSelect() + "WHERE m.active=TRUE AND m.client_id=? ORDER BY m.plate", mapper, clientId);
    }

    public Optional<Motorcycle> findById(Long id) {
        return jdbcTemplate.query(baseSelect() + "WHERE m.id=?", mapper, id).stream().findFirst();
    }

    public Long save(Motorcycle motorcycle) {
        String sql = "INSERT INTO motorcycles(client_id,plate,brand,model,model_year,color,vin,active) VALUES(?,?,?,?,?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, motorcycle.getClientId());
            ps.setString(2, motorcycle.getPlate().toUpperCase());
            ps.setString(3, motorcycle.getBrand());
            ps.setString(4, motorcycle.getModel());
            if (motorcycle.getModelYear() == null) ps.setNull(5, java.sql.Types.INTEGER); else ps.setInt(5, motorcycle.getModelYear());
            ps.setString(6, blankToNull(motorcycle.getColor()));
            ps.setString(7, blankToNull(motorcycle.getVin()));
            ps.setBoolean(8, motorcycle.isActive());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public void update(Motorcycle motorcycle) {
        jdbcTemplate.update("UPDATE motorcycles SET client_id=?,plate=?,brand=?,model=?,model_year=?,color=?,vin=?,active=? WHERE id=?",
                motorcycle.getClientId(), motorcycle.getPlate().toUpperCase(), motorcycle.getBrand(), motorcycle.getModel(),
                motorcycle.getModelYear(), blankToNull(motorcycle.getColor()), blankToNull(motorcycle.getVin()),
                motorcycle.isActive(), motorcycle.getId());
    }

    public void setActive(Long id, boolean active) {
        jdbcTemplate.update("UPDATE motorcycles SET active=? WHERE id=?", active, id);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
