package javaweb.repository.impl;

import javaweb.builder.BuildingSearchBuilder;
import javaweb.repository.BuildingRepository;
import javaweb.repository.entity.BuildingEntity;
import javaweb.repository.entity.DistrictEntity;
import javaweb.utils.NumberUtil;
import javaweb.utils.StringUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Repository;

import java.lang.reflect.Field;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Repository
@PropertySource("classpath:application.properties")
public class BuildingRepositoryImpl implements BuildingRepository {
    @Value("${spring.datasource.url}")
    private String DB_URL;
    @Value("${spring.datasource.username}")
    private String USER_NAME;
    @Value("${spring.datasource.password}")
    private String PASSWORD;

    public static void joinTable(BuildingSearchBuilder buildingSearchBuilder,StringBuilder sql){
        Long staffId =buildingSearchBuilder.getStaffId();
        if (staffId != null){
            sql.append("INNER JOIN assignmentbuilding ON b.id = assignmentbuilding.buildingid ");
        }
        List<String> typeCode = buildingSearchBuilder.getTypeCode();
        if (typeCode != null && typeCode.size() != 0 ){
            sql.append(" INNER JOIN buildingrenttype ON b.id = buildingrenttype.buildingid ");
            sql.append(" INNER JOIN renttype ON renttype.id = buildingrenttype.renttypeid ");
        }
    }

    public static void queryNormal(BuildingSearchBuilder buildingSearchBuilder, StringBuilder where) {
        try {
            Field[] fields = BuildingSearchBuilder.class.getDeclaredFields();
            for (Field item : fields) {
                item.setAccessible(true);
                String fieldName = item.getName();

                // Bỏ qua các trường xử lý riêng ở querySpecial
                if (!fieldName.equals("staffId") && !fieldName.equals("typeCode")
                        && !fieldName.startsWith("area") && !fieldName.startsWith("rentPrice")) {

                    // 1. Lấy đối tượng ra trước
                    Object valueObj = item.get(buildingSearchBuilder);

                    // 2. Kiểm tra null trước khi gọi toString()
                    if (valueObj != null) {
                        String value = valueObj.toString();
                        if (StringUtil.checkString(value)) {
                            if (NumberUtil.isNumber(value)) {
                                where.append(" AND b." + fieldName.toLowerCase() + " = " + value);
                            } else {
                                // Sửa lỗi dấu & thành % cho đúng chuẩn SQL LIKE
                                where.append(" AND b." + fieldName.toLowerCase() + " LIKE '%" + value + "%' ");
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static void querySpecial(BuildingSearchBuilder buildingSearchBuilder,StringBuilder where){
        Long staffId =buildingSearchBuilder.getStaffId();
        if ( staffId != null ){
            where.append(" AND assignmentbuilding.staffid = " + staffId) ;
        }
        Long rentAreaTo = buildingSearchBuilder.getAreaTo();
        Long rentAreaFrom = buildingSearchBuilder.getAreaFrom();
        if(rentAreaTo != null || rentAreaFrom != null){
            where.append(" AND EXISTS (SELECT * FROM rentarea r WHERE b.id = r.buildingid ");
            if (rentAreaTo != null){
                where.append( " AND r.value >= " + rentAreaTo);
            }
            if (rentAreaFrom != null){
                where.append(" AND r.value <= " + rentAreaFrom);
            }
            where.append(") ");
        }

        Long rentPriceTo = buildingSearchBuilder.getRentPriceTo();
        Long rentPriceFrom = buildingSearchBuilder.getRentPriceFrom();
        if( rentPriceTo != null || rentPriceFrom != null){
            if( rentPriceTo != null ){
                where.append(" AND b.rentprice >= " + rentPriceTo);
            }
            if (rentPriceFrom != null){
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
        List<String> typeCode = buildingSearchBuilder.getTypeCode();
        if (typeCode != null && typeCode.size() != 0 ){
            where.append(" AND(");
            String sql = typeCode.stream().map(it -> "renttype.code LIKE " + "'%" + it + "%'").collect(Collectors.joining(" OR "));
            where.append(sql);
            where.append(") ");
        }
    }

    @Override
    public List<BuildingEntity> findAll(BuildingSearchBuilder buildingSearchBuilder) {
        StringBuilder sql = new StringBuilder("SELECT DISTINCT b.id, b.name,b.districtid, b.street, b.ward," +
                "b.numberofbasement, b.floorarea, b.rentprice, b.managername, b.managerphonenumber, " +
                "b.servicefee, b.brokeragefee  FROM building b ");
        joinTable(buildingSearchBuilder,sql);
        StringBuilder where = new StringBuilder(" WHERE 1=1 ");
        queryNormal(buildingSearchBuilder,where);
        querySpecial(buildingSearchBuilder,where);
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
                Long districtId = rs.getLong("districtid");
                if( districtId != null){
                    // Tạo mới đối tượng DistrictEntity
                    DistrictEntity districtEntity = new DistrictEntity();
                    // Gán ID vào đối tượng này
                    districtEntity.setId(districtId);
                    // Sau đó mới set đối tượng này vào building
                    building.setDistrict(districtEntity);
                }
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
