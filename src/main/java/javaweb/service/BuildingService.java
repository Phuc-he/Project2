package javaweb.service;

import javaweb.model.BuildingDTO;
import javaweb.repository.entity.BuildingEntity;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public interface BuildingService {
    List<BuildingDTO> findAll(Map<String, Object> params,List<String> typeCode);
}
