package cr.ac.ucr.motofix.service;

import cr.ac.ucr.motofix.model.*;
import cr.ac.ucr.motofix.repository.ElectronicDocumentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ElectronicDocumentServiceTest {

    @Test
    void generaXmlYGuardaSusLineas() {
        ElectronicDocumentRepository repository = mock(ElectronicDocumentRepository.class);
        BillingCalculator calculator = new BillingCalculator(new BigDecimal("0.13"));
        ElectronicDocumentService service = new ElectronicDocumentService(repository, calculator);

        ReflectionTestUtils.setField(service, "issuerName", "MotoFix LM");
        ReflectionTestUtils.setField(service, "issuerIdentificationType", "02");
        ReflectionTestUtils.setField(service, "issuerIdentification", "3101123456");
        ReflectionTestUtils.setField(service, "issuerEmail", "facturacion@motofix.local");
        ReflectionTestUtils.setField(service, "issuerPhone", "88888888");
        ReflectionTestUtils.setField(service, "issuerAddress", "Golfito, Puntarenas");
        ReflectionTestUtils.setField(service, "activityCode", "452001");
        ReflectionTestUtils.setField(service, "providerId", "3101123456");
        ReflectionTestUtils.setField(service, "branch", "001");
        ReflectionTestUtils.setField(service, "terminal", "00001");
        ReflectionTestUtils.setField(service, "defaultCabys", "0000000000000");

        when(repository.nextSequence(ElectronicDocumentType.TIQUETE_ELECTRONICO)).thenReturn(1L);
        when(repository.insert(any(ElectronicDocument.class))).thenReturn(10L);

        List<BillingLine> lines = List.of(
                new BillingLine("REP-ACE", "Aceite 10W-40", 1, new BigDecimal("6500.00"), false)
        );
        PaymentQuote quote = calculator.calculate(lines);

        ElectronicDocument document = service.issue(
                ElectronicDocumentType.TIQUETE_ELECTRONICO,
                BillingService.SOURCE_QUICK_SALE,
                20L,
                null,
                null,
                null,
                PaymentMethod.SINPE,
                lines,
                quote
        );

        assertEquals(10L, document.getId());
        assertEquals(PaymentMethod.SINPE, document.getPaymentMethod());
        assertEquals("GENERADO", document.getStatus());
        assertTrue(document.getXmlContent().contains("<TiqueteElectronico"));
        assertTrue(document.getXmlContent().contains("<TipoMedioPago>06</TipoMedioPago>"));
        assertEquals("Comprobante generado correctamente en el sistema.", document.getResponseMessage());
        verify(repository).insertLine(eq(10L), eq(1), eq("REP-ACE"), eq("Aceite 10W-40"),
                eq(1), eq(new BigDecimal("6500.00")), eq(new BigDecimal("6500.00")),
                eq(new BigDecimal("845.00")), eq(new BigDecimal("7345.00")));
    }
}
