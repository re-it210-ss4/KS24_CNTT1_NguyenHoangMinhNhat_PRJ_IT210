package org.example.it210_prj_smartacademicandlabsupportplatform.repository;

import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.BorrowingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BorrowingRecordRepository extends JpaRepository<BorrowingRecord, Long> {
}