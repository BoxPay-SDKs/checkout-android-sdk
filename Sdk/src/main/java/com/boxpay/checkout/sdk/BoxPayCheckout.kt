package com.boxpay.checkout.sdk

import android.content.Context
import android.content.Intent
import android.view.View
import androidx.activity.ComponentActivity
import com.crossplatform.BoxPayActivity
import com.crossplatform.BoxPayElementsView
import com.crossplatform.sdk.data.handler.BoxPayElementsHandler
import com.crossplatform.sdk.data.handler.SDKPaymentResponseHandler
import com.crossplatform.sdk.data.model.SDKPaymentResponse
import com.crossplatform.sdk.presentation.theme.BoxPayThemeMode

class BoxPayCheckout(
    private val context: Context,
    private val token: String,
    val onPaymentResult: (SDKPaymentResponse) -> Unit,
    private val customerShopperToken: String = "",
    private val configurationOptions: Map<ConfigurationOptions, Boolean>? = null,
    private val uiConfiguration : UIConfiguration? = null
) {
    constructor(
        context: Context,
        token: String,
        onPaymentResult: (SDKPaymentResponse) -> Unit,
        configurationOptions: Map<ConfigurationOptions, Boolean>,
        customerShopperToken: String = "",
        uiConfiguration: UIConfiguration?
    ) : this(
        context,
        token,
        onPaymentResult,
        customerShopperToken,
        configurationOptions,
        uiConfiguration
    )

    fun display() {
        SDKPaymentResponseHandler.set(onPaymentResult)

        val theme = when(uiConfiguration?.themeMode) {
            BoxPayTheme.DEFAULT -> BoxPayThemeMode.DEFAULT
            BoxPayTheme.DARK -> BoxPayThemeMode.DARK
            BoxPayTheme.SYSTEM -> BoxPayThemeMode.SYSTEM
            null -> BoxPayThemeMode.SYSTEM
        }

        val intent = BoxPayActivity.createIntent(
            context = context,
            token = token,
            isTestEnv = flag(ConfigurationOptions.ENABLE_SANDBOX_ENV),
            shopperToken = customerShopperToken,
            showQROnLoad = flag(ConfigurationOptions.SHOW_UPI_QR_ON_LOAD),
            isSICheckBoxEnabled = flag(ConfigurationOptions.IS_SI_CHECKBOX_ENABLED),
            isSICheckBoxChecked = flag(ConfigurationOptions.IS_SI_CHECKBOX_CHECKED),
            isFailedScreenVisible = flag(ConfigurationOptions.SHOW_BOXPAY_FAILED_SCREEN),
            isSuccessScreenVisible = flag(ConfigurationOptions.SHOW_BOXPAY_SUCCESS_SCREEN),
            ctaBorderRadius = uiConfiguration?.ctaBorderRadius ?: 12,
            focusedTextInputBorderColor = uiConfiguration?.focusedTextInputBorderColor ?: "",
            unfocusedTextInputBorderColor = uiConfiguration?.unfocusedTextInputBorderColor ?: "",
            fontFamily = uiConfiguration?.fontFamily,
            themeMode = theme
        )
        context.startActivity(intent)
    }

    fun createElementsView(
        handler: BoxPayElementsHandler,
        paymentMethodList: List<String>,
    ): View {
        SDKPaymentResponseHandler.set(onPaymentResult)

        return BoxPayElementsView.create(
            context = context,
            handler = handler,
            token = token,
            isTestEnv = flag(ConfigurationOptions.ENABLE_SANDBOX_ENV),
            shopperToken = customerShopperToken,
            showQROnLoad = flag(ConfigurationOptions.SHOW_UPI_QR_ON_LOAD),
            isSICheckBoxEnabled = flag(ConfigurationOptions.IS_SI_CHECKBOX_ENABLED),
            isSICheckBoxChecked = flag(ConfigurationOptions.IS_SI_CHECKBOX_CHECKED),
            ctaBorderRadius = uiConfiguration?.ctaBorderRadius ?: 12,
            focusedTextInputBorderColor = uiConfiguration?.focusedTextInputBorderColor ?: "",
            unfocusedTextInputBorderColor = uiConfiguration?.unfocusedTextInputBorderColor ?: "",
            fontFamily = uiConfiguration?.fontFamily,
            paymentMethodList = paymentMethodList,
            isBoxPayProceedButtonVisible = flag(ConfigurationOptions.IS_BOXPAY_PROCEED_BUTTON_VISIBLE)
        )
    }

    private fun flag(option: ConfigurationOptions): Boolean =
        configurationOptions?.get(option) == true


    companion object {
        // Call from the Activity's onCreate, as MainActivity does
        @JvmStatic
        fun register(activity: ComponentActivity) {
            BoxPayElementsView.register(activity)
        }

        // Call from onActivityResult; true means BoxPay handled it
        @JvmStatic
        fun handleActivityResult(
            activity: ComponentActivity,
            requestCode: Int,
            resultCode: Int,
            data: Intent?
        ): Boolean =
            BoxPayElementsView.handleActivityResult(activity, requestCode, resultCode, data)
    }
}

enum class ConfigurationOptions {
    ENABLE_SANDBOX_ENV,
    SHOW_BOXPAY_SUCCESS_SCREEN,
    SHOW_BOXPAY_FAILED_SCREEN,
    SHOW_UPI_QR_ON_LOAD,
    IS_SI_CHECKBOX_ENABLED,
    IS_SI_CHECKBOX_CHECKED,
    IS_BOXPAY_PROCEED_BUTTON_VISIBLE

}

data class UIConfiguration (
    val ctaBorderRadius: Int?,
    val focusedTextInputBorderColor : String?,
    val unfocusedTextInputBorderColor : String?,
    val fontFamily : String?,
    val themeMode : BoxPayTheme?
)

enum class BoxPayTheme {
    DEFAULT,
    DARK,
    SYSTEM
}