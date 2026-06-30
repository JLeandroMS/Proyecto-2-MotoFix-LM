package cr.ac.ucr.motofix.model;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SparePart {
    private Long id;

    @NotBlank(message = "El código es obligatorio")
    @Size(max = 40)
    private String code;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120)
    private String name;

    @Size(max = 250)
    private String description;

    @NotNull(message = "El inventario es obligatorio")
    @Min(value = 0, message = "El inventario no puede ser negativo")
    private Integer stock = 0;

    @NotNull(message = "El mínimo es obligatorio")
    @Min(value = 0, message = "El mínimo no puede ser negativo")
    private Integer minimumStock = 0;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
    private BigDecimal unitPrice = BigDecimal.ZERO;

    private boolean active = true;
    private LocalDateTime createdAt;

    public SparePart() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Integer getMinimumStock() { return minimumStock; }
    public void setMinimumStock(Integer minimumStock) { this.minimumStock = minimumStock; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public boolean isLowStock() { return stock != null && minimumStock != null && stock <= minimumStock; }
}
