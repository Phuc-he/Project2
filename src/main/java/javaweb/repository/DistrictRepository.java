package javaweb.repository;

import javaweb.repository.entity.DistrictEntity;

public interface DistrictRepository {
    DistrictEntity findNameById(Long id);
}
