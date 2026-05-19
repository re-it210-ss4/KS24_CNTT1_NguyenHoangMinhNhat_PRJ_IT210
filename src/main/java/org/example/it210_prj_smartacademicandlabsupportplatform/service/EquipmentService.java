package org.example.it210_prj_smartacademicandlabsupportplatform.service;

import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.Equipment;
import org.example.it210_prj_smartacademicandlabsupportplatform.repository.EquipmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class EquipmentService {

    private final EquipmentRepository equipmentRepository;

    public EquipmentService(EquipmentRepository equipmentRepository) {

        this.equipmentRepository = equipmentRepository;
    }

    public List<Equipment> getAllEquipments() {
        return equipmentRepository.findAll();
    }

    public Equipment getEquipmentById(Long id) {
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thiết bị với ID: " + id));
    }

    @Transactional
    public void saveEquipment(Equipment equipment) {
        if (equipment.getId() == null) {
            equipment.setQuantityAvailable(equipment.getQuantityTotal());
        } else {
            Equipment oldEq = getEquipmentById(equipment.getId());
            int borrowed = oldEq.getQuantityTotal() - oldEq.getQuantityAvailable();
            equipment.setQuantityAvailable(equipment.getQuantityTotal() - borrowed);
        }
        equipmentRepository.save(equipment);
    }

    @Transactional
    public void deleteEquipment(Long id) {
        equipmentRepository.deleteById(id);
    }
}