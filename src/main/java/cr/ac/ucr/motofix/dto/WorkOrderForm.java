package cr.ac.ucr.motofix.dto;

import cr.ac.ucr.motofix.model.WorkOrderStatus;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WorkOrderForm {
    private Long id;

    @NotNull(message = "Debe seleccionar un cliente")
    private Long clientId;

    @NotNull(message = "Debe seleccionar una motocicleta")
    private Long motorcycleId;

    private Long mechanicId;

    @NotNull(message = "El estado es obligatorio")
    private WorkOrderStatus status = WorkOrderStatus.PENDIENTE;

    @NotNull(message = "La fecha de ingreso es obligatoria")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate entryDate = LocalDate.now();

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate estimatedDelivery;

    @NotBlank(message = "Describa el problema o trabajo solicitado")
    @Size(max = 1000)
    private String problemDescription;

    @Size(max = 1000)
    private String observations;

    @NotNull(message = "El costo de mano de obra es obligatorio")
    @DecimalMin(value = "0.00", message = "El costo no puede ser negativo")
    private BigDecimal laborCost = BigDecimal.ZERO;

    private List<Long> serviceIds = new ArrayList<>();
    private Map<Long, Integer> partQuantities = new LinkedHashMap<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }
    public Long getMotorcycleId() { return motorcycleId; }
    public void setMotorcycleId(Long motorcycleId) { this.motorcycleId = motorcycleId; }
    public Long getMechanicId() { return mechanicId; }
    public void setMechanicId(Long mechanicId) { this.mechanicId = mechanicId; }
    public WorkOrderStatus getStatus() { return status; }
    public void setStatus(WorkOrderStatus status) { this.status = status; }
    public LocalDate getEntryDate() { return entryDate; }
    public void setEntryDate(LocalDate entryDate) { this.entryDate = entryDate; }
    public LocalDate getEstimatedDelivery() { return estimatedDelivery; }
    public void setEstimatedDelivery(LocalDate estimatedDelivery) { this.estimatedDelivery = estimatedDelivery; }
    public String getProblemDescription() { return problemDescription; }
    public void setProblemDescription(String problemDescription) { this.problemDescription = problemDescription; }
    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }
    public BigDecimal getLaborCost() { return laborCost; }
    public void setLaborCost(BigDecimal laborCost) { this.laborCost = laborCost; }
    public List<Long> getServiceIds() { return serviceIds; }
    public void setServiceIds(List<Long> serviceIds) { this.serviceIds = serviceIds == null ? new ArrayList<>() : serviceIds; }
    public Map<Long, Integer> getPartQuantities() { return partQuantities; }
    public void setPartQuantities(Map<Long, Integer> partQuantities) { this.partQuantities = partQuantities == null ? new LinkedHashMap<>() : partQuantities; }
}
