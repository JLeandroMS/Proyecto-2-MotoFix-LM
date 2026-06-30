package cr.ac.ucr.motofix.controller;

import cr.ac.ucr.motofix.service.DashboardService;
import cr.ac.ucr.motofix.service.WorkOrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    private final DashboardService dashboardService;
    private final WorkOrderService workOrderService;

    public DashboardController(DashboardService dashboardService, WorkOrderService workOrderService) {
        this.dashboardService = dashboardService;
        this.workOrderService = workOrderService;
    }

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("stats", dashboardService.getStats());
        model.addAttribute("recentOrders", workOrderService.recent(8));
        return "dashboard/index";
    }
}
