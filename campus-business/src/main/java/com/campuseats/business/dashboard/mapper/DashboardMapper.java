package com.campuseats.business.dashboard.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface DashboardMapper {

    @Select("SELECT COUNT(*) FROM ce_order WHERE DATE(create_time) = CURDATE()")
    Long countTodayOrders();

    @Select("SELECT COALESCE(SUM(total_amount), 0) FROM ce_order WHERE DATE(create_time) = CURDATE() AND status != '5'")
    java.math.BigDecimal sumTodayRevenue();

    @Select("SELECT COUNT(*) FROM ce_order WHERE DATE(create_time) = DATE_SUB(CURDATE(), INTERVAL 1 DAY)")
    Long countYesterdayOrders();

    @Select("SELECT COALESCE(SUM(total_amount), 0) FROM ce_order WHERE DATE(create_time) = DATE_SUB(CURDATE(), INTERVAL 1 DAY) AND status != '5'")
    java.math.BigDecimal sumYesterdayRevenue();

    @Select("SELECT COUNT(*) FROM sys_user WHERE del_flag = '0'")
    Long countTotalUsers();

    @Select("SELECT COUNT(*) FROM sys_user WHERE DATE_FORMAT(create_time, '%Y-%m') = DATE_FORMAT(CURDATE(), '%Y-%m') AND del_flag = '0'")
    Long countNewUsersThisMonth();

    @Select("SELECT COUNT(*) FROM ce_order WHERE status = '0'")
    Long countPendingOrders();

    @Select("SELECT DATE_FORMAT(create_time, '%m-%d') AS date, COUNT(*) AS orderCount, " +
            "COALESCE(SUM(CASE WHEN status != '5' THEN total_amount ELSE 0 END), 0) AS revenue " +
            "FROM ce_order " +
            "WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL #{days} DAY) " +
            "GROUP BY DATE_FORMAT(create_time, '%m-%d') " +
            "ORDER BY MIN(create_time) ASC")
    List<Map<String, Object>> selectOrderTrend(@Param("days") Integer days);

    @Select("SELECT COALESCE(s.name, '其他') AS category, COUNT(*) AS sales " +
            "FROM ce_order o LEFT JOIN ce_shop s ON o.shop_id = s.id " +
            "GROUP BY s.name " +
            "ORDER BY sales DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> selectCategorySales(@Param("limit") Integer limit);

    @Select("SELECT s.id AS shopId, s.name AS shopName, " +
            "COUNT(*) AS orderCount, " +
            "COALESCE(SUM(CASE WHEN o.status != '5' THEN o.total_amount ELSE 0 END), 0) AS totalRevenue " +
            "FROM ce_order o LEFT JOIN ce_shop s ON o.shop_id = s.id " +
            "GROUP BY s.id, s.name " +
            "ORDER BY totalRevenue DESC " +
            "LIMIT #{limit}")
    List<Map<String, Object>> selectTopShops(@Param("limit") Integer limit);

    @Select("SELECT status AS name, COUNT(*) AS value " +
            "FROM ce_order " +
            "GROUP BY status")
    List<Map<String, Object>> selectOrderStatusDist();
}
