package view;

import model.ScholarshipAdvertisement;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.function.Supplier;
import repository.DatabaseAccessException;

public class ManageScholarshipAdsView extends JFrame {
    public interface Listener {
        String validate(ScholarshipAdvertisement advertisement);

        boolean isStored(ScholarshipAdvertisement advertisement);

        String saveChanges(
            ScholarshipAdvertisement selectedAdvertisement,
            ScholarshipAdvertisement updatedAdvertisement
        );

        String unpublish(ScholarshipAdvertisement advertisement);

        String republish(ScholarshipAdvertisement advertisement);

        String delete(ScholarshipAdvertisement advertisement);
    }

    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("MMM d, yyyy");

    private final DefaultTableModel adsModel = new DefaultTableModel(
        new String[]{"Title", "Category", "Program", "Opening Date", "Deadline", "Status"},
        0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable adsTable = new JTable(adsModel);
    private final ArrayList<ScholarshipAdvertisement> displayedAds = new ArrayList<>();
    private final CardLayout adsCards = new CardLayout();
    private final JPanel adsListPanel = new JPanel(adsCards);
    private final JLabel emptyStateLabel = new JLabel("No scholarship advertisements have been created.",
        SwingConstants.CENTER);
    private final JTextField titleField = new JTextField(24);
    private final JComboBox<String> categoryBox =
        createUnselectedComboBox("Need-Based", "Merit-Based");
    private final JComboBox<String> programBox =
        createUnselectedComboBox("BS", "MS", "MPhil", "PhD");
    private final JTextArea descriptionArea = new JTextArea(5, 24);
    private final CalendarDatePicker openingDatePicker = new CalendarDatePicker();
    private final CalendarDatePicker deadlineDatePicker = new CalendarDatePicker();
    private final JButton saveButton = new JButton("Save Changes");
    private final JButton unpublishButton = new JButton("Unpublish");
    private final JButton republishButton = new JButton("Republish");
    private final JButton deleteButton = new JButton("Delete Ad");
    private final Supplier<List<ScholarshipAdvertisement>> advertisementsProvider;
    private final Listener listener;
    private ScholarshipAdvertisement selectedAd;
    private boolean refreshingTable;

    private static JComboBox<String> createUnselectedComboBox(String... options) {
        JComboBox<String> comboBox = new JComboBox<>(options);
        comboBox.setSelectedIndex(-1);
        return comboBox;
    }

    public ManageScholarshipAdsView(
        Supplier<List<ScholarshipAdvertisement>> advertisementsProvider,
        Listener listener
    ) {
        this.advertisementsProvider = advertisementsProvider;
        this.listener = listener;
        setTitle("Manage Scholarship Ads");
        setSize(1100, 720);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel heading = new JLabel("Manage Scholarship Ads", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 24));
        heading.setBorder(BorderFactory.createEmptyBorder(12, 10, 4, 10));
        add(heading, BorderLayout.NORTH);

        adsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        adsTable.setRowHeight(26);
        adsTable.getSelectionModel().addListSelectionListener(this::onAdSelected);
        JScrollPane tableScrollPane = new JScrollPane(adsTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Existing advertisements"));
        adsListPanel.add(tableScrollPane, "ads");
        adsListPanel.add(emptyStateLabel, "empty");

        JPanel editor = createEditorPanel();
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, adsListPanel, editor);
        splitPane.setResizeWeight(0.42);
        splitPane.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        add(splitPane, BorderLayout.CENTER);

        saveButton.addActionListener(e -> saveChanges());
        unpublishButton.addActionListener(e -> unpublishSelectedAd());
        republishButton.addActionListener(e -> republishSelectedAd());
        deleteButton.addActionListener(e -> deleteSelectedAd());

        refreshAdsTable();
        clearEditor();
        setVisible(true);
    }

