package org.example.it210_prj_smartacademicandlabsupportplatform.repository;

import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}