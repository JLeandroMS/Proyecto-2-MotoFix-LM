package cr.ac.ucr.motofix.service;

import cr.ac.ucr.motofix.dto.QuickSaleForm;
import cr.ac.ucr.motofix.dto.WorkOrderPaymentForm;
import cr.ac.ucr.motofix.exception.BusinessException;
import cr.ac.ucr.motofix.exception.ResourceNotFoundException;
import cr.ac.ucr.motofix.model.*;
import cr.ac.ucr.motofix.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
public class BillingService {
    public static final String SOURCE_WORK_ORDER_PAYMENT = "WORK_ORDER_PAYMENT";
    public static final String SOURCE_QUICK_SALE = "QUICK_SALE";

    private final WorkOrderService workOrderService;
    private final ClientRepository clientRepository;
    private final SparePartRepository partRepository;
    private final UserRepository userRepository;
    private final WorkOrderPaymentRepository paymentRepository;
    private final QuickSaleRepository quickSaleRepository;
    private final ElectronicDocumentService documentService;
    private final BillingCalculator calculator;

    public BillingService(WorkOrderService workOrderService, ClientRepository clientRepository,
                          SparePartRepository partRepository, UserRepository userRepository,
                          WorkOrderPaymentRepository paymentRepository, QuickSaleRepository quickSaleRepository,
                          ElectronicDocumentService documentService, BillingCalculator calculator) {
        this.workOrderService = workOrderService;
        this.clientRepository = clientRepository;
        this.partRepository = partRepository;
        this.userRepository = userRepository;
        this.paymentRepository = paymentRepository;
        this.quickSaleRepository = quickSaleRepository;
        this.documentService = documentService;
        this.calculator = calculator;
    }

