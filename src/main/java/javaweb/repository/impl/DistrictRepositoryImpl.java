package javaweb.repository.impl;

import javaweb.repository.DistrictRepository;
import javaweb.repository.entity.BuildingEntity;
import javaweb.repository.entity.DistrictEntity;
import org.springframework.stereotype.Repository;

import java.sql.*;
@Repository
public class DistrictRepositoryImpl implements DistrictRepository {
    private static String DB_URL = "jdbc:mysql://localhost:3306/estatebasic";
    private static String USER_NAME = "root";
    private static String PASSWORD = "123456";
    @Override
    public DistrictEntity findNameById(Long id) {
        StringBuilder sql = new StringBuilder("SELECT d.name FROM district d WHERE d.id = " + id + ";");
        DistrictEntity districtEntity = new DistrictEntity();
        try(Connection conn = DriverManager.getConnection(DB_URL,USER_NAME,PASSWORD);){
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql.toString());
            while (rs.next()){
                districtEntity.setName(rs.getString("name"));
            }
        }catch (SQLException ex){
            ex.printStackTrace();
            System.out.println("Connected database failed...");
        }
        return districtEntity;
    }
}
