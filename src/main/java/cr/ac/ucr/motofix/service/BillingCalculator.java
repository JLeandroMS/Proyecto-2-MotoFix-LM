package cr.ac.ucr.motofix.service;

import cr.ac.ucr.motofix.model.BillingLine;
import cr.ac.ucr.motofix.model.PaymentQuote;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Component
public class BillingCalculator {
    private final BigDecimal taxRate;

    public BillingCalculator(@Value("${app.invoice.tax-rate:0.13}") BigDecimal taxRate) {
        this.taxRate = taxRate;
    }

    public PaymentQuote calculate(List<BillingLine> lines) {
        BigDecimal subtotal = lines.stream()
                .map(BillingLine::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        return calculate(subtotal);
    }

    public PaymentQuote calculate(BigDecimal subtotalValue) {
        BigDecimal subtotal = (subtotalValue == null ? BigDecimal.ZERO : subtotalValue)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal tax = subtotal.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
        return new PaymentQuote(subtotal, tax, subtotal.add(tax).setScale(2, RoundingMode.HALF_UP));
    }

    public BigDecimal getTaxRate() { return taxRate; }
    public BigDecimal getTaxPercentage() { return taxRate.multiply(BigDecimal.valueOf(100)); }
}
