package org.voidkit.economy

import java.math.BigDecimal
import java.math.RoundingMode

internal object Money {
    fun round(value: Double): Double {
        require(value.isFinite()) { "金额必须为有限数" }
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).toDouble()
    }

    fun credit(balance: Double, amount: Double, max: Double): Double? {
        if (!amount.isFinite() || amount <= 0 || !balance.isFinite()) return null
        val delta = round(amount)
        if (delta <= 0 || delta > max) return null
        if (!(balance + delta).isFinite()) return null
        val next = round(balance + delta)
        return next.takeIf { it > balance && it <= max }
    }

    fun debit(balance: Double, amount: Double): Double? {
        if (!amount.isFinite() || amount <= 0 || !balance.isFinite()) return null
        val delta = round(amount)
        if (delta <= 0 || delta > balance) return null
        return round(balance - delta).takeIf { it < balance }
    }

    fun tax(amount: Double, percent: Double): Double =
        BigDecimal.valueOf(round(amount)).multiply(BigDecimal.valueOf(percent))
            .movePointLeft(2).setScale(2, RoundingMode.HALF_UP).toDouble()

    fun transfer(from: Double, to: Double, amount: Double, cfg: EconomyConfig): Pair<Double, Double>? {
        val after = credit(to, amount, cfg.maxBalance) ?: return null
        val left = debit(from, round(amount) + tax(amount, cfg.taxPercent)) ?: return null
        return left to after
    }
}
