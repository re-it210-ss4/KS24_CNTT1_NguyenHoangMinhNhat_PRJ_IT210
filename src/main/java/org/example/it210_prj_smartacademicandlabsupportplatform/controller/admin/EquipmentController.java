package org.example.it210_prj_smartacademicandlabsupportplatform.controller.admin;

import org.example.it210_prj_smartacademicandlabsupportplatform.model.entity.Equipment;
import org.example.it210_prj_smartacademicandlabsupportplatform.service.EquipmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/equipments")
public class EquipmentController {

    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @GetMapping
    public String listEquipments(Model model) {
        model.addAttribute("equipments", equipmentService.getAllEquipments());
        if (!model.containsAttribute("equipment")) {
            model.addAttribute("equipment", new Equipment());
        }
        return "admin/equipment-list";
    }

    @PostMapping("/save")
    public String saveEquipment(@ModelAttribute("equipment") Equipment equipment, RedirectAttributes ra) {
        if (equipment.getQuantityTotal() < 0) {
            ra.addFlashAttribute("error", "Số lượng tổng không được nhỏ hơn 0!");
            ra.addFlashAttribute("equipment", equipment);
            return "redirect:/admin/equipments";
        }
        equipmentService.saveEquipment(equipment);
        ra.addFlashAttribute("success", "Lưu thông tin thiết bị thành công!");
        return "redirect:/admin/equipments";
    }

    @GetMapping("/edit/{id}")
    public String editEquipment(@PathVariable Long id, Model model) {
        Equipment eq = equipmentService.getEquipmentById(id);
        model.addAttribute("equipment", eq);
        model.addAttribute("equipments", equipmentService.getAllEquipments());
        return "admin/equipment-list";
    }

    @PostMapping("/delete/{id}")
    public String deleteEquipment(@PathVariable Long id, RedirectAttributes ra) {
        try {
            equipmentService.deleteEquipment(id);
            ra.addFlashAttribute("success", "Đã xóa thiết bị ra khỏi hệ thống!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Không thể xóa thiết bị này (Có thể đang được liên kết dữ liệu)!");
        }
        return "redirect:/admin/equipments";
    }
}