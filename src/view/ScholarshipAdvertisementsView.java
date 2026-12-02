package view;

import model.ScholarshipAdvertisement;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import repository.DatabaseAccessException;

public class ScholarshipAdvertisementsView extends JFrame {
    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("MMM d, yyyy");

    private final DefaultTableModel advertisementsModel;
    private final boolean showPreviousAds;
    private final JTextField titleFilter = new JTextField();
    private final JComboBox<String> categoryFilter =
        new JComboBox<>(new String[]{"All categories", "Need-Based", "Merit-Based"});
    private final JComboBox<String> programFilter =
        new JComboBox<>(new String[]{"All programs", "BS", "MS", "MPhil", "PhD"});
    private final CalendarDatePicker openingDateFilter = new CalendarDatePicker();
    private final CalendarDatePicker deadlineDateFilter = new CalendarDatePicker();
    private final JComboBox<String> filterType = new JComboBox<>(new String[]{
        "Choose a filter...", "Title", "Category", "Program", "Opening date", "Deadline"
    });
    private final JPanel selectedFilterPanel = new JPanel(new BorderLayout(8, 0));
    private final JLabel activeFiltersLabel = new JLabel("Active filters: none");
    private final CardLayout listingsCardLayout = new CardLayout();
    private final JPanel listingsPanel = new JPanel(listingsCardLayout);
    private final JLabel emptyStateLabel = new JLabel("", SwingConstants.CENTER);
    private final Supplier<List<ScholarshipAdvertisement>> advertisementsProvider;
    private List<ScholarshipAdvertisement> cachedAdvertisements = new ArrayList<>();

    public ScholarshipAdvertisementsView(
        Supplier<List<ScholarshipAdvertisement>> advertisementsProvider
    ) {
        this(false, advertisementsProvider);
    }

    protected ScholarshipAdvertisementsView(
        boolean showPreviousAds,
        Supplier<List<ScholarshipAdvertisement>> advertisementsProvider
    ) {
        this.showPreviousAds = showPreviousAds;
        this.advertisementsProvider = advertisementsProvider;
        String screenTitle = showPreviousAds
            ? "Previous Scholarship Advertisements"
            : "Available Scholarship Advertisements";
        setTitle(screenTitle);
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel(screenTitle, SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 22));
        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(createFilterPanel(), BorderLayout.CENTER);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        add(topPanel, BorderLayout.NORTH);

