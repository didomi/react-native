// TODO
export enum DidomiEventType {
    // Consent
    CONSENT_CHANGED = "on_consent_changed",
    // SDK lifecycle events
    ERROR = "on_error",
    READY = "on_ready",
    // Notice
    HIDE_NOTICE = "on_hide_notice",
    SHOW_NOTICE = "on_show_notice",
    NOTICE_CLICK_AGREE = "on_notice_click_agree",
    NOTICE_CLICK_DISAGREE = "on_notice_click_disagree",
    NOTICE_CLICK_VIEW_VENDORS = "on_notice_click_view_vendors",
    /** 
     * @deprecated SPI purposes are now displayed in preferences screen, use {@link #NOTICE_CLICK_MORE_INFO} instead.
     */
    NOTICE_CLICK_VIEW_SPI_PURPOSES = "on_notice_click_view_spi_purposes",
    NOTICE_CLICK_MORE_INFO = "on_notice_click_more_info",
    NOTICE_CLICK_PRIVACY_POLICY = "on_notice_click_privacy_policy",
    // Preferences
    HIDE_PREFERENCES = "on_hide_preferences",
    SHOW_PREFERENCES = "on_show_preferences",
    // Preferences - Views
    PREFERENCES_CLICK_VIEW_PURPOSES = "on_preferences_click_view_purposes",
    PREFERENCES_CLICK_VIEW_VENDORS = "on_preferences_click_view_vendors",
    /**
     *  @deprecated SPI purposes are now displayed in preferences screen.
     */
    PREFERENCES_CLICK_VIEW_SPI_PURPOSES = "on_preferences_click_view_spi_purposes",
    // Preferences - Purpose
    PREFERENCES_CLICK_AGREE_TO_ALL = "on_preferences_click_agree_to_all",
    PREFERENCES_CLICK_DISAGREE_TO_ALL = "on_preferences_click_disagree_to_all",
    PREFERENCES_CLICK_AGREE_TO_ALL_PURPOSES = "on_preferences_click_agree_to_all_purposes",
    PREFERENCES_CLICK_DISAGREE_TO_ALL_PURPOSES = "on_preferences_click_disagree_to_all_purposes",
    PREFERENCES_CLICK_RESET_ALL_PURPOSES = "on_preferences_click_reset_all_purposes",
    PREFERENCES_CLICK_PURPOSE_AGREE = "on_preferences_click_purpose_agree",
    PREFERENCES_CLICK_PURPOSE_DISAGREE = "on_preferences_click_purpose_disagree",
    PREFERENCES_CLICK_CATEGORY_AGREE = "on_preferences_click_category_agree",
    PREFERENCES_CLICK_CATEGORY_DISAGREE = "on_preferences_click_category_disagree",
    PREFERENCES_CLICK_SAVE_CHOICES = "on_preferences_click_save_choices",
    // Preferences - Vendor
    PREFERENCES_CLICK_AGREE_TO_ALL_VENDORS = "on_preferences_click_agree_to_all_vendors",
    PREFERENCES_CLICK_DISAGREE_TO_ALL_VENDORS = "on_preferences_click_disagree_to_all_vendors",
    PREFERENCES_CLICK_VENDOR_AGREE = "on_preferences_click_vendor_agree",
    PREFERENCES_CLICK_VENDOR_DISAGREE = "on_preferences_click_vendor_disagree",
    PREFERENCES_CLICK_VENDOR_SAVE_CHOICES = "on_preferences_click_vendor_save_choices",
    // Preferences - Sensitive Personal Information (deprecated)
    /** 
     * @deprecated SPI purposes are now treated as other purposes, use {@link #PREFERENCES_CLICK_PURPOSE_AGREE} instead.
     */
    PREFERENCES_CLICK_SPI_PURPOSE_AGREE = "on_preferences_click_spi_purpose_agree",
    /**
     * @deprecated SPI purposes are now treated as other purposes, use {@link #PREFERENCES_CLICK_PURPOSE_DISAGREE} instead.
     */
    PREFERENCES_CLICK_SPI_PURPOSE_DISAGREE = "on_preferences_click_spi_purpose_disagree",
    /** 
     * @deprecated SPI purposes are now treated as other purposes, use {@link #PREFERENCES_CLICK_CATEGORY_AGREE} instead.
     */
    PREFERENCES_CLICK_SPI_CATEGORY_AGREE = "on_preferences_click_spi_category_agree",
    /** 
     * @deprecated SPI purposes are now treated as other purposes, use {@link #PREFERENCES_CLICK_CATEGORY_DISAGREE} instead.
     */
    PREFERENCES_CLICK_SPI_CATEGORY_DISAGREE = "on_preferences_click_spi_category_disagree",
    /** 
     * @deprecated SPI purposes are now displayed in preferences screen, use {@link #PREFERENCES_CLICK_SAVE_CHOICES} instead.
     */
    PREFERENCES_CLICK_SPI_PURPOSE_SAVE_CHOICES = "on_preferences_click_spi_purpose_save_choices",
    // Sync
    SYNC_READY = "on_sync_ready",
    SYNC_ERROR = "on_sync_error",
    /** 
     * @deprecated use {@link #SYNC_READY} instead.
     */
    SYNC_DONE = "on_sync_done",
    // Language
    LANGUAGE_UPDATED = "on_language_updated",
    LANGUAGE_UPDATE_FAILED = "on_language_update_failed",
    // Integrations
    INTEGRATION_ERROR = "on_integration_error",
    // Widgets
    SHOW_WIDGET = "on_show_widget",
    HIDE_WIDGET = "on_hide_widget",
    WIDGET_SWITCH_LAYER = "on_widget_switch_layer",
    WIDGET_CUSTOM_ACTION = "on_widget_custom_action",
    WIDGET_ERROR = "on_widget_error",
    // Manual consent UI (only triggered when `handleConsentUIAutomatically` is `false`)
    /**
     * The consent UI is ready to be displayed: call {@link Didomi.showConsentUI} to display it.
     * Only triggered when `handleConsentUIAutomatically` is `false` in {@link DidomiInitializeParameters}.
     */
    CONSENT_UI_READY = "on_consent_ui_ready",
    /**
     * The consent UI was dismissed: the bridge already removed the UI it displayed with {@link Didomi.showConsentUI}.
     * Only triggered when `handleConsentUIAutomatically` is `false` in {@link DidomiInitializeParameters}.
     */
    CONSENT_UI_FINISHED = "on_consent_ui_finished",
}

