package org.example.it210_prj_smartacademicandlabsupportplatform.config;

import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.Department;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.LabType;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.Role;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.User;
import org.example.it210_prj_smartacademicandlabsupportplatform.repository.DepartmentRepository;
import org.example.it210_prj_smartacademicandlabsupportplatform.repository.LabTypeRepository;
import org.example.it210_prj_smartacademicandlabsupportplatform.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(
            DepartmentRepository departmentRepository,
            LabTypeRepository labTypeRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (departmentRepository.count() == 0) {
                Department d1 = new Department(null, "Công nghệ thông tin");
                Department d2 = new Department(null, "Điện tử viễn thông");
                Department d3 = new Department(null, "Kinh tế & Quản trị kinh doanh");
                departmentRepository.saveAll(Arrays.asList(d1, d2, d3));
                System.out.println("Đã nạp dữ liệu mẫu cho bảng Departments thành công!");
            }

            if (labTypeRepository.count() == 0) {
                LabType l1 = new LabType(null, "Phòng thực hành Máy tính");
                LabType l2 = new LabType(null, "Phòng Lab Điện tử");
                LabType l3 = new LabType(null, "Xưởng Cơ khí động lực");
                labTypeRepository.saveAll(Arrays.asList(l1, l2, l3));
                System.out.println("Đã nạp dữ liệu mẫu cho bảng LabTypes thành công!");
            }

            String adminEmail = "admin@school.edu";
            if (userRepository.findByEmail(adminEmail).isEmpty()) {
                User admin = new User();
                admin.setEmail(adminEmail);
//                admin.setPassword("admin123");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole(Role.ADMIN);
                admin.setFullName("Quản trị viên Hệ thống");
                admin.setPhone("0905123456");

                userRepository.save(admin);
                System.out.println("tài khoản Admin mặc định (tk: admin@school.edu / mk: admin123)");
            }

            // Chèn 1 Giảng viên mẫu
            String lecturerEmail = "giangvien@school.edu";
            if (userRepository.findByEmail(lecturerEmail).isEmpty()) {
                User lecturer = new User();
                lecturer.setEmail(lecturerEmail);
                lecturer.setPassword(passwordEncoder.encode("123456"));
                lecturer.setRole(Role.LECTURER);
                lecturer.setFullName("Thầy Nguyễn Văn Bình");
                lecturer.setPhone("0987654321");
                lecturer.setDepartment(departmentRepository.findAll().get(0));
                lecturer.setSpecialization("Trí tuệ nhân tạo & Kỹ thuật phần mềm");
                userRepository.save(lecturer);
            }

            String lecturerEmail2 = "giangvien2@school.edu";
            if (userRepository.findByEmail(lecturerEmail2).isEmpty()) {
                User lecturer2 = new User();
                lecturer2.setEmail(lecturerEmail2);
                lecturer2.setPassword(passwordEncoder.encode("123456"));
                lecturer2.setRole(Role.LECTURER);
                lecturer2.setFullName("Cô Trần Thị Mai");
                lecturer2.setPhone("0912345678");
                lecturer2.setDepartment(departmentRepository.findAll().get(1));
                lecturer2.setSpecialization("Hệ thống nhúng & Vi mạch");
                userRepository.save(lecturer2);
                System.out.println("Đã tạo tài khoản Giảng viên 2 (tk: giangvien2@school.edu / mk: 123456)");
            }
        };
    }


}