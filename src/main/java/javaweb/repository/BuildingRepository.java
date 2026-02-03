package javaweb.repository;

import javaweb.repository.entity.BuildingEntity;

import java.util.ArrayList;
import java.util.List;


public interface BuildingRepository {
    List<BuildingEntity> findAll(String name,Long districtID);
}
