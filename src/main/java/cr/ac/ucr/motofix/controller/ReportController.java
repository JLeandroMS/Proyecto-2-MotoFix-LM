package cr.ac.ucr.motofix.controller;

import cr.ac.ucr.motofix.dto.ReportFilter;
import cr.ac.ucr.motofix.model.WorkOrder;
import cr.ac.ucr.motofix.service.ClientService;
import cr.ac.ucr.motofix.service.WorkOrderService;
import javax.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
@RequestMapping("/reports")
public class ReportController {
    private final WorkOrderService orderService;
    private final ClientService clientService;

    public ReportController(WorkOrderService orderService, ClientService clientService) {
        this.orderService = orderService;
        this.clientService = clientService;
    }

    @GetMapping
    public String report(@ModelAttribute("filter") ReportFilter filter, Model model) {
        List<WorkOrder> orders = orderService.report(filter);
        model.addAttribute("orders", orders);
        model.addAttribute("clients", clientService.listActive());
        model.addAttribute("totalAmount", orders.stream()
                .map(WorkOrder::getTotalCost)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
        return "reports/index";
    }

    @GetMapping("/csv")
    public void exportCsv(@ModelAttribute ReportFilter filter, HttpServletResponse response) throws IOException {
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=ordenes_motofix.csv");
        PrintWriter writer = response.getWriter();
        writer.write('\uFEFF');
        writer.println("Número,Fecha,Cliente,Motocicleta,Mecánico,Estado,Total");
        for (WorkOrder order : orderService.report(filter)) {
            writer.printf("%s,%s,%s,%s,%s,%s,%s%n",
                    csv(order.getOrderNumber()), csv(order.getEntryDate().toString()), csv(order.getClientName()),
                    csv(order.getMotorcycleDescription()), csv(order.getMechanicName()),
                    csv(order.getStatus().getLabel()), order.getTotalCost());
        }
        writer.flush();
    }

    private String csv(String value) {
        String safe = value == null ? "" : value.replace("\"", "\"\"");
        return "\"" + safe + "\"";
    }
}
