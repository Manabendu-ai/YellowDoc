package com.yellowdoc.app

import android.animation.ValueAnimator
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.yellowdoc.app.core.AppContainer
import com.yellowdoc.app.ui.components.SplashGradientView
import com.yellowdoc.app.ui.components.bottomGrainWave
import com.yellowdoc.app.ui.navigation.AppNavHost
import com.yellowdoc.app.ui.theme.YellowDocTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        splashScreen.setOnExitAnimationListener { splash ->
            val layer = splash.view as? ViewGroup
            if (!ValueAnimator.areAnimatorsEnabled() || layer == null) {
                splash.remove()
                return@setOnExitAnimationListener
            }

            val gradient = SplashGradientView(this)
            layer.addView(
                gradient,
                0,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                ),
            )
            ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 1_150L
                interpolator = LinearInterpolator()
                addUpdateListener { animator ->
                    val progress = animator.animatedFraction
                    gradient.progress = progress
                    val reveal = ((progress - 0.71f) / 0.29f).coerceIn(0f, 1f)
                    layer.alpha = 1f - reveal * reveal * (3f - 2f * reveal)
                }
                doOnEnd { splash.remove() }
                start()
            }
        }
        val container = (application as YellowDocApplication).container
        setContent {
            YellowDocTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .bottomGrainWave()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                            .clipToBounds(),
                    ) {
                        AppNavHost(container = container)
                    }
                }
            }
        }
    }
}
