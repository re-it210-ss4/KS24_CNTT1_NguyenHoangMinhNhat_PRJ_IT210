package org.example.it210_prj_smartacademicandlabsupportplatform.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TopLecturerDTO {
    private String lecturerName;
    private Long sessionCount;
}