@file:Suppress("unused")
package io.didomi.reactnative

import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.FragmentActivity
import com.facebook.react.bridge.*
import com.facebook.react.bridge.UiThreadUtil.runOnUiThread
import com.facebook.react.common.MapBuilder
import io.didomi.sdk.Didomi
import io.didomi.sdk.DidomiInitializeParameters
import io.didomi.sdk.DidomiMultiUserParameters
import io.didomi.sdk.DidomiUserParameters
import io.didomi.sdk.DidomiWidgetParameters
import io.didomi.sdk.Regulation
import io.didomi.sdk.events.*
import io.didomi.sdk.exceptions.DidomiNotReadyException
import io.didomi.sdk.user.model.UserAuthParams
import io.didomi.sdk.user.model.UserAuth
import io.didomi.sdk.user.model.UserAuthWithEncryptionParams
import io.didomi.sdk.user.model.UserAuthWithHashParams
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

class DidomiModule(reactContext: ReactApplicationContext) : DidomiModuleSpec(reactContext) {

    companion object {
        const val NAME = "Didomi"
    }

    private val reactContext: ReactContext = reactContext
    private val eventListener = object : EventListener() {

        /**
         * The consent status of the user has changed
         */
        override fun consentChanged(event: ConsentChangedEvent) = prepareEvent(EventTypes.CONSENT_CHANGED.event, null)

        /**
         * SDK has been successfully initialized
         */
        override fun ready(event: ReadyEvent) = prepareEvent(EventTypes.READY.event, null)

        /**
         * An error occurred during the SDK initialization
         */
        override fun error(event: ErrorEvent) = prepareEvent(EventTypes.ERROR.event, event.errorMessage)

        /**
         * The notice screen is being hidden
         */
        override fun hideNotice(event: HideNoticeEvent) = prepareEvent(EventTypes.HIDE_NOTICE.event, null)

        /**
         * The notice screen is being shown
         */
        override fun showNotice(event: ShowNoticeEvent) = prepareEvent(EventTypes.SHOW_NOTICE.event, null)

        /**
         * Click on agree from notice
         */
        override fun noticeClickAgree(event: NoticeClickAgreeEvent) = prepareEvent(EventTypes.NOTICE_CLICK_AGREE.event, null)

        /**
         * Click on disagree from the notice
         */
        override fun noticeClickDisagree(event: NoticeClickDisagreeEvent) = prepareEvent(EventTypes.NOTICE_CLICK_DISAGREE.event, null)

        /**
         * Click on partners from the notice
         */
        override fun noticeClickViewVendors(event: NoticeClickViewVendorsEvent) = prepareEvent(EventTypes.NOTICE_CLICK_VIEW_VENDORS.event, null)

        /**
         * Click on SPI from the notice
         */
        override fun noticeClickViewSPIPurposes(event: NoticeClickViewSPIPurposesEvent) = prepareEvent(EventTypes.NOTICE_CLICK_VIEW_SPI_PURPOSES.event, null)

        /**
         * Click on learn more from notice
         */
        override fun noticeClickMoreInfo(event: NoticeClickMoreInfoEvent) = prepareEvent(EventTypes.NOTICE_CLICK_MORE_INFO.event, null)

        /**
         * Click on privacy policy from the notice
         */
        override fun noticeClickPrivacyPolicy(event: NoticeClickPrivacyPolicyEvent) = prepareEvent(EventTypes.NOTICE_CLICK_PRIVACY_POLICY.event, null)

        /**
         * The preferences screen is being hidden
         */
        override fun hidePreferences(event: HidePreferencesEvent) = prepareEvent(EventTypes.HIDE_PREFERENCES.event, null)

        /**
         * The preferences screen is being shown
         */
        override fun showPreferences(event: ShowPreferencesEvent) = prepareEvent(EventTypes.SHOW_PREFERENCES.event, null)

        /**
         * Click on view purposes from the preferences popup
         */
        override fun preferencesClickViewPurposes(event: PreferencesClickViewPurposesEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_VIEW_PURPOSES.event, null)

        /**
         * Click view vendors on purposes view from preferences popup
         */
        override fun preferencesClickViewVendors(event: PreferencesClickViewVendorsEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_VIEW_VENDORS.event, null)

        /**
         * Click on view SPI purposes from the preferences popup
         */
        override fun preferencesClickViewSPIPurposes(event: PreferencesClickViewSPIPurposesEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_VIEW_SPI_PURPOSES.event, null)

        /**
         * Click on agree to all from preferences popup
         */
        override fun preferencesClickAgreeToAll(event: PreferencesClickAgreeToAllEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_AGREE_TO_ALL.event, null)

        /**
         * Click on disagree to all from preferences popup
         */
        override fun preferencesClickDisagreeToAll(event: PreferencesClickDisagreeToAllEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_DISAGREE_TO_ALL.event, null)

        /**
         * Flip ON all purposes switch from the preferences popup
         */
        override fun preferencesClickAgreeToAllPurposes(event: PreferencesClickAgreeToAllPurposesEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_AGREE_TO_ALL_PURPOSES.event, null)

        /**
         * Flip OFF all purposes switch from the preferences popup
         */
        override fun preferencesClickDisagreeToAllPurposes(event: PreferencesClickDisagreeToAllPurposesEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_DISAGREE_TO_ALL_PURPOSES.event, null)

        /**
         * Click on reset purposes from the preferences popup
         */
        override fun preferencesClickResetAllPurposes(event: PreferencesClickResetAllPurposesEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_RESET_ALL_PURPOSES.event, null)

        /**
         * Click on agree to a purpose from preferences popup
         */
        override fun preferencesClickPurposeAgree(event: PreferencesClickPurposeAgreeEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_PURPOSE_AGREE.event, event.purposeId)

        /**
         * Click on disagree to a purpose from preferences popup
         */
        override fun preferencesClickPurposeDisagree(event: PreferencesClickPurposeDisagreeEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_PURPOSE_DISAGREE.event, event.purposeId)

        /**
         * Click on agree to a category from preferences popup
         */
        override fun preferencesClickCategoryAgree(event: PreferencesClickCategoryAgreeEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_CATEGORY_AGREE.event, event.categoryId)

        /**
         * Click on disagree to a category from preferences popup
         */
        override fun preferencesClickCategoryDisagree(event: PreferencesClickCategoryDisagreeEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_CATEGORY_DISAGREE.event, event.categoryId)

        /**
         * Click on save on the purposes view from preferences popup
         */
        override fun preferencesClickSaveChoices(event: PreferencesClickSaveChoicesEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_SAVE_CHOICES.event, null)

        /**
         * Click on agree to all vendors from preferences popup
         */
        override fun preferencesClickAgreeToAllVendors(event: PreferencesClickAgreeToAllVendorsEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_AGREE_TO_ALL_VENDORS.event, null)

        /**
         * Click on disagree to all vendors from preferences popup
         */
        override fun preferencesClickDisagreeToAllVendors(event: PreferencesClickDisagreeToAllVendorsEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_DISAGREE_TO_ALL_VENDORS.event, null)

        /**
         * Click on agree to a vendor from preferences popup
         */
        override fun preferencesClickVendorAgree(event: PreferencesClickVendorAgreeEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_VENDOR_AGREE.event, event.vendorId)

        /**
         * Click on disagree to a vendor from preferences popup
         */
        override fun preferencesClickVendorDisagree(event: PreferencesClickVendorDisagreeEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_VENDOR_DISAGREE.event, event.vendorId)

        /**
         * Click on save on the vendors view from preferences popup
         */
        override fun preferencesClickVendorSaveChoices(event: PreferencesClickVendorSaveChoicesEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_VENDOR_SAVE_CHOICES.event, null)

        /**
         * Click on agree to a SPI purpose from preferences popup
         */
        override fun preferencesClickSPIPurposeAgree(event: PreferencesClickSPIPurposeAgreeEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_SPI_PURPOSE_AGREE.event, event.purposeId)

        /**
         * Click on disagree to a SPI purpose from preferences popup
         */
        override fun preferencesClickSPIPurposeDisagree(event: PreferencesClickSPIPurposeDisagreeEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_SPI_PURPOSE_DISAGREE.event, event.purposeId)

        /**
         * Click on agree to a SPI category from preferences popup
         */
        override fun preferencesClickSPICategoryAgree(event: PreferencesClickSPICategoryAgreeEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_SPI_CATEGORY_AGREE.event, event.categoryId)

        /**
         * Click on disagree to a SPI category from preferences popup
         */
        override fun preferencesClickSPICategoryDisagree(event: PreferencesClickSPICategoryDisagreeEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_SPI_CATEGORY_DISAGREE.event, event.categoryId)

        /**
         * Click on save on the SPI purposes view from preferences popup
         */
        override fun preferencesClickSPIPurposeSaveChoices(event: PreferencesClickSPIPurposeSaveChoicesEvent) = prepareEvent(EventTypes.PREFERENCES_CLICK_SPI_PURPOSE_SAVE_CHOICES.event, null)

        /**
         * Sync finished
         */
        @Deprecated("Use syncReady instead", replaceWith = ReplaceWith("syncReady()"))
        override fun syncDone(event: SyncDoneEvent) = prepareEvent(EventTypes.SYNC_DONE.event, event.organizationUserId)

        /**
         * Sync error
         */
        override fun syncError(event: SyncErrorEvent) = prepareEvent(EventTypes.SYNC_ERROR.event, event.error)

        /**
         * Sync ready
         */
        override fun syncReady(event: SyncReadyEvent) = prepareSyncReadyEvent(event)

        /**
         * Language updated
         */
        override fun languageUpdated(event: LanguageUpdatedEvent) = prepareEvent(EventTypes.LANGUAGE_UPDATED.event, event.languageCode)

        /**
         * Language update failed
         */
        override fun languageUpdateFailed(event: LanguageUpdateFailedEvent) = prepareEvent(EventTypes.LANGUAGE_UPDATE_FAILED.event, event.reason)

        /*
         * Error while using an external SDK integration
         */
        override fun integrationError(event: IntegrationErrorEvent) = prepareIntegrationErrorEvent(event)

        /**
         * A widget was displayed
         */
        override fun showWidget(event: ShowWidgetEvent) = prepareShowWidgetEvent(event)

        /**
         * A widget was hidden
         */
        override fun hideWidget(event: HideWidgetEvent) = prepareEvent(EventTypes.HIDE_WIDGET.event, null)

        /**
         * The user navigated to another layer of a widget
         */
        override fun widgetSwitchLayer(event: WidgetSwitchLayerEvent) = prepareWidgetSwitchLayerEvent(event)

        /**
         * A custom action button was clicked in a widget
         */
        override fun widgetCustomAction(event: WidgetCustomActionEvent) = prepareWidgetCustomActionEvent(event)

        override fun widgetError(event: WidgetErrorEvent) = prepareWidgetErrorEvent(event)

        /**
         * The consent UI is ready to be displayed (manual mode, see [showConsentUI])
         */
        override fun consentUIReady(event: ConsentUIReadyEvent) = onConsentUIReady(event)

        /**
         * The consent UI should be dismissed (manual mode, see [showConsentUI])
         */
        override fun consentUIFinished(event: ConsentUIFinishedEvent) = onConsentUIFinished(event)
    }

