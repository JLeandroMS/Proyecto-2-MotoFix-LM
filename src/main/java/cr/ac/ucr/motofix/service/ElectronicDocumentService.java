package cr.ac.ucr.motofix.service;

import cr.ac.ucr.motofix.exception.BusinessException;
import cr.ac.ucr.motofix.exception.ResourceNotFoundException;
import cr.ac.ucr.motofix.model.BillingLine;
import cr.ac.ucr.motofix.model.ElectronicDocument;
import cr.ac.ucr.motofix.model.ElectronicDocumentType;
import cr.ac.ucr.motofix.model.ElectronicDocumentLine;
import cr.ac.ucr.motofix.model.PaymentMethod;
import cr.ac.ucr.motofix.model.PaymentQuote;
import cr.ac.ucr.motofix.repository.ElectronicDocumentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
public class ElectronicDocumentService {
    private static final ZoneId COSTA_RICA = ZoneId.of("America/Costa_Rica");
    private static final DateTimeFormatter KEY_DATE = DateTimeFormatter.ofPattern("ddMMyy");
    private static final DateTimeFormatter XML_DATE = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    private final SecureRandom secureRandom = new SecureRandom();
    private final ElectronicDocumentRepository repository;
    private final BillingCalculator calculator;

    @Value("${app.invoice.issuer.name:MotoFix LM}")
    private String issuerName;
    @Value("${app.invoice.issuer.identification-type:02}")
    private String issuerIdentificationType;
    @Value("${app.invoice.issuer.identification:3101123456}")
    private String issuerIdentification;
    @Value("${app.invoice.issuer.email:facturacion@motofix.local}")
    private String issuerEmail;
    @Value("${app.invoice.issuer.phone:88888888}")
    private String issuerPhone;
    @Value("${app.invoice.issuer.address:Golfito, Puntarenas, Costa Rica}")
    private String issuerAddress;
    @Value("${app.invoice.activity-code:452001}")
    private String activityCode;
    @Value("${app.invoice.provider-id:3101123456}")
    private String providerId;
    @Value("${app.invoice.branch:001}")
    private String branch;
    @Value("${app.invoice.terminal:00001}")
    private String terminal;
    @Value("${app.invoice.default-cabys:0000000000000}")
    private String defaultCabys;

    public ElectronicDocumentService(ElectronicDocumentRepository repository, BillingCalculator calculator) {
        this.repository = repository;
        this.calculator = calculator;
    }

