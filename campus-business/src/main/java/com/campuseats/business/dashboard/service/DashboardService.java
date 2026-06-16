package com.campuseats.business.dashboard.service;

import com.campuseats.business.dashboard.mapper.DashboardMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class DashboardService {

    @Autowired
    private DashboardMapper dashboardMapper;

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();

        long todayOrders = dashboardMapper.countTodayOrders();
        BigDecimal todayRevenue = dashboardMapper.sumTodayRevenue();
        long yesterdayOrders = dashboardMapper.countYesterdayOrders();
        BigDecimal yesterdayRevenue = dashboardMapper.sumYesterdayRevenue();
        long totalUsers = dashboardMapper.countTotalUsers();
        long newUsersThisMonth = dashboardMapper.countNewUsersThisMonth();
        long pendingOrders = dashboardMapper.countPendingOrders();

        stats.put("todayOrders", todayOrders);
        stats.put("todayRevenue", todayRevenue);
        stats.put("totalUsers", totalUsers);
        stats.put("pendingOrders", pendingOrders);

        if (yesterdayOrders > 0) {
            double change = ((double)(todayOrders - yesterdayOrders) / yesterdayOrders) * 100;
            stats.put("orderChange", roundToTwoDecimals(change));
        } else {
            stats.put("orderChange", todayOrders > 0 ? 100.0 : 0.0);
        }

        if (yesterdayRevenue != null && yesterdayRevenue.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal diff = todayRevenue.subtract(yesterdayRevenue);
            double change = diff.divide(yesterdayRevenue, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100)).doubleValue();
            stats.put("revenueChange", roundToTwoDecimals(change));
        } else {
            stats.put("revenueChange", todayRevenue.compareTo(BigDecimal.ZERO) > 0 ? 100.0 : 0.0);
        }

        stats.put("newUsersThisMonth", newUsersThisMonth);

        return stats;
    }

    public Map<String, Object> getOrderTrend(Integer days) {
        if (days == null || days <= 0) {
            days = 7;
        }

        List<Map<String, Object>> dbRows = dashboardMapper.selectOrderTrend(days);

        Map<String, Long> orderMap = new LinkedHashMap<>();
        Map<String, Double> revenueMap = new LinkedHashMap<>();

        for (Map<String, Object> row : dbRows) {
            String date = (String) row.get("date");
            Long orderCount = ((Number) row.get("orderCount")).longValue();
            Double revenue = ((Number) row.get("revenue")).doubleValue();
            orderMap.put(date, orderCount);
            revenueMap.put(date, revenue);
        }

        List<String> dates = new ArrayList<>();
        List<Long> orderCounts = new ArrayList<>();
        List<Double> revenues = new ArrayList<>();

        LocalDate today = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String dateKey = date.format(formatter);

            dates.add(dateKey);
            orderCounts.add(orderMap.getOrDefault(dateKey, 0L));
            revenues.add(revenueMap.getOrDefault(dateKey, 0.0));
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("dates", dates);
        result.put("orderCounts", orderCounts);
        result.put("revenues", revenues);
        return result;
    }

    public Map<String, Object> getCategorySales(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        List<Map<String, Object>> dbRows = dashboardMapper.selectCategorySales(limit);

        List<String> categories = new ArrayList<>();
        List<Long> sales = new ArrayList<>();

        for (Map<String, Object> row : dbRows) {
            String category = (String) row.get("category");
            Long count = ((Number) row.get("sales")).longValue();
            categories.add(category != null ? category : "其他");
            sales.add(count);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("categories", categories);
        result.put("sales", sales);
        return result;
    }

    public List<Map<String, String>> getOrderStatusDist() {
        List<Map<String, Object>> dbRows = dashboardMapper.selectOrderStatusDist();

        // 订单状态: 0=待支付, 1=已支付, 2=商家接单, 3=配送中, 4=已完成, 5=已取消, 6=已退款
        Map<String, String> statusNameMap = new LinkedHashMap<>();
        statusNameMap.put("0", "待支付");
        statusNameMap.put("1", "已支付");
        statusNameMap.put("2", "商家接单");
        statusNameMap.put("3", "配送中");
        statusNameMap.put("4", "已完成");
        statusNameMap.put("5", "已取消");
        statusNameMap.put("6", "已退款");

        List<Map<String, String>> result = new ArrayList<>();
        for (Map<String, Object> row : dbRows) {
            String status = (String) row.get("name");
            Long count = ((Number) row.get("value")).longValue();
            Map<String, String> item = new LinkedHashMap<>();
            item.put("name", statusNameMap.getOrDefault(status, status));
            item.put("value", count.toString());
            result.add(item);
        }

        return result;
    }

    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public Map<String, Object> getTopShops(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }

        List<Map<String, Object>> dbRows = dashboardMapper.selectTopShops(limit);

        List<String> names = new ArrayList<>();
        List<java.math.BigDecimal> revenues = new ArrayList<>();
        List<Long> orderCounts = new ArrayList<>();

        for (Map<String, Object> row : dbRows) {
            String name = (String) row.get("shopName");
            java.math.BigDecimal revenue = (java.math.BigDecimal) row.get("totalRevenue");
            Long count = ((Number) row.get("orderCount")).longValue();
            names.add(name != null ? name : "未知");
            revenues.add(revenue != null ? revenue : java.math.BigDecimal.ZERO);
            orderCounts.add(count);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("names", names);
        result.put("revenues", revenues);
        result.put("orderCounts", orderCounts);
        return result;
    }
}
