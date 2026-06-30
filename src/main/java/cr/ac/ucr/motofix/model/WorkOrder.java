package cr.ac.ucr.motofix.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class WorkOrder {
    private Long id;
    private String orderNumber;
    private Long clientId;
    private String clientName;
    private Long motorcycleId;
    private String motorcycleDescription;
    private Long mechanicId;
    private String mechanicName;
    private WorkOrderStatus status;
    private LocalDate entryDate;
    private LocalDate estimatedDelivery;
    private String problemDescription;
    private String observations;
    private BigDecimal laborCost = BigDecimal.ZERO;
    private BigDecimal servicesCost = BigDecimal.ZERO;
    private BigDecimal partsCost = BigDecimal.ZERO;
    private BigDecimal totalCost = BigDecimal.ZERO;
    private Long paymentId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public WorkOrder() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }
    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }
    public Long getMotorcycleId() { return motorcycleId; }
    public void setMotorcycleId(Long motorcycleId) { this.motorcycleId = motorcycleId; }
    public String getMotorcycleDescription() { return motorcycleDescription; }
    public void setMotorcycleDescription(String motorcycleDescription) { this.motorcycleDescription = motorcycleDescription; }
    public Long getMechanicId() { return mechanicId; }
    public void setMechanicId(Long mechanicId) { this.mechanicId = mechanicId; }
    public String getMechanicName() { return mechanicName; }
    public void setMechanicName(String mechanicName) { this.mechanicName = mechanicName; }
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
    public BigDecimal getServicesCost() { return servicesCost; }
    public void setServicesCost(BigDecimal servicesCost) { this.servicesCost = servicesCost; }
    public BigDecimal getPartsCost() { return partsCost; }
    public void setPartsCost(BigDecimal partsCost) { this.partsCost = partsCost; }
    public BigDecimal getTotalCost() { return totalCost; }
    public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }
    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }
    public boolean isPaid() { return paymentId != null; }
    public boolean isFinalized() { return status == WorkOrderStatus.FINALIZADA; }
    public boolean isCancelled() { return status == WorkOrderStatus.CANCELADA; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
