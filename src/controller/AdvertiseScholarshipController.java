package controller;

import model.ScholarshipAdvertisement;
import repository.DatabaseAccessException;
import repository.ScholarshipAdvertisementRepository;
import view.AdvertiseScholarshipView;

public final class AdvertiseScholarshipController {
    private final ScholarshipAdvertisementRepository advertisementRepository;

    public AdvertiseScholarshipController(
        ScholarshipAdvertisementRepository advertisementRepository
    ) {
        this.advertisementRepository = advertisementRepository;
    }

    public void show() {
        new AdvertiseScholarshipView(this::publishAdvertisement);
    }

    private String publishAdvertisement(ScholarshipAdvertisement advertisement) {
        String validationError = advertisement.publish();
        if (!validationError.isEmpty()) {
            return validationError;
        }
        try {
            advertisementRepository.save(advertisement);
            return "";
        } catch (DatabaseAccessException exception) {
            return "Could not save the scholarship advertisement: " + exception.getMessage();
        }
    }
}
