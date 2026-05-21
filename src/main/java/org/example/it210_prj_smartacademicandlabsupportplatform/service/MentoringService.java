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

    @Transactional
    public void cancelSession(Long sessionId, String studentEmail) {
        MentoringSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy ca tư vấn!"));

        // Đảm bảo sinh viên chỉ được hủy lịch của chính mình
        if (!session.getStudent().getEmail().equals(studentEmail)) {
            throw new IllegalStateException("Bạn không có quyền hủy ca tư vấn của người khác!");
        }

        // Chỉ cho phép hủy nếu lịch vẫn đang ở trạng thái PENDING
        if (session.getStatus() != SessionStatus.PENDING) {
            throw new IllegalStateException("Chỉ có thể hủy ca tư vấn đang ở trạng thái Chờ xác nhận!");
        }

        //Kiểm tra điều kiện thời gian (Phải hủy trước 24 giờ)
        if (LocalDateTime.now().plusHours(24).isAfter(session.getStartTime())) {
            throw new IllegalStateException("Không thể hủy! Bạn chỉ được phép hủy lịch trước thời điểm bắt đầu ít nhất 24 giờ.");
        }

        // Cập nhật trạng thái thành Đã hủy. Khung giờ này tự động được giải phóng nhờ SQL ở Chặng 7.
        session.setStatus(SessionStatus.CANCELLED);
        sessionRepository.save(session);
    }
}

//dat linh hen cua sinh vien