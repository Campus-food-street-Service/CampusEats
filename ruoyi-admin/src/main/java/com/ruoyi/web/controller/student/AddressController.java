package com.ruoyi.web.controller.student;

import com.campuseats.business.address.service.CeAddressService;
import com.campuseats.business.common.dto.AddressRequest;
import com.campuseats.business.common.dto.AddressResponse;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/address")
public class AddressController extends BaseController {

    @Autowired
    private CeAddressService addressService;

    @GetMapping("/list")
    public AjaxResult list() {
        Long userId = SecurityUtils.getUserId();
        List<AddressResponse> list = addressService.listAddresses(userId);
        return success(list);
    }

    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        AddressResponse address = addressService.getAddress(userId, id);
        return success(address);
    }

    @PostMapping
    public AjaxResult add(@RequestBody AddressRequest request) {
        Long userId = SecurityUtils.getUserId();
        AddressResponse address = addressService.createAddress(userId, request);
        return success(address);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody AddressRequest request) {
        Long userId = SecurityUtils.getUserId();
        AddressResponse address = addressService.updateAddress(userId, id, request);
        return success(address);
    }

    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        addressService.deleteAddress(userId, id);
        return success();
    }

    @PutMapping("/{id}/default")
    public AjaxResult setDefault(@PathVariable Long id) {
        Long userId = SecurityUtils.getUserId();
        AddressResponse address = addressService.setDefault(userId, id);
        return success(address);
    }
}
