package com.brain30.app.presentation

import com.brain30.app.TestEnvironment
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ProfileFlowTest {

    private val env = TestEnvironment()

    @AfterTest
    fun tearDown() = env.close()

    @Test
    fun onboardingRequiresNameThenOpensHome() {
        val root = env.observe(env.root().state)
        val onboarding = env.onboarding()
        assertEquals(RootScreen.ONBOARDING, root.value)

        onboarding.submit("   ")
        assertTrue(onboarding.state.value.showNameError)
        assertEquals(RootScreen.ONBOARDING, root.value)

        onboarding.onNameEdited()
        assertFalse(onboarding.state.value.showNameError)

        onboarding.submit(" Ada ")
        assertEquals(RootScreen.HOME, root.value)
        assertEquals("Ada", env.dashboardState().playerName)
    }

    @Test
    fun profileCannotBeSavedWithoutName() {
        env.onboarding().submit("Ada")
        val viewModel = env.profile()
        val state = env.observe(viewModel.state)

        viewModel.save("  ", "Yeni slogan")
        assertEquals(ProfileFormStatus.NAME_MISSING, state.value.formStatus)
        assertEquals("Ada", state.value.playerName)

        viewModel.save("Can", "Yeni slogan")
        assertEquals(ProfileFormStatus.SAVED, state.value.formStatus)
        assertEquals("Can", state.value.playerName)
        assertEquals("Yeni slogan", state.value.slogan)
    }
}
