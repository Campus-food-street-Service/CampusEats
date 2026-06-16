package com.ruoyi.web.controller.merchant;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.order.domain.CeOrder;
import com.campuseats.business.order.mapper.CeOrderMapper;
import com.campuseats.business.report.vo.OrderExportVO;
import com.campuseats.business.shop.domain.CeShop;
import com.campuseats.business.shop.service.CeShopService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.utils.SecurityUtils;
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
@RequestMapping("/merchant/report")
public class MerchantReportController extends BaseController {

    @Autowired
    private CeOrderMapper ceOrderMapper;

    @Autowired
    private CeShopService ceShopService;

    @PreAuthorize("@ss.hasPermi('merchant:report:sales')")
    @GetMapping("/sales")
    public void exportSales(HttpServletResponse response,
                            @RequestParam(required = false) String startDate,
                            @RequestParam(required = false) String endDate) throws Exception {
        Long userId = SecurityUtils.getUserId();
        CeShop shop = ceShopService.lambdaQuery()
                .eq(CeShop::getUserId, userId)
                .one();

        if (shop == null) {
            response.setContentType("application/json;charset=utf-8");
            response.getWriter().write("{\"code\":500,\"msg\":\"未找到关联店铺\"}");
            return;
        }

        LambdaQueryWrapper<CeOrder> qw = new LambdaQueryWrapper<>();
        qw.eq(CeOrder::getShopId, shop.getId());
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

        String fileName = "销售报表_" + shop.getName() + "_" + LocalDate.now().toString() + ".xlsx";
        FileUtils.setAttachmentResponseHeader(response, fileName);
        ExcelUtil<OrderExportVO> util = new ExcelUtil<>(OrderExportVO.class);
        util.exportExcel(response, exportList, "销售报表");
    }
}
