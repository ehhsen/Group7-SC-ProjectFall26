package controller;

import repository.ScholarshipAdvertisementRepository;
import view.ScholarshipHomeView;

public final class ScholarshipHomeController implements ScholarshipHomeView.NavigationListener {
    private final ScholarshipAdvertisementRepository advertisementRepository;

    public ScholarshipHomeController(ScholarshipAdvertisementRepository advertisementRepository) {
        this.advertisementRepository = advertisementRepository;
    }

    public void show() {
        new ScholarshipHomeView(this);
    }

    @Override
    public void onAdvertiseScholarship() {
        new AdvertiseScholarshipController(advertisementRepository).show();
    }

    @Override
    public void onViewAvailableScholarships() {
        new ScholarshipAdvertisementsController(advertisementRepository, false).show();
    }

    @Override
    public void onViewPreviousScholarships() {
        new ScholarshipAdvertisementsController(advertisementRepository, true).show();
    }

    @Override
    public void onManageScholarships() {
        new ManageScholarshipAdsController(advertisementRepository).show();
    }

    @Override
    public void onReviewApplications() {
        new ReviewApplicationsController().show();
    }

    @Override
    public void onCalculateMerit() {
        new CalculateMeritController(advertisementRepository).show();
    }
}
