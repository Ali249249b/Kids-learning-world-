package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.InkDark

/** Bright tile colors for the alphabets; all dark enough for white text. */
private val AlphabetColors = listOf(
    Color(0xFFE53935), Color(0xFFEF6C00), Color(0xFF2E7D32), Color(0xFF00838F),
    Color(0xFF1E88E5), Color(0xFF5E35B1), Color(0xFFD81B60), Color(0xFF6D4C41)
)

fun alphabetColor(index: Int): Color = AlphabetColors[index % AlphabetColors.size]

/** A grid that always fits its space: rows share the height, so nothing scrolls. */
@Composable
fun FitGrid(
    count: Int,
    columns: Int,
    modifier: Modifier = Modifier,
    rtl: Boolean = false,
    tagPrefix: String = "tile",
    color: (Int) -> Color = { CardWhite },
    onClick: (Int) -> Unit,
    content: @Composable (index: Int, width: Dp, height: Dp) -> Unit
) {
    val rows = (count + columns - 1) / columns
    CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Column(modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(rows) { r ->
                Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(columns) { c ->
                        val i = r * columns + c
                        if (i < count) {
                            Surface(
                                modifier = Modifier.weight(1f).fillMaxHeight()
                                    .testTag("${tagPrefix}_$i")
                                    .clickable { onClick(i) },
                                shape = RoundedCornerShape(14.dp),
                                color = color(i),
                                shadowElevation = 2.dp
                            ) {
                                BoxWithConstraints(contentAlignment = Alignment.Center) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        content(i, maxWidth, maxHeight)
                                    }
                                }
                            }
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

/** Small one-line tab buttons shown under the page heading. */
@Composable
fun SegmentTabs(labels: List<String>, selected: Int, color: Color, onSelect: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        labels.forEachIndexed { i, label ->
            Surface(
                modifier = Modifier.weight(1f).height(32.dp).testTag("tab_$i").clickable { onSelect(i) },
                shape = RoundedCornerShape(12.dp),
                color = if (i == selected) color else CardWhite,
                shadowElevation = 1.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        label, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold,
                        fontSize = 12.sp, maxLines = 1,
                        color = if (i == selected) CardWhite else InkDark
                    )
                }
            }
        }
    }
}

/** Full-screen pop-up: big content in the middle, one row of big buttons below. */
@Composable
fun BigPopup(
    accent: Color,
    onClose: () -> Unit,
    onPrev: (() -> Unit)? = null,
    onNext: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    popKey: Any? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    BackHandler(onBack = onClose)
    // When popKey is given, the content slowly grows and fades in (2 seconds) each time it changes.
    val pop = remember(popKey) { Animatable(if (popKey == null) 1f else 0f) }
    LaunchedEffect(popKey) {
        pop.animateTo(1f, tween(durationMillis = 2000, easing = FastOutSlowInEasing))
    }
    Box(
        Modifier.fillMaxSize().background(Color(0xB3000000)).testTag("big_popup")
            .clickable(remember { MutableInteractionSource() }, indication = null) {}
            .padding(8.dp)
    ) {
        Surface(Modifier.fillMaxSize(), shape = RoundedCornerShape(24.dp), color = CardWhite) {
            Column(Modifier.fillMaxSize().padding(8.dp)) {
                Column(
                    Modifier.weight(1f).fillMaxWidth()
                        .graphicsLayer {
                            val s = 0.2f + 0.8f * pop.value
                            scaleX = s; scaleY = s
                            alpha = pop.value
                            translationY = (1f - pop.value) * size.height * 0.35f
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    content = content
                )
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onPrev != null) PopupButton("◀", accent, "popup_prev", onPrev)
                    actions()
                    PopupButton("✕", Color(0xFFE53935), "popup_close", onClose)
                    if (onNext != null) PopupButton("▶", accent, "popup_next", onNext)
                }
            }
        }
    }
}

@Composable
fun RowScope.PopupButton(label: String, color: Color, tag: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.weight(1f).height(46.dp).testTag(tag).clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = color,
        shadowElevation = 3.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = CardWhite, maxLines = 1)
        }
    }
}

/** A landscape game card: question and buttons on the left, the play area on the right. */
@Composable
fun GameCard(
    modifier: Modifier = Modifier,
    info: @Composable ColumnScope.() -> Unit,
    play: @Composable ColumnScope.() -> Unit
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(26.dp), color = CardWhite, shadowElevation = 4.dp) {
        Row(Modifier.fillMaxSize().padding(10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(
                Modifier.weight(0.42f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
                content = info
            )
            Column(
                Modifier.weight(0.58f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                content = play
            )
        }
    }
}
