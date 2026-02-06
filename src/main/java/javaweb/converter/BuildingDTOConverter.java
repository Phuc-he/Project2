package javaweb.converter;

import javaweb.model.BuildingDTO;
import javaweb.repository.DistrictRepository;
import javaweb.repository.RentAreaRepository;
import javaweb.repository.entity.BuildingEntity;
import javaweb.repository.entity.DistrictEntity;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class BuildingDTOConverter {
    @Autowired
    private DistrictRepository districtRepository;
    @Autowired
    private RentAreaRepository rentAreaRepository;
    @Autowired
    private ModelMapper modelMapper;

    public BuildingDTO toBuildingDTO(BuildingEntity item){
        BuildingDTO buildingDTO = modelMapper.map(item,BuildingDTO.class);
        DistrictEntity districtEntity =districtRepository.findNameById(item.getId());
        buildingDTO.setAddress(item.getStreet() + " " + item.getWard() + " " + districtEntity.getName());
        List<String> rentAreas = new ArrayList<>();
        rentAreas = rentAreaRepository.findValueByBuildingId(item.getId());
        buildingDTO.setRentArea(String.join(",",rentAreas));
        return buildingDTO;
    }
}