    public WorkOrderPaymentForm paymentForm(Long orderId) {
        WorkOrder order = workOrderService.get(orderId);
        Client client = clientRepository.findById(order.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente de la orden no encontrado"));
        WorkOrderPaymentForm form = new WorkOrderPaymentForm();
        form.setReceiverName(client.getFullName());
        form.setReceiverIdentification(client.getIdentification());
        form.setReceiverEmail(client.getEmail());
        return form;
    }

    public PaymentQuote quoteOrder(Long orderId) {
        return calculator.calculate(workOrderService.get(orderId).getTotalCost());
    }

    public BigDecimal taxPercentage() { return calculator.getTaxPercentage(); }

    public BigDecimal taxRate() { return calculator.getTaxRate(); }

    public Optional<WorkOrderPayment> paymentForOrder(Long orderId) {
        return paymentRepository.findByOrderId(orderId);
    }

    public Optional<ElectronicDocument> documentForPayment(Long paymentId) {
        return documentService.findBySource(SOURCE_WORK_ORDER_PAYMENT, paymentId);
    }

    public List<QuickSale> listQuickSales() { return quickSaleRepository.findAll(); }

    public QuickSale getQuickSale(Long id) {
        return quickSaleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Venta rápida no encontrada"));
    }

    public List<QuickSaleItem> quickSaleItems(Long id) {
        getQuickSale(id);
        return quickSaleRepository.findItems(id);
    }

    public Optional<ElectronicDocument> documentForQuickSale(Long saleId) {
        return documentService.findBySource(SOURCE_QUICK_SALE, saleId);
    }

    @Transactional
    public BillingResult payWorkOrder(Long orderId, WorkOrderPaymentForm form, Long currentUserId) {
        validateSeller(currentUserId);
        WorkOrder order = workOrderService.get(orderId);
        if (order.isPaid() || paymentRepository.findByOrderId(orderId).isPresent()) {
            throw new BusinessException("Esta orden ya fue pagada");
        }
        if (order.getStatus() == WorkOrderStatus.CANCELADA) {
            throw new BusinessException("No se puede pagar una orden cancelada");
        }
        if (order.getStatus() != WorkOrderStatus.FINALIZADA) {
            throw new BusinessException("La orden debe estar finalizada antes de registrar el pago");
        }
        validateDocumentReceiver(form.getDocumentType(), form.getReceiverName(), form.getReceiverIdentification());

        List<BillingLine> lines = workOrderLines(orderId, order);
        PaymentQuote quote = calculator.calculate(lines);

        WorkOrderPayment payment = new WorkOrderPayment();
        payment.setPaymentNumber("TMP-" + UUID.randomUUID().toString().substring(0, 20));
        payment.setWorkOrderId(orderId);
        payment.setReceivedBy(currentUserId);
        payment.setPaymentMethod(form.getPaymentMethod());
        payment.setSubtotal(quote.getSubtotal());
        payment.setTaxAmount(quote.getTax());
        payment.setTotalAmount(quote.getTotal());
        payment.setNotes(clean(form.getNotes()));
        Long paymentId = paymentRepository.insert(payment);
        paymentRepository.updatePaymentNumber(paymentId, String.format("PAG-%d-%05d", LocalDate.now().getYear(), paymentId));

        ElectronicDocument document = documentService.issue(
                form.getDocumentType(), SOURCE_WORK_ORDER_PAYMENT, paymentId,
                form.getReceiverName(), form.getReceiverIdentification(), form.getReceiverEmail(),
                form.getPaymentMethod(), lines, quote);
        return new BillingResult(paymentId, document.getId());
    }

    @Transactional
    public BillingResult createQuickSale(QuickSaleForm form, Long currentUserId) {
        validateSeller(currentUserId);
        validateDocumentReceiver(form.getDocumentType(), form.getBuyerName(), form.getBuyerIdentification());

        Map<SparePart, Integer> selectedParts = new LinkedHashMap<>();
        if (form.getPartQuantities() != null) {
            for (Map.Entry<Long, Integer> entry : form.getPartQuantities().entrySet()) {
                int quantity = entry.getValue() == null ? 0 : entry.getValue();
                if (quantity <= 0) continue;
                SparePart part = partRepository.findById(entry.getKey())
                        .orElseThrow(() -> new BusinessException("Uno de los repuestos seleccionados no existe"));
                if (!part.isActive()) throw new BusinessException("El repuesto " + part.getName() + " está inactivo");
                if (part.getStock() < quantity) {
                    throw new BusinessException("Inventario insuficiente para " + part.getName() + ". Disponible: " + part.getStock());
                }
                selectedParts.put(part, quantity);
            }
        }
        if (selectedParts.isEmpty()) {
            throw new BusinessException("Seleccione al menos un repuesto con cantidad mayor que cero");
        }

        List<BillingLine> lines = new ArrayList<>();
        for (Map.Entry<SparePart, Integer> entry : selectedParts.entrySet()) {
            SparePart part = entry.getKey();
            lines.add(new BillingLine(part.getCode(), part.getName(), entry.getValue(), part.getUnitPrice(), false));
        }
        PaymentQuote quote = calculator.calculate(lines);

        QuickSale sale = new QuickSale();
        sale.setSaleNumber("TMP-" + UUID.randomUUID().toString().substring(0, 20));
        sale.setSellerId(currentUserId);
        sale.setPaymentMethod(form.getPaymentMethod());
        sale.setSubtotal(quote.getSubtotal());
        sale.setTaxAmount(quote.getTax());
        sale.setTotalAmount(quote.getTotal());
        sale.setBuyerName(clean(form.getBuyerName()));
        sale.setBuyerIdentification(clean(form.getBuyerIdentification()));
        sale.setBuyerEmail(clean(form.getBuyerEmail()));
        sale.setNotes(clean(form.getNotes()));
        Long saleId = quickSaleRepository.insert(sale);
        quickSaleRepository.updateSaleNumber(saleId, String.format("VR-%d-%05d", LocalDate.now().getYear(), saleId));

        for (Map.Entry<SparePart, Integer> entry : selectedParts.entrySet()) {
            SparePart part = entry.getKey();
            int quantity = entry.getValue();
            partRepository.adjustStock(part.getId(), -quantity);
            quickSaleRepository.insertItem(saleId, part.getId(), quantity, part.getUnitPrice());
        }

        ElectronicDocument document = documentService.issue(
                form.getDocumentType(), SOURCE_QUICK_SALE, saleId,
                form.getBuyerName(), form.getBuyerIdentification(), form.getBuyerEmail(),
                form.getPaymentMethod(), lines, quote);
        return new BillingResult(saleId, document.getId());
    }

    private List<BillingLine> workOrderLines(Long orderId, WorkOrder order) {
        List<BillingLine> lines = new ArrayList<>();
        for (WorkOrderServiceItem item : workOrderService.serviceItems(orderId)) {
            lines.add(new BillingLine("SERV-" + item.getServiceId(), item.getServiceName(),
                    item.getQuantity(), item.getUnitPrice(), true));
        }
        for (WorkOrderPartItem item : workOrderService.partItems(orderId)) {
            lines.add(new BillingLine(item.getPartCode(), item.getPartName(),
                    item.getQuantity(), item.getUnitPrice(), false));
        }
        if (order.getLaborCost() != null && order.getLaborCost().signum() > 0) {
            lines.add(new BillingLine("MANO-OBRA", "Mano de obra", 1, order.getLaborCost(), true));
        }
        if (lines.isEmpty()) {
            throw new BusinessException("La orden no contiene conceptos cobrables");
        }
        return lines;
    }

    private void validateSeller(Long userId) {
        UserAccount user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("El usuario de la sesión no existe"));
        if (!user.isActive() || !("ADMIN".equals(user.getRoleName()) || "VENDOR".equals(user.getRoleName()))) {
            throw new BusinessException("Solo un administrador o vendedor puede registrar pagos y ventas rápidas");
        }
    }

    private void validateDocumentReceiver(ElectronicDocumentType type, String name, String identification) {
        if (type == null) throw new BusinessException("Seleccione el tipo de comprobante");
        if (type.isReceiverRequired() && (isBlank(name) || isBlank(identification))) {
            throw new BusinessException("Para emitir factura electrónica debe indicar el nombre y la identificación del comprador");
        }
    }

    private String clean(String value) { return isBlank(value) ? null : value.trim(); }
    private boolean isBlank(String value) { return value == null || value.isBlank(); }
}