        advertisementsModel = new DefaultTableModel(
            new String[]{"Title", "Category", "Program", "Description", "Opening Date", "Deadline"},
            0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable advertisementsTable = new JTable(advertisementsModel);
        advertisementsTable.setAutoCreateRowSorter(true);
        advertisementsTable.setRowHeight(28);
        advertisementsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listingsPanel.add(new JScrollPane(advertisementsTable), "results");
        listingsPanel.add(emptyStateLabel, "empty");
        add(listingsPanel, BorderLayout.CENTER);

        JTextArea detailsArea = new JTextArea(4, 40);
        detailsArea.setEditable(false);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setText("Select an advertisement to view its description.");
        advertisementsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = advertisementsTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int modelRow = advertisementsTable.convertRowIndexToModel(selectedRow);
                    detailsArea.setText((String) advertisementsModel.getValueAt(modelRow, 3));
                    detailsArea.setCaretPosition(0);
                } else {
                    detailsArea.setText("Select an advertisement to view its description.");
                }
            }
        });

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.add(new JLabel("Description:"), BorderLayout.NORTH);
        bottomPanel.add(new JScrollPane(detailsArea), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        titleFilter.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                applyFilters();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                applyFilters();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                applyFilters();
            }
        });
        categoryFilter.addActionListener(e -> applyFilters());
        programFilter.addActionListener(e -> applyFilters());
        openingDateFilter.setOnDateChanged(this::applyFilters);
        deadlineDateFilter.setOnDateChanged(this::applyFilters);

        refreshAdvertisements();
        Timer refreshTimer = new Timer(60_000, e -> refreshAdvertisements());
        refreshTimer.start();
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                refreshTimer.stop();
            }
        });
        setVisible(true);
    }

    private JPanel createFilterPanel() {
        JPanel filterPanel = new JPanel(new BorderLayout(8, 0));
        filterPanel.add(new JLabel("Filter by:"), BorderLayout.WEST);
        filterPanel.add(filterType, BorderLayout.CENTER);

        selectedFilterPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        filterType.addActionListener(e -> showSelectedFilter());

        JButton clearFiltersButton = new JButton("Clear filters");
        clearFiltersButton.addActionListener(e -> {
            titleFilter.setText("");
            categoryFilter.setSelectedIndex(0);
            programFilter.setSelectedIndex(0);
            openingDateFilter.setDate(null);
            deadlineDateFilter.setDate(null);
            filterType.setSelectedIndex(0);
            showSelectedFilter();
        });

        JPanel controls = new JPanel(new BorderLayout(8, 0));
        controls.add(filterPanel, BorderLayout.WEST);
        controls.add(selectedFilterPanel, BorderLayout.CENTER);
        controls.add(clearFiltersButton, BorderLayout.EAST);
        activeFiltersLabel.setForeground(Color.DARK_GRAY);
        JPanel panel = new JPanel(new BorderLayout(4, 8));
        panel.add(controls, BorderLayout.NORTH);
        panel.add(activeFiltersLabel, BorderLayout.SOUTH);
        return panel;
    }

    private void showSelectedFilter() {
        selectedFilterPanel.removeAll();
        String selection = (String) filterType.getSelectedItem();
        if ("Title".equals(selection)) {
            addFilterControl("Enter title:", titleFilter);
        } else if ("Category".equals(selection)) {
            addFilterControl("Select category:", categoryFilter);
        } else if ("Program".equals(selection)) {
            addFilterControl("Select program:", programFilter);
        } else if ("Opening date".equals(selection)) {
            addFilterControl("Select opening date:", openingDateFilter);
        } else if ("Deadline".equals(selection)) {
            addFilterControl("Select deadline:", deadlineDateFilter);
        }
        selectedFilterPanel.revalidate();
        selectedFilterPanel.repaint();
    }

    private void addFilterControl(String label, Component control) {
        selectedFilterPanel.add(new JLabel(label), BorderLayout.WEST);
        selectedFilterPanel.add(control, BorderLayout.CENTER);
    }

    private void refreshAdvertisements() {
        try {
            cachedAdvertisements = advertisementsProvider.get();
        } catch (DatabaseAccessException exception) {
            JOptionPane.showMessageDialog(
                this,
                "Could not load scholarship advertisements: " + exception.getMessage(),
                "Database error",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        applyFilters();
    }

    private void applyFilters() {
        advertisementsModel.setRowCount(0);
        String titleQuery = titleFilter.getText().trim().toLowerCase(Locale.ROOT);
        String selectedCategory = (String) categoryFilter.getSelectedItem();
        String selectedProgram = (String) programFilter.getSelectedItem();
        LocalDate selectedOpeningDate = openingDateFilter.getDate();
        LocalDate selectedDeadline = deadlineDateFilter.getDate();
        List<String> activeFilters = new ArrayList<>();
        if (!titleQuery.isEmpty()) {
            activeFilters.add("Title contains \"" + titleFilter.getText().trim() + "\"");
        }
        if (!"All categories".equals(selectedCategory)) {
            activeFilters.add("Category: " + selectedCategory);
        }
        if (!"All programs".equals(selectedProgram)) {
            activeFilters.add("Program: " + selectedProgram);
        }
        if (selectedOpeningDate != null) {
            activeFilters.add("Opening date: " + selectedOpeningDate.format(DATE_FORMAT));
        }
        if (selectedDeadline != null) {
            activeFilters.add("Deadline: " + selectedDeadline.format(DATE_FORMAT));
        }
        activeFiltersLabel.setText(activeFilters.isEmpty()
            ? "Active filters: none"
            : "Active filters: " + String.join(" | ", activeFilters));

        for (ScholarshipAdvertisement advertisement : cachedAdvertisements) {
            boolean expired = advertisement.getApplicationDeadline().isBefore(LocalDate.now());
            if (!advertisement.isPublished()
                || expired != showPreviousAds
                || !advertisement.getTitle().toLowerCase(Locale.ROOT).contains(titleQuery)
                || (!"All categories".equals(selectedCategory)
                    && !advertisement.getCategory().equals(selectedCategory))
                || (!"All programs".equals(selectedProgram)
                    && !advertisement.getProgram().equals(selectedProgram))
                || (selectedOpeningDate != null
                    && !advertisement.getOpeningDate().equals(selectedOpeningDate))
                || (selectedDeadline != null
                    && !advertisement.getApplicationDeadline().equals(selectedDeadline))) {
                continue;
            }
            advertisementsModel.addRow(new Object[]{
                advertisement.getTitle(),
                advertisement.getCategory(),
                advertisement.getProgram(),
                advertisement.getDescription(),
                advertisement.getOpeningDate().format(DATE_FORMAT),
                advertisement.getApplicationDeadline().format(DATE_FORMAT)
            });
        }
        if (advertisementsModel.getRowCount() == 0) {
            emptyStateLabel.setText(activeFilters.isEmpty()
                ? (showPreviousAds
                    ? "There are no previous scholarship advertisements."
                    : "There are no available scholarship advertisements.")
                : "No scholarships match the selected filters. Use Clear filters to see all ads.");
            listingsCardLayout.show(listingsPanel, "empty");
        } else {
            listingsCardLayout.show(listingsPanel, "results");
        }
    }
}
