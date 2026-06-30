package cr.ac.ucr.motofix.model;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

public class Motorcycle {
    private Long id;

    @NotNull(message = "Debe seleccionar un cliente")
    private Long clientId;

    private String clientName;

    @NotBlank(message = "La placa es obligatoria")
    @Size(max = 20)
    private String plate;

    @NotBlank(message = "La marca es obligatoria")
    @Size(max = 60)
    private String brand;

    @NotBlank(message = "El modelo es obligatorio")
    @Size(max = 80)
    private String model;

    @Min(value = 1950, message = "El año no es válido")
    @Max(value = 2100, message = "El año no es válido")
    private Integer modelYear;

    @Size(max = 40)
    private String color;

    @Size(max = 60)
    private String vin;

    private boolean active = true;
    private LocalDateTime createdAt;

    public Motorcycle() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }
    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }
    public String getPlate() { return plate; }
    public void setPlate(String plate) { this.plate = plate; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public Integer getModelYear() { return modelYear; }
    public void setModelYear(Integer modelYear) { this.modelYear = modelYear; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public String getVin() { return vin; }
    public void setVin(String vin) { this.vin = vin; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getDescription() { return brand + " " + model + " (" + plate + ")"; }
}
