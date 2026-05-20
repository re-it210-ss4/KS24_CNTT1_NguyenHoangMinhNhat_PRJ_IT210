package org.example.it210_prj_smartacademicandlabsupportplatform.controller.lecturer;

import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.MentoringSession;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.User;
import org.example.it210_prj_smartacademicandlabsupportplatform.repository.EquipmentRepository;
import org.example.it210_prj_smartacademicandlabsupportplatform.repository.MentoringSessionRepository;
import org.example.it210_prj_smartacademicandlabsupportplatform.repository.UserRepository;
import org.example.it210_prj_smartacademicandlabsupportplatform.service.EvaluationService;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.dto.EquipmentBorrowRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/lecturer")
public class LecturerSessionController {

    private final MentoringSessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final EquipmentRepository equipmentRepository;
    private final EvaluationService evaluationService;

    public LecturerSessionController(MentoringSessionRepository sessionRepository,
                                     UserRepository userRepository,
                                     EquipmentRepository equipmentRepository,
                                     EvaluationService evaluationService) {
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
        this.equipmentRepository = equipmentRepository;
        this.evaluationService = evaluationService;
    }

    // 1. Xem danh sách các ca tư vấn sinh viên đặt cho thầy
    @GetMapping("/sessions")
    public String viewMySessions(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User lecturer = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        List<MentoringSession> mySessions = sessionRepository.findByLecturerId(lecturer.getId());
        model.addAttribute("sessions", mySessions);
        return "lecturer/session-list";
    }

    // 2. Mở trang nhập Đánh giá va chỉ định cấp vật tư cho 1 ca cụ thể
    @GetMapping("/sessions/evaluate/{id}")
    public String showEvaluationForm(@PathVariable Long id, Model model) {
        MentoringSession session = sessionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy ca tư vấn"));

        // 1. Chuẩn bị sẵn DTO Form
        org.example.it210_prj_smartacademicandlabsupportplatform.model.dto.EvaluationFormDTO formDTO = new org.example.it210_prj_smartacademicandlabsupportplatform.model.dto.EvaluationFormDTO();
        formDTO.setSessionId(session.getId());

        // 2. Nạp sẵn danh sách toàn bộ thiết bị trong kho vào DTO dưới dạng mặc định (số lượng = 0)
        List<org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.Equipment> allEquipments = equipmentRepository.findAll();
        for (org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.Equipment eq : allEquipments) {
            formDTO.getSelectedItems().add(new org.example.it210_prj_smartacademicandlabsupportplatform.model.dto.EquipmentBorrowRequest(eq.getId(), 0));
        }

        model.addAttribute("mentoringSession", session);
        model.addAttribute("evaluationForm", formDTO);
        model.addAttribute("equipments", allEquipments);

        return "lecturer/evaluate-form";
    }

    // 3. Xử lý lưu kết quả Đánh giá
    @PostMapping("/sessions/evaluate/save")
    public String saveEvaluation(
            @ModelAttribute("evaluationForm") org.example.it210_prj_smartacademicandlabsupportplatform.model.dto.EvaluationFormDTO formDTO,
            RedirectAttributes ra) {

        try {
            // Lọc ra các dòng thiết bị được giảng viên nhập số lượng thực tế lớn hơn 0
            List<org.example.it210_prj_smartacademicandlabsupportplatform.model.dto.EquipmentBorrowRequest> validRequests = formDTO.getSelectedItems().stream()
                    .filter(item -> item.getQuantity() != null && item.getQuantity() > 0)
                    .toList();

            evaluationService.evaluateAndAssignEquipments(
                    formDTO.getSessionId(),
                    formDTO.getRating(),
                    formDTO.getComments(),
                    validRequests
            );

            ra.addFlashAttribute("success", "Đã lưu đánh giá và tạo phiếu mượn thiết bị thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Xử lý giao dịch thất bại: " + e.getMessage());
        }
        return "redirect:/lecturer/sessions";
    }
}

//hiển thị danh sách ca tư vấn của gv, hiển thị trang nhập điểm nhận xét, và tiếp nhận submit form.