
package com.healshare.backend.controller;

import com.healshare.backend.entity.Medicine;
import com.healshare.backend.entity.Reservation;
import com.healshare.backend.entity.Customer;
import com.healshare.backend.repository.CustomerRepository;
import com.healshare.backend.repository.MedicineRepository;
import com.healshare.backend.repository.PharmacistRepository;
import com.healshare.backend.repository.ReservationRepository;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/analytics")
@CrossOrigin(origins = "*")
public class AnalyticsController {

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private PharmacistRepository pharmacistRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboardAnalytics(
            HttpServletRequest request) {

        String role = (String) request.getAttribute("role");
        String email = (String) request.getAttribute("email");

        if (!"PHARMACIST".equals(role) || email == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Forbidden");
        }

        Long pharmacistId = pharmacistRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Pharmacist not found"))
                .getId();

        List<Medicine> medicines =
                medicineRepository.findByPharmacistId(pharmacistId);

        LocalDate today = LocalDate.now();

        int totalStock = 0;
        int lowStockCount = 0;
        int outOfStockCount = 0;
        int nearExpiryCount = 0;

        for (Medicine medicine : medicines) {

            int quantity = medicine.getQuantity();
            totalStock += quantity;

            if (quantity == 0) {
                outOfStockCount++;
            } else if (quantity > 0 && quantity <= 5) {
                lowStockCount++;
            }

            long daysLeft = ChronoUnit.DAYS.between(
                    today, medicine.getExpiry());

            // Medicines expiring within 2–30 days.
            // Existing application logic deletes medicines
            // expiring today or tomorrow when the list is fetched.
            if (daysLeft >= 2 && daysLeft <= 30) {
                nearExpiryCount++;
            }
        }

        List<Long> medicineIds = medicines.stream()
                .map(Medicine::getId)
                .toList();

        List<Reservation> reservations = medicineIds.isEmpty()
                ? List.of()
                : reservationRepository.findByMedicineIdIn(medicineIds);

        long pendingReservations = reservations.stream()
                .filter(r -> "PENDING".equals(r.getStatus()))
                .count();

        long approvedReservations = reservations.stream()
                .filter(r -> "APPROVED".equals(r.getStatus()))
                .count();

        Map<String, Object> analytics = new HashMap<>();

        analytics.put("totalMedicines", medicines.size());
        analytics.put("totalStock", totalStock);
        analytics.put("lowStockCount", lowStockCount);
        analytics.put("outOfStockCount", outOfStockCount);
        analytics.put("nearExpiryCount", nearExpiryCount);
        analytics.put("pendingReservations", pendingReservations);
        analytics.put("approvedReservations", approvedReservations);

        return ResponseEntity.ok(analytics);
    }
    @GetMapping("/medicines")
    public ResponseEntity<?> getMedicineDetails(HttpServletRequest request) {

        String role = (String) request.getAttribute("role");
        String email = (String) request.getAttribute("email");

        if (!"PHARMACIST".equals(role) || email == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Forbidden");
        }

        Long pharmacistId = pharmacistRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Pharmacist not found"))
                .getId();

        List<Medicine> medicines =
                medicineRepository.findByPharmacistId(pharmacistId);

        LocalDate today = LocalDate.now();

        List<Map<String, Object>> details = medicines.stream()
                .map(medicine -> {
                    Map<String, Object> item = new HashMap<>();

                    item.put("id", medicine.getId());
                    item.put("name", medicine.getName());
                    item.put("quantity", medicine.getQuantity());
                    item.put("expiry", medicine.getExpiry());


                    String stockStatus;
                    int quantity = medicine.getQuantity();

                    if (quantity == 0) {
                        stockStatus = "OUT OF STOCK";
                    } else if (quantity <= 5) {
                        stockStatus = "LOW STOCK";
                    } else {
                        stockStatus = "IN STOCK";
                    }

                    String expiryStatus;
                    long daysLeft = ChronoUnit.DAYS.between(
                            today, medicine.getExpiry());

                    if (daysLeft < 0) {
                        expiryStatus = "EXPIRED";
                    } else if (daysLeft >= 2 && daysLeft <= 30) {
                        expiryStatus = "NEAR EXPIRY";
                    } else {
                        expiryStatus = "NOT NEAR EXPIRY";
                    }

                    item.put("stockStatus", stockStatus);
                    item.put("expiryStatus", expiryStatus);

                    return item;
                })
                .toList();

        return ResponseEntity.ok(details);
    }
    @GetMapping("/reservations")
    public ResponseEntity<?> getReservationDetails(HttpServletRequest request) {

        String role = (String) request.getAttribute("role");
        String email = (String) request.getAttribute("email");

        if (!"PHARMACIST".equals(role) || email == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Forbidden");
        }

        Long pharmacistId = pharmacistRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Pharmacist not found"))
                .getId();

        List<Medicine> medicines =
                medicineRepository.findByPharmacistId(pharmacistId);

        List<Long> medicineIds = medicines.stream()
                .map(Medicine::getId)
                .toList();

        Map<Long, Medicine> medicineMap = new HashMap<>();
        for (Medicine medicine : medicines) {
            medicineMap.put(medicine.getId(), medicine);
        }

        List<Reservation> reservations = medicineIds.isEmpty()
                ? List.of()
                : reservationRepository.findByMedicineIdIn(medicineIds);

        List<Map<String, Object>> details = reservations.stream()
                .map(reservation -> {
                    Map<String, Object> item = new HashMap<>();

                    item.put("id", reservation.getId());
                    item.put("quantity", reservation.getQuantity());
                    item.put("status", reservation.getStatus());
                    item.put("reservedAt", reservation.getReservedAt());
                    item.put("approvedAt", reservation.getApprovedAt());

                    Medicine medicine =
                            medicineMap.get(reservation.getMedicineId());

                    item.put("medicineName",
                            medicine != null ? medicine.getName() : "Unknown");

                    String customerName = customerRepository
                            .findById(reservation.getCustomerId())
                            .map(Customer::getName)
                            .orElse("Unknown");

                    item.put("customerName", customerName);

                    return item;
                })
                .toList();

        return ResponseEntity.ok(details);
    }
}
