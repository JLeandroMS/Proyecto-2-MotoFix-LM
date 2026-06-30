package cr.ac.ucr.motofix.service;

import cr.ac.ucr.motofix.dto.ReportFilter;
import cr.ac.ucr.motofix.dto.WorkOrderForm;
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
public class WorkOrderService {
    private final WorkOrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final MotorcycleRepository motorcycleRepository;
    private final UserRepository userRepository;
    private final WorkshopServiceRepository serviceRepository;
    private final SparePartRepository partRepository;

    public WorkOrderService(WorkOrderRepository orderRepository,
                            ClientRepository clientRepository,
                            MotorcycleRepository motorcycleRepository,
                            UserRepository userRepository,
                            WorkshopServiceRepository serviceRepository,
                            SparePartRepository partRepository) {
        this.orderRepository = orderRepository;
        this.clientRepository = clientRepository;
        this.motorcycleRepository = motorcycleRepository;
        this.userRepository = userRepository;
        this.serviceRepository = serviceRepository;
        this.partRepository = partRepository;
    }

    public List<WorkOrder> list(String search, WorkOrderStatus status) { return orderRepository.findAll(search, status); }
    public List<WorkOrder> recent(int limit) { return orderRepository.findRecent(limit); }
    public List<WorkOrder> report(ReportFilter filter) { return orderRepository.findByFilter(filter); }
    public WorkOrder get(Long id) { return orderRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Orden de trabajo no encontrada")); }
    public List<WorkOrderServiceItem> serviceItems(Long id) { get(id); return orderRepository.findServiceItems(id); }
    public List<WorkOrderPartItem> partItems(Long id) { get(id); return orderRepository.findPartItems(id); }
    public long countByStatus(WorkOrderStatus status) { return orderRepository.countByStatus(status); }

    @Transactional
    public Long create(WorkOrderForm form) {
        validateReferences(form);
        Calculation calculation = calculate(form);
        WorkOrder order = map(form, new WorkOrder(), calculation);
        // El ID autoincremental se usa para generar el número definitivo.
        order.setOrderNumber("TMP-" + UUID.randomUUID().toString().substring(0, 20));
        Long orderId = orderRepository.insert(order);
        orderRepository.updateOrderNumber(orderId, formatOrderNumber(orderId));
        insertItemsAndAdjustStock(orderId, calculation);
        return orderId;
    }

    @Transactional
    public void update(WorkOrderForm form) {
        WorkOrder existing = get(form.getId());
        if (existing.isPaid()) {
            throw new BusinessException("No se puede editar una orden que ya fue pagada");
        }
        validateReferences(form);

        // Se restaura el inventario antes de recalcular la orden.
        for (WorkOrderPartItem oldItem : orderRepository.findPartItems(existing.getId())) {
            partRepository.adjustStock(oldItem.getSparePartId(), oldItem.getQuantity());
        }
        orderRepository.deleteItems(existing.getId());

        Calculation calculation = calculate(form);
        WorkOrder updated = map(form, existing, calculation);
        orderRepository.update(updated);
        insertItemsAndAdjustStock(existing.getId(), calculation);
    }

    public WorkOrderForm toForm(Long id) {
        WorkOrder order = get(id);
        WorkOrderForm form = new WorkOrderForm();
        form.setId(order.getId());
        form.setClientId(order.getClientId());
        form.setMotorcycleId(order.getMotorcycleId());
        form.setMechanicId(order.getMechanicId());
        form.setStatus(order.getStatus());
        form.setEntryDate(order.getEntryDate());
        form.setEstimatedDelivery(order.getEstimatedDelivery());
        form.setProblemDescription(order.getProblemDescription());
        form.setObservations(order.getObservations());
        form.setLaborCost(order.getLaborCost());

        List<Long> serviceIds = new ArrayList<>();
        for (WorkOrderServiceItem item : orderRepository.findServiceItems(id)) {
            serviceIds.add(item.getServiceId());
        }
        form.setServiceIds(serviceIds);

        Map<Long, Integer> quantities = new LinkedHashMap<>();
        for (WorkOrderPartItem item : orderRepository.findPartItems(id)) {
            quantities.put(item.getSparePartId(), item.getQuantity());
        }
        form.setPartQuantities(quantities);
        return form;
    }

    public void updateStatus(Long id, WorkOrderStatus status) {
        WorkOrder order = get(id);
        if (status == null) throw new BusinessException("Seleccione un estado válido");
        if (order.isPaid() && status != WorkOrderStatus.FINALIZADA) {
            throw new BusinessException("Una orden pagada debe conservar el estado finalizada");
        }
        orderRepository.updateStatus(id, status);
    }

    private void validateReferences(WorkOrderForm form) {
        if (form.getEntryDate() == null) {
            throw new BusinessException("La fecha de ingreso es obligatoria");
        }
        if (form.getEstimatedDelivery() != null && form.getEstimatedDelivery().isBefore(form.getEntryDate())) {
            throw new BusinessException("La fecha estimada no puede ser anterior a la fecha de ingreso");
        }
        Client client = clientRepository.findById(form.getClientId())
                .orElseThrow(() -> new BusinessException("El cliente seleccionado no existe"));
        if (!client.isActive()) {
            throw new BusinessException("El cliente seleccionado está inactivo");
        }
        Motorcycle motorcycle = motorcycleRepository.findById(form.getMotorcycleId())
                .orElseThrow(() -> new BusinessException("La motocicleta seleccionada no existe"));
        if (!motorcycle.isActive()) {
            throw new BusinessException("La motocicleta seleccionada está inactiva");
        }
        if (!Objects.equals(motorcycle.getClientId(), form.getClientId())) {
            throw new BusinessException("La motocicleta seleccionada no pertenece al cliente indicado");
        }
        if (form.getMechanicId() != null) {
            UserAccount mechanic = userRepository.findById(form.getMechanicId())
                    .orElseThrow(() -> new BusinessException("El mecánico seleccionado no existe"));
            boolean mechanicRole = "MECHANIC".equals(mechanic.getRoleName()) || "VENDOR".equals(mechanic.getRoleName());
            if (!mechanic.isActive() || !mechanicRole) {
                throw new BusinessException("El usuario seleccionado no puede realizar funciones mecánicas");
            }
        }
        if (form.getLaborCost() == null || form.getLaborCost().signum() < 0) {
            throw new BusinessException("El costo de mano de obra no puede ser negativo");
        }
    }

    private Calculation calculate(WorkOrderForm form) {
        Calculation calculation = new Calculation();
        Set<Long> uniqueServices = new LinkedHashSet<>(form.getServiceIds() == null ? Collections.emptyList() : form.getServiceIds());
        for (Long serviceId : uniqueServices) {
            WorkshopService service = serviceRepository.findById(serviceId)
                    .orElseThrow(() -> new BusinessException("Uno de los servicios seleccionados no existe"));
            if (!service.isActive()) throw new BusinessException("El servicio " + service.getName() + " está inactivo");
            calculation.services.add(service);
            calculation.servicesCost = calculation.servicesCost.add(service.getBasePrice());
        }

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
                calculation.parts.put(part, quantity);
                calculation.partsCost = calculation.partsCost.add(part.getUnitPrice().multiply(BigDecimal.valueOf(quantity)));
            }
        }
        return calculation;
    }

    private WorkOrder map(WorkOrderForm form, WorkOrder order, Calculation calculation) {
        order.setId(form.getId() == null ? order.getId() : form.getId());
        order.setClientId(form.getClientId());
        order.setMotorcycleId(form.getMotorcycleId());
        order.setMechanicId(form.getMechanicId());
        order.setStatus(form.getStatus() == null ? WorkOrderStatus.PENDIENTE : form.getStatus());
        order.setEntryDate(form.getEntryDate());
        order.setEstimatedDelivery(form.getEstimatedDelivery());
        order.setProblemDescription(form.getProblemDescription().trim());
        order.setObservations(form.getObservations() == null ? null : form.getObservations().trim());
        order.setLaborCost(form.getLaborCost());
        order.setServicesCost(calculation.servicesCost);
        order.setPartsCost(calculation.partsCost);
        order.setTotalCost(form.getLaborCost().add(calculation.servicesCost).add(calculation.partsCost));
        return order;
    }

    private void insertItemsAndAdjustStock(Long orderId, Calculation calculation) {
        for (WorkshopService service : calculation.services) {
            orderRepository.insertServiceItem(orderId, service.getId(), 1, service.getBasePrice());
        }
        for (Map.Entry<SparePart, Integer> entry : calculation.parts.entrySet()) {
            SparePart part = entry.getKey();
            int quantity = entry.getValue();
            partRepository.adjustStock(part.getId(), -quantity);
            orderRepository.insertPartItem(orderId, part.getId(), quantity, part.getUnitPrice());
        }
    }

    private String formatOrderNumber(Long id) {
        return String.format("OT-%d-%04d", LocalDate.now().getYear(), id);
    }

    private static class Calculation {
        private final List<WorkshopService> services = new ArrayList<>();
        private final Map<SparePart, Integer> parts = new LinkedHashMap<>();
        private BigDecimal servicesCost = BigDecimal.ZERO;
        private BigDecimal partsCost = BigDecimal.ZERO;
    }
}
