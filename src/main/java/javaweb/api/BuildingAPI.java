package javaweb.api;

import javaweb.model.BuildingDTO;
import javaweb.customexception.FieldRequiredException;
import javaweb.service.BuildingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
public class BuildingAPI {
    @Autowired
    private BuildingService buildingService;
    @GetMapping("/api/building/")
    public List<BuildingDTO> GetMapping(@RequestParam Map<String, Object> params,
                                        @RequestParam(name = "typeCode", required = false) List<String> typeCode){
        List<BuildingDTO> result = buildingService.findAll(params,typeCode);
        return result;
    }

    public void validate(BuildingDTO buildingDTO) {
        if (buildingDTO.getName() == null || buildingDTO.getName().equals("") || buildingDTO.getNumberOfBasement() == null){
            throw new FieldRequiredException("name or numberOfBasement is null");
        }
    }

    @PostMapping("/api/building/")
    public void PostBuilding(@RequestBody BuildingDTO buildingDTO){
        System.out.println("ok");
    }

    @DeleteMapping("/api/building/{id}")
    public void DeleteBuilding(@PathVariable Integer id){
        System.out.println("ok");
    }
}
