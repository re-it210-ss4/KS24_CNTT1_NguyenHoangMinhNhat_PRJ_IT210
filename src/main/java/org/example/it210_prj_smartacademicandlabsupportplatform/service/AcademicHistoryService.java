package org.example.it210_prj_smartacademicandlabsupportplatform.service;

import org.example.it210_prj_smartacademicandlabsupportplatform.model.dto.AcademicHistoryRecordDTO;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.dto.EquipmentBorrowDetailDTO;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.BorrowingDetail;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.BorrowingRecord;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.MentoringSession;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.User;
import org.example.it210_prj_smartacademicandlabsupportplatform.repository.MentoringSessionRepository;
import org.example.it210_prj_smartacademicandlabsupportplatform.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AcademicHistoryService {

    private final MentoringSessionRepository sessionRepository;
    private final UserRepository userRepository;

    public AcademicHistoryService(MentoringSessionRepository sessionRepository, UserRepository userRepository) {
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
    }

    public List<AcademicHistoryRecordDTO> getStudentAcademicHistory(String studentEmail) {
        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sinh viên"));

        // Lấy toàn bộ lịch hẹn của sinh viên này
        List<MentoringSession> sessions = sessionRepository.findByStudentId(student.getId());
        List<AcademicHistoryRecordDTO> records = new ArrayList<>();

        for (MentoringSession session : sessions) {
            AcademicHistoryRecordDTO dto = new AcademicHistoryRecordDTO();
            dto.setSessionId(session.getId());
            dto.setSessionDate(session.getStartTime());
            dto.setLecturerName(session.getLecturer().getFullName());
            dto.setDepartmentName(session.getDepartment().getName());
            dto.setSessionStatus(session.getStatus().name());

            // trích dữ liệu Đánh giá
            if (session.getEvaluation() != null) {
                dto.setEvaluationRating(session.getEvaluation().getRating());
                dto.setEvaluationComments(session.getEvaluation().getComments());
            }

            // trích dữ liệu Thiết bị mượn
            BorrowingRecord borrowRecord = session.getBorrowingRecord();
            if (borrowRecord != null && borrowRecord.getDetails() != null) {
                for (BorrowingDetail detail : borrowRecord.getDetails()) {
                    EquipmentBorrowDetailDTO eqDto = new EquipmentBorrowDetailDTO();
                    eqDto.setEquipmentName(detail.getEquipment().getName());
                    eqDto.setQuantity(detail.getQuantity());
                    eqDto.setBorrowStatus(borrowRecord.getStatus().name());

                    dto.getEquipmentBorrowed().add(eqDto);
                }
            }
            records.add(dto);
        }

        return records;
    }
}