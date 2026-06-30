package cr.ac.ucr.motofix.repository;

import cr.ac.ucr.motofix.dto.ReportFilter;
import cr.ac.ucr.motofix.model.WorkOrder;
import cr.ac.ucr.motofix.model.WorkOrderPartItem;
import cr.ac.ucr.motofix.model.WorkOrderServiceItem;
import cr.ac.ucr.motofix.model.WorkOrderStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class WorkOrderRepository {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<WorkOrder> orderMapper = (rs, rowNum) -> {
        WorkOrder order = new WorkOrder();
        order.setId(rs.getLong("id"));
        order.setOrderNumber(rs.getString("order_number"));
        order.setClientId(rs.getLong("client_id"));
        order.setClientName(rs.getString("client_name"));
        order.setMotorcycleId(rs.getLong("motorcycle_id"));
        order.setMotorcycleDescription(rs.getString("motorcycle_description"));
        long mechanicId = rs.getLong("mechanic_id");
        order.setMechanicId(rs.wasNull() ? null : mechanicId);
        order.setMechanicName(rs.getString("mechanic_name"));
        order.setStatus(WorkOrderStatus.fromDatabase(rs.getString("status")));
        order.setEntryDate(rs.getDate("entry_date").toLocalDate());
        order.setEstimatedDelivery(rs.getDate("estimated_delivery") == null ? null : rs.getDate("estimated_delivery").toLocalDate());
        order.setProblemDescription(rs.getString("problem_description"));
        order.setObservations(rs.getString("observations"));
        order.setLaborCost(rs.getBigDecimal("labor_cost"));
        order.setServicesCost(rs.getBigDecimal("services_cost"));
        order.setPartsCost(rs.getBigDecimal("parts_cost"));
        order.setTotalCost(rs.getBigDecimal("total_cost"));
        long paymentId = rs.getLong("payment_id");
        order.setPaymentId(rs.wasNull() ? null : paymentId);
        order.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        order.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return order;
    };

    public WorkOrderRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private String baseSelect() {
        return "SELECT o.*, c.full_name client_name, " +
                "CONCAT(m.brand,' ',m.model,' (',m.plate,')') motorcycle_description, " +
                "u.full_name mechanic_name, p.id payment_id " +
                "FROM work_orders o " +
                "JOIN clients c ON c.id=o.client_id " +
                "JOIN motorcycles m ON m.id=o.motorcycle_id " +
                "LEFT JOIN users u ON u.id=o.mechanic_id " +
                "LEFT JOIN work_order_payments p ON p.work_order_id=o.id ";
    }

    public List<WorkOrder> findAll(String search, WorkOrderStatus status) {
        StringBuilder sql = new StringBuilder(baseSelect()).append(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (search != null && !search.isBlank()) {
            String term = "%" + search.trim() + "%";
            sql.append("AND (o.order_number LIKE ? OR c.full_name LIKE ? OR m.plate LIKE ?) ");
            params.add(term);
            params.add(term);
            params.add(term);
        }
        if (status != null) {
            sql.append("AND o.status=? ");
            params.add(status.name());
        }
        sql.append("ORDER BY o.entry_date DESC,o.id DESC");
        return jdbcTemplate.query(sql.toString(), orderMapper, params.toArray());
    }

    public List<WorkOrder> findRecent(int limit) {
        return jdbcTemplate.query(baseSelect() + " ORDER BY o.created_at DESC LIMIT ?", orderMapper, limit);
    }

    public List<WorkOrder> findByFilter(ReportFilter filter) {
        StringBuilder sql = new StringBuilder(baseSelect()).append(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (filter != null) {
            if (filter.getStatus() != null) {
                sql.append("AND o.status=? ");
                params.add(filter.getStatus().name());
            }
            if (filter.getClientId() != null) {
                sql.append("AND o.client_id=? ");
                params.add(filter.getClientId());
            }
            if (filter.getFromDate() != null) {
                sql.append("AND o.entry_date>=? ");
                params.add(filter.getFromDate());
            }
            if (filter.getToDate() != null) {
                sql.append("AND o.entry_date<=? ");
                params.add(filter.getToDate());
            }
        }
        sql.append("ORDER BY o.entry_date DESC,o.id DESC");
        return jdbcTemplate.query(sql.toString(), orderMapper, params.toArray());
    }

    public Optional<WorkOrder> findById(Long id) {
        return jdbcTemplate.query(baseSelect() + " WHERE o.id=?", orderMapper, id).stream().findFirst();
    }

    public List<WorkOrderServiceItem> findServiceItems(Long orderId) {
        String sql = "SELECT os.service_id,s.name service_name,os.quantity,os.unit_price,os.subtotal " +
                "FROM work_order_services os JOIN workshop_services s ON s.id=os.service_id " +
                "WHERE os.work_order_id=? ORDER BY s.name";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            WorkOrderServiceItem item = new WorkOrderServiceItem();
            item.setServiceId(rs.getLong("service_id"));
            item.setServiceName(rs.getString("service_name"));
            item.setQuantity(rs.getInt("quantity"));
            item.setUnitPrice(rs.getBigDecimal("unit_price"));
            item.setSubtotal(rs.getBigDecimal("subtotal"));
            return item;
        }, orderId);
    }

    public List<WorkOrderPartItem> findPartItems(Long orderId) {
        String sql = "SELECT op.spare_part_id,p.code part_code,p.name part_name,op.quantity,op.unit_price,op.subtotal " +
                "FROM work_order_parts op JOIN spare_parts p ON p.id=op.spare_part_id " +
                "WHERE op.work_order_id=? ORDER BY p.name";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            WorkOrderPartItem item = new WorkOrderPartItem();
            item.setSparePartId(rs.getLong("spare_part_id"));
            item.setPartCode(rs.getString("part_code"));
            item.setPartName(rs.getString("part_name"));
            item.setQuantity(rs.getInt("quantity"));
            item.setUnitPrice(rs.getBigDecimal("unit_price"));
            item.setSubtotal(rs.getBigDecimal("subtotal"));
            return item;
        }, orderId);
    }

    public void updateOrderNumber(Long id, String orderNumber) {
        jdbcTemplate.update("UPDATE work_orders SET order_number=? WHERE id=?", orderNumber, id);
    }

    public Long insert(WorkOrder order) {
        String sql = "INSERT INTO work_orders(order_number,client_id,motorcycle_id,mechanic_id,status,entry_date,estimated_delivery," +
                "problem_description,observations,labor_cost,services_cost,parts_cost,total_cost) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, order.getOrderNumber());
            ps.setLong(2, order.getClientId());
            ps.setLong(3, order.getMotorcycleId());
            if (order.getMechanicId() == null) ps.setNull(4, Types.BIGINT); else ps.setLong(4, order.getMechanicId());
            ps.setString(5, order.getStatus().name());
            ps.setObject(6, order.getEntryDate());
            if (order.getEstimatedDelivery() == null) ps.setNull(7, Types.DATE); else ps.setObject(7, order.getEstimatedDelivery());
            ps.setString(8, order.getProblemDescription());
            ps.setString(9, blankToNull(order.getObservations()));
            ps.setBigDecimal(10, order.getLaborCost());
            ps.setBigDecimal(11, order.getServicesCost());
            ps.setBigDecimal(12, order.getPartsCost());
            ps.setBigDecimal(13, order.getTotalCost());
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public void update(WorkOrder order) {
        String sql = "UPDATE work_orders SET client_id=?,motorcycle_id=?,mechanic_id=?,status=?,entry_date=?,estimated_delivery=?," +
                "problem_description=?,observations=?,labor_cost=?,services_cost=?,parts_cost=?,total_cost=? WHERE id=?";
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setLong(1, order.getClientId());
            ps.setLong(2, order.getMotorcycleId());
            if (order.getMechanicId() == null) ps.setNull(3, Types.BIGINT); else ps.setLong(3, order.getMechanicId());
            ps.setString(4, order.getStatus().name());
            ps.setObject(5, order.getEntryDate());
            if (order.getEstimatedDelivery() == null) ps.setNull(6, Types.DATE); else ps.setObject(6, order.getEstimatedDelivery());
            ps.setString(7, order.getProblemDescription());
            ps.setString(8, blankToNull(order.getObservations()));
            ps.setBigDecimal(9, order.getLaborCost());
            ps.setBigDecimal(10, order.getServicesCost());
            ps.setBigDecimal(11, order.getPartsCost());
            ps.setBigDecimal(12, order.getTotalCost());
            ps.setLong(13, order.getId());
            return ps;
        });
    }

    public void updateStatus(Long id, WorkOrderStatus status) {
        jdbcTemplate.update("UPDATE work_orders SET status=? WHERE id=?", status.name(), id);
    }

    public void deleteItems(Long orderId) {
        jdbcTemplate.update("DELETE FROM work_order_services WHERE work_order_id=?", orderId);
        jdbcTemplate.update("DELETE FROM work_order_parts WHERE work_order_id=?", orderId);
    }

    public void insertServiceItem(Long orderId, Long serviceId, int quantity, java.math.BigDecimal unitPrice) {
        java.math.BigDecimal subtotal = unitPrice.multiply(java.math.BigDecimal.valueOf(quantity));
        jdbcTemplate.update("INSERT INTO work_order_services(work_order_id,service_id,quantity,unit_price,subtotal) VALUES(?,?,?,?,?)",
                orderId, serviceId, quantity, unitPrice, subtotal);
    }

    public void insertPartItem(Long orderId, Long partId, int quantity, java.math.BigDecimal unitPrice) {
        java.math.BigDecimal subtotal = unitPrice.multiply(java.math.BigDecimal.valueOf(quantity));
        jdbcTemplate.update("INSERT INTO work_order_parts(work_order_id,spare_part_id,quantity,unit_price,subtotal) VALUES(?,?,?,?,?)",
                orderId, partId, quantity, unitPrice, subtotal);
    }

    public long countByStatus(WorkOrderStatus status) {
        Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM work_orders WHERE status=?", Long.class, status.name());
        return count == null ? 0L : count;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