export interface Vendor {
  id: string;
  name: string;
  namespaces: VendorNamespaces;
  policyUrl: string;
  purposeIds: string[];
  flexibleIds: string[];
  legIntPurposeIds: string[];
  flexiblePurposeIds: string[];
  specialFeatureIds: string[];
  specialPurposeIds: string[];
  urls: VendorUrls[];
}

export interface VendorNamespaces {
  iab2: string;
}

export interface VendorUrls {
  privacy: string;
  legIntClaim: string;
  langId: string;
}

export interface VendorDataRetention {
  stdRetention: number;
  purposes: StringMap<number>;
  specialPurposes: StringMap<number>;
}

export interface Purpose {
  id: string;
  name: string;
  description: string;
}

export interface StringMap<T> {
  [index: string]: T;
}

/**
 * @deprecated Use StringMap instead to avoid shadowing the native Map type
 */
export type Map<T> = StringMap<T>;

export interface UserStatus {
  purposes: UserStatusPurposes;
  vendors: UserStatusVendors;
  user_id: string;
  created: string;
  updated: string;
  consent_string: string;
  addtl_consent: string;
  /**
   * @deprecated Never populated, use `addtl_consent` instead.
   */
  additional_consent?: string;
  didomi_dcs: string;
  regulation: string;
}

