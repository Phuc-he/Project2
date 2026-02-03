package javaweb.service.impl;

import javaweb.model.BuildingDTO;
import javaweb.repository.BuildingRepository;
import javaweb.repository.entity.BuildingEntity;
import javaweb.service.BuildingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BuildingServiceImpl implements BuildingService {
    @Autowired
    private BuildingRepository buildingRepository;
    @Override
    public List<BuildingDTO> findAll(String name,Long districtID) {
        List<BuildingEntity> buildingEntities = buildingRepository.findAll(name,districtID);
        List<BuildingDTO> result = new ArrayList<BuildingDTO>();
        for (BuildingEntity item : buildingEntities){
            BuildingDTO buildingDTO = new BuildingDTO();
            buildingDTO.setName(item.getName());
            buildingDTO.setNumberOfBasement(item.getNumberOfBasement());
            buildingDTO.setAddress(item.getStreet() + " " + item.getWard());
            buildingDTO.setDistrictID(item.getDistrictID());
            result.add(buildingDTO);
        }
        return result;
    }
}
