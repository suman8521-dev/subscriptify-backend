package com.suman.backend.service.cupon;

import com.suman.backend.entity.Coupon;
import com.suman.backend.repository.CouponRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
@Service
public class CuponService {

    @Autowired
    private CouponRepository couponRepository;

    public Coupon createCoupon(Coupon coupon) {
        coupon.setActive(true);
        return couponRepository.save(coupon);
    }

    public Coupon updateCoupon(String code, Coupon updated) {
        Coupon coupon = couponRepository.findById(code)
                .orElseThrow(() -> new IllegalArgumentException("Coupon not found"));

        coupon.setDiscountPercent(updated.getDiscountPercent());
        coupon.setExpiryDate(updated.getExpiryDate());
        coupon.setActive(updated.isActive());

        return couponRepository.save(coupon);
    }

    public void deleteCoupon(String code) {
        couponRepository.deleteById(code);
    }
}

