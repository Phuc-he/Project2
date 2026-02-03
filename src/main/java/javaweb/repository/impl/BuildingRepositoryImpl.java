package javaweb.repository.impl;

import javaweb.repository.BuildingRepository;
import javaweb.repository.entity.BuildingEntity;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
@Repository
public class BuildingRepositoryImpl implements BuildingRepository {
    private static String DB_URL = "jdbc:mysql://localhost:3306/estatebasic";
    private static String USER_NAME = "root";
    private static String PASSWORD = "123456";

    @Override
    public List<BuildingEntity> findAll(String name,Long districtID) {
        StringBuilder sql = new StringBuilder("SELECT * FROM building b WHERE 1 = 1 ");
        if( name != null && !name.equals("") ){
            sql.append(" AND b.name like '%" + name + "%' " );
        }
        if (districtID != null ){
            sql.append(" AND b.districtid = " + districtID + " ");

        }
        List<BuildingEntity> result = new ArrayList<>();
        try(Connection conn = DriverManager.getConnection(DB_URL,USER_NAME,PASSWORD);){
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql.toString());
            while (rs.next()){
                BuildingEntity building = new BuildingEntity();
                building.setName(rs.getString("name"));
                building.setStreet(rs.getString("street"));
                building.setWard(rs.getString("ward"));
                building.setNumberOfBasement(rs.getInt("numberofbasement"));
                building.setDistrictID(rs.getLong("districtid"));
                result.add(building);
            }
        }catch (SQLException ex){
            ex.printStackTrace();
            System.out.println("Connected database failed...");
        }
        return result;
    }
}