export interface UserStatusPurposes {
  global: UserStatusIds;
  consent: UserStatusIds;
  legitimate_interest: UserStatusIds;
  essential: string[];
}

export interface UserStatusVendors {
  global: UserStatusIds;
  global_consent: UserStatusIds;
  global_li: UserStatusIds;
  /**
   * @deprecated Never populated, use `global_li` instead.
   */
  global_legitimate_interest?: UserStatusIds;
  consent: UserStatusIds;
  legitimate_interest: UserStatusIds;
}

export interface UserStatusIds {
  disabled: string[];
  enabled: string[];
}

export interface CurrentUserStatus {
  purposes: StringMap<PurposeStatus>;
  vendors: StringMap<VendorStatus>;
  user_id: string;
  created: string;
  updated: string;
  consent_string: string;
  addtl_consent: string;
  didomi_dcs: string;
  gpp_string: string;
  /**
   * Current regulation ("custom" if a regulation configuration is provided, see {@link regulation_configuration}).
   *
   * **Beta**: "custom" is in beta and may change in future releases.
   */
  regulation: string;
  /**
   * Regulation configuration applicable for the user (if a regulation configuration is provided).
   *
   * **Beta**: this API is in beta and may change in future releases.
   */
  regulation_configuration?: RegulationConfiguration | null;
  /**
   * Privacy Widget that collected the current consent, or null if not available.
   *
   * **Beta**: this API is in beta and may change in future releases.
   */
  widget?: SourceWidget | null;
}

/**
 * Privacy Widget that collected the current consent.
 *
 * **Beta**: this API is in beta and may change in future releases.
 */
export interface SourceWidget {
  /** The widget type, if defined in the widget catalog */
  type: string | null;
  /** The widget id */
  id: string;
  /** The widget version id, if defined in the widget catalog */
  version_id: string | null;
}

/**
 * Regulation configuration defined in the console, applicable when the regulation is "custom" (identity and version).
 *
 * **Beta**: this API is in beta and may change in future releases.
 */
export interface RegulationConfiguration {
  /** The regulation configuration id (`regulation.config.id`) */
  id: string;
  /** The regulation configuration version id (`regulation.config.versionId`) */
  versionId: string | null;
  /** The regulation configuration numerical id (`regulation.config.numericalId`) */
  numericalId: number | null;
  /** The regulation name from the configuration (`regulation.name`), for example `gdpr` */
  regulationName: string;
  /** Key under which the consent token is saved (`regulation.cookies.didomiTokenStorageName`) */
  tokenStorageName: string;
  /** Whether the regulation configuration belongs to the `mixed` group (`regulation.group`) */
  mixed: boolean;
}

export interface PurposeStatus {
  id: string;
  enabled: boolean;
}

export interface VendorStatus {
  id: string;
  enabled: boolean;
}

export interface SyncReadyEvent {
  organizationUserId: string;
  statusApplied: boolean;
  syncAcknowledged: () => Promise<boolean>;
}

export interface WidgetErrorEvent {
  widgetId: string | null;
  reason: string;
}

export interface IntegrationErrorEvent {
  integrationName: string;
  reason: string;
}

/**
 * A widget layer was displayed.
 * Emitted with the {@link DidomiEventType#SHOW_WIDGET} event type when the widget is displayed, and again
 * each time the user navigates to another layer of the same widget (e.g. from `notice` to `purposes` and back),
 * with no {@link DidomiEventType#HIDE_WIDGET} in between. The widget is closed only when
 * {@link DidomiEventType#HIDE_WIDGET} is emitted.
 * @interface
 */
export interface ShowWidgetEvent {
  /**
   * Identifier of the widget that was displayed, as resolved by the Rules Engine.
   * @property
   */
  widgetId?: string;
  /**
   * Name of the layer that was displayed.
   * @property
   */
  layerName?: string;
}

