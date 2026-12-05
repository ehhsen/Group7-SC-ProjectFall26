package controller;

import repository.ScholarshipAdvertisementRepository;
import view.ScholarshipHomeView;

/** Controller for home-screen navigation; opens the Controller for each selected use case. */
public final class ScholarshipHomeController implements ScholarshipHomeView.NavigationListener {
    private final ScholarshipAdvertisementRepository advertisementRepository;

    /** Controller setup: stores the shared Model repository for screens opened from home. */
    public ScholarshipHomeController(ScholarshipAdvertisementRepository advertisementRepository) {
        this.advertisementRepository = advertisementRepository;
    }

    /** Controller action: creates the home View and attaches this controller as its listener. */
    public void show() {
        new ScholarshipHomeView(this);
    }

    /** Navigation action: opens the advertise View through its controller. */
    @Override
    public void onAdvertiseScholarship() {
        new AdvertiseScholarshipController(advertisementRepository).show();
    }

    /** Navigation action: opens the available-advertisements View with repository data. */
    @Override
    public void onViewAvailableScholarships() {
        new ScholarshipAdvertisementsController(advertisementRepository, false).show();
    }

    /** Navigation action: opens the previous-advertisements View with repository data. */
    @Override
    public void onViewPreviousScholarships() {
        new ScholarshipAdvertisementsController(advertisementRepository, true).show();
    }

    /** Navigation action: opens the manage-advertisements View. */
    @Override
    public void onManageScholarships() {
        new ManageScholarshipAdsController(advertisementRepository).show();
    }

    /** Navigation action: opens the review-applications View. */
    @Override
    public void onReviewApplications() {
        new ReviewApplicationsController().show();
    }

    /** Navigation action: opens merit calculation with the shared advertisement repository. */
    @Override
    public void onCalculateMerit() {
        new CalculateMeritController(advertisementRepository).show();
    }
}
