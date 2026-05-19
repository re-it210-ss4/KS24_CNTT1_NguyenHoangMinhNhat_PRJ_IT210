package org.example.it210_prj_smartacademicandlabsupportplatform.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "academic_evaluations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AcademicEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "session_id", nullable = false)
    private MentoringSession session;

    private Integer rating;

    @Column(length = 2000)
    private String comments;
}

//Hồ sơ Đánh giá