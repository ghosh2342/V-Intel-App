package com.example

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.VehicleRepository
import com.example.ui.MainAppScreen
import com.example.ui.SearchViewModel
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class AppRuntimeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var db: AppDatabase
    private lateinit var viewModel: SearchViewModel

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repository = VehicleRepository(db.vehicleDao())
        viewModel = SearchViewModel(repository)
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun testAppLaunchAndComposition() {
        composeTestRule.setContent {
            MyApplicationTheme {
                MainAppScreen(viewModel = viewModel)
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/app_launch.png")

        // Perform search query input and verify search UI is responsive without crashing
        viewModel.onSearchQueryChanged("DL01")
        composeTestRule.waitForIdle()

        // Switch to Dashboard tab
        viewModel.selectTab(com.example.ui.AppTab.DASHBOARD)
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/dashboard_tab.png")

        // Switch to Upload tab
        viewModel.selectTab(com.example.ui.AppTab.UPLOAD)
        composeTestRule.waitForIdle()
        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/upload_tab.png")
    }

    @Test
    fun testMainActivityLifecycle() {
        val controller = org.robolectric.Robolectric.buildActivity(MainActivity::class.java)
        val activity = controller.setup().get()
        assert(activity != null)
    }
}
