package model;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

public class ScholarshipAdvertisement {
    public static final int MAX_TITLE_LENGTH = 100;
    public static final int MAX_DESCRIPTION_LENGTH = 2000;

    private static final List<String> VALID_CATEGORIES =
        Arrays.asList("Need-Based", "Merit-Based");
    private static final List<String> VALID_PROGRAMS =
        Arrays.asList("BS", "MS", "MPhil", "PhD");

    private String title;
    private String category;
    private String program;
    private String description;
    private LocalDate openingDate;
    private LocalDate applicationDeadline;
    private boolean published;
    private long databaseId;

    public ScholarshipAdvertisement(String title, String category, String program,
                                    String description, LocalDate openingDate, LocalDate applicationDeadline) {
        this.title = normalize(title);
        this.category = normalize(category);
        this.program = normalize(program);
        this.description = normalize(description);
        this.openingDate = openingDate;
        this.applicationDeadline = applicationDeadline;
    }

    public ScholarshipAdvertisement(
        long databaseId,
        String title,
        String category,
        String program,
        String description,
        LocalDate openingDate,
        LocalDate applicationDeadline,
        boolean published
    ) {
        this(title, category, program, description, openingDate, applicationDeadline);
        assignDatabaseId(databaseId);
        this.published = published;
    }

    public String validate() {
        // Validate that the scholarship title is present and includes a letter.
        if (title == null || title.isEmpty()) {
            return "Please enter the scholarship title";
        }
        if (!title.matches("(?s).*\\p{L}.*")) {
            return "Scholarship title must contain at least one letter";
        }
        if (title.length() > MAX_TITLE_LENGTH) {
            return "Scholarship title must be " + MAX_TITLE_LENGTH + " characters or fewer";
        }

        // Validate the selected category against the supported categories.
        if (category == null || !VALID_CATEGORIES.contains(category)) {
            return "Please select a valid scholarship category";
        }

        // Validate the selected program against the supported programs.
        if (program == null || !VALID_PROGRAMS.contains(program)) {
            return "Please select a valid program";
        }

        // Validate that the description is meaningful and within the supported length.
        if (description == null || description.isEmpty()) {
            return "Please enter the description";
        }
        if (!description.matches("(?s).*\\p{L}.*")) {
            return "Description must contain at least one letter";
        }
        if (description.length() > MAX_DESCRIPTION_LENGTH) {
            return "Description must be " + MAX_DESCRIPTION_LENGTH + " characters or fewer";
        }

        // Validate that an opening date has been selected.
        if (openingDate == null) {
            return "Please select an opening date";
        }

        // Validate that a closing date has been selected and follows the opening date.
        if (applicationDeadline == null) {
            return "Please select a deadline";
        }
        if (!applicationDeadline.isAfter(openingDate)) {
            return "Deadline must be after the opening date";
        }
        return "";
    }

    public String publish() {
        String validationError = validate();
        if (!validationError.isEmpty()) {
            return validationError;
        }
        published = true;
        return "";
    }

    public String updateFrom(ScholarshipAdvertisement updatedAd) {
        if (updatedAd == null) {
            return "Updated advertisement details are missing";
        }
        String validationError = updatedAd.validate();
        if (!validationError.isEmpty()) {
            return validationError;
        }
        title = updatedAd.title;
        category = updatedAd.category;
        program = updatedAd.program;
        description = updatedAd.description;
        openingDate = updatedAd.openingDate;
        applicationDeadline = updatedAd.applicationDeadline;
        return "";
    }

    public boolean unpublish() {
        if (!published) {
            return false;
        }
        published = false;
        return true;
    }

    public boolean isPublished() {
        return published;
    }

    public long getDatabaseId() {
        return databaseId;
    }

    public void assignDatabaseId(long databaseId) {
        if (databaseId <= 0) {
            throw new IllegalArgumentException("Database ID must be positive");
        }
        if (this.databaseId != 0 && this.databaseId != databaseId) {
            throw new IllegalStateException("A different database ID is already assigned");
        }
        this.databaseId = databaseId;
    }

    public String getStatus() {
        if (!published) {
            return "Unpublished";
        }
        if (applicationDeadline == null) {
            return "Invalid";
        }
        return applicationDeadline.isBefore(LocalDate.now()) ? "Previous" : "Available";
    }

    public String getTitle() {
        return title;
    }

    public String getCategory() {
        return category;
    }

    public String getProgram() {
        return program;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getOpeningDate() {
        return openingDate;
    }

    public LocalDate getApplicationDeadline() {
        return applicationDeadline;
    }

    private static String normalize(String value) {
        return value == null ? null : value.trim();
    }
}
