package org.example.it210_prj_smartacademicandlabsupportplatform.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Cho phép tải tài nguyên tĩnh (giao diện không bị vỡ)
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()

                        // Cho phép vào trang login, register công khai
                        .requestMatchers("/auth/**").permitAll()

                        // Khách vãng lai chưa login chỉ được xem trang chủ, xem danh mục thiết bị công khai
                        .requestMatchers(HttpMethod.GET, "/", "/home", "/equipments/view/**").permitAll()

                        // Phân quyền chi tiết (CORE-02)
                        .requestMatchers("/admin/**").hasAnyAuthority("ADMIN", "ROLE_ADMIN")
                        .requestMatchers("/lecturer/**").hasAnyAuthority("LECTURER", "ROLE_LECTURER")
                        .requestMatchers("/student/**").hasAnyAuthority("STUDENT", "ROLE_STUDENT")

                        // Trang cá nhân bắt buộc phải đăng nhập mới được vào
                        .requestMatchers("/profile/**", "/change-password").authenticated()

                        // Tất cả các request khác đều phải đăng nhập
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/auth/login") // Trang giao diện đăng nhập tự thiết kế
                        .loginProcessingUrl("/internal-security-login") // Nơi form submit lên để Spring xử lý ngầm
                        .defaultSuccessUrl("/", true) // Đăng nhập thành công thì đá về trang chủ
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/auth/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                // Tránh lỗi hiển thị thô khi người dùng cố tình vào trang không đủ thẩm quyền
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/auth/access-denied")
                );

        return http.build();
    }
}