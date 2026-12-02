package repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.ScholarshipAdvertisement;

public class InMemoryScholarshipAdvertisementRepository
        implements ScholarshipAdvertisementRepository {
    private final List<ScholarshipAdvertisement> advertisements = new ArrayList<>();

    @Override
    public List<ScholarshipAdvertisement> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(advertisements));
    }

    @Override
    public boolean contains(ScholarshipAdvertisement advertisement) {
        return advertisements.contains(advertisement);
    }

    @Override
    public void save(ScholarshipAdvertisement advertisement) {
        if (advertisement != null && !advertisements.contains(advertisement)) {
            advertisements.add(advertisement);
        }
    }

    @Override
    public boolean delete(ScholarshipAdvertisement advertisement) {
        return advertisements.remove(advertisement);
    }
}
