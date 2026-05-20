package org.example.it210_prj_smartacademicandlabsupportplatform.controller.student;

import org.example.it210_prj_smartacademicandlabsupportplatform.service.AcademicHistoryService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/student/academic-history")
public class StudentHistoryController {

    private final AcademicHistoryService historyService;

    public StudentHistoryController(AcademicHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    public String viewHistory(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        var historyRecords = historyService.getStudentAcademicHistory(userDetails.getUsername());
        model.addAttribute("historyRecords", historyRecords);
        return "student/academic-history";
    }
}