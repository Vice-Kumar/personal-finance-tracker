package com.aditya.finance.dashboard;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) String month, Model model) {
        YearMonth selectedMonth;
        try {
            selectedMonth = month == null || month.isBlank()
                    ? YearMonth.now() : YearMonth.parse(month);
        } catch (DateTimeParseException ex) {
            selectedMonth = YearMonth.now();
        }
        DashboardSummary summary = dashboardService.getSummary(selectedMonth);
        model.addAttribute("summary", summary);
        model.addAttribute("month", selectedMonth);
        return "dashboard";
    }
}
