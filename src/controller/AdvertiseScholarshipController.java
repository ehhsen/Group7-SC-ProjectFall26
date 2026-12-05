package controller;

import model.ScholarshipAdvertisementModel;
import repository.DatabaseAccessException;
import repository.ScholarshipAdvertisementRepository;
import view.AdvertiseScholarshipView;

/** Controller for the advertise use case: coordinates View submissions with Model persistence. */
public final class AdvertiseScholarshipController {
    private final ScholarshipAdvertisementRepository advertisementRepository;

    /** Controller setup: stores the Model repository used to persist new advertisements. */
    public AdvertiseScholarshipController(
        ScholarshipAdvertisementRepository advertisementRepository
    ) {
        this.advertisementRepository = advertisementRepository;
    }

    /** Controller setup: connects the advertise View's submit event to this controller action. */
    public void show() {
        new AdvertiseScholarshipView(this::publish);
    }

    /** Controller action: marks the Model published, persists it, and returns success only after saving. */
    public String publish(ScholarshipAdvertisementModel advertisement) {
        if (advertisement == null) {
            return "Scholarship advertisement details are missing.";
        }
        boolean wasPublished = advertisement.isPublished();
        try {
            advertisement.publish();
            advertisementRepository.save(advertisement);
            return "";
        } catch (DatabaseAccessException exception) {
            if (!wasPublished) {
                advertisement.unpublish();
            }
            return "Could not save the scholarship advertisement: " + exception.getMessage();
        }
    }
}
