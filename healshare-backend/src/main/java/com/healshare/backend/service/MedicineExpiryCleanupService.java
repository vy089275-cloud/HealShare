
package com.healshare.backend.service;

import com.healshare.backend.entity.Medicine;
import com.healshare.backend.entity.Notification;
import com.healshare.backend.repository.MedicineRepository;
import com.healshare.backend.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class MedicineExpiryCleanupService {

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    // Runs every day at midnight
    @Scheduled(cron = "0 0 0 * * ?", zone = "Asia/Kolkata")
    @Transactional
    public void deleteExpiredMedicines() {
        System.out.println("Medicine expiry cleanup is running");
        LocalDate today = LocalDate.now(
                java.time.ZoneId.of("Asia/Kolkata")
        );

        List<Medicine> medicines = medicineRepository.findAll();

        for (Medicine medicine : medicines) {
            if (medicine.getExpiry() != null
                    && !medicine.getExpiry().isAfter(today.plusDays(1))) {

                Notification notification = new Notification();
                notification.setPharmacistId(medicine.getPharmacistId());
                notification.setMessage(
                        "Medicine '" + medicine.getName()
                                + "' (Qty: " + medicine.getQuantity()
                                + ") deleted automatically because it expired."
                );
                notification.setTimestamp(
                        LocalDateTime.now(java.time.ZoneId.of("Asia/Kolkata"))
                );

                notificationRepository.save(notification);
                medicineRepository.delete(medicine);
            }
        }
    }
}
