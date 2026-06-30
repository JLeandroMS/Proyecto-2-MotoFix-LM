package cr.ac.ucr.motofix.repository;

import cr.ac.ucr.motofix.model.SparePart;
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
public class SparePartRepository {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<SparePart> mapper = (rs, rowNum) -> {
        SparePart part = new SparePart();
        part.setId(rs.getLong("id"));
        part.setCode(rs.getString("code"));
        part.setName(rs.getString("name"));
        part.setDescription(rs.getString("description"));
        part.setStock(rs.getInt("stock"));
        part.setMinimumStock(rs.getInt("minimum_stock"));
        part.setUnitPrice(rs.getBigDecimal("unit_price"));
        part.setActive(rs.getBoolean("active"));
        part.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return part;
    };

    public SparePartRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<SparePart> findAll(String search) {
        if (search == null || search.isBlank()) {
            return jdbcTemplate.query("SELECT * FROM spare_parts ORDER BY active DESC,name", mapper);
        }
        String term = "%" + search.trim() + "%";
        return jdbcTemplate.query("SELECT * FROM spare_parts WHERE code LIKE ? OR name LIKE ? OR description LIKE ? ORDER BY active DESC,name",
                mapper, term, term, term);
    }

    public List<SparePart> findActive() {
        return jdbcTemplate.query("SELECT * FROM spare_parts WHERE active=TRUE ORDER BY name", mapper);
    }

    public Optional<SparePart> findById(Long id) {
        return jdbcTemplate.query("SELECT * FROM spare_parts WHERE id=?", mapper, id).stream().findFirst();
    }

    public Long save(SparePart part) {
        String sql = "INSERT INTO spare_parts(code,name,description,stock,minimum_stock,unit_price,active) VALUES(?,?,?,?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, part.getCode().toUpperCase());
            ps.setString(2, part.getName());
            ps.setString(3, blankToNull(part.getDescription()));
            ps.setInt(4, part.getStock());
            ps.setInt(5, part.getMinimumStock());
            ps.setBigDecimal(6, part.getUnitPrice());
            ps.setBoolean(7, part.isActive());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public void update(SparePart part) {
        jdbcTemplate.update("UPDATE spare_parts SET code=?,name=?,description=?,stock=?,minimum_stock=?,unit_price=?,active=? WHERE id=?",
                part.getCode().toUpperCase(), part.getName(), blankToNull(part.getDescription()), part.getStock(),
                part.getMinimumStock(), part.getUnitPrice(), part.isActive(), part.getId());
    }

    public void setActive(Long id, boolean active) {
        jdbcTemplate.update("UPDATE spare_parts SET active=? WHERE id=?", active, id);
    }

    public void adjustStock(Long id, int delta) {
        int updated = jdbcTemplate.update("UPDATE spare_parts SET stock=stock+? WHERE id=? AND stock+? >= 0", delta, id, delta);
        if (updated == 0) {
            throw new IllegalStateException("No hay inventario suficiente para el repuesto seleccionado");
        }
    }

    public long countActive() {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM spare_parts WHERE active=TRUE", Long.class);
        return count == null ? 0L : count;
    }

    public long countLowStock() {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM spare_parts WHERE active=TRUE AND stock<=minimum_stock", Long.class);
        return count == null ? 0L : count;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