    /** Consent UI received with the last [ConsentUIReadyEvent], displayed by [showConsentUI] (manual mode) */
    private var pendingConsentView: View? = null
    /** Consent UI currently displayed by [showConsentUI] */
    private var displayedConsentView: View? = null
    /** Back callback registered while [displayedConsentView] is displayed */
    private var consentUIBackCallback: OnBackPressedCallback? = null

    private val vendorStatusListeners: MutableSet<String> = mutableSetOf()
    private val syncAcknowledgedCallbacks: MutableMap<Int, () -> Boolean> = mutableMapOf()
    private var syncAcknowledgedCallbackIndex = 0

    override fun getName() = NAME

    override fun getConstants(): Map<String, Any> {
        val map = mutableMapOf<String, Any>()

        EventTypes.values().forEach {
            map[it.event] = MapBuilder.of("registrationName", it.event)
        }

        return map
    }

    private fun ReadableArray.toSet(): Set<String> {
        val set = mutableSetOf<String>()

        for (i in 0 until size()) {
            getString(i)?.also { set.add(it) }
        }

        return set
    }

    private fun regulationConfigurationToWritableMap(configuration: Regulation.Configuration?): WritableMap? =
        configuration?.let { Arguments.makeNativeMap(EntitiesHelper.toMap(it)) }

