package org.example.it210_prj_smartacademicandlabsupportplatform.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "lab_types")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LabType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;
}

//loại phòng