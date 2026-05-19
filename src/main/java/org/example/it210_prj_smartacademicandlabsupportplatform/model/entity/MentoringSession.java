package org.example.it210_prj_smartacademicandlabsupportplatform.model.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "mentoring_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MentoringSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne
    @JoinColumn(name = "lecturer_id", nullable = false)
    private User lecturer;

    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    private SessionStatus status = SessionStatus.PENDING;

    private LocalDateTime createdAt;

    // Đánh giá năng lực của giảng viên sau buổi tư vấn
    @OneToOne(mappedBy = "session", cascade = CascadeType.ALL)
    private AcademicEvaluation evaluation;

    // Phiếu mượn thiết bị đi kèm buổi tư vấn này/
    @OneToOne(mappedBy = "session", cascade = CascadeType.ALL)
    private BorrowingRecord borrowingRecord;
}

//Lịch hẹn tư vấn