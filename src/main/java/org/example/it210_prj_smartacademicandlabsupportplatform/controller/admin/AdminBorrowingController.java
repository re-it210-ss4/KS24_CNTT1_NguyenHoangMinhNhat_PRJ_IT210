package org.example.it210_prj_smartacademicandlabsupportplatform.controller.admin;

import org.example.it210_prj_smartacademicandlabsupportplatform.service.BorrowingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/borrowing")
public class AdminBorrowingController {

    private final BorrowingService borrowingService;

    public AdminBorrowingController(BorrowingService borrowingService) {
        this.borrowingService = borrowingService;
    }

    // Hiển thị danh sách phiếu đang chờ
    @GetMapping
    public String viewPendingBorrowings(Model model) {
        model.addAttribute("records", borrowingService.getPendingRecords());
        return "admin/borrowing-list";
    }

    // Xử lý khi Admin ấn nút Xác nhận xuất kho
    @PostMapping("/approve/{id}")
    public String approveBorrowing(@PathVariable Long id, RedirectAttributes ra) {
        try {
            borrowingService.approveIssue(id);
            ra.addFlashAttribute("success", "Đã xuất kho và cập nhật số lượng thiết bị thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Lỗi cấp phát: " + e.getMessage());
        }
        return "redirect:/admin/borrowing";
    }
}