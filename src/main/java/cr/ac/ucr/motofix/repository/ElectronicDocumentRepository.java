package cr.ac.ucr.motofix.repository;

import cr.ac.ucr.motofix.model.ElectronicDocument;
import cr.ac.ucr.motofix.model.ElectronicDocumentType;
import cr.ac.ucr.motofix.model.ElectronicDocumentLine;
import cr.ac.ucr.motofix.model.PaymentMethod;
import org.springframework.dao.EmptyResultDataAccessException;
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
public class ElectronicDocumentRepository {
    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<ElectronicDocument> mapper = (rs, rowNum) -> {
        ElectronicDocument document = new ElectronicDocument();
        document.setId(rs.getLong("id"));
        document.setDocumentNumber(rs.getString("document_number"));
        document.setDocumentType(ElectronicDocumentType.valueOf(rs.getString("document_type")));
        document.setSourceType(rs.getString("source_type"));
        document.setSourceId(rs.getLong("source_id"));
        document.setClave(rs.getString("clave"));
        document.setConsecutiveNumber(rs.getString("consecutive_number"));
        document.setIssueDate(rs.getTimestamp("issue_date").toLocalDateTime());
        document.setReceiverName(rs.getString("receiver_name"));
        document.setReceiverIdentification(rs.getString("receiver_identification"));
        document.setReceiverEmail(rs.getString("receiver_email"));
        document.setPaymentMethod(PaymentMethod.valueOf(rs.getString("payment_method")));
        document.setSubtotal(rs.getBigDecimal("subtotal"));
        document.setTaxAmount(rs.getBigDecimal("tax_amount"));
        document.setTotalAmount(rs.getBigDecimal("total_amount"));
        document.setStatus(rs.getString("status"));
        document.setXmlContent(rs.getString("xml_content"));
        document.setResponseMessage(rs.getString("response_message"));
        document.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return document;
    };

    public ElectronicDocumentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long nextSequence(ElectronicDocumentType type) {
        try {
            Long current = jdbcTemplate.queryForObject(
                    "SELECT next_value FROM electronic_document_sequences WHERE document_type=? FOR UPDATE",
                    Long.class, type.name());
            jdbcTemplate.update("UPDATE electronic_document_sequences SET next_value=next_value+1 WHERE document_type=?", type.name());
            return current == null ? 1L : current;
        } catch (EmptyResultDataAccessException ex) {
            jdbcTemplate.update("INSERT INTO electronic_document_sequences(document_type,next_value) VALUES(?,?)", type.name(), 2L);
            return 1L;
        }
    }

    public Long insert(ElectronicDocument document) {
        String sql = "INSERT INTO electronic_documents(document_number,document_type,source_type,source_id,clave," +
                "consecutive_number,issue_date,receiver_name,receiver_identification,receiver_email,payment_method,subtotal,tax_amount," +
                "total_amount,status,xml_content,response_message) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, document.getDocumentNumber());
            ps.setString(2, document.getDocumentType().name());
            ps.setString(3, document.getSourceType());
            ps.setLong(4, document.getSourceId());
            ps.setString(5, document.getClave());
            ps.setString(6, document.getConsecutiveNumber());
            ps.setObject(7, document.getIssueDate());
            ps.setString(8, blankToNull(document.getReceiverName()));
            ps.setString(9, blankToNull(document.getReceiverIdentification()));
            ps.setString(10, blankToNull(document.getReceiverEmail()));
            ps.setString(11, document.getPaymentMethod().name());
            ps.setBigDecimal(12, document.getSubtotal());
            ps.setBigDecimal(13, document.getTaxAmount());
            ps.setBigDecimal(14, document.getTotalAmount());
            ps.setString(15, document.getStatus());
            ps.setString(16, document.getXmlContent());
            ps.setString(17, blankToNull(document.getResponseMessage()));
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public void insertLine(Long documentId, int lineNumber, String itemCode, String description,
                           int quantity, java.math.BigDecimal unitPrice, java.math.BigDecimal subtotal,
                           java.math.BigDecimal taxAmount, java.math.BigDecimal totalLine) {
        jdbcTemplate.update("INSERT INTO electronic_document_lines(document_id,line_number,item_code,description," +
                        "quantity,unit_price,subtotal,tax_amount,total_line) VALUES(?,?,?,?,?,?,?,?,?)",
                documentId, lineNumber, itemCode, description, quantity, unitPrice, subtotal, taxAmount, totalLine);
    }

    public List<ElectronicDocumentLine> findLines(Long documentId) {
        String sql = "SELECT id,document_id,line_number,item_code,description,quantity,unit_price,subtotal,tax_amount,total_line " +
                "FROM electronic_document_lines WHERE document_id=? ORDER BY line_number";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            ElectronicDocumentLine line = new ElectronicDocumentLine();
            line.setId(rs.getLong("id"));
            line.setDocumentId(rs.getLong("document_id"));
            line.setLineNumber(rs.getInt("line_number"));
            line.setItemCode(rs.getString("item_code"));
            line.setDescription(rs.getString("description"));
            line.setQuantity(rs.getInt("quantity"));
            line.setUnitPrice(rs.getBigDecimal("unit_price"));
            line.setSubtotal(rs.getBigDecimal("subtotal"));
            line.setTaxAmount(rs.getBigDecimal("tax_amount"));
            line.setTotalLine(rs.getBigDecimal("total_line"));
            return line;
        }, documentId);
    }

    public Optional<ElectronicDocument> findById(Long id) {
        return jdbcTemplate.query("SELECT * FROM electronic_documents WHERE id=?", mapper, id).stream().findFirst();
    }

    public Optional<ElectronicDocument> findBySource(String sourceType, Long sourceId) {
        return jdbcTemplate.query("SELECT * FROM electronic_documents WHERE source_type=? AND source_id=?", mapper,
                sourceType, sourceId).stream().findFirst();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
