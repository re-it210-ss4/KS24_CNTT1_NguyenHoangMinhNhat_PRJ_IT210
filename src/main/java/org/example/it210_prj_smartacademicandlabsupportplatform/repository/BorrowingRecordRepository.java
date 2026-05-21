package org.example.it210_prj_smartacademicandlabsupportplatform.repository;

import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.BorrowingRecord;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.BorrowingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BorrowingRecordRepository extends JpaRepository<BorrowingRecord, Long> {

    List<BorrowingRecord> findByStatus(BorrowingStatus status);

    // Tính tổng số lượng thiết bị đã xuất kho bằng  sum
    @Query("SELECT COALESCE(SUM(d.quantity), 0) FROM BorrowingDetail d " +
            "JOIN d.borrowingRecord r WHERE r.status = 'ISSUED'")
    Long countTotalIssuedEquipments();
}