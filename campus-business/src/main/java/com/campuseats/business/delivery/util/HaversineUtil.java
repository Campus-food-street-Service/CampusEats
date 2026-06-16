package com.campuseats.business.delivery.util;

/**
 * Haversine公式：计算地球表面两点间的最短距离
 */
public class HaversineUtil {

    /** 地球半径 (千米) */
    private static final double EARTH_RADIUS_KM = 6371.0;

    /**
     * 使用Haversine公式计算两点间的距离(千米)
     *
     * @param lat1 点1纬度
     * @param lng1 点1经度
     * @param lat2 点2纬度
     * @param lng2 点2经度
     * @return 两点间距离(千米)
     */
    public static double calculate(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }

    /**
     * 计算两点间的距离(米)
     */
    public static double calculateMeters(double lat1, double lng1, double lat2, double lng2) {
        return calculate(lat1, lng1, lat2, lng2) * 1000;
    }
}
