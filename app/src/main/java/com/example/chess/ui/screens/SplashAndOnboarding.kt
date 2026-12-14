package com.example.chess.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.chess.localization.AppLanguage
import com.example.chess.localization.ChessStrings
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MidnightNavyDeep
import com.example.ui.theme.RoyalGold
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    strings: ChessStrings,
    onFinished: () -> Unit
) {
    val latestOnFinished by rememberUpdatedState(onFinished)
    var completed by remember { mutableStateOf(false) }

    fun finishOnce() {
        if (!completed) {
            completed = true
            latestOnFinished()
        }
    }

    LaunchedEffect(Unit) {
        delay(1000L)
        finishOnce()
    }

    val pulse = rememberInfiniteTransition(label = "splash_pulse")
    val scale by pulse.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "logo_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(MidnightNavy, MidnightNavyDeep)
                )
            )
            .clickable { finishOnce() }
            .safeDrawingPadding()
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MidnightNavy,
                border = BorderStroke(2.dp, RoyalGold),
                shadowElevation = 16.dp,
                modifier = Modifier
                    .size(136.dp)
                    .scale(scale)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_launcher_crest),
                    contentDescription = strings.appTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = strings.appTitle,
                style = MaterialTheme.typography.displayLarge,
                color = RoyalGold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.tagline,
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFFE6DEC8),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(22.dp))
            LinearProgressIndicator(
                color = RoyalGold,
                trackColor = Color(0xFF283A5A),
                modifier = Modifier
                    .width(180.dp)
                    .height(4.dp)
                    .clip(CircleShape)
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = strings.developerCredit,
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF9FB0CA)
            )
        }
    }
}

@Composable
fun OnboardingScreen(
    strings: ChessStrings,
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    onComplete: () -> Unit
) {
    var page by remember { mutableIntStateOf(0) }

    val titles = if (currentLanguage == AppLanguage.HINDI) {
        listOf(
            "6-स्तरीय बुद्धिमान शतरंज इंजन",
            "पहेलियाँ, पाठ और विश्लेषण",
            "ऑफ़लाइन व ऑनलाइन अखाड़ा"
        )
    } else {
        listOf(
            "6-Tier Intelligent Chess AI",
            "Tactical Puzzles & Chess Academy",
            "Offline & Global Online Arena"
        )
    }
    val descs = if (currentLanguage == AppLanguage.HINDI) {
        listOf(
            "शुरुआती से मास्टर स्तर तक AI या एक ही डिवाइस पर 2 खिलाड़ियों के साथ FIDE नियमों के अनुसार खेलें।",
            "दैनिक चेकमेट पहेलियाँ, इंटरैक्टिव पाठ, ओपनिंग एक्सप्लोरर और पोस्ट-मैच विश्लेषण प्राप्त करें।",
            "बिना इंटरनेट के खेलें, या Google साइन-इन करके प्राइवेट रूम और ग्लोबल लीडरबोर्ड में प्रतिस्पर्धा करें।"
        )
    } else {
        listOf(
            "Play full FIDE chess offline against 6 calibrated AI strengths or pass-and-play with a friend on the same device.",
            "Sharpen your tactics with daily mate puzzles, guided academy lessons, opening recognition, and blunder analysis.",
            "Enjoy complete offline play anytime, or sign in with Google for matchmaking, private room codes, and global rankings."
        )
    }
    val icons = listOf(Icons.Default.Psychology, Icons.Default.EmojiEvents, Icons.Default.Public)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(MidnightNavy, MidnightNavyDeep))
            )
            .safeDrawingPadding()
            .padding(20.dp)
            .testTag("onboarding_screen")
    ) {
        val isLandscape = maxWidth > maxHeight
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopEnd),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    val next = if (currentLanguage == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
                    onLanguageChange(next)
                },
                border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.6f))
            ) {
                Text(
                    text = if (currentLanguage == AppLanguage.ENGLISH) "हिन्दी" else "English",
                    color = RoyalGold
                )
            }
            TextButton(
                onClick = onComplete,
                modifier = Modifier.testTag("onboarding_skip_button")
            ) {
                Text(strings.onboardingSkip, color = Color(0xFFC2C9D6))
            }
        }

        if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 52.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.5.dp, RoyalGold.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(220.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = strings.appTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Column(
                    modifier = Modifier.weight(1.1f),
                    verticalArrangement = Arrangement.Center
                ) {
                    OnboardingContentBlock(
                        icon = icons[page],
                        title = titles[page],
                        desc = descs[page],
                        page = page,
                        totalPages = 3,
                        strings = strings,
                        onNext = {
                            if (page < 2) page++ else onComplete()
                        }
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 540.dp)
                    .align(Alignment.Center)
                    .padding(top = 56.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.5.dp, RoyalGold.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_banner),
                        contentDescription = strings.appTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                OnboardingContentBlock(
                    icon = icons[page],
                    title = titles[page],
                    desc = descs[page],
                    page = page,
                    totalPages = 3,
                    strings = strings,
                    onNext = {
                        if (page < 2) page++ else onComplete()
                    }
                )
            }
        }
    }
}

@Composable
private fun OnboardingContentBlock(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String,
    page: Int,
    totalPages: Int,
    strings: ChessStrings,
    onNext: () -> Unit
) {
    Column {
        Surface(
            shape = CircleShape,
            color = RoyalGold.copy(alpha = 0.16f),
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = RoyalGold)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = Color(0xFFF6F0E4),
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = desc,
            style = MaterialTheme.typography.bodyLarge,
            color = Color(0xFFC2C9D6)
        )
        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(totalPages) { idx ->
                    Box(
                        modifier = Modifier
                            .size(width = if (idx == page) 22.dp else 8.dp, height = 8.dp)
                            .clip(CircleShape)
                            .background(if (idx == page) RoyalGold else Color(0xFF425475))
                    )
                }
            }
            Button(
                onClick = onNext,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalGold, contentColor = MidnightNavyDeep),
                modifier = Modifier.testTag("onboarding_next_button")
            ) {
                Text(if (page < totalPages - 1) strings.onboardingNext else strings.onboardingStart)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}
