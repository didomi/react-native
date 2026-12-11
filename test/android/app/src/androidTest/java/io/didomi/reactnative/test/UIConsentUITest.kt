package io.didomi.reactnative.test

import android.webkit.WebView
import androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.filters.LargeTest
import androidx.test.internal.runner.junit4.AndroidJUnit4ClassRunner
import io.didomi.reactnative.test.EspressoViewFinder.waitForDisplayed
import org.hamcrest.Matchers.containsString
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4ClassRunner::class)
@LargeTest
class UIConsentUITest : BaseUITest() {

    @get:Rule
    var activityRule: ActivityScenarioRule<MainActivity> = ActivityScenarioRule(MainActivity::class.java)

    // The activity is relaunched for each test, which initializes the SDK in automatic mode with the default notice again
    @Before
    fun init() {
        waitForSdkToBeReady()
        testMethodCall("Initialize manual consent UI")
        waitForSdkToBeReady()
    }

    private fun testMethodCall(method: String) {
        tapButton(method)
        waitForDisplayed(withText("$method-OK"))
    }

    @Test
    fun test_ShowConsentUI() {
        // The test app displays the consent UI when it is ready, then hides it 5 seconds later
        tapButton("showConsentUI")

        waitForDisplayed(withText(containsString("> on_consent_ui_ready")))
        // The consent WebView is added on top of the app by the bridge
        waitForDisplayed(isAssignableFrom(WebView::class.java))
        waitForDisplayed(withText(containsString("> on_consent_ui_finished")))
    }
}
