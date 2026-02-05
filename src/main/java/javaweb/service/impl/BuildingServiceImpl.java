package javaweb.service.impl;

import javaweb.model.BuildingDTO;
import javaweb.repository.BuildingRepository;
import javaweb.repository.DistrictRepository;
import javaweb.repository.entity.BuildingEntity;
import javaweb.repository.entity.DistrictEntity;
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
    private DistrictRepository districtRepository;
    @Override
    public List<BuildingDTO> findAll(Map<String, Object> params,List<String> typeCode) {
        List<BuildingEntity> buildingEntities = buildingRepository.findAll(params,typeCode);
        List<BuildingDTO> result = new ArrayList<BuildingDTO>();
        for (BuildingEntity item : buildingEntities){
            BuildingDTO buildingDTO = new BuildingDTO();
            buildingDTO.setName(item.getName());
            buildingDTO.setNumberOfBasement(item.getNumberOfBasement());
            DistrictEntity districtEntity =districtRepository.findNameById(item.getId());
            buildingDTO.setAddress(item.getStreet() + " " + item.getWard() + " " + districtEntity.getName());
            buildingDTO.setFloorArea(item.getFloorArea());
            buildingDTO.setRentPrice(item.getRentPrice());
            buildingDTO.setManagerName(item.getManagerName());
            buildingDTO.setManagerPhoneNumber(item.getManagerPhoneNumber());
            buildingDTO.setServiceFee(item.getServiceFee());
            buildingDTO.setBrokerageFee(item.getBrokerageFee());
            result.add(buildingDTO);
        }
        return result;
    }
}
