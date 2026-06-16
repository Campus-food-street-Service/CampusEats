package com.campuseats.business.delivery.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 配送骑手
 */
@TableName("ce_delivery_rider")
public class CeDeliveryRider implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 骑手姓名 */
    private String riderName;

    /** 骑手电话 */
    private String phone;

    /** 状态: ONLINE-在线接单, OFFLINE-离线, BUSY-繁忙 */
    private String status;

    /** 当前纬度 */
    private Double latitude;

    /** 当前经度 */
    private Double longitude;

    /** 当前负载(正在配送的订单数) */
    private Integer currentLoad;

    /** 最大负载(最多同时配送订单数) */
    private Integer maxLoad;

    /** 所属校区ID */
    private Long campusId;

    /** 创建时间 */
    private LocalDateTime createTime;

    /** 更新时间 */
    private LocalDateTime updateTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRiderName() { return riderName; }
    public void setRiderName(String riderName) { this.riderName = riderName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public Integer getCurrentLoad() { return currentLoad; }
    public void setCurrentLoad(Integer currentLoad) { this.currentLoad = currentLoad; }

    public Integer getMaxLoad() { return maxLoad; }
    public void setMaxLoad(Integer maxLoad) { this.maxLoad = maxLoad; }

    public Long getCampusId() { return campusId; }
    public void setCampusId(Long campusId) { this.campusId = campusId; }

    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }

    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
}
