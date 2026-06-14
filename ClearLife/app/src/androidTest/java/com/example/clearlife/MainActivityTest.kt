package com.example.clearlife

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    private val device =
        UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    private val targetContext = InstrumentationRegistry.getInstrumentation().targetContext
    private val targetPackage = targetContext.packageName

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }

        context.startActivity(intent)

        device.waitForIdle()
    }

    @After
    fun tearDown() {
        device.pressHome()
    }


    @Test
    fun cliccandoOspite_disabilitaBottoni() {

        val guestSelector = By.res(targetPackage, "btnGuest")

        val guest = device.wait(
            Until.findObject(guestSelector),
            5_000
        )

        requireNotNull(guest) { "Guest button non trovato" }

        guest.click()

        val account = device.wait(
            Until.findObject(By.res(targetPackage, "btnAccount")),
            5_000
        )

        requireNotNull(account) { "Account button non trovato" }

        assert(!account.isEnabled)
    }

    @Test
    fun elementiPrincipaliSonoVisibili() {

        val accountSelector = By.res(targetPackage, "btnAccount")
        val guestSelector = By.res(targetPackage, "btnGuest")

        require(device.wait(Until.hasObject(accountSelector), 10_000)) {
            "Account button non visibile"
        }

        require(device.wait(Until.hasObject(guestSelector), 10_000)) {
            "Guest button non visibile"
        }

        val account = device.findObject(accountSelector)
        val guest = device.findObject(guestSelector)

        val title = device.wait(
            Until.findObject(By.textContains("Sezioni")),
            5_000
        )

        requireNotNull(title) { "Titolo 'Sezioni' non trovato" }

        assert(account.isEnabled)
        assert(guest.isEnabled)
    }
}