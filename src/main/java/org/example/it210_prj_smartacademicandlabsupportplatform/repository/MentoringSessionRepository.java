package org.example.it210_prj_smartacademicandlabsupportplatform.repository;

import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.MentoringSession;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.SessionStatus;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MentoringSessionRepository extends JpaRepository<MentoringSession, Long> {

    // danh sách lịch hẹn lịch sử
    List<MentoringSession> findByStudentId(Long studentId);
    // danh sách các ca tư vấn thuộc về một Giảng viên
    List<MentoringSession> findByLecturerId(Long lecturerId);

    @Query("SELECT COUNT(s) FROM MentoringSession s WHERE s.lecturer.id = :lecturerId " +
            "AND s.status <> 'CANCELLED' " +
            "AND (:start < s.endTime AND :end > s.startTime)")
    long countOverlappingSessions(@Param("lecturerId") Long lecturerId,
                                  @Param("start") LocalDateTime start,
                                  @Param("end") LocalDateTime end);

    // Truy vấn SQL nâng cao: Lấy Top Giảng viên có nhiều lịch hẹn nhất
    @Query("SELECT new org.example.it210_prj_smartacademicandlabsupportplatform.model.dto.TopLecturerDTO(s.lecturer.fullName, COUNT(s.id)) " +
            "FROM MentoringSession s " +
            "GROUP BY s.lecturer.fullName " +
            "ORDER BY COUNT(s.id) DESC")
    List<org.example.it210_prj_smartacademicandlabsupportplatform.model.dto.TopLecturerDTO> findTopLecturers();
}

//phiên cố vấn ht