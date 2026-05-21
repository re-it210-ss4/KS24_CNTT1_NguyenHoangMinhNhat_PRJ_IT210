package org.example.it210_prj_smartacademicandlabsupportplatform.controller.admin;

import org.example.it210_prj_smartacademicandlabsupportplatform.repository.BorrowingRecordRepository;
import org.example.it210_prj_smartacademicandlabsupportplatform.repository.MentoringSessionRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/dashboard")
public class DashboardController {

    private final MentoringSessionRepository sessionRepository;
    private final BorrowingRecordRepository borrowingRepository;

    public DashboardController(MentoringSessionRepository sessionRepository, BorrowingRecordRepository borrowingRepository) {
        this.sessionRepository = sessionRepository;
        this.borrowingRepository = borrowingRepository;
    }

    @GetMapping
    public String viewDashboard(Model model) {
        // Lấy dữ liệu từ Database đẩy ra giao diện
        model.addAttribute("totalIssuedItems", borrowingRepository.countTotalIssuedEquipments());

        // Lấy Top 5
        var topLecturers = sessionRepository.findTopLecturers();
        if (topLecturers.size() > 5) {
            topLecturers = topLecturers.subList(0, 5);
        }
        model.addAttribute("topLecturers", topLecturers);

        return "admin/dashboard";
    }
}