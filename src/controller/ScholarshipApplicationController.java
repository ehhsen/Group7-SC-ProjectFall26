package controller;

import javax.swing.SwingUtilities;
import repository.JdbcScholarshipAdvertisementRepository;
import repository.ScholarshipAdvertisementRepository;

public final class ScholarshipApplicationController {
    private final ScholarshipAdvertisementRepository advertisementRepository;

    public ScholarshipApplicationController() {
        this(new JdbcScholarshipAdvertisementRepository());
    }

    public ScholarshipApplicationController(
        ScholarshipAdvertisementRepository advertisementRepository
    ) {
        this.advertisementRepository = advertisementRepository;
    }

    public void start() {
        new ScholarshipHomeController(advertisementRepository).show();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ScholarshipApplicationController().start());
    }
}
