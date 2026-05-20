package org.example.it210_prj_smartacademicandlabsupportplatform.model.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EquipmentBorrowRequestDTO {
    private Long equipmentId;
    private Integer quantity;
}