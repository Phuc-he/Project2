package javaweb.repository;

import javaweb.repository.entity.RentAreaEntity;

import java.util.List;

public interface RentAreaRepository {
    List<String> findValueByBuildingId(Long id);
}
