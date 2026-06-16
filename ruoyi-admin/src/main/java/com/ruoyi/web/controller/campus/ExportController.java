package com.ruoyi.web.controller.campus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.order.domain.CeOrder;
import com.campuseats.business.order.mapper.CeOrderMapper;
import com.campuseats.business.report.vo.OrderExportVO;
import com.campuseats.business.report.vo.UserExportVO;
import com.campuseats.business.user.domain.CeUser;
import com.campuseats.business.user.mapper.CeUserMapper;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.utils.file.FileUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/campus/report")
public class ExportController extends BaseController {

    @Autowired
    private CeOrderMapper ceOrderMapper;

    @Autowired
    private CeUserMapper ceUserMapper;

    @PreAuthorize("@ss.hasPermi('campus:report:export')")
    @GetMapping("/export")
    public void export(HttpServletResponse response,
                       @RequestParam String type,
                       @RequestParam(required = false) String startDate,
                       @RequestParam(required = false) String endDate) throws Exception {
        if ("order".equals(type)) {
            LambdaQueryWrapper<CeOrder> qw = new LambdaQueryWrapper<>();
            if (startDate != null && !startDate.isEmpty()) {
                qw.ge(CeOrder::getCreateTime, LocalDateTime.of(LocalDate.parse(startDate), LocalTime.MIN));
            }
            if (endDate != null && !endDate.isEmpty()) {
                qw.le(CeOrder::getCreateTime, LocalDateTime.of(LocalDate.parse(endDate), LocalTime.MAX));
            }
            qw.orderByDesc(CeOrder::getCreateTime);
            List<CeOrder> orders = ceOrderMapper.selectList(qw);
            List<OrderExportVO> exportList = orders.stream().map(o -> {
                OrderExportVO vo = new OrderExportVO();
                vo.setOrderNo(o.getOrderNo());
                vo.setShopName(o.getShopName());
                vo.setContactName(o.getContactName());
                vo.setContactPhone(o.getContactPhone());
                vo.setDeliveryAddress(o.getDeliveryAddress());
                vo.setTotalAmount(o.getTotalAmount());
                vo.setPayAmount(o.getPayAmount());
                vo.setDeliveryFee(o.getDeliveryFee());
                vo.setDiscountAmount(o.getDiscountAmount());
                vo.setStatus(o.getStatus());
                vo.setCreateTime(o.getCreateTime());
                vo.setRemark(o.getRemark());
                return vo;
            }).collect(Collectors.toList());

            String fileName = "订单数据_" + LocalDate.now().toString() + ".xlsx";
            FileUtils.setAttachmentResponseHeader(response, fileName);
            ExcelUtil<OrderExportVO> util = new ExcelUtil<>(OrderExportVO.class);
            util.exportExcel(response, exportList, "订单数据");
        } else if ("user".equals(type)) {
            LambdaQueryWrapper<CeUser> qw = new LambdaQueryWrapper<>();
            qw.orderByDesc(CeUser::getCreateTime);
            List<CeUser> users = ceUserMapper.selectList(qw);
            List<UserExportVO> exportList = users.stream().map(u -> {
                UserExportVO vo = new UserExportVO();
                vo.setId(u.getId());
                vo.setUserName(u.getUserName());
                vo.setNickName(u.getNickName());
                vo.setPhone(u.getPhone());
                vo.setSex(u.getSex());
                vo.setEmail(u.getEmail());
                vo.setRole(u.getRole());
                vo.setStatus(u.getStatus());
                vo.setCreateTime(u.getCreateTime());
                return vo;
            }).collect(Collectors.toList());

            String fileName = "用户数据_" + LocalDate.now().toString() + ".xlsx";
            FileUtils.setAttachmentResponseHeader(response, fileName);
            ExcelUtil<UserExportVO> util = new ExcelUtil<>(UserExportVO.class);
            util.exportExcel(response, exportList, "用户数据");
        }
    }
}
