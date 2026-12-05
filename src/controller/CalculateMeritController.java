package controller;

import javax.swing.JOptionPane;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.ScholarshipAdvertisementModel;
import repository.DatabaseAccessException;
import repository.ScholarshipAdvertisementRepository;
import view.CalculateMeritView;

/** Controller for merit calculation: selects eligible Model data before opening its View. */
public final class CalculateMeritController {
    private final ScholarshipAdvertisementRepository advertisementRepository;

    /** Controller setup: receives the repository used to load scholarship Models. */
    public CalculateMeritController(
        ScholarshipAdvertisementRepository advertisementRepository
    ) {
        this.advertisementRepository = advertisementRepository;
    }

    /** Controller action: filters published, expired ads from Model data before opening the View. */
    public void show() {
        try {
            List<ScholarshipAdvertisementModel> eligibleAdvertisements = new ArrayList<>();
            for (ScholarshipAdvertisementModel advertisement : advertisementRepository.findAll()) {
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
