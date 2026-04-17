package com.suman.backend.controller;

import com.suman.backend.entity.Coupon;
import com.suman.backend.service.cupon.CuponService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/coupon")
public class CouponController {

  @Autowired private CuponService cuponService;

  @PostMapping
  public Coupon create(@RequestBody Coupon coupon) {
    return cuponService.createCoupon(coupon);
  }

  @PutMapping("/{code}")
  public Coupon update(@PathVariable String code, @RequestBody Coupon coupon) {
    return cuponService.updateCoupon(code, coupon);
  }

  @DeleteMapping("/{code}")
  public void delete(@PathVariable String code) {
    cuponService.deleteCoupon(code);
  }
}
