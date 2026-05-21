package org.example.it210_prj_smartacademicandlabsupportplatform.service;

import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.BorrowingDetail;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.BorrowingRecord;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.BorrowingStatus;
import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.Equipment;
import org.example.it210_prj_smartacademicandlabsupportplatform.repository.BorrowingRecordRepository;
import org.example.it210_prj_smartacademicandlabsupportplatform.repository.EquipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BorrowingService {

    private final BorrowingRecordRepository borrowingRecordRepository;
    private final EquipmentRepository equipmentRepository;

    public BorrowingService(BorrowingRecordRepository borrowingRecordRepository, EquipmentRepository equipmentRepository) {
        this.borrowingRecordRepository = borrowingRecordRepository;
        this.equipmentRepository = equipmentRepository;
    }

    public List<BorrowingRecord> getPendingRecords() {
        return borrowingRecordRepository.findByStatus(BorrowingStatus.WAITING_ISSUE);
    }

    @Transactional
    public void approveIssue(Long recordId) {
        BorrowingRecord record = borrowingRecordRepository.findById(recordId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phiếu mượn hợp lệ!"));

        if (record.getStatus() != BorrowingStatus.WAITING_ISSUE) {
            throw new IllegalStateException("Phiếu này đã được xử lý!");
        }

        // Kiểm tra tồn kho và trừ lùi cho từng thiết bị trong phiếu
        for (BorrowingDetail detail : record.getDetails()) {
            Equipment eq = detail.getEquipment();

            if (detail.getQuantity() > eq.getQuantityAvailable()) {
                throw new IllegalStateException("Không đủ tồn kho cho thiết bị: " + eq.getName()
                        + " (Cần: " + detail.getQuantity() + ", Còn: " + eq.getQuantityAvailable() + ")");
            }

            // Đủ điều kiện -> Thực hiện trừ số lượng co
            eq.setQuantityAvailable(eq.getQuantityAvailable() - detail.getQuantity());
            equipmentRepository.save(eq);
        }

// Cập nhật trạng thái phiếu thành Đã xuất kho
        record.setStatus(BorrowingStatus.ISSUED);
        borrowingRecordRepository.save(record);
    }
}