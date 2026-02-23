package javaweb.service.impl;

import javaweb.builder.BuildingSearchBuilder;
import javaweb.converter.BuildingDTOConverter;
import javaweb.converter.BuildingSearchBuilderConverter;
import javaweb.model.BuildingDTO;
import javaweb.repository.BuildingRepository;
import javaweb.repository.DistrictRepository;
import javaweb.repository.RentAreaRepository;
import javaweb.repository.entity.BuildingEntity;
import javaweb.repository.entity.DistrictEntity;
import javaweb.repository.entity.RentAreaEntity;
import javaweb.service.BuildingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class BuildingServiceImpl implements BuildingService {
    @Autowired
    private BuildingRepository buildingRepository;
    @Autowired
    private BuildingDTOConverter buildingDTOConverter;
    @Autowired
    private BuildingSearchBuilderConverter buildingSearchBuilderConverter;
    @Override
    public List<BuildingDTO> findAll(Map<String, Object> params,List<String> typeCode) {
        BuildingSearchBuilder buildingSearchBuilder = buildingSearchBuilderConverter.toBuildingSearchBuilder(params, typeCode);
        List<BuildingEntity> buildingEntities = buildingRepository.findAll(buildingSearchBuilder);
        List<BuildingDTO> result = new ArrayList<BuildingDTO>();
        for (BuildingEntity item : buildingEntities){
            BuildingDTO buildingDTO = buildingDTOConverter.toBuildingDTO(item);
            result.add(buildingDTO);
        }
        return result;
    }
}
