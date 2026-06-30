package cr.ac.ucr.motofix.repository;

import cr.ac.ucr.motofix.model.PaymentMethod;
import cr.ac.ucr.motofix.model.QuickSale;
import cr.ac.ucr.motofix.model.QuickSaleItem;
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
public class QuickSaleRepository {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<QuickSale> mapper = (rs, rowNum) -> {
        QuickSale sale = new QuickSale();
        sale.setId(rs.getLong("id"));
        sale.setSaleNumber(rs.getString("sale_number"));
        sale.setSellerId(rs.getLong("seller_id"));
        sale.setSellerName(rs.getString("seller_name"));
        sale.setPaymentMethod(PaymentMethod.valueOf(rs.getString("payment_method")));
        sale.setSubtotal(rs.getBigDecimal("subtotal"));
        sale.setTaxAmount(rs.getBigDecimal("tax_amount"));
        sale.setTotalAmount(rs.getBigDecimal("total_amount"));
        sale.setBuyerName(rs.getString("buyer_name"));
        sale.setBuyerIdentification(rs.getString("buyer_identification"));
        sale.setBuyerEmail(rs.getString("buyer_email"));
        sale.setNotes(rs.getString("notes"));
        sale.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return sale;
    };

    public QuickSaleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private String baseSelect() {
        return "SELECT s.*,u.full_name seller_name FROM quick_sales s JOIN users u ON u.id=s.seller_id ";
    }

    public List<QuickSale> findAll() {
        return jdbcTemplate.query(baseSelect() + "ORDER BY s.created_at DESC,s.id DESC", mapper);
    }

    public Optional<QuickSale> findById(Long id) {
        return jdbcTemplate.query(baseSelect() + "WHERE s.id=?", mapper, id).stream().findFirst();
    }

    public Long insert(QuickSale sale) {
        String sql = "INSERT INTO quick_sales(sale_number,seller_id,payment_method,subtotal,tax_amount,total_amount," +
                "buyer_name,buyer_identification,buyer_email,notes) VALUES(?,?,?,?,?,?,?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, sale.getSaleNumber());
            ps.setLong(2, sale.getSellerId());
            ps.setString(3, sale.getPaymentMethod().name());
            ps.setBigDecimal(4, sale.getSubtotal());
            ps.setBigDecimal(5, sale.getTaxAmount());
            ps.setBigDecimal(6, sale.getTotalAmount());
            ps.setString(7, blankToNull(sale.getBuyerName()));
            ps.setString(8, blankToNull(sale.getBuyerIdentification()));
            ps.setString(9, blankToNull(sale.getBuyerEmail()));
            ps.setString(10, blankToNull(sale.getNotes()));
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public void updateSaleNumber(Long id, String saleNumber) {
        jdbcTemplate.update("UPDATE quick_sales SET sale_number=? WHERE id=?", saleNumber, id);
    }

    public void insertItem(Long saleId, Long partId, int quantity, java.math.BigDecimal unitPrice) {
        java.math.BigDecimal subtotal = unitPrice.multiply(java.math.BigDecimal.valueOf(quantity));
        jdbcTemplate.update("INSERT INTO quick_sale_items(quick_sale_id,spare_part_id,quantity,unit_price,subtotal) VALUES(?,?,?,?,?)",
                saleId, partId, quantity, unitPrice, subtotal);
    }

    public List<QuickSaleItem> findItems(Long saleId) {
        String sql = "SELECT i.spare_part_id,p.code part_code,p.name part_name,i.quantity,i.unit_price,i.subtotal " +
                "FROM quick_sale_items i JOIN spare_parts p ON p.id=i.spare_part_id " +
                "WHERE i.quick_sale_id=? ORDER BY p.name";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            QuickSaleItem item = new QuickSaleItem();
            item.setSparePartId(rs.getLong("spare_part_id"));
            item.setPartCode(rs.getString("part_code"));
            item.setPartName(rs.getString("part_name"));
            item.setQuantity(rs.getInt("quantity"));
            item.setUnitPrice(rs.getBigDecimal("unit_price"));
            item.setSubtotal(rs.getBigDecimal("subtotal"));
            return item;
        }, saleId);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
