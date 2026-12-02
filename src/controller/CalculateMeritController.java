package controller;

import javax.swing.JOptionPane;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.ScholarshipAdvertisement;
import repository.DatabaseAccessException;
import repository.ScholarshipAdvertisementRepository;
import view.CalculateMeritView;

public final class CalculateMeritController {
    private final ScholarshipAdvertisementRepository advertisementRepository;

    public CalculateMeritController(
        ScholarshipAdvertisementRepository advertisementRepository
    ) {
        this.advertisementRepository = advertisementRepository;
    }

    public void show() {
        try {
            List<ScholarshipAdvertisement> eligibleAdvertisements = new ArrayList<>();
            for (ScholarshipAdvertisement advertisement : advertisementRepository.findAll()) {
                if (advertisement.isPublished()
                    && advertisement.getApplicationDeadline() != null
                    && advertisement.getApplicationDeadline().isBefore(LocalDate.now())) {
                    eligibleAdvertisements.add(advertisement);
                }
            }
            new CalculateMeritView(eligibleAdvertisements);
        } catch (DatabaseAccessException exception) {
            JOptionPane.showMessageDialog(
                null,
                "Could not load scholarship advertisements: " + exception.getMessage(),
                "Database error",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }
}
