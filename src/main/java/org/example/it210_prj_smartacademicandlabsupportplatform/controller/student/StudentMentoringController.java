package org.example.it210_prj_smartacademicandlabsupportplatform.controller.student;

import org.example.it210_prj_smartacademicandlabsupportplatform.service.MentoringService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/student/mentoring")
public class StudentMentoringController {

    private final MentoringService mentoringService;

    public StudentMentoringController(MentoringService mentoringService) {
        this.mentoringService = mentoringService;
    }

    // 1. Hiển thị form để chọn Giảng viên và chọn giờ
    @GetMapping("/book")
    public String showBookingForm(Model model) {
        model.addAttribute("lecturers", mentoringService.getAllLecturers());
        return "student/book-session"; // Trỏ vào thư mục templates/student/
    }

    // 2. Xử lý dữ liệu Submit đặt lịch từ Form gửi lên (POST)
    @PostMapping("/book/save")
    public String saveBooking(
            @RequestParam("lecturerId") Long lecturerId,
            @RequestParam("startTime") String startStr,
            @RequestParam("endTime") String endStr,
            // email sinh viên đang login
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes ra) {

        try {
            LocalDateTime start = LocalDateTime.parse(startStr);
            LocalDateTime end = LocalDateTime.parse(endStr);

            mentoringService.bookSession(userDetails.getUsername(), lecturerId, start, end);
            ra.addFlashAttribute("success", "Đăng ký lịch hẹn cố vấn thành công! Vui lòng chờ Giảng viên xác nhận.");
            return "redirect:/";
        } catch (IllegalArgumentException | IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/student/mentoring/book";
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Định dạng ngày giờ không hợp lệ!");
            return "redirect:/student/mentoring/book";
        }
    }
}