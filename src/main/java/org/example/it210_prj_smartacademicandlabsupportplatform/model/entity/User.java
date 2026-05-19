package  org.example.it210_prj_smartacademicandlabsupportplatform.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    // Profile
    private String fullName;
    private String phone;
    private String studentId;

    @ManyToOne // gv vs sv đều có thể thuộc 1 Khoa
    @JoinColumn(name = "department_id")
    private Department department;

    // chỉ gv
    private String specialization; //hướng chuyên môn
}