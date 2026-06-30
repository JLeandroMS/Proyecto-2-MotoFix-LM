package cr.ac.ucr.motofix.repository;

import cr.ac.ucr.motofix.model.PaymentMethod;
import cr.ac.ucr.motofix.model.WorkOrderPayment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Optional;

@Repository
public class WorkOrderPaymentRepository {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<WorkOrderPayment> mapper = (rs, rowNum) -> {
        WorkOrderPayment payment = new WorkOrderPayment();
        payment.setId(rs.getLong("id"));
        payment.setPaymentNumber(rs.getString("payment_number"));
        payment.setWorkOrderId(rs.getLong("work_order_id"));
        payment.setReceivedBy(rs.getLong("received_by"));
        payment.setReceivedByName(rs.getString("received_by_name"));
        payment.setPaymentMethod(PaymentMethod.valueOf(rs.getString("payment_method")));
        payment.setSubtotal(rs.getBigDecimal("subtotal"));
        payment.setTaxAmount(rs.getBigDecimal("tax_amount"));
        payment.setTotalAmount(rs.getBigDecimal("total_amount"));
        payment.setPaidAt(rs.getTimestamp("paid_at").toLocalDateTime());
        payment.setNotes(rs.getString("notes"));
        return payment;
    };

    public WorkOrderPaymentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private String baseSelect() {
        return "SELECT p.*,u.full_name received_by_name FROM work_order_payments p " +
                "JOIN users u ON u.id=p.received_by ";
    }

    public Optional<WorkOrderPayment> findById(Long id) {
        return jdbcTemplate.query(baseSelect() + "WHERE p.id=?", mapper, id).stream().findFirst();
    }

    public Optional<WorkOrderPayment> findByOrderId(Long orderId) {
        return jdbcTemplate.query(baseSelect() + "WHERE p.work_order_id=?", mapper, orderId).stream().findFirst();
    }

    public Long insert(WorkOrderPayment payment) {
        String sql = "INSERT INTO work_order_payments(payment_number,work_order_id,received_by,payment_method," +
                "subtotal,tax_amount,total_amount,notes) VALUES(?,?,?,?,?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, payment.getPaymentNumber());
            ps.setLong(2, payment.getWorkOrderId());
            ps.setLong(3, payment.getReceivedBy());
            ps.setString(4, payment.getPaymentMethod().name());
            ps.setBigDecimal(5, payment.getSubtotal());
            ps.setBigDecimal(6, payment.getTaxAmount());
            ps.setBigDecimal(7, payment.getTotalAmount());
            ps.setString(8, blankToNull(payment.getNotes()));
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public void updatePaymentNumber(Long id, String paymentNumber) {
        jdbcTemplate.update("UPDATE work_order_payments SET payment_number=? WHERE id=?", paymentNumber, id);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
