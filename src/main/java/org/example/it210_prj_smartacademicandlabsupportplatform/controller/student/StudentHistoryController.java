package org.example.it210_prj_smartacademicandlabsupportplatform.controller.student;

import org.example.it210_prj_smartacademicandlabsupportplatform.service.AcademicHistoryService;
import org.example.it210_prj_smartacademicandlabsupportplatform.service.MentoringService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/student/academic-history")
public class StudentHistoryController {

    private final AcademicHistoryService historyService;
    private final MentoringService mentoringService; // Tiêm thêm Service này

    public StudentHistoryController(AcademicHistoryService historyService, MentoringService mentoringService) {
        this.historyService = historyService;
        this.mentoringService = mentoringService;
    }

    @GetMapping
    public String viewHistory(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        var historyRecords = historyService.getStudentAcademicHistory(userDetails.getUsername());
        model.addAttribute("historyRecords", historyRecords);
        return "student/academic-history";
    }

    @PostMapping("/cancel/{id}")
    public String cancelSession(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails, RedirectAttributes ra) {
        try {
            mentoringService.cancelSession(id, userDetails.getUsername());
            ra.addFlashAttribute("success", "Đã hủy lịch tư vấn thành công! Khung giờ này đã được giải phóng cho sinh viên khác.");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi: " + e.getMessage());
        }
        return "redirect:/student/academic-history";
    }
}