package controller;

import repository.ScholarshipAdvertisementRepository;
import view.PreviousScholarshipAdvertisementsView;
import view.ScholarshipAdvertisementsView;

public final class ScholarshipAdvertisementsController {
    private final ScholarshipAdvertisementRepository advertisementRepository;
    private final boolean showPreviousAdvertisements;

    public ScholarshipAdvertisementsController(
        ScholarshipAdvertisementRepository advertisementRepository,
        boolean showPreviousAdvertisements
    ) {
        this.advertisementRepository = advertisementRepository;
        this.showPreviousAdvertisements = showPreviousAdvertisements;
    }

    public void show() {
        if (showPreviousAdvertisements) {
            new PreviousScholarshipAdvertisementsView(advertisementRepository::findAll);
        } else {
            new ScholarshipAdvertisementsView(advertisementRepository::findAll);
        }
    }
}
