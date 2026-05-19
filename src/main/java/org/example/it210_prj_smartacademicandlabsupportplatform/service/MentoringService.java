package org.example.it210_prj_smartacademicandlabsupportplatform.service;

import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.MentoringSession;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.Role;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.SessionStatus;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.User;
import org.example.it210_prj_smartacademicandlabsupportplatform.repository.MentoringSessionRepository;
import org.example.it210_prj_smartacademicandlabsupportplatform.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MentoringService {

    private final MentoringSessionRepository sessionRepository;
    private final UserRepository userRepository;

    public MentoringService(MentoringSessionRepository sessionRepository, UserRepository userRepository) {
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
    }

    // danh sách tất cả LECTURER để sinh viên chọn trên Form
    public List<User> getAllLecturers() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.LECTURER).toList();
    }

    @Transactional
    public void bookSession(String studentEmail, Long lecturerId, LocalDateTime start, LocalDateTime end) {
        // Chặn thời gian trong quá khứ
        if (start.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Không thể đặt lịch hẹn tư vấn vào thời gian trong quá khứ!");
        }
        if (end.isBefore(start) || end.isEqual(start)) {
            throw new IllegalArgumentException("Thời gian kết thúc phải lớn hơn thời gian bắt đầu!");
        }

        // chống xung đột lịch  Giảng viên
        long overlaps = sessionRepository.countOverlappingSessions(lecturerId, start, end);
        if (overlaps > 0) {
            throw new IllegalStateException("Giảng viên đã có lịch tư vấn khác trong khung giờ này! Vui lòng chọn giờ khác.");
        }

        // Tìm thông tin đối tượng Sinh viên và Giảng viên
        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy sinh viên đang đăng nhập."));
        User lecturer = userRepository.findById(lecturerId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy Giảng viên được chọn."));

        MentoringSession session = new MentoringSession();
        session.setStudent(student);
        session.setLecturer(lecturer);
        session.setDepartment(lecturer.getDepartment());
        session.setStartTime(start);
        session.setEndTime(end);
        session.setStatus(SessionStatus.PENDING);
        session.setCreatedAt(LocalDateTime.now());

        sessionRepository.save(session);
    }
}