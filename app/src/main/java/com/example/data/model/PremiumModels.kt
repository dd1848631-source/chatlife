package com.example.data.model

data class PremiumPlan(
    val id: String,
    val title: String,
    val subtitle: String,
    val priceRupees: Int,
    val periodLabel: String,
    val effectiveMonthlyLabel: String,
    val badgeText: String? = null,
    val includesGoldRing: Boolean,
    val includesVipThemes: Boolean,
    val includesStealthPrivacy: Boolean,
    val includesHdAudio: Boolean,
    val durationDays: Long
)

data class PremiumSettings(
    val isActive: Boolean = false,
    val planId: String = "popular_79",
    val expiresAtMs: Long = 0L,
    val customBrandIconPath: String? = null,
    val showGoldBadge: Boolean = true,
    val showGoldRing: Boolean = true,
    val hdAudioBoost: Boolean = true,
    val stealthPrivacy: Boolean = false
) {
    val activePlan: PremiumPlan?
        get() = if (isActive) PremiumCatalog.byId(planId) else null

    val hasCustomIcon: Boolean
        get() = isActive && !customBrandIconPath.isNullOrBlank()
}

object PremiumCatalog {
    val plans: List<PremiumPlan> = listOf(
        PremiumPlan(
            id = "starter_59",
            title = "Starter",
            subtitle = "Custom ChatVibe photo icon + Gold badge",
            priceRupees = 59,
            periodLabel = "/month",
            effectiveMonthlyLabel = "₹59/mo • Under ₹2/day",
            badgeText = null,
            includesGoldRing = false,
            includesVipThemes = false,
            includesStealthPrivacy = false,
            includesHdAudio = true,
            durationDays = 30L
        ),
        PremiumPlan(
            id = "popular_79",
            title = "Gold Plus",
            subtitle = "Custom Icon + Badge + Gold Ring + VIP Themes",
            priceRupees = 79,
            periodLabel = "/month",
            effectiveMonthlyLabel = "₹79/mo • Best value",
            badgeText = "MOST POPULAR",
            includesGoldRing = true,
            includesVipThemes = true,
            includesStealthPrivacy = false,
            includesHdAudio = true,
            durationDays = 30L
        ),
        PremiumPlan(
            id = "vip_99",
            title = "VIP All-Access",
            subtitle = "Everything unlocked + Stealth Privacy Plus",
            priceRupees = 99,
            periodLabel = "/month",
            effectiveMonthlyLabel = "₹99/mo • Full VIP power",
            badgeText = "ALL FEATURES",
            includesGoldRing = true,
            includesVipThemes = true,
            includesStealthPrivacy = true,
            includesHdAudio = true,
            durationDays = 30L
        ),
        PremiumPlan(
            id = "yearly_599",
            title = "Yearly Saver",
            subtitle = "All VIP features for 12 full months",
            priceRupees = 599,
            periodLabel = "/year",
            effectiveMonthlyLabel = "≈ ₹50/mo • Save 50%",
            badgeText = "SAVE 50%",
            includesGoldRing = true,
            includesVipThemes = true,
            includesStealthPrivacy = true,
            includesHdAudio = true,
            durationDays = 365L
        )
    )

    fun byId(id: String): PremiumPlan = plans.firstOrNull { it.id == id } ?: plans[1]
}
