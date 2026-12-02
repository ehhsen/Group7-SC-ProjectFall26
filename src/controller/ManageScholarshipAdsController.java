package controller;

import model.ScholarshipAdvertisement;
import repository.DatabaseAccessException;
import repository.ScholarshipAdvertisementRepository;
import view.ManageScholarshipAdsView;

public final class ManageScholarshipAdsController implements ManageScholarshipAdsView.Listener {
    private static final String NOT_AVAILABLE_MESSAGE =
        "This advertisement is no longer available. Refresh the list and try again.";

    private final ScholarshipAdvertisementRepository advertisementRepository;

    public ManageScholarshipAdsController(
        ScholarshipAdvertisementRepository advertisementRepository
    ) {
        this.advertisementRepository = advertisementRepository;
    }

    public void show() {
        new ManageScholarshipAdsView(advertisementRepository::findAll, this);
    }

    @Override
    public String validate(ScholarshipAdvertisement advertisement) {
        return advertisement == null
            ? "Updated advertisement details are missing"
            : advertisement.validate();
    }

    @Override
    public boolean isStored(ScholarshipAdvertisement advertisement) {
        return advertisementRepository.contains(advertisement);
    }

    @Override
    public String saveChanges(
        ScholarshipAdvertisement selectedAdvertisement,
        ScholarshipAdvertisement updatedAdvertisement
    ) {
        if (updatedAdvertisement == null) {
            return "Updated advertisement details are missing";
        }
        try {
            if (!advertisementRepository.contains(selectedAdvertisement)) {
                return NOT_AVAILABLE_MESSAGE;
            }
        } catch (DatabaseAccessException exception) {
            return databaseError("Could not verify the advertisement", exception);
        }
        ScholarshipAdvertisement previousValues = new ScholarshipAdvertisement(
            selectedAdvertisement.getTitle(),
            selectedAdvertisement.getCategory(),
            selectedAdvertisement.getProgram(),
            selectedAdvertisement.getDescription(),
            selectedAdvertisement.getOpeningDate(),
            selectedAdvertisement.getApplicationDeadline()
        );
        String updateError = selectedAdvertisement.updateFrom(updatedAdvertisement);
        if (!updateError.isEmpty()) {
            return updateError;
        }
        try {
            advertisementRepository.save(selectedAdvertisement);
            return "";
        } catch (DatabaseAccessException exception) {
            selectedAdvertisement.updateFrom(previousValues);
            return databaseError("Could not save the changes", exception);
        }
    }

    @Override
    public String unpublish(ScholarshipAdvertisement advertisement) {
        try {
            if (!advertisementRepository.contains(advertisement)) {
                return NOT_AVAILABLE_MESSAGE;
            }
        } catch (DatabaseAccessException exception) {
            return databaseError("Could not verify the advertisement", exception);
        }
        if (!advertisement.unpublish()) {
            return "This advertisement is already unpublished.";
        }
        try {
            advertisementRepository.save(advertisement);
            return "";
        } catch (DatabaseAccessException exception) {
            advertisement.publish();
            return databaseError("Could not unpublish the advertisement", exception);
        }
    }

    @Override
    public String republish(ScholarshipAdvertisement advertisement) {
        try {
            if (!advertisementRepository.contains(advertisement)) {
                return NOT_AVAILABLE_MESSAGE;
            }
        } catch (DatabaseAccessException exception) {
            return databaseError("Could not verify the advertisement", exception);
        }
        String publishError = advertisement.publish();
        if (!publishError.isEmpty()) {
            return publishError;
        }
        try {
            advertisementRepository.save(advertisement);
            return "";
        } catch (DatabaseAccessException exception) {
            advertisement.unpublish();
            return databaseError("Could not republish the advertisement", exception);
        }
    }

    @Override
    public String delete(ScholarshipAdvertisement advertisement) {
        try {
            if (!advertisementRepository.contains(advertisement)) {
                return NOT_AVAILABLE_MESSAGE;
            }
            if (!advertisementRepository.delete(advertisement)) {
                return NOT_AVAILABLE_MESSAGE;
            }
        } catch (DatabaseAccessException exception) {
            return databaseError("Could not delete the advertisement", exception);
        }
        advertisement.unpublish();
        return "";
    }

    private String databaseError(String action, DatabaseAccessException exception) {
        return action + ". " + exception.getMessage();
    }
}