/**
 * The user navigated to another layer of a widget (e.g. with a "Learn more" or "View vendors" button).
 * Emitted with the {@link DidomiEventType#WIDGET_SWITCH_LAYER} event type. It is not emitted when the widget
 * is closed, when the backdrop is clicked, or when the user agrees or disagrees.
 * @interface
 */
export interface WidgetSwitchLayerEvent {
  /**
   * Identifier of the widget, as resolved by the Rules Engine.
   * @property
   */
  widgetId?: string;
  /**
   * Name of the layer the user navigated from.
   * @property
   */
  layerName?: string;
  /**
   * Name of the layer the user navigated to.
   * @property
   */
  targetLayerName?: string;
}

/**
 * The user clicked a custom action button in a widget.
 * Emitted with the {@link DidomiEventType#WIDGET_CUSTOM_ACTION} event type. It does not change the widget visibility
 * or the user consent.
 * @interface
 */
export interface WidgetCustomActionEvent {
  /**
   * Identifier of the widget, as resolved by the Rules Engine.
   * @property
   */
  widgetId: string;
  /**
   * Name of the layer where the custom action button was clicked.
   * @property
   */
  layerName: string;
  /**
   * Client-defined action identifier, passed through unchanged.
   * @property
   */
  customActionId: string;
}

/**
 * Parameters used to display a widget.
 * @interface
 */
export interface DidomiWidgetParameters {
  /**
   * Identifier of the widget to display. If not provided, the widget is selected by the Rules Engine.
   * @property
   */
  widgetId?: string;
  /**
   * Name of the layer at which the widget should be displayed (e.g. `notice`, `purposes` or `vendors`). If not provided, the default layer is used.
   * @property
   */
  layerName?: string;
}

export interface UserAuth {
  id: string;
}

export interface UserAuthParams extends UserAuth {
  algorithm: string;
  secretId: string;
  expiration?: number;
}

export interface UserAuthWithEncryptionParams extends UserAuthParams {
  initializationVector: string;
}

export interface UserAuthWithHashParams extends UserAuthParams {
  digest: string;
  salt?: string;
}

/**
 * Initialization parameters for Didomi SDK
 * @interface
 */
