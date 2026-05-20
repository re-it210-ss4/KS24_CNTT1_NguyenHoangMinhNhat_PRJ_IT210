package org.example.it210_prj_smartacademicandlabsupportplatform.model.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AcademicHistoryRecordDTO {
    private Long sessionId;
    private String lecturerName;
    private String departmentName;
    private LocalDateTime sessionDate;
    private String sessionStatus;

    private Integer evaluationRating;
    private String evaluationComments;

    private List<EquipmentBorrowDetailDTO> equipmentBorrowed = new ArrayList<>();
}