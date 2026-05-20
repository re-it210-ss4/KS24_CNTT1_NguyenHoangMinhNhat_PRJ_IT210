package org.example.it210_prj_smartacademicandlabsupportplatform.model.dto;

import lombok.*;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationFormDTO {
    private Long sessionId;
    private Integer rating;
    private String comments;

    private List<EquipmentBorrowRequestDTO> selectedItems = new ArrayList<>();
}