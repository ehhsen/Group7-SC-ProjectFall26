package view;

import javax.swing.*;
import java.awt.*;

// Starting screen for the scholarship advertisement workflow.
public class ScholarshipHomeView extends JFrame {
    public interface NavigationListener {
        void onAdvertiseScholarship();

        void onViewAvailableScholarships();

        void onViewPreviousScholarships();

        void onManageScholarships();

        void onReviewApplications();

        void onCalculateMerit();
    }

    public ScholarshipHomeView(NavigationListener listener) {
        setTitle("Scholarship Management");
        setSize(600, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        JPanel actionsPanel = new JPanel(new GridLayout(0, 1, 12, 12));
        actionsPanel.setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));

        JButton advertiseButton = new JButton("Advertise Scholarship");
        advertiseButton.addActionListener(e -> listener.onAdvertiseScholarship());
        actionsPanel.add(advertiseButton);

        JButton viewAdvertisementsButton = new JButton("View Available Scholarships");
        viewAdvertisementsButton.addActionListener(e -> listener.onViewAvailableScholarships());
        actionsPanel.add(viewAdvertisementsButton);

        JButton viewPreviousAdvertisementsButton = new JButton("View Previous Scholarships");
        viewPreviousAdvertisementsButton.addActionListener(e -> listener.onViewPreviousScholarships());
        actionsPanel.add(viewPreviousAdvertisementsButton);

        JButton manageAdvertisementsButton = new JButton("Manage Scholarship Ads");
        manageAdvertisementsButton.addActionListener(e -> listener.onManageScholarships());
        actionsPanel.add(manageAdvertisementsButton);

        JButton reviewApplicationsButton = new JButton("Review Submitted Applications");
        reviewApplicationsButton.addActionListener(e -> listener.onReviewApplications());
        actionsPanel.add(reviewApplicationsButton);

        JButton calculateMeritButton = new JButton("Calculate Merit");
        calculateMeritButton.addActionListener(e -> listener.onCalculateMerit());
        actionsPanel.add(calculateMeritButton);

        add(actionsPanel);
        setVisible(true);
    }
}
