package cr.ac.ucr.motofix.repository;

import cr.ac.ucr.motofix.model.WorkshopService;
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
public class WorkshopServiceRepository {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<WorkshopService> mapper = (rs, rowNum) -> {
        WorkshopService service = new WorkshopService();
        service.setId(rs.getLong("id"));
        service.setName(rs.getString("name"));
        service.setDescription(rs.getString("description"));
        service.setBasePrice(rs.getBigDecimal("base_price"));
        service.setActive(rs.getBoolean("active"));
        service.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return service;
    };

    public WorkshopServiceRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<WorkshopService> findAll(String search) {
        if (search == null || search.isBlank()) {
            return jdbcTemplate.query("SELECT * FROM workshop_services ORDER BY active DESC,name", mapper);
        }
        String term = "%" + search.trim() + "%";
        return jdbcTemplate.query("SELECT * FROM workshop_services WHERE name LIKE ? OR description LIKE ? ORDER BY active DESC,name",
                mapper, term, term);
    }

    public List<WorkshopService> findActive() {
        return jdbcTemplate.query("SELECT * FROM workshop_services WHERE active=TRUE ORDER BY name", mapper);
    }

    public Optional<WorkshopService> findById(Long id) {
        return jdbcTemplate.query("SELECT * FROM workshop_services WHERE id=?", mapper, id).stream().findFirst();
    }

    public Long save(WorkshopService service) {
        String sql = "INSERT INTO workshop_services(name,description,base_price,active) VALUES(?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, service.getName());
            ps.setString(2, blankToNull(service.getDescription()));
            ps.setBigDecimal(3, service.getBasePrice());
            ps.setBoolean(4, service.isActive());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public void update(WorkshopService service) {
        jdbcTemplate.update("UPDATE workshop_services SET name=?,description=?,base_price=?,active=? WHERE id=?",
                service.getName(), blankToNull(service.getDescription()), service.getBasePrice(), service.isActive(), service.getId());
    }

    public void setActive(Long id, boolean active) {
        jdbcTemplate.update("UPDATE workshop_services SET active=? WHERE id=?", active, id);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
