package org.example.it210_prj_smartacademicandlabsupportplatform.model.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EquipmentBorrowDetailDTO {
    private String equipmentName;
    private Integer quantity;
    private String borrowStatus;
}