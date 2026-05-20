package org.example.it210_prj_smartacademicandlabsupportplatform.service;

import org.example.it210_prj_smartacademicandlabsupportplatform.model.dto.EquipmentBorrowRequestDTO;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.*;
import org.example.it210_prj_smartacademicandlabsupportplatform.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class EvaluationService {

    private final MentoringSessionRepository sessionRepository;
    private final EquipmentRepository equipmentRepository;
    private final BorrowingRecordRepository borrowingRecordRepository;

    public EvaluationService(MentoringSessionRepository sessionRepository,
                             EquipmentRepository equipmentRepository,
                             BorrowingRecordRepository borrowingRecordRepository) {
        this.sessionRepository = sessionRepository;
        this.equipmentRepository = equipmentRepository;
        this.borrowingRecordRepository = borrowingRecordRepository;
    }

    @Transactional
    public void evaluateAndAssignEquipments(Long sessionId, Integer rating, String comments,
                                            List<EquipmentBorrowRequestDTO> itemRequests) {

        // Tìm và kiểm tra ca tư vấn
        MentoringSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy ca tư vấn hợp lệ!"));

        if (session.getStatus() != SessionStatus.PENDING) {
            throw new IllegalStateException("Ca tư vấn này đã được xử lý từ trước!");
        }

        // Khởi tạo và lưu kết quả đánh giá
        AcademicEvaluation evaluation = new AcademicEvaluation();
        evaluation.setSession(session);
        evaluation.setRating(rating);
        evaluation.setComments(comments);
        session.setEvaluation(evaluation);

        // Cập nhật trạng thái ca tư vấn thành CONFIRMED
        session.setStatus(SessionStatus.CONFIRMED);
        sessionRepository.save(session);

        // Tạo phiếu mượn thiết bị tự động trạng thái WAITING_ISSUE
        if (itemRequests != null && !itemRequests.isEmpty()) {
            BorrowingRecord record = new BorrowingRecord();
            record.setSession(session);
            record.setStatus(BorrowingStatus.WAITING_ISSUE);
            record.setCreatedAt(LocalDateTime.now());

            List<BorrowingDetail> details = new ArrayList<>();
            for (EquipmentBorrowRequestDTO req : itemRequests) {
                // Kiểm tra xem ID thiết bị có tồn tại trong kho không
                Equipment eq = equipmentRepository.findById(req.getEquipmentId())
                        .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy vật tư có ID: " + req.getEquipmentId()));

                if (req.getQuantity() <= 0) {
                    throw new IllegalArgumentException("Số lượng mượn thiết bị phải lớn hơn 0!");
                }

                BorrowingDetail detail = new BorrowingDetail();
                detail.setBorrowingRecord(record);
                detail.setEquipment(eq);
                detail.setQuantity(req.getQuantity());
                details.add(detail);
            }

            record.setDetails(details);
            borrowingRecordRepository.save(record);
        }
    }

}

//file danh gia sau buoi tu van
//truyền danh sách thiết bị giảng viên chọn từ giao diện (gồm ID thiết bị và Số lượng) về Service