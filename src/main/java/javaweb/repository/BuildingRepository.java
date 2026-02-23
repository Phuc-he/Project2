package javaweb.repository;

import javaweb.builder.BuildingSearchBuilder;
import javaweb.repository.entity.BuildingEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;


public interface BuildingRepository {
    List<BuildingEntity> findAll(BuildingSearchBuilder buildingSearchBuilder);
}
