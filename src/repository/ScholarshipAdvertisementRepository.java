package repository;

import java.util.List;
import model.ScholarshipAdvertisement;

public interface ScholarshipAdvertisementRepository {
    List<ScholarshipAdvertisement> findAll();

    boolean contains(ScholarshipAdvertisement advertisement);

    void save(ScholarshipAdvertisement advertisement);

    boolean delete(ScholarshipAdvertisement advertisement);
}
