package cr.ac.ucr.motofix.model;

import java.math.BigDecimal;

public class PaymentQuote {
    private final BigDecimal subtotal;
    private final BigDecimal tax;
    private final BigDecimal total;

    public PaymentQuote(BigDecimal subtotal, BigDecimal tax, BigDecimal total) {
        this.subtotal = subtotal;
        this.tax = tax;
        this.total = total;
    }

    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getTax() { return tax; }
    public BigDecimal getTotal() { return total; }
}
