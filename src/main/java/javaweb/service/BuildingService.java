package javaweb.service;

import javaweb.model.BuildingDTO;
import javaweb.repository.entity.BuildingEntity;

import java.util.List;

public interface BuildingService {
    List<BuildingDTO> findAll(String name, Long districtID);
}