    public ElectronicDocument get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comprobante electrónico no encontrado"));
    }

    public Optional<ElectronicDocument> findBySource(String sourceType, Long sourceId) {
        return repository.findBySource(sourceType, sourceId);
    }

    public List<ElectronicDocumentLine> lines(Long documentId) {
        get(documentId);
        return repository.findLines(documentId);
    }

    @Transactional
    public ElectronicDocument issue(ElectronicDocumentType type, String sourceType, Long sourceId,
                                    String receiverName, String receiverIdentification, String receiverEmail,
                                    PaymentMethod paymentMethod, List<BillingLine> lines, PaymentQuote quote) {
        validateInput(type, paymentMethod, receiverName, receiverIdentification, lines, quote);

        long sequence = repository.nextSequence(type);
        String consecutive = fixedDigits(branch, 3)
                + fixedDigits(terminal, 5)
                + type.getCode()
                + String.format("%010d", sequence);
        ZonedDateTime now = ZonedDateTime.now(COSTA_RICA);
        String clave = createKey(now, consecutive);

        ElectronicDocument document = new ElectronicDocument();
        document.setDocumentNumber(type.getPrefix() + "-" + now.getYear() + "-" + String.format("%06d", sequence));
        document.setDocumentType(type);
        document.setSourceType(sourceType);
        document.setSourceId(sourceId);
        document.setClave(clave);
        document.setConsecutiveNumber(consecutive);
        document.setIssueDate(now.toLocalDateTime());
        document.setReceiverName(clean(receiverName));
        document.setReceiverIdentification(clean(receiverIdentification));
        document.setReceiverEmail(clean(receiverEmail));
        document.setPaymentMethod(paymentMethod);
        document.setSubtotal(quote.getSubtotal());
        document.setTaxAmount(quote.getTax());
        document.setTotalAmount(quote.getTotal());
        document.setStatus("GENERADO");
        document.setResponseMessage("Comprobante generado correctamente en el sistema.");
        document.setXmlContent(buildXml(document, paymentMethod, lines, now));

        Long id = repository.insert(document);
        document.setId(id);
        int lineNumber = 1;
        for (BillingLine line : lines) {
            BigDecimal subtotal = line.getSubtotal().setScale(2, RoundingMode.HALF_UP);
            BigDecimal tax = subtotal.multiply(calculator.getTaxRate()).setScale(2, RoundingMode.HALF_UP);
            repository.insertLine(id, lineNumber++, line.getCode(), line.getDescription(), line.getQuantity(),
                    line.getUnitPrice(), subtotal, tax, subtotal.add(tax).setScale(2, RoundingMode.HALF_UP));
        }
        return document;
    }

    private void validateInput(ElectronicDocumentType type, PaymentMethod paymentMethod,
                               String receiverName, String receiverIdentification,
                               List<BillingLine> lines, PaymentQuote quote) {
        if (type == null) throw new BusinessException("Seleccione un tipo de comprobante");
        if (paymentMethod == null) throw new BusinessException("Seleccione un método de pago");
        if (type.isReceiverRequired() && (isBlank(receiverName) || isBlank(receiverIdentification))) {
            throw new BusinessException("La factura electrónica requiere nombre e identificación del receptor");
        }
        if (lines == null || lines.isEmpty()) {
            throw new BusinessException("El comprobante debe contener al menos una línea");
        }
        if (quote == null || quote.getTotal() == null || quote.getTotal().signum() <= 0) {
            throw new BusinessException("El total del comprobante debe ser mayor que cero");
        }
        for (BillingLine line : lines) {
            if (line == null || line.getQuantity() <= 0 || line.getUnitPrice() == null || line.getUnitPrice().signum() < 0) {
                throw new BusinessException("El comprobante contiene una línea inválida");
            }
        }
    }

    private String buildXml(ElectronicDocument document, PaymentMethod paymentMethod,
                            List<BillingLine> lines, ZonedDateTime issueMoment) {
        String root = document.getDocumentType().getRootElement();
        BigDecimal services = lines.stream().filter(BillingLine::isService)
                .map(BillingLine::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal goods = lines.stream().filter(line -> !line.isService())
                .map(BillingLine::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal taxRatePercent = calculator.getTaxPercentage();

        StringBuilder xml = new StringBuilder(6000);
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append('<').append(root).append(" xmlns=\"")
                .append(document.getDocumentType().getNamespace()).append("\">\n");
        tag(xml, "Clave", document.getClave(), 1);
        tag(xml, "ProveedorSistemas", cleanIdentification(providerId), 1);
        tag(xml, "CodigoActividadEmisor", activityCode, 1);
        tag(xml, "NumeroConsecutivo", document.getConsecutiveNumber(), 1);
        tag(xml, "FechaEmision", issueMoment.format(XML_DATE), 1);

        xml.append("  <Emisor>\n");
        tag(xml, "Nombre", issuerName, 2);
        xml.append("    <Identificacion>\n");
        tag(xml, "Tipo", issuerIdentificationType, 3);
        tag(xml, "Numero", cleanIdentification(issuerIdentification), 3);
        xml.append("    </Identificacion>\n");
        xml.append("    <Ubicacion>\n");
        tag(xml, "Provincia", "6", 3);
        tag(xml, "Canton", "07", 3);
        tag(xml, "Distrito", "01", 3);
        tag(xml, "OtrasSenas", issuerAddress, 3);
        xml.append("    </Ubicacion>\n");
        xml.append("    <Telefono>\n");
        tag(xml, "CodigoPais", "506", 3);
        tag(xml, "NumTelefono", digitsOnly(issuerPhone), 3);
        xml.append("    </Telefono>\n");
        tag(xml, "CorreoElectronico", issuerEmail, 2);
        xml.append("  </Emisor>\n");

        if (!isBlank(document.getReceiverName()) || document.getDocumentType().isReceiverRequired()) {
            xml.append("  <Receptor>\n");
            tag(xml, "Nombre", document.getReceiverName(), 2);
            if (!isBlank(document.getReceiverIdentification())) {
                xml.append("    <Identificacion>\n");
                tag(xml, "Tipo", identificationType(document.getReceiverIdentification()), 3);
                tag(xml, "Numero", cleanIdentification(document.getReceiverIdentification()), 3);
                xml.append("    </Identificacion>\n");
            }
            if (!isBlank(document.getReceiverEmail())) {
                tag(xml, "CorreoElectronico", document.getReceiverEmail(), 2);
            }
            xml.append("  </Receptor>\n");
        }

        tag(xml, "CondicionVenta", "01", 1);

        xml.append("  <DetalleServicio>\n");
        int lineNumber = 1;
        for (BillingLine line : lines) {
            BigDecimal subtotal = line.getSubtotal().setScale(5, RoundingMode.HALF_UP);
            BigDecimal tax = line.getSubtotal().multiply(calculator.getTaxRate())
                    .setScale(5, RoundingMode.HALF_UP);
            xml.append("    <LineaDetalle>\n");
            tag(xml, "NumeroLinea", String.valueOf(lineNumber++), 3);
            tag(xml, "CodigoCABYS", fixedDigits(defaultCabys, 13), 3);
            xml.append("      <CodigoComercial>\n");
            tag(xml, "Tipo", "04", 4);
            tag(xml, "Codigo", line.getCode(), 4);
            xml.append("      </CodigoComercial>\n");
            tag(xml, "Cantidad", decimal(BigDecimal.valueOf(line.getQuantity())), 3);
            tag(xml, "UnidadMedida", "Unid", 3);
            tag(xml, "Detalle", line.getDescription(), 3);
            tag(xml, "PrecioUnitario", decimal(line.getUnitPrice()), 3);
            tag(xml, "MontoTotal", decimal(subtotal), 3);
            tag(xml, "SubTotal", decimal(subtotal), 3);
            xml.append("      <Impuesto>\n");
            tag(xml, "Codigo", "01", 4);
            tag(xml, "CodigoTarifaIVA", "08", 4);
            tag(xml, "Tarifa", decimal(taxRatePercent), 4);
            tag(xml, "Monto", decimal(tax), 4);
            xml.append("      </Impuesto>\n");
            tag(xml, "ImpuestoNeto", decimal(tax), 3);
            tag(xml, "MontoTotalLinea", decimal(subtotal.add(tax)), 3);
            xml.append("    </LineaDetalle>\n");
        }
        xml.append("  </DetalleServicio>\n");

        xml.append("  <ResumenFactura>\n");
        xml.append("    <CodigoTipoMoneda>\n");
        tag(xml, "CodigoMoneda", "CRC", 3);
        tag(xml, "TipoCambio", "1.00000", 3);
        xml.append("    </CodigoTipoMoneda>\n");
        tag(xml, "TotalServGravados", decimal(services), 2);
        tag(xml, "TotalMercanciasGravadas", decimal(goods), 2);
        tag(xml, "TotalGravado", decimal(document.getSubtotal()), 2);
        tag(xml, "TotalVenta", decimal(document.getSubtotal()), 2);
        tag(xml, "TotalVentaNeta", decimal(document.getSubtotal()), 2);
        xml.append("    <TotalDesgloseImpuesto>\n");
        tag(xml, "Codigo", "01", 3);
        tag(xml, "CodigoTarifaIVA", "08", 3);
        tag(xml, "TotalMontoImpuesto", decimal(document.getTaxAmount()), 3);
        xml.append("    </TotalDesgloseImpuesto>\n");
        tag(xml, "TotalImpuesto", decimal(document.getTaxAmount()), 2);
        xml.append("    <MedioPago>\n");
        tag(xml, "TipoMedioPago", paymentMethod.getHaciendaCode(), 3);
        tag(xml, "TotalMedioPago", decimal(document.getTotalAmount()), 3);
        xml.append("    </MedioPago>\n");
        tag(xml, "TotalComprobante", decimal(document.getTotalAmount()), 2);
        xml.append("  </ResumenFactura>\n");
        xml.append("</").append(root).append(">\n");
        return xml.toString();
    }

    private String createKey(ZonedDateTime now, String consecutive) {
        String issuer = fixedDigits(normalizeForKey(issuerIdentification), 12);
        String security = String.format("%08d", secureRandom.nextInt(100_000_000));
        return "506" + now.format(KEY_DATE) + issuer + consecutive + "1" + security;
    }

    private String identificationType(String value) {
        int length = cleanIdentification(value).length();
        if (length == 9) return "01";
        if (length == 10) return "02";
        if (length == 11 || length == 12) return "03";
        return "05";
    }

    private String normalizeForKey(String value) {
        String normalized = cleanIdentification(value);
        return normalized.length() > 12 ? normalized.substring(normalized.length() - 12) : normalized;
    }

    private String cleanIdentification(String value) {
        return value == null ? "" : value.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
    }

    private String digitsOnly(String value) {
        String digits = value == null ? "" : value.replaceAll("\\D", "");
        return digits.isEmpty() ? "88888888" : digits;
    }

    private String fixedDigits(String value, int length) {
        String normalized = value == null ? "" : value.replaceAll("[^A-Za-z0-9]", "").toUpperCase();
        if (normalized.length() > length) normalized = normalized.substring(normalized.length() - length);
        return String.format("%" + length + "s", normalized).replace(' ', '0');
    }

    private String decimal(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value)
                .setScale(5, RoundingMode.HALF_UP).toPlainString();
    }

    private void tag(StringBuilder xml, String name, String value, int indent) {
        xml.append("  ".repeat(Math.max(0, indent))).append('<').append(name).append('>')
                .append(escapeXml(value)).append("</").append(name).append(">\n");
    }

    private String escapeXml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }

    private String clean(String value) {
        return isBlank(value) ? null : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
