package view;

import model.ScholarshipAdvertisement;
import java.util.List;
import java.util.function.Supplier;

public class PreviousScholarshipAdvertisementsView extends ScholarshipAdvertisementsView {
    public PreviousScholarshipAdvertisementsView(
        Supplier<List<ScholarshipAdvertisement>> advertisementsProvider
    ) {
        super(true, advertisementsProvider);
    }
}
