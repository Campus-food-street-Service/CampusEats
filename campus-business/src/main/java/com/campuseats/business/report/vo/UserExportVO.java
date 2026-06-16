package com.campuseats.business.report.vo;

import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户导出VO
 */
@Data
public class UserExportVO {

    @Excel(name = "用户ID", sort = 0)
    private Long id;

    @Excel(name = "用户名", sort = 1)
    private String userName;

    @Excel(name = "昵称", sort = 2)
    private String nickName;

    @Excel(name = "手机号", sort = 3)
    private String phone;

    @Excel(name = "性别", sort = 4, readConverterExp = "0=男,1=女,2=未知")
    private String sex;

    @Excel(name = "邮箱", sort = 5)
    private String email;

    @Excel(name = "角色", sort = 6)
    private String role;

    @Excel(name = "状态", sort = 7, readConverterExp = "0=正常,1=停用")
    private String status;

    @Excel(name = "注册时间", sort = 8, width = 20, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
