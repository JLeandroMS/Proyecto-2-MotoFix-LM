package cr.ac.ucr.motofix.model;

import java.math.BigDecimal;

public class BillingLine {
    private String code;
    private String description;
    private int quantity;
    private BigDecimal unitPrice;
    private boolean service;

    public BillingLine() {}

    public BillingLine(String code, String description, int quantity, BigDecimal unitPrice, boolean service) {
        this.code = code;
        this.description = description;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.service = service;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public boolean isService() { return service; }
    public void setService(boolean service) { this.service = service; }
    public BigDecimal getSubtotal() { return unitPrice.multiply(BigDecimal.valueOf(quantity)); }
}
