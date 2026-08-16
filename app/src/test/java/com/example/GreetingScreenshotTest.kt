package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.model.MarketInstrument
import com.example.data.model.InstrumentSegment
import com.example.ui.components.TopMarketTicker
import com.example.ui.theme.BharatTradeTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun top_market_ticker_screenshot() {
    val mockIndices = listOf(
      MarketInstrument("NIFTY 50", "NIFTY 50 INDEX", "NSE", InstrumentSegment.INDICES, 24852.40, 24710.20, 24730.00, 24890.50, 24715.00, 48291000, 25, 0.05, "Index"),
      MarketInstrument("BANKNIFTY", "NIFTY BANK INDEX", "NSE", InstrumentSegment.INDICES, 52340.80, 52120.00, 52150.00, 52450.00, 52080.00, 31240000, 15, 0.05, "Banking")
    )
    composeTestRule.setContent {
      BharatTradeTheme {
        TopMarketTicker(
          instruments = mockIndices,
          selectedSymbol = "NIFTY 50",
          sessionInfo = com.example.data.model.MarketHoursManager.getCurrentSessionInfo(),
          onSelectIndex = {}
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/ticker.png")
  }
}