export interface DidomiInitializeParameters {
  /**
   * Public API key of the organization from the Didomi Console.
   * @property
   */
  apiKey: string;
  /**
   * Path to your local config file. Defaults to didomi_config.json if nil.
   * @property
   */
  localConfigurationPath?: string;
  /**
   * URL to a remote configuration file to load during initialization. This parameter is not used yet. Set it to nil for now.
   * @property
   */
  remoteConfigurationUrl?: string;
  /**
   * The provider ID (if any).
   * @property
   */
  providerId?: string;
  /** 
   * Whether to disable loading the remove configuration from the Didomi config. Keep this to `false` for loading configuration from the Didomi Console.
   * @property
   * @deprecated In the future, it will be mandatory to create your notice from the console (see https://developers.didomi.io/cmp/mobile-sdk/android/setup#from-the-console-recommended for more information).
   */
  disableDidomiRemoteConfig?: boolean;
  /** 
   * Language in which the consent UI should be displayed. By default, the consent UI is displayed in the language configured in the device settings.
   * This property allows you to override the default setting and specify a language to display the UI in. String containing the language code e.g.: "es", "fr", etc.
   * @property
   */
  languageCode?: string;
  /**
   * ID of the notice configuration to load from the Didomi Console.
   * @property
   */
  noticeId?: string;
  /**
   * ID of the notice to display on Android TV
   * @property
   */
  androidTvNoticeId?: string;
  /**
   * Enable/disable Android TV specific features
   * @property
   */
  androidTvEnabled?: boolean;
  /** 
   * Override user country code when determining the privacy regulation to apply.
   * Keep `undefined` to let the Didomi SDK determine the user country.
   * @property
   */
  countryCode?: string;
  /** 
   * Override user region code when determining the privacy regulation to apply.
   * Keep `undefined` to let the Didomi SDK determine the user region.
   * Ignored if `countryCode` is not set.
   * @property
   */
  regionCode?: string;
  /**
   * If set to `true`, the SDK will only display the underage notice (`false` by default).
   * @property
   */
  isUnderage?: boolean;
  /**
   * Base URL used to load all static files (didomi_config.json, GVL, IAB vendor list).
   * Defaults to the Didomi SDK CDN if not set. Must use HTTPS.
   * @property
   */
  sdkPath?: string;
  /**
   * Base URL used for all API requests (Consents API, cross-device sync, API Events).
   * Defaults to the Didomi API if not set. Must use HTTPS.
   * @property
   */
  apiPath?: string;
  /**
   * If set to `false`, the SDK does not display the consent UI (notice, preferences) by itself (`true` by default).
   * Instead, {@link DidomiEventType.CONSENT_UI_READY} is triggered when the consent UI is ready: call
   * {@link Didomi.showConsentUI} to display it, for instance once the app is ready to show it.
   * {@link DidomiEventType.CONSENT_UI_FINISHED} is triggered when the consent UI is dismissed: the UI displayed
   * by {@link Didomi.showConsentUI} is then removed automatically.
   * To dismiss the consent UI from the app, call {@link Didomi.hideNotice} / {@link Didomi.hidePreferences}.
   *
   * - Android: manual mode requires the Web SDK UI (`notice.enableWebView` in the configuration). Otherwise the SDK
   *   displays its native UI automatically, the consent UI events are not triggered, and an error event is triggered
   *   at initialization. The UI events are triggered once per UI session (the notice and the preferences share the same view).
   * - iOS: works with both the native and the Web SDK UI. A {@link DidomiEventType.CONSENT_UI_READY} event is
   *   triggered for each screen the SDK would present (e.g. the preferences over the notice): while a consent UI
   *   displayed with {@link Didomi.showConsentUI} is visible, the next one is displayed right away.
   *   `sdkPath` and `apiPath` cannot be combined with the manual mode on iOS: they are ignored (with a warning)
   *   when this parameter is `false`.
   * @property
   */
  handleConsentUIAutomatically?: boolean;
}

/**
 * User context forwarded to the native SDK.
 * @interface
 */
export interface DidomiUserContext {
  attributes?: Record<string, string>;
  variables?: Record<string, string>;
  /**
   * Age used by rules. Undefined preserves the previous value when setting the user.
   * @property
   */
  age?: number;
  /**
   * Login status used by rules. Undefined preserves the previous value or falls back to authentication.
   * @property
   */
  isLoggedIn?: boolean;
}

/**
 * Object that contains the parameters for the setUser method.
 * @interface
 */
export interface DidomiUserParameters {
  /**
   * @property
   */
  userId?: string;
  /**
   * Main user authentication
   * - [UserAuthWithEncryptionParams] (encryption)
   * - [UserAuthWithHashParams] (hash)
   * - [UserAuthWithoutParams] (ID only)
   * @property
   */
  userAuth?: UserAuth;
  /**
   * User authentication for Didomi Consent String
   * - [UserAuthWithEncryptionParams] (encryption)
   * - [UserAuthWithHashParams] (hash)
   * @property
   */
  dcsUserAuth?: UserAuthParams;
  /**
   * If the user is underage (undefined will keep the previous setting)
   * @property
   */
  isUnderage?: boolean;
  /**
   * Additional user context.
   * @property
   */
  userContext?: DidomiUserContext;
}

/**
 * Object that contains the parameters for the setUser method including synchronized users.
 * @interface
 */ 
export interface DidomiMultiUserParameters extends DidomiUserParameters {
  /**
   * Synchronized user list
   * - [UserAuthWithEncryptionParams] (encryption)
   * - [UserAuthWithHashParams] (hash)
   * @property
   */
  synchronizedUsers?: UserAuthParams[];
}
