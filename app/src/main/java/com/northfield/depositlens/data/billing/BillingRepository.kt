package com.northfield.depositlens.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.northfield.depositlens.BuildConfig
import com.northfield.depositlens.data.local.PreferencesStore
import com.northfield.depositlens.domain.AppTier
import com.northfield.depositlens.domain.BillingPlan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

data class BillingCatalogItem(
    val plan: BillingPlan,
    val formattedPrice: String,
    val productDetails: ProductDetails?,
)

class BillingRepository(
    context: Context,
    private val preferencesStore: PreferencesStore,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val hasOwnedSubState = MutableStateFlow(false)
    private val hasOwnedInAppState = MutableStateFlow(false)
    private val billingStatusMessage = MutableStateFlow<String?>(null)
    private val catalogState = MutableStateFlow(
        BillingPlan.entries.map { BillingCatalogItem(it, it.fallbackPrice, null) },
    )

    val catalog: StateFlow<List<BillingCatalogItem>> = catalogState.asStateFlow()
    val statusMessage: StateFlow<String?> = billingStatusMessage.asStateFlow()

    val effectiveTier: StateFlow<AppTier> = combine(
        hasOwnedSubState,
        hasOwnedInAppState,
        preferencesStore.preferencesFlow,
    ) { subOwned, inAppOwned, prefs ->
        val debugPreview = BuildConfig.DEBUG && prefs.proPreviewEnabled
        if (subOwned || inAppOwned || debugPreview) AppTier.PRO else AppTier.FREE
    }.stateIn(scope, SharingStarted.Eagerly, AppTier.FREE)

    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            scope.launch { processPurchases(purchases) }
        } else if (billingResult.responseCode != BillingClient.BillingResponseCode.USER_CANCELED) {
            billingStatusMessage.value = billingResult.debugMessage.ifBlank { null }
        }
    }

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    fun startConnection() {
        if (billingClient.isReady) {
            scope.launch {
                queryCatalog()
                reconcilePurchases()
            }
            return
        }
        billingClient.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        scope.launch {
                            queryCatalog()
                            reconcilePurchases()
                        }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    // Re-connects on next resume or user action.
                }
            },
        )
    }

    fun refreshOnResume() {
        if (billingClient.isReady) {
            scope.launch { reconcilePurchases() }
        } else {
            startConnection()
        }
    }

    fun launchPurchase(activity: Activity, plan: BillingPlan): Boolean {
        val item = catalogState.value.firstOrNull { it.plan == plan }
        val details = item?.productDetails ?: return false
        val offerToken = if (plan.isSubscription) {
            details.subscriptionOfferDetails?.firstOrNull()?.offerToken
        } else {
            null
        }
        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
            .apply {
                if (!offerToken.isNullOrBlank()) {
                    setOfferToken(offerToken)
                }
            }
            .build()
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()
        val result = billingClient.launchBillingFlow(activity, flowParams)
        return result.responseCode == BillingClient.BillingResponseCode.OK
    }

    suspend fun restorePurchases(): Boolean {
        if (!billingClient.isReady) {
            startConnection()
            return false
        }
        reconcilePurchases()
        return hasOwnedSubState.value || hasOwnedInAppState.value
    }

    suspend fun setProPreviewEnabled(enabled: Boolean) {
        preferencesStore.setProPreviewEnabled(enabled)
    }

    private suspend fun queryCatalog() {
        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                BillingPlan.entries.filter { it.isSubscription }.map {
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(it.productId)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
                },
            )
            .build()
        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                BillingPlan.entries.filter { !it.isSubscription }.map {
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(it.productId)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                },
            )
            .build()

        val subRes = runCatching { billingClient.queryProductDetails(subsParams) }.getOrNull()
        val inAppRes = runCatching { billingClient.queryProductDetails(inAppParams) }.getOrNull()

        val byId = buildMap<String, ProductDetails> {
            subRes?.productDetailsList.orEmpty().forEach { put(it.productId, it) }
            inAppRes?.productDetailsList.orEmpty().forEach { put(it.productId, it) }
        }

        catalogState.value = BillingPlan.entries.map { plan ->
            val details = byId[plan.productId]
            val price = when {
                details == null -> plan.fallbackPrice
                plan.isSubscription -> details.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.firstOrNull()
                    ?.formattedPrice ?: plan.fallbackPrice
                else -> details.oneTimePurchaseOfferDetails?.formattedPrice ?: plan.fallbackPrice
            }
            BillingCatalogItem(plan = plan, formattedPrice = price, productDetails = details)
        }
    }

    private suspend fun reconcilePurchases() {
        val subPurchases = runCatching {
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build(),
            ).purchasesList
        }.getOrDefault(emptyList())

        val inAppPurchases = runCatching {
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.INAPP)
                    .build(),
            ).purchasesList
        }.getOrDefault(emptyList())

        val ownedSub = evaluatePurchases(subPurchases)
        val ownedInApp = evaluatePurchases(inAppPurchases)
        hasOwnedSubState.value = ownedSub
        hasOwnedInAppState.value = ownedInApp
    }

    private suspend fun processPurchases(purchases: List<Purchase>) {
        val subIds = BillingPlan.entries.filter { it.isSubscription }.map { it.productId }.toSet()
        val inAppIds = BillingPlan.entries.filter { !it.isSubscription }.map { it.productId }.toSet()
        for (purchase in purchases) {
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                if (!purchase.isAcknowledged) {
                    billingClient.acknowledgePurchase(
                        AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build(),
                    )
                }
                if (purchase.products.any { it in subIds }) {
                    hasOwnedSubState.value = true
                }
                if (purchase.products.any { it in inAppIds }) {
                    hasOwnedInAppState.value = true
                }
            }
        }
    }

    private suspend fun evaluatePurchases(purchases: List<Purchase>): Boolean {
        var foundPurchased = false
        for (purchase in purchases) {
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                foundPurchased = true
                if (!purchase.isAcknowledged) {
                    billingClient.acknowledgePurchase(
                        AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build(),
                    )
                }
            }
        }
        return foundPurchased
    }
}
