package javaweb.repository.impl;

import javaweb.repository.BuildingRepository;
import javaweb.repository.entity.BuildingEntity;
import javaweb.utils.NumberUtil;
import javaweb.utils.StringUtil;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Repository
public class BuildingRepositoryImpl implements BuildingRepository {
    private static String DB_URL = "jdbc:mysql://localhost:3306/estatebasic";
    private static String USER_NAME = "root";
    private static String PASSWORD = "123456";

    public static void joinTable(Map<String, Object> params,List<String> typeCode,StringBuilder sql){
        String staffId =(String)params.get("staffId");
        if (StringUtil.checkString(staffId)){
            sql.append("INNER JOIN assignmentbuilding ON b.id = assignmentbuilding.buildingid ");
        }
        if (typeCode != null && typeCode.size() != 0 ){
            sql.append(" INNER JOIN buildingrenttype ON b.id = buildingrenttype.buildingid ");
            sql.append(" INNER JOIN renttype ON renttype.id = buildingrenttype.renttypeid ");
        }
    }

    public static void queryNormal(Map<String, Object> params,StringBuilder where){
        for(Map.Entry<String,Object> it : params.entrySet()){
              if( !it.getKey().equals("staffId") && !it.getKey().equals("typeCode")
                      && !it.getKey().startsWith("area") && !it.getKey().startsWith("rentPrice")){
                  String value = it.getValue().toString();
                  if(StringUtil.checkString(value)){
                      if (NumberUtil.isNumber(value)){
                          where.append(" AND b." + it.getKey() + " = " + value);
                      }else{
                          where.append(" AND b." + it.getKey() + " LIKE '&" + value + "%' ");
                      }
                  }
              }
        }
    }
    public static void querySpecial(Map<String, Object> params,List<String> typeCode,StringBuilder where){
        String staffId =(String)params.get("staffId");
        if ( staffId != null ){
            where.append(" AND assignmentbuilding.staffid = " + staffId) ;
        }
        String rentAreaTo = (String)params.get("areaTo");
        String rentAreaFrom = (String)params.get("areaFrom");
        if(StringUtil.checkString(rentAreaTo) || StringUtil.checkString(rentAreaFrom)){
            where.append(" AND EXISTS (SELECT * FROM rentarea r WHERE b.id = r.buildingid ");
            if (StringUtil.checkString(rentAreaTo)){
                where.append( " AND r.value >= " + rentAreaTo);
            }
            if (StringUtil.checkString(rentAreaFrom)){
                where.append(" AND r.value <= " + rentAreaFrom);
            }
            where.append(") ");
        }

        String rentPriceTo = (String)params.get("rentPriceTo");
        String rentPriceFrom = (String)params.get("rentPriceFrom");
        if( StringUtil.checkString(rentPriceTo) || StringUtil.checkString(rentPriceFrom)){
            if( StringUtil.checkString(rentPriceTo) ){
                where.append(" AND b.rentprice >= " + rentPriceTo);
            }
            if (StringUtil.checkString(rentPriceFrom)){
                where.append(" AND b.rentprice <= " + rentPriceFrom);
            }
        }
        //java 7
//        if (typeCode != null && typeCode.size() != 0 ){
//            List<String> code = new ArrayList<>();
//            for( String item : typeCode ){
//                code.add("'" + item + "'");
//            }
//            where.append(" AND renttype.code IN(" + String.join(",",code) + ") ");
//        }
        //java 8
        if (typeCode != null && typeCode.size() != 0 ){
            where.append(" AND(");
            String sql = typeCode.stream().map(it -> "renttype.code LIKE " + "'%" + it + "%'").collect(Collectors.joining(" OR "));
            where.append(sql);
            where.append(") ");
        }
    }

    @Override
    public List<BuildingEntity> findAll(Map<String, Object> params,List<String> typeCode) {
        StringBuilder sql = new StringBuilder("SELECT b.id, b.name,b.districtid, b.street, b.ward," +
                "b.numberofbasement, b.floorarea, b.rentprice, b.managername, b.managerphonenumber, " +
                "b.servicefee, b.brokeragefee  FROM building b ");
        joinTable(params,typeCode,sql);
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        queryNormal(params,where);
        querySpecial(params,typeCode,where);
        sql.append(where);
        System.out.println(sql);

        List<BuildingEntity> result = new ArrayList<>();
        try(Connection conn = DriverManager.getConnection(DB_URL,USER_NAME,PASSWORD);){
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql.toString());
            while (rs.next()){
                BuildingEntity building = new BuildingEntity();
                building.setId(rs.getLong("id"));
                building.setName(rs.getString("name"));
                building.setStreet(rs.getString("street"));
                building.setWard(rs.getString("ward"));
                building.setNumberOfBasement(rs.getInt("numberofbasement"));
                building.setDistrictID(rs.getLong("districtid"));
                building.setFloorArea(rs.getLong("floorarea"));
                building.setRentPrice(rs.getLong("rentprice"));
                building.setServiceFee(rs.getString("servicefee"));
                building.setBrokerageFee(rs.getString("brokeragefee"));
                building.setManagerName(rs.getString("managername"));
                building.setManagerPhoneNumber(rs.getString("managerphonenumber"));
                result.add(building);
            }
        }catch (SQLException ex){
            ex.printStackTrace();
            System.out.println("Connected database failed...");
        }
        return result;
    }
}
