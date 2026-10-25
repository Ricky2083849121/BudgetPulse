package com.example.budgetpulse.domain.model

/** Monthly net cashflow is compared in the ledger's fixed USD unit. */
fun savingsProgress(monthlyNet: Double, target: Double): Float {
    if (!monthlyNet.isFinite() || !target.isFinite() || target <= 0) return 0f
    return (monthlyNet / target).coerceIn(0.0, 1.0).toFloat()
}
