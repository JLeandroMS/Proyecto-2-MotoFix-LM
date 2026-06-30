package cr.ac.ucr.motofix.service;

import cr.ac.ucr.motofix.model.BillingLine;
import cr.ac.ucr.motofix.model.PaymentQuote;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BillingCalculatorTest {

    @Test
    void calculaSubtotalIvaYTotalConTarifaConfigurada() {
        BillingCalculator calculator = new BillingCalculator(new BigDecimal("0.13"));
        List<BillingLine> lines = List.of(
                new BillingLine("REP-1", "Repuesto", 2, new BigDecimal("2500.00"), false),
                new BillingLine("SERV-1", "Servicio", 1, new BigDecimal("5000.00"), true)
        );

        PaymentQuote quote = calculator.calculate(lines);

        assertEquals(new BigDecimal("10000.00"), quote.getSubtotal());
        assertEquals(new BigDecimal("1300.00"), quote.getTax());
        assertEquals(new BigDecimal("11300.00"), quote.getTotal());
    }
}