    private fun setOfStringToWritableArray(set: Set<String?>?): WritableArray {
        val array = WritableNativeArray()

        set?.forEach { array.pushString(it) }

        return array
    }

    @ReactMethod
    override fun initialize(
        userAgentName: String,
        userAgentVersion: String,
        apiKey: String,
        localConfigurationPath: String?,
        remoteConfigurationUrl: String?,
        providerId: String?,
        disableDidomiRemoteConfig: Boolean,
        languageCode: String?,
        noticeId: String?,
        androidTvNoticeId: String?,
        androidTvEnabled: Boolean,
        countryCode: String?,
        regionCode: String?,
        promise: Promise
    ) {
        try {
            Didomi.getInstance().addEventListener(eventListener)

            Didomi.getInstance().setUserAgent(userAgentName, userAgentVersion)

            val parameters = DidomiInitializeParameters(
                apiKey,
                localConfigurationPath,
                remoteConfigurationUrl,
                providerId,
                disableDidomiRemoteConfig,
                languageCode,
                noticeId,
                androidTvNoticeId,
                androidTvEnabled,
                countryCode,
                regionCode,
                false
            )

            val application = reactContext.currentActivity?.application ?: throw IllegalStateException("No activity present")
            Didomi.getInstance().initialize(application, parameters)

            promise.resolve(0)

        } catch (e: Exception) {
            Log.e("initialize", "Error while initializing the Didomi SDK", e)
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun initializeWithParameters(
        userAgentName: String,
        userAgentVersion: String,
        jsonParameters: String,
        promise: Promise
    ) {
        try {
            Didomi.getInstance().addEventListener(eventListener)

            Didomi.getInstance().setUserAgent(userAgentName, userAgentVersion)

            val parameters = buildDidomiInitializeParameters(jsonParameters)

            val application = reactContext.currentActivity?.application ?: throw IllegalStateException("No activity present")
            Didomi.getInstance().initialize(application, parameters)

            promise.resolve(0)
        } catch (e: Exception) {
            Log.e("initialize", "Error while initializing the Didomi SDK", e)
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun onReady(promise: Promise) {
        Didomi.getInstance().onReady { prepareEvent(EventTypes.READY_CALLBACK.event, null) }
        promise.resolve(0)
    }

    @ReactMethod
    override fun onError(promise: Promise) {
        Didomi.getInstance().onError { prepareEvent(EventTypes.ERROR_CALLBACK.event, null) }
        promise.resolve(0)
    }

    @ReactMethod
    override fun setupUI(promise: Promise) {
        resolveOnUiThread(promise, "setupUI", "An error occurred while setting up the UI") {
            Didomi.getInstance().setupUI(reactContext.currentActivity as? FragmentActivity)
        }
    }

    @ReactMethod
    override fun setLogLevel(level: Double, promise: Promise) {
        Didomi.getInstance().setLogLevel(
            when (level.toInt()) {
                0 -> Log.INFO
                1 -> Log.DEBUG
                2 -> Log.WARN
                3 -> Log.ERROR
                4 -> Log.VERBOSE
                else -> Log.WARN
            }
        )
        promise.resolve(0)
    }

    @ReactMethod
    override fun getJavaScriptForWebView(extra: String?, promise: Promise) {
        try {
            extra?.also {
                promise.resolve(Didomi.getInstance().getJavaScriptForWebView(extra))
            } ?: run {
                promise.resolve(Didomi.getInstance().getJavaScriptForWebView())
            }
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun getQueryStringForWebView(promise: Promise) {
        try {
            promise.resolve(Didomi.getInstance().queryStringForWebView)
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun getPurpose(purposeId: String, promise: Promise) {
        try {
            promise.resolve(Arguments.makeNativeMap(Didomi.getInstance().getPurpose(purposeId)?.let { EntitiesHelper.toMap(it) }))
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun getRequiredPurposes(promise: Promise) {
        try {
            promise.resolve(Arguments.makeNativeArray(EntitiesHelper.toList(Didomi.getInstance().requiredPurposes)))
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun getRequiredPurposeIds(promise: Promise) {
        try {
            promise.resolve(setOfStringToWritableArray(Didomi.getInstance().requiredPurposeIds))
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun getVendor(vendorId: String, promise: Promise) {
        try {
            promise.resolve(Arguments.makeNativeMap(Didomi.getInstance().getVendor(vendorId)?.let { EntitiesHelper.toMap(it) }))
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun getTotalVendorCount(promise: Promise) {
        try {
            promise.resolve(Didomi.getInstance().getTotalVendorCount())
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun getIabVendorCount(promise: Promise) {
        try {
            promise.resolve(Didomi.getInstance().getIabVendorCount())
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun getNonIabVendorCount(promise: Promise) {
        try {
            promise.resolve(Didomi.getInstance().getNonIabVendorCount())
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun getRequiredVendors(promise: Promise) {
        try {
            promise.resolve(Arguments.makeNativeArray(EntitiesHelper.toList(Didomi.getInstance().requiredVendors)))
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun getRequiredVendorIds(promise: Promise) {
        try {
            promise.resolve(setOfStringToWritableArray(Didomi.getInstance().requiredVendorIds))
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun getText(textKey: String, promise: Promise) {
        try {
            val map = Didomi.getInstance().getText(textKey)
            val writableMap = WritableNativeMap()

            map?.also {
                for (elem in it) writableMap.putString(elem.key, elem.value)
            }

            promise.resolve(writableMap)
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun getTranslatedText(key: String, promise: Promise) {
        try {
            promise.resolve(Didomi.getInstance().getTranslatedText(key))
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun getCurrentUserStatus(promise: Promise) {
        try {
            val currentUserStatus = Didomi.getInstance().currentUserStatus
            promise.resolve(Arguments.makeNativeMap(EntitiesHelper.toMap(currentUserStatus)))
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun getUserStatus(promise: Promise) {
        try {
            promise.resolve(Arguments.makeNativeMap(EntitiesHelper.toMap(Didomi.getInstance().userStatus)))
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun getApplicableRegulation(promise: Promise) {
        try {
            promise.resolve(Didomi.getInstance().applicableRegulation.value)
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun getApplicableRegulationConfiguration(promise: Promise) {
        try {
            promise.resolve(regulationConfigurationToWritableMap(Didomi.getInstance().applicableRegulationConfiguration))
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun getUserCountryCode(promise: Promise) {
        try {
            promise.resolve(Didomi.getInstance().userCountryCode)
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun getUserRegionCode(promise: Promise) {
        try {
            promise.resolve(Didomi.getInstance().userRegionCode)
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun hideNotice(promise: Promise) {
        try {
            Didomi.getInstance().hideNotice()
            promise.resolve(0)
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun hidePreferences(promise: Promise) {
        try {
            Didomi.getInstance().hidePreferences()
            promise.resolve(0)
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun isConsentRequired(promise: Promise) {
        try {
            promise.resolve(Didomi.getInstance().isConsentRequired)
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun shouldUserStatusBeCollected(promise: Promise) {
        try {
            promise.resolve(Didomi.getInstance().shouldUserStatusBeCollected())
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun isUserConsentStatusPartial(promise: Promise) {
        try {
            promise.resolve(Didomi.getInstance().isUserConsentStatusPartial)
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun isUserStatusPartial(promise: Promise) {
        try {
            promise.resolve(Didomi.getInstance().isUserStatusPartial)
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun isUserLegitimateInterestStatusPartial(promise: Promise) {
        try {
            promise.resolve(Didomi.getInstance().isUserLegitimateInterestStatusPartial)
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun isNoticeVisible(promise: Promise) {
        try {
            promise.resolve(Didomi.getInstance().isNoticeVisible())
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun isWidgetVisible(widgetId: String?, promise: Promise) {
        try {
            promise.resolve(Didomi.getInstance().isWidgetVisible(widgetId?.let { DidomiWidgetParameters(widgetId = it) }))
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun isPreferencesVisible(promise: Promise) {
        try {
            promise.resolve(Didomi.getInstance().isPreferencesVisible())
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun isError(promise: Promise) {
        promise.resolve(Didomi.getInstance().isError)
    }

    @ReactMethod
    override fun isReady(promise: Promise) {
        promise.resolve(Didomi.getInstance().isReady)
    }

    @ReactMethod
    override fun clearUser(promise: Promise) {
        Didomi.getInstance().clearUser()
        promise.resolve(0)
    }

    @ReactMethod
    override fun setUser(organizationUserId: String, promise: Promise) {
        Didomi.getInstance().setUser(organizationUserId)
        promise.resolve(0)
    }

    @ReactMethod
    override fun setUserAndSetupUI(organizationUserId: String, promise: Promise) {
        Didomi.getInstance().setUser(organizationUserId, reactContext.currentActivity as? FragmentActivity)
        promise.resolve(0)
    }

    @ReactMethod
    override fun setUserWithHashAuth(
        organizationUserId: String,
        algorithm: String,
        secretId: String,
        digest: String,
        salt: String?,
        promise: Promise
    ) {
        Didomi.getInstance().setUser(
            UserAuthWithHashParams(
                organizationUserId,
                algorithm,
                secretId,
                digest,
                salt
            )
        )
        promise.resolve(0)
    }

    @ReactMethod
    override fun setUserWithHashAuthAndSetupUI(
        organizationUserId: String,
        algorithm: String,
        secretId: String,
        digest: String,
        salt: String?,
        promise: Promise
    ) {
        Didomi.getInstance().setUser(
            userAuthParams = UserAuthWithHashParams(
                organizationUserId,
                algorithm,
                secretId,
                digest,
                salt
            ),
            activity = reactContext.currentActivity as? FragmentActivity
        )
        promise.resolve(0)
    }

    @ReactMethod
    override fun setUserWithHashAuthWithExpiration(
        organizationUserId: String,
        algorithm: String,
        secretId: String,
        digest: String,
        salt: String?,
        expiration: Double,
        promise: Promise
    ) {
        Didomi.getInstance().setUser(
            UserAuthWithHashParams(
                organizationUserId,
                algorithm,
                secretId,
                digest,
                salt,
                expiration.toLong()
            )
        )
        promise.resolve(0)
    }

    @ReactMethod
    override fun setUserWithHashAuthWithExpirationAndSetupUI(
        organizationUserId: String,
        algorithm: String,
        secretId: String,
        digest: String,
        salt: String?,
        expiration: Double,
        promise: Promise
    ) {
        Didomi.getInstance().setUser(
            userAuthParams = UserAuthWithHashParams(
                organizationUserId,
                algorithm,
                secretId,
                digest,
                salt,
                expiration.toLong()
            ),
            activity = reactContext.currentActivity as? FragmentActivity
        )
        promise.resolve(0)
    }

    @ReactMethod
    override fun setUserWithEncryptionAuth(
        organizationUserId: String,
        algorithm: String,
        secretId: String,
        initializationVector: String,
        promise: Promise
    ) {
        Didomi.getInstance().setUser(
            UserAuthWithEncryptionParams(
                organizationUserId,
                algorithm,
                secretId,
                initializationVector
            )
        )
        promise.resolve(0)
    }

    @ReactMethod
    override fun setUserWithEncryptionAuthAndSetupUI(
        organizationUserId: String,
        algorithm: String,
        secretId: String,
        initializationVector: String,
        promise: Promise
    ) {
        Didomi.getInstance().setUser(
            userAuthParams = UserAuthWithEncryptionParams(
                organizationUserId,
                algorithm,
                secretId,
                initializationVector
            ),
            activity = reactContext.currentActivity as? FragmentActivity
        )
        promise.resolve(0)
    }

    @ReactMethod
    override fun setUserWithEncryptionAuthWithExpiration(
        organizationUserId: String,
        algorithm: String,
        secretId: String,
        initializationVector: String,
        expiration: Double,
        promise: Promise
    ) {
        Didomi.getInstance().setUser(
            UserAuthWithEncryptionParams(
                organizationUserId,
                algorithm,
                secretId,
                initializationVector,
                expiration.toLong()
            )
        )
        promise.resolve(0)
    }

    @ReactMethod
    override fun setUserWithEncryptionAuthWithExpirationAndSetupUI(
        organizationUserId: String,
        algorithm: String,
        secretId: String,
        initializationVector: String,
        expiration: Double,
        promise: Promise
    ) {
        Didomi.getInstance().setUser(
            userAuthParams = UserAuthWithEncryptionParams(
                organizationUserId,
                algorithm,
                secretId,
                initializationVector,
                expiration.toLong()
            ),
            activity = reactContext.currentActivity as? FragmentActivity
        )
        promise.resolve(0)
    }

    @ReactMethod
    override fun setUserWithAuthParams(
        jsonUserAuthParams: String,
        jsonSynchronizedUsers: String?,
        promise: Promise
    ) {
        try {
            val userAuthParams = buildUserAuthParams(JSONObject(jsonUserAuthParams))

            val synchronizedUsers = jsonSynchronizedUsers?.let {
                JSONArray(it).run {
                    List(length()) { i -> buildUserAuthParams(getJSONObject(i)) }
                }
            } ?: emptyList()

            Didomi.getInstance().setUser(
                userAuthParams = userAuthParams,
                synchronizedUsers = synchronizedUsers,
            )

            promise.resolve(0)
        } catch (e: JSONException) {
            Log.e("setUserWithAuthParams", "Error while parsing user with auth params", e)
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun setUserWithAuthParamsAndSetupUI(
        jsonUserAuthParams: String,
        jsonSynchronizedUsers: String?,
        promise: Promise
    ) {
        try {
            val userAuthParams = buildUserAuthParams(JSONObject(jsonUserAuthParams))

            val synchronizedUsers = jsonSynchronizedUsers?.let {
                JSONArray(it).run {
                    List(length()) { i -> buildUserAuthParams(getJSONObject(i)) }
                }
            } ?: emptyList()

            Didomi.getInstance().setUser(
                userAuthParams = userAuthParams,
                synchronizedUsers = synchronizedUsers,
                activity = reactContext.currentActivity as? FragmentActivity,
            )

            promise.resolve(0)
        } catch (e: JSONException) {
            Log.e("setUserWithAuthParams", "Error while parsing user with auth params", e)
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun setUserWithParameters(
        jsonUserParameters: String,
        promise: Promise
    ) {
        try {
            val userParameters = buildDidomiUserParameters(JSONObject(jsonUserParameters))
            Didomi.getInstance().setUser(userParameters)
            promise.resolve(0)
        } catch (e: Exception) {
            Log.e("setUserWithParameters", "Error while parsing user with parameters", e)
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun setUserWithParametersAndSetupUI(
        jsonUserParameters: String,
        promise: Promise
    ) {
        try {
            val userParameters = buildDidomiUserParameters(JSONObject(jsonUserParameters), reactContext.currentActivity as? FragmentActivity)

            Didomi.getInstance().setUser(userParameters)
            promise.resolve(0)
        } catch (e: Exception) {
            Log.e("setUserWithParameters", "Error while parsing user with parameters", e)
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun showNotice(promise: Promise) {
        resolveOnUiThread(promise, "showNotice", "An error occurred while showing the notice") {
            Didomi.getInstance().showNotice(reactContext.currentActivity as? FragmentActivity)
        }
    }

    @ReactMethod
    override fun forceShowNotice(promise: Promise) {
        resolveOnUiThread(promise, "forceShowNotice", "An error occurred while force-showing the notice") {
            Didomi.getInstance().forceShowNotice(reactContext.currentActivity as? FragmentActivity)
        }
    }

    @ReactMethod
    override fun showPreferences(view: String?, promise: Promise) {
        resolveOnUiThread(promise, "showPreferences", "An error occurred while showing the notice") {
            view?.also {
                Didomi.getInstance().showPreferences(reactContext.currentActivity as? FragmentActivity, view)
            } ?: Didomi.getInstance().showPreferences(reactContext.currentActivity as? FragmentActivity)
        }
    }

    @ReactMethod
    override fun showWidget(widgetId: String?, layerName: String?, promise: Promise) {
        resolveOnUiThread(promise, "showWidget", "An error occurred while showing the widget") {
            Didomi.getInstance().showWidget(
                reactContext.currentActivity as? FragmentActivity,
                DidomiWidgetParameters(widgetId = widgetId, layerName = layerName)
            )
        }
    }

    @ReactMethod
    override fun hideWidget(promise: Promise) {
        resolveOnUiThread(promise, "hideWidget", "An error occurred while hiding the widget") {
            Didomi.getInstance().hideWidget()
        }
    }

    @ReactMethod
    override fun showConsentUI(promise: Promise) {
        resolveOnUiThread(promise, "showConsentUI", "An error occurred while showing the consent UI") {
            displayPendingConsentUI()
        }
    }

    @ReactMethod
    override fun reset(promise: Promise) {
        try {
            Didomi.getInstance().reset()
            promise.resolve(0)
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun setUserAgreeToAll(promise: Promise) {
        try {
            promise.resolve(Didomi.getInstance().setUserAgreeToAll())
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun setUserDisagreeToAll(promise: Promise) {
        try {
            promise.resolve(Didomi.getInstance().setUserDisagreeToAll())
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun setCurrentUserStatus(
        currentUserStatusAsString: String,
        promise: Promise
    ) {
        try {
            val currentUserStatus = EntitiesHelper.parseCurrentUserStatus(currentUserStatusAsString)
            promise.resolve(
                Didomi.getInstance().setCurrentUserStatus(currentUserStatus)
            )
        } catch (e: Exception) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun setUserStatus(
        purposesConsentStatus: Boolean,
        purposesLIStatus: Boolean,
        vendorsConsentStatus: Boolean,
        vendorsLIStatus: Boolean,
        promise: Promise
    ) {
        try {
            promise.resolve(
                Didomi.getInstance().setUserStatus(
                    purposesConsentStatus,
                    purposesLIStatus,
                    vendorsConsentStatus,
                    vendorsLIStatus
                )
            )
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun setUserConsentStatus(
        enabledPurposeIds: ReadableArray,
        disabledPurposeIds: ReadableArray,
        enabledVendorIds: ReadableArray,
        disabledVendorIds: ReadableArray,
        promise: Promise
    ) {
        try {
            @Suppress("DEPRECATION")
            promise.resolve(
                Didomi.getInstance().setUserStatus(
                    enabledPurposeIds.toSet(),
                    disabledPurposeIds.toSet(),
                    emptySet(),
                    emptySet(),
                    enabledVendorIds.toSet(),
                    disabledVendorIds.toSet(),
                    emptySet(),
                    emptySet()
                )
            )
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun setUserStatusSets(
        enabledConsentPurposeIds: ReadableArray,
        disabledConsentPurposeIds: ReadableArray,
        enabledLIPurposeIds: ReadableArray,
        disabledLIPurposeIds: ReadableArray,
        enabledConsentVendorIds: ReadableArray,
        disabledConsentVendorIds: ReadableArray,
        enabledLIVendorIds: ReadableArray,
        disabledLIVendorIds: ReadableArray,
        promise: Promise
    ) {
        try {
            promise.resolve(
                Didomi.getInstance().setUserStatus(
                    enabledConsentPurposeIds.toSet(),
                    disabledConsentPurposeIds.toSet(),
                    enabledLIPurposeIds.toSet(),
                    disabledLIPurposeIds.toSet(),
                    enabledConsentVendorIds.toSet(),
                    disabledConsentVendorIds.toSet(),
                    enabledLIVendorIds.toSet(),
                    disabledLIVendorIds.toSet()
                )
            )
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun shouldConsentBeCollected(promise: Promise) {
        try {
            @Suppress("DEPRECATION")
            promise.resolve(Didomi.getInstance().shouldConsentBeCollected())
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @ReactMethod
    override fun updateSelectedLanguage(languageCode: String, promise: Promise) {
        try {
            Didomi.getInstance().updateSelectedLanguage(languageCode)
            promise.resolve(0)
        } catch (e: DidomiNotReadyException) {
            promise.reject(e)
        }
    }

    @Suppress("UNUSED_PARAMETER")
    @ReactMethod
    override fun addListener(eventName: String) {
        // Keep: Required for RN built in Event Emitter Calls.
    }

    @Suppress("UNUSED_PARAMETER")
    @ReactMethod
    override fun removeListeners(count: Double) {
        // Keep: Required for RN built in Event Emitter Calls.
    }

    @ReactMethod
    override fun listenToVendorStatus(vendorId: String, promise: Promise) {
        if (!vendorStatusListeners.contains(vendorId)) {
            Didomi.getInstance().addVendorStatusListener(vendorId) { vendorStatus ->
                val statusAsMap = Arguments.makeNativeMap(EntitiesHelper.toMap(vendorStatus))
                prepareEvent("${EventTypes.VENDOR_STATUS_CHANGE_PREFIX.event}$vendorId", statusAsMap)
            }
            vendorStatusListeners.add(vendorId)
        }
        promise.resolve(0)
    }

    @ReactMethod
    override fun stopListeningToVendorStatus(vendorId: String, promise: Promise) {
        if (vendorStatusListeners.contains(vendorId)) {
            Didomi.getInstance().removeVendorStatusListener(vendorId)
            vendorStatusListeners.remove(vendorId)
        }
        promise.resolve(0)
    }

    @ReactMethod
    override fun commitCurrentUserStatusTransaction(
        enabledPurposes: ReadableArray,
        disabledPurposes: ReadableArray,
        enabledVendors: ReadableArray,
        disabledVendors: ReadableArray,
        promise: Promise
    ) {
        val transaction = Didomi.getInstance().openCurrentUserStatusTransaction()
        transaction.enablePurposes(*readableArrayToStringArray(enabledPurposes))
        transaction.disablePurposes(*readableArrayToStringArray(disabledPurposes))
        transaction.enableVendors(*readableArrayToStringArray(enabledVendors))
        transaction.disableVendors(*readableArrayToStringArray(disabledVendors))
        promise.resolve(transaction.commit())
    }

    @ReactMethod
    override fun syncAcknowledged(callbackIndex: Double, promise: Promise) {
        val index = callbackIndex.toInt()
        val result = syncAcknowledgedCallbacks[index]?.let { it() }
        syncAcknowledgedCallbacks.remove(index)
        if (result != null) {
            promise.resolve(result)
        } else {
            promise.reject(java.lang.IllegalStateException("SyncAcknowledged: Native callback not found. The method can be called only once."))
        }
    }

    @ReactMethod
    override fun removeSyncAcknowledgedCallback(callbackIndex: Double, promise: Promise) {
        syncAcknowledgedCallbacks.remove(callbackIndex.toInt())
        promise.resolve(0)
    }

    private fun prepareEvent(eventName: String, params: Any?) {
        Log.d("prepareEvent", "Sending $eventName")
        reactContext.emitDeviceEvent(eventName, params)
    }

    private fun prepareSyncReadyEvent(event: SyncReadyEvent) {
        val eventName = EventTypes.SYNC_READY.event
        val callbackIndex = syncAcknowledgedCallbackIndex++
        syncAcknowledgedCallbacks[callbackIndex] = event.syncAcknowledged
        val params = WritableNativeMap().apply {
            putString("organizationUserId", event.organizationUserId)
            putBoolean("statusApplied", event.statusApplied)
            putInt("syncAcknowledgedIndex", callbackIndex)
        }
        prepareEvent(eventName, params)
    }

    private fun prepareIntegrationErrorEvent(event: IntegrationErrorEvent) {
        val eventName = EventTypes.INTEGRATION_ERROR_EVENT.event
        val params = WritableNativeMap().apply {
            putString("integrationName", event.integrationName)
            putString("reason", event.reason)
        }
        prepareEvent(eventName, params)
    }

    private fun prepareShowWidgetEvent(event: ShowWidgetEvent) {
        val eventName = EventTypes.SHOW_WIDGET.event
        val params = WritableNativeMap().apply {
            putString("widgetId", event.widgetId)
            putString("layerName", event.layerName)
        }
        prepareEvent(eventName, params)
    }

    private fun prepareWidgetSwitchLayerEvent(event: WidgetSwitchLayerEvent) {
        val eventName = EventTypes.WIDGET_SWITCH_LAYER.event
        val params = WritableNativeMap().apply {
            putString("widgetId", event.widgetId)
            putString("layerName", event.layerName)
            putString("targetLayerName", event.targetLayerName)
        }
        prepareEvent(eventName, params)
    }

    private fun prepareWidgetErrorEvent(event: WidgetErrorEvent) {
        val eventName = EventTypes.WIDGET_ERROR.event
        val params = WritableNativeMap().apply {
            putString("widgetId", event.widgetId)
            putString("reason", event.reason)
        }
        prepareEvent(eventName, params)
    }

    private fun prepareWidgetCustomActionEvent(event: WidgetCustomActionEvent) {
        val eventName = EventTypes.WIDGET_CUSTOM_ACTION.event
        val params = WritableNativeMap().apply {
            putString("widgetId", event.widgetId)
            putString("layerName", event.layerName)
            putString("customActionId", event.customActionId)
        }
        prepareEvent(eventName, params)
    }

    /** Run [block] right away on the UI thread, or post it there from another thread */
    private fun runOnUiThreadNow(block: () -> Unit) {
        if (UiThreadUtil.isOnUiThread()) block() else runOnUiThread(block)
    }

    private fun onConsentUIReady(event: ConsentUIReadyEvent) = runOnUiThreadNow {
        pendingConsentView = event.uiEvent.view
        // A consent UI displayed by the bridge is still visible: display the new one right away
        if (displayedConsentView != null) {
            displayPendingConsentUI()
        }
        prepareEvent(EventTypes.CONSENT_UI_READY.event, null)
    }

    private fun onConsentUIFinished(event: ConsentUIFinishedEvent) = runOnUiThreadNow {
        val view = event.uiEvent.view
        // The bridge owns the view (the JS app cannot access it): remove it and release it
        view?.let {
            removeConsentView(it)
            if (!callConsentViewMethod(it, "cleanup")) {
                (it as? WebView)?.destroy()
            }
        }
        if (pendingConsentView === view) {
            pendingConsentView = null
        }
        prepareEvent(EventTypes.CONSENT_UI_FINISHED.event, null)
    }

    /**
     * Add the pending consent UI full screen to the current activity, and intercept Back while it is displayed.
     * Must be called on the main thread.
     */
    private fun displayPendingConsentUI() {
        val view = pendingConsentView
        if (view == null) {
            Log.w("showConsentUI", "No consent UI to display: wait for the ${EventTypes.CONSENT_UI_READY.event} event")
            return
        }
        val activity = reactContext.currentActivity
        if (activity == null) {
            Log.w("showConsentUI", "No activity to display the consent UI")
            return
        }
        val content = activity.findViewById<ViewGroup>(android.R.id.content)
        if (view.parent === content) return

        displayedConsentView?.takeIf { it !== view }?.let { removeConsentView(it) }
        (view.parent as? ViewGroup)?.removeView(view)
        content.addView(view, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        displayedConsentView = view

        consentUIBackCallback?.remove()
        consentUIBackCallback = (activity as? ComponentActivity)?.let {
            val callback = object : OnBackPressedCallback(true) {
                // The consent notice cannot be dismissed with Back (as in automatic mode): always consume it
                override fun handleOnBackPressed() {
                    callConsentViewMethod(view, "handleBackNavigation")
                }
            }
            it.onBackPressedDispatcher.addCallback(callback)
            callback
        }
    }

    /**
     * Call a public method of `io.didomi.sdk.webview.DidomiConsentWebView` (`cleanup` or `handleBackNavigation`) by reflection:
     * the class is obfuscated in Android SDK 2.56.0 (not kept), so it cannot be referenced by name.
     * When the method is not available, the WebView is destroyed instead of cleaned up, and Back is only consumed.
     * @return true if the method was called
     */
    // TODO: Once the Android SDK keeps DidomiConsentWebView (CMP-7452), reference it directly: cast the view and call
    // cleanup() / handleBackNavigation() instead of calling them by name, and remove the fallbacks.
    private fun callConsentViewMethod(view: View, methodName: String): Boolean {
        return try {
            view.javaClass.getMethod(methodName).invoke(view)
            true
        } catch (e: NoSuchMethodException) {
            Log.w("showConsentUI", "$methodName is not available on the consent view")
            false
        } catch (e: Exception) {
            Log.e("showConsentUI", "Error while calling $methodName on the consent view", e)
            false
        }
    }

    /**
     * Remove a consent UI from its parent and stop intercepting Back if it was displayed by [showConsentUI].
     * Must be called on the main thread.
     */
    private fun removeConsentView(view: View) {
        (view.parent as? ViewGroup)?.removeView(view)
        if (displayedConsentView === view) {
            displayedConsentView = null
            consentUIBackCallback?.remove()
            consentUIBackCallback = null
        }
    }

    /**
     * Run [block] on the UI thread, then resolve the [promise] (or reject it if [block] throws).
     * The block runs later on the UI thread, so its exceptions (e.g. DidomiNotReadyException) must be
     * caught there: an uncaught exception on the UI thread would crash the app.
     */
    private fun resolveOnUiThread(promise: Promise, tag: String, errorMessage: String, block: () -> Unit) {
        runOnUiThread {
            try {
                block()
                promise.resolve(0)
            } catch (e: Exception) {
                Log.e(tag, errorMessage, e)
                promise.reject(e)
            }
        }
    }

    // Required to transform from array to variadic.
    private fun readableArrayToStringArray(readableArray: ReadableArray) = readableArray.toSet().toTypedArray()

    private fun buildDidomiInitializeParameters(jsonParameters: String): DidomiInitializeParameters {
        val jsonObject = JSONObject(jsonParameters)
        
        return DidomiInitializeParameters(
            apiKey = jsonObject.getString("apiKey"),
            localConfigurationPath = jsonObject.opt("localConfigurationPath")?.toString(),
            remoteConfigurationUrl = jsonObject.opt("remoteConfigurationUrl")?.toString(),
            providerId = jsonObject.opt("providerId")?.toString(),
            disableDidomiRemoteConfig = (jsonObject.opt("disableDidomiRemoteConfig") as? Boolean) ?: false,
            languageCode = jsonObject.opt("languageCode")?.toString(),
            noticeId = jsonObject.opt("noticeId")?.toString(),
            tvNoticeId = jsonObject.opt("androidTvNoticeId")?.toString(),
            androidTvEnabled = (jsonObject.opt("androidTvEnabled") as? Boolean) ?: false,
            countryCode = jsonObject.opt("countryCode")?.toString(),
            regionCode = jsonObject.opt("regionCode")?.toString(),
            isUnderage = (jsonObject.opt("isUnderage") as? Boolean) ?: false,
            sdkPath = jsonObject.opt("sdkPath")?.toString(),
            apiPath = jsonObject.opt("apiPath")?.toString(),
            handleConsentUIAutomatically = (jsonObject.opt("handleConsentUIAutomatically") as? Boolean) ?: true
        )
    }

    private fun buildDidomiUserParameters(
        jsonParameters: JSONObject,
        activity: FragmentActivity? = null
    ): DidomiUserParameters {
        val userAuth = if (!jsonParameters.isNull("userAuth")) {
            buildUserAuthParams(jsonParameters.getJSONObject("userAuth"))
        } else null
        
        val dcsUserAuth = if (jsonParameters.has("dcsUserAuth")) {
            buildUserAuthParams(jsonParameters.getJSONObject("dcsUserAuth"))
        } else null

        val isUnderage = jsonParameters.opt("isUnderage") as? Boolean
        val userContext = jsonParameters.optJSONObject("userContext")?.let { EntitiesHelper.parseUserContext(it) }

        if (jsonParameters.has("synchronizedUsers")) {
            val synchronizedUsers = buildUserAuthParamsArray(jsonParameters.getJSONArray("synchronizedUsers"))
            return DidomiMultiUserParameters(
                userAuth = userAuth as UserAuth?,
                dcsUserAuth = dcsUserAuth,
                synchronizedUsers = synchronizedUsers,
                activity = activity,
                isUnderage = isUnderage,
                userContext = userContext
            )
        } else {
            return DidomiUserParameters(
                userAuth = userAuth as UserAuth?,
                dcsUserAuth = dcsUserAuth,
                activity = activity,
                isUnderage = isUnderage,
                userContext = userContext
            )
        }
    }

    private fun buildUserAuthParams(jsonParameters: JSONObject): UserAuthParams {

        val id = jsonParameters.getString("id")
        val algorithm = jsonParameters.getString("algorithm")
        val secretId = jsonParameters.getString("secretId")

        return if (jsonParameters.has("initializationVector")) {
            val expiration = if (jsonParameters.has("expiration")) jsonParameters.getLong("expiration") else null
            val initializationVector = jsonParameters.getString("initializationVector")
            UserAuthWithEncryptionParams(
                id = id,
                algorithm = algorithm,
                secretId = secretId,
                initializationVector = initializationVector,
                expiration = expiration
            )
        } else {
            val expiration = if (jsonParameters.has("expiration")) jsonParameters.getLong("expiration") else null
            val digest = jsonParameters.getString("digest")
            val salt = if (jsonParameters.has("salt")) jsonParameters.getString("salt") else null
            UserAuthWithHashParams(
                id = id,
                algorithm = algorithm,
                secretId = secretId,
                digest = digest,
                salt = salt,
                expiration = expiration
            )
        }
    }

    private fun buildUserAuthParamsArray(jsonArray: JSONArray): Array<UserAuthParams> {
        return Array(jsonArray.length()) { i -> buildUserAuthParams(jsonArray.getJSONObject(i)) }
    }
}
