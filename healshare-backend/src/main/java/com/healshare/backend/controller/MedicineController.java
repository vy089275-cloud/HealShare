package com.healshare.backend.controller;

import com.healshare.backend.dto.MedicineWithPharmacist;
import com.healshare.backend.entity.Medicine;
import com.healshare.backend.entity.Notification;
import com.healshare.backend.entity.Pharmacist;
import com.healshare.backend.repository.MedicineRepository;
import com.healshare.backend.repository.NotificationRepository;
import com.healshare.backend.repository.PharmacistRepository;
import com.healshare.backend.repository.ReservationRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/medicines")
@CrossOrigin(origins = "*")
public class MedicineController {

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private PharmacistRepository pharmacistRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    // ✅ Get all medicines of logged-in pharmacist


    // Get all medicines of the logged-in pharmacist
    @GetMapping
    public List<Medicine> getMedicines(HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        String email = (String) request.getAttribute("email");

        if (!"PHARMACIST".equals(role)) {
            return List.of();
        }

        Long pharmacistId = pharmacistRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Pharmacist not found"))
                .getId();

        List<Medicine> medicines =
                medicineRepository.findByPharmacistId(pharmacistId);

        // Sort alphabetically by medicine name
        medicines.sort((m1, m2) ->
                m1.getName().compareToIgnoreCase(m2.getName()));

        return medicines;
    }


    // ✅ Add medicine for logged-in pharmacist
    @PostMapping
    public Medicine addMedicine(@RequestBody Medicine med, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        String email = (String) request.getAttribute("email");

        if (!"PHARMACIST".equals(role)) {
            throw new RuntimeException("Forbidden");
        }

        Long pharmacistId = pharmacistRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Pharmacist not found"))
                .getId();

        LocalDate today = LocalDate.now();
        long daysLeft = ChronoUnit.DAYS.between(today, med.getExpiry());
        if (daysLeft <= 1) {
            throw new RuntimeException("Expiry is today or tomorrow. Cannot add this medicine.");
        }

        med.setFree(
                (med.getPrice() != null && med.getPrice() == 0)
                        || (med.getDiscountedPrice() != null && med.getDiscountedPrice() == 0)
        );
        med.setPharmacistId(pharmacistId);

        return medicineRepository.save(med);
    }

    // ✅ Update medicine for logged-in pharmacist
    @PutMapping("/{id}")
    public Medicine updateMedicine(@PathVariable Long id, @RequestBody Medicine med, HttpServletRequest request) {
        String role = (String) request.getAttribute("role");
        String email = (String) request.getAttribute("email");

        if (!"PHARMACIST".equals(role)) {
            throw new RuntimeException("Forbidden");
        }

        Long pharmacistId = pharmacistRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Pharmacist not found"))
                .getId();

        Medicine existing = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Medicine not found"));

        if (!existing.getPharmacistId().equals(pharmacistId)) {
            throw new RuntimeException("You are not allowed to update this medicine");
        }

        LocalDate today = LocalDate.now();
        long daysLeft = ChronoUnit.DAYS.between(today, med.getExpiry());
        if (daysLeft <= 1) {
            throw new RuntimeException("Expiry is today or tomorrow. Cannot update this medicine.");
        }



        med.setId(id);
        med.setPharmacistId(pharmacistId);
        med.setFree(
                (med.getPrice() != null && med.getPrice() == 0)
                        || (med.getDiscountedPrice() != null && med.getDiscountedPrice() == 0)
        );

        return medicineRepository.save(med);
    }

    // ✅ Delete medicine for logged-in pharmacist
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMedicine(
            @PathVariable Long id,
            @RequestParam(value = "confirm", required = false, defaultValue = "false") boolean confirm,
            HttpServletRequest request) {

        String role = (String) request.getAttribute("role");
        String email = (String) request.getAttribute("email");

        if (!"PHARMACIST".equals(role)) {
            return ResponseEntity.status(403).body("Forbidden");
        }

        Long pharmacistId = pharmacistRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Pharmacist not found"))
                .getId();

        Medicine med = medicineRepository.findById(id).orElse(null);
        if (med == null) return ResponseEntity.notFound().build();

        if (!med.getPharmacistId().equals(pharmacistId)) {
            return ResponseEntity.status(403).body("You are not allowed to delete this medicine");
        }


        // Count reservations that still hold stock
        long activeReservations = reservationRepository
                .countByMedicineIdAndStatusIn(
                        med.getId(),
                        List.of("PENDING", "APPROVED")
                );

        if (activeReservations > 0) {
            return ResponseEntity.status(409).body(
                    "Cannot delete this medicine because it has "
                            + activeReservations
                            + " active reservation(s)."
            );
        }

        // If not confirmed, return warning (or NO_WARNING for clean delete)
        if (!confirm) {
            return ResponseEntity.ok("NO_WARNING");
        }

        // Save notification
        Notification n = new Notification();
        n.setPharmacistId(med.getPharmacistId());
        n.setMessage("Medicine '" + med.getName() + "' (Qty: " + med.getQuantity() + ") deleted manually.");
        n.setTimestamp(LocalDateTime.now());
        notificationRepository.save(n);

        // Delete medicine
        medicineRepository.deleteById(id);

        return ResponseEntity.ok("Medicine deleted successfully.");
    }
    // ✅ Get ALL medicines for customers (public)
    @GetMapping("/all")
    public List<MedicineWithPharmacist> getAllMedicinesForCustomers() {

        List<Medicine> medicines = medicineRepository.findAll();
        List<MedicineWithPharmacist> result = new ArrayList<>();

        for (Medicine med : medicines) {
            Pharmacist pharmacist = pharmacistRepository.findById(med.getPharmacistId()).orElse(null);
            result.add(new MedicineWithPharmacist(med, pharmacist));
        }

        return result;
    }
}
