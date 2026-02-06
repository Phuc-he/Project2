package javaweb.repository.impl;

import javaweb.repository.RentAreaRepository;
import javaweb.repository.entity.RentAreaEntity;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class RentAreaRepositoryImpl implements RentAreaRepository {
    private static String DB_URL = "jdbc:mysql://localhost:3306/estatebasic";
    private static String USER_NAME = "root";
    private static String PASSWORD = "123456";
    @Override
    public List<String> findValueByBuildingId(Long id) {
        StringBuilder sql = new StringBuilder("SELECT * FROM rentarea r WHERE r.buildingid = " + id + ";");
        List<String> rentAreas = new ArrayList<>();
        try(Connection conn = DriverManager.getConnection(DB_URL,USER_NAME,PASSWORD);){
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql.toString());
            while (rs.next()){
                RentAreaEntity rentArea = new RentAreaEntity();
                rentArea.setValue(rs.getString("value"));
                rentAreas.add(rentArea.getValue());
            }
        }catch (SQLException ex){
            ex.printStackTrace();
            System.out.println("Connected database failed...");
        }
        return rentAreas;
    }
}
