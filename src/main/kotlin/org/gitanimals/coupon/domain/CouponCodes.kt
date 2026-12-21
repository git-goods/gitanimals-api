package org.gitanimals.coupon.domain

enum class CouponCodes {

    NEW_USER_BONUS_PET,
    XMAS_2026,
    XMAS_2026_STAR_BONUS,
    ;

    companion object {
        fun getByCode(code: String): CouponCodes {
            return CouponCodes.valueOf(code.uppercase())
        }
    }
}
