package com.ruoyi.web.controller.student;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.location.domain.CeBuilding;
import com.campuseats.business.location.domain.CeCampus;
import com.campuseats.business.location.service.CeBuildingService;
import com.campuseats.business.location.service.CeCampusService;
import com.campuseats.business.shop.domain.CeProduct;
import com.campuseats.business.shop.domain.CeShop;
import com.campuseats.business.shop.domain.CeSku;
import com.campuseats.business.shop.service.CeProductService;
import com.campuseats.business.shop.service.CeShopService;
import com.campuseats.business.shop.service.CeSkuService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 学生端公开浏览接口（无需登录）
 */
@Anonymous
@RestController
@RequestMapping("/api/shop")
public class ShopBrowseController extends BaseController {

    @Autowired
    private CeShopService shopService;

    @Autowired
    private CeProductService productService;

    @Autowired
    private CeSkuService skuService;

    @Autowired
    private CeCampusService campusService;

    @Autowired
    private CeBuildingService buildingService;

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String category,
                              @RequestParam(required = false) String keyword) {
        startPage();
        LambdaQueryWrapper<CeShop> qw = new LambdaQueryWrapper<CeShop>()
                .eq(CeShop::getStatus, 1)
                .orderByDesc(CeShop::getCreateTime);
        if (category != null && !category.isEmpty()) {
            qw.eq(CeShop::getCategory, category);
        }
        if (keyword != null && !keyword.isBlank()) {
            // 先按商品名模糊搜，找到匹配的shopId
            List<CeProduct> matchedProducts = productService.list(
                    new LambdaQueryWrapper<CeProduct>()
                            .like(CeProduct::getName, keyword)
                            .eq(CeProduct::getStatus, 1));
            Set<Long> productShopIds = matchedProducts.stream()
                    .map(CeProduct::getShopId).collect(Collectors.toSet());

            // 店铺名 OR 店铺类别 OR 商品名匹配的店铺
            qw.and(w -> w
                    .like(CeShop::getName, keyword)
                    .or().like(CeShop::getCategory, keyword)
                    .or().like(CeShop::getDescription, keyword)
                    .or().in(!productShopIds.isEmpty(), CeShop::getId, productShopIds));
        }
        List<CeShop> list = shopService.list(qw);
        return getDataTable(list);
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id) {
        CeShop shop = shopService.getById(id);
        if (shop == null) {
            return error("店铺不存在");
        }
        return success(shop);
    }

    @GetMapping("/{shopId}/products")
    public TableDataInfo products(@PathVariable Long shopId) {
        startPage();
        List<CeProduct> list = productService.list(
                new LambdaQueryWrapper<CeProduct>()
                        .eq(CeProduct::getShopId, shopId)
                        .eq(CeProduct::getStatus, 1)
                        .orderByAsc(CeProduct::getSort));
        return getDataTable(list);
    }

    @GetMapping("/product/{id}")
    public AjaxResult productDetail(@PathVariable Long id) {
        CeProduct product = productService.getById(id);
        if (product == null) {
            return error("商品不存在");
        }
        return success(product);
    }

    @GetMapping("/product/{productId}/skus")
    public AjaxResult skus(@PathVariable Long productId) {
        List<CeSku> list = skuService.list(
                new LambdaQueryWrapper<CeSku>()
                        .eq(CeSku::getProductId, productId)
                        .eq(CeSku::getStatus, 1));
        return success(list);
    }

    @GetMapping("/campus/list")
    public TableDataInfo campusList() {
        startPage();
        List<CeCampus> list = campusService.list(
                new LambdaQueryWrapper<CeCampus>().orderByAsc(CeCampus::getCampusId));
        return getDataTable(list);
    }

    @GetMapping("/building/list")
    public TableDataInfo buildingList(@RequestParam(required = false) Long campusId) {
        startPage();
        LambdaQueryWrapper<CeBuilding> qw = new LambdaQueryWrapper<CeBuilding>()
                .orderByAsc(CeBuilding::getBuildingId);
        if (campusId != null) qw.eq(CeBuilding::getCampusId, campusId);
        List<CeBuilding> list = buildingService.list(qw);
        return getDataTable(list);
    }
}