    private JPanel createEditorPanel() {
        JPanel editor = new JPanel(new BorderLayout(8, 8));
        editor.setBorder(BorderFactory.createTitledBorder("Advertisement details"));

        JPanel fields = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0;

        addField(fields, gbc, 0, "Title (max " + ScholarshipAdvertisement.MAX_TITLE_LENGTH
            + " characters):", titleField);
        addField(fields, gbc, 1, "Category:", categoryBox);
        addField(fields, gbc, 2, "Program:", programBox);

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        addField(fields, gbc, 3, "Description (max " + ScholarshipAdvertisement.MAX_DESCRIPTION_LENGTH
            + " characters):", new JScrollPane(descriptionArea));
        addField(fields, gbc, 4, "Opening Date:", openingDatePicker);
        addField(fields, gbc, 5, "Application Deadline:", deadlineDatePicker);
        editor.add(fields, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(saveButton);
        actions.add(unpublishButton);
        actions.add(republishButton);
        actions.add(deleteButton);
        editor.add(actions, BorderLayout.SOUTH);
        return editor;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int row, String label, Component field) {
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void onAdSelected(ListSelectionEvent event) {
        if (event.getValueIsAdjusting() || refreshingTable) {
            return;
        }
        int selectedRow = adsTable.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= displayedAds.size()) {
            selectedAd = null;
            clearEditor();
            return;
        }

        selectedAd = displayedAds.get(selectedRow);
        titleField.setText(selectedAd.getTitle());
        categoryBox.setSelectedItem(selectedAd.getCategory());
        programBox.setSelectedItem(selectedAd.getProgram());
        descriptionArea.setText(selectedAd.getDescription());
        openingDatePicker.setDate(selectedAd.getOpeningDate());
        deadlineDatePicker.setDate(selectedAd.getApplicationDeadline());
        saveButton.setEnabled(true);
        unpublishButton.setEnabled(selectedAd.isPublished());
        republishButton.setEnabled(!selectedAd.isPublished());
        deleteButton.setEnabled(true);
    }

    private void saveChanges() {
        if (!ensureSelectedAdStored()) {
            return;
        }

        ScholarshipAdvertisement updatedAd = new ScholarshipAdvertisement(
            titleField.getText(),
            (String) categoryBox.getSelectedItem(),
            (String) programBox.getSelectedItem(),
            descriptionArea.getText(),
            openingDatePicker.getDate(),
            deadlineDatePicker.getDate()
        );
        String validationError = listener.validate(updatedAd);
        if (!validationError.isEmpty()) {
            JOptionPane.showMessageDialog(this, validationError, "Invalid advertisement",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Save the changes to this scholarship advertisement?",
            "Confirm changes",
            JOptionPane.YES_NO_OPTION
        );
        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        if (!ensureSelectedAdStored()) {
            return;
        }
        String updateError = listener.saveChanges(selectedAd, updatedAd);
        if (!updateError.isEmpty()) {
            showOperationError(updateError);
            return;
        }
        refreshAdsTable();
        selectAd(selectedAd);
        JOptionPane.showMessageDialog(this, "Advertisement updated successfully.");
    }

    private void unpublishSelectedAd() {
        if (!ensureSelectedAdStored() || !selectedAd.isPublished()) {
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Unpublish this advertisement? Students will no longer see it.",
            "Confirm unpublish",
            JOptionPane.YES_NO_OPTION
        );
        if (confirmation == JOptionPane.YES_OPTION) {
            if (!ensureSelectedAdStored()) {
                return;
            }
            String unpublishError = listener.unpublish(selectedAd);
            if (!unpublishError.isEmpty()) {
                showOperationError(unpublishError);
                return;
            }
            refreshAdsTable();
            selectAd(selectedAd);
        }
    }

    private void republishSelectedAd() {
        if (!ensureSelectedAdStored() || selectedAd.isPublished()) {
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Republish this advertisement?",
            "Confirm republish",
            JOptionPane.YES_NO_OPTION
        );
        if (confirmation == JOptionPane.YES_OPTION) {
            if (!ensureSelectedAdStored()) {
                return;
            }
            String publishError = listener.republish(selectedAd);
            if (!publishError.isEmpty()) {
                JOptionPane.showMessageDialog(this, publishError, "Unable to republish",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            refreshAdsTable();
            selectAd(selectedAd);
        }
    }

    private void deleteSelectedAd() {
        if (!ensureSelectedAdStored()) {
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Permanently delete this advertisement? This cannot be undone.",
            "Confirm delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirmation == JOptionPane.YES_OPTION) {
            if (!ensureSelectedAdStored()) {
                return;
            }
            String deleteError = listener.delete(selectedAd);
            if (!deleteError.isEmpty()) {
                showOperationError(deleteError);
                return;
            }
            selectedAd = null;
            refreshAdsTable();
            clearEditor();
        }
    }

    private void refreshAdsTable() {
        List<ScholarshipAdvertisement> advertisements;
        try {
            advertisements = advertisementsProvider.get();
        } catch (DatabaseAccessException exception) {
            showOperationError("Could not load scholarship advertisements: " + exception.getMessage());
            return;
        }
        refreshingTable = true;
        try {
            adsModel.setRowCount(0);
            displayedAds.clear();
            for (ScholarshipAdvertisement advertisement : advertisements) {
                displayedAds.add(advertisement);
                adsModel.addRow(new Object[]{
                    advertisement.getTitle(),
                    advertisement.getCategory(),
                    advertisement.getProgram(),
                    advertisement.getOpeningDate().format(DATE_FORMAT),
                    advertisement.getApplicationDeadline().format(DATE_FORMAT),
                    advertisement.getStatus()
                });
            }
            if (displayedAds.isEmpty()) {
                adsCards.show(adsListPanel, "empty");
            } else {
                adsCards.show(adsListPanel, "ads");
            }
        } finally {
            refreshingTable = false;
        }
    }

    private void selectAd(ScholarshipAdvertisement advertisement) {
        int row = displayedAds.indexOf(advertisement);
        if (row >= 0) {
            adsTable.setRowSelectionInterval(row, row);
        }
    }

    private void clearEditor() {
        titleField.setText("");
        categoryBox.setSelectedIndex(-1);
        programBox.setSelectedIndex(-1);
        descriptionArea.setText("");
        openingDatePicker.setDate(null);
        deadlineDatePicker.setDate(null);
        saveButton.setEnabled(false);
        unpublishButton.setEnabled(false);
        republishButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    private boolean ensureSelectedAdStored() {
        if (selectedAd == null) {
            JOptionPane.showMessageDialog(this, "Select a scholarship advertisement first.",
                "No advertisement selected", JOptionPane.INFORMATION_MESSAGE);
            return false;
        }
        try {
            if (listener.isStored(selectedAd)) {
                return true;
            }
        } catch (DatabaseAccessException exception) {
            showOperationError("Could not verify the advertisement: " + exception.getMessage());
            return false;
        }
        selectedAd = null;
        refreshAdsTable();
        clearEditor();
        showOperationError("This advertisement is no longer available. The list has been refreshed.");
        return false;
    }

    private void showOperationError(String message) {
        JOptionPane.showMessageDialog(this, message, "Operation not completed",
            JOptionPane.WARNING_MESSAGE);
    }
}
