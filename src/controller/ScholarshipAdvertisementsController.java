package controller;

import java.util.List;
import model.ScholarshipAdvertisementModel;
import repository.ScholarshipAdvertisementRepository;
import view.PreviousScholarshipAdvertisementsView;
import view.ScholarshipAdvertisementsView;

/** Controller for available/previous listing use cases; supplies repository data to the chosen View. */
public final class ScholarshipAdvertisementsController {
    private final ScholarshipAdvertisementRepository advertisementRepository;
    private final boolean showPreviousAdvertisements;

    /** Controller setup: records the shared data source and whether expired ads should be shown. */
    public ScholarshipAdvertisementsController(
        ScholarshipAdvertisementRepository advertisementRepository,
        boolean showPreviousAdvertisements
    ) {
        this.advertisementRepository = advertisementRepository;
        this.showPreviousAdvertisements = showPreviousAdvertisements;
    }

    /** Controller action: selects the list View and gives it a callback back to this Controller. */
    public void show() {
        if (showPreviousAdvertisements) {
            new PreviousScholarshipAdvertisementsView(this::loadAdvertisements);
        } else {
            new ScholarshipAdvertisementsView(this::loadAdvertisements);
        }
    }

    /** Controller query: retrieves Models from the repository when the View initially loads or refreshes. */
    private List<ScholarshipAdvertisementModel> loadAdvertisements() {
        return advertisementRepository.findAll();
    }
}
