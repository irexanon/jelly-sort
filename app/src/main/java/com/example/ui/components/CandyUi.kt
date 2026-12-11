package com.example.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CandyAmber
import com.example.ui.theme.CandyAmberLip
import com.example.ui.theme.CandyAmberTop
import com.example.ui.theme.CandyBlue
import com.example.ui.theme.CandyBlueLip
import com.example.ui.theme.CandyBlueTop
import com.example.ui.theme.CandyGreen
import com.example.ui.theme.CandyGreenLip
import com.example.ui.theme.CandyGreenTop
import com.example.ui.theme.CandyPink
import com.example.ui.theme.CandyPinkLip
import com.example.ui.theme.CandyPinkTop
import com.example.ui.theme.CandyPurple
import com.example.ui.theme.CandyPurpleLip
import com.example.ui.theme.CandyPurpleTop
import com.example.ui.theme.CandyRed
import com.example.ui.theme.CandyRedLip
import com.example.ui.theme.CandyRedTop
import com.example.ui.theme.CreamWell
import com.example.ui.theme.DynaPuffFamily
import com.example.ui.theme.GoldCoin
import com.example.ui.theme.LocalAdaptiveSpec
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.OnCandyAmber
import com.example.ui.theme.OnCreamWell
import com.example.ui.theme.PrimaryAmethyst
import com.example.ui.theme.PrimaryContainerAmethyst
import com.example.ui.theme.RoyalBackdrop
import com.example.ui.theme.RoyalDeep
import com.example.ui.theme.RoyalRim
import com.example.ui.theme.RubikFamily

enum class CandyStyle(
    val topColor: Color,
    val bottomColor: Color,
    val lipColor: Color,
    val contentColor: Color,
    val strokeText: Boolean = true
) {
    GREEN(CandyGreenTop, CandyGreen, CandyGreenLip, Color.White, true),
    AMBER(CandyAmberTop, CandyAmber, CandyAmberLip, OnCandyAmber, false),
    RED(CandyRedTop, CandyRed, CandyRedLip, Color.White, true),
    BLUE(CandyBlueTop, CandyBlue, CandyBlueLip, Color.White, true),
    PINK(CandyPinkTop, CandyPink, CandyPinkLip, Color.White, true),
    PURPLE(CandyPurpleTop, CandyPurple, CandyPurpleLip, Color.White, true),
    CREAM(Color.White, CreamWell, Color(0xFFD6C9E6), OnCreamWell, false)
}

@Composable
fun CandyMeadowBackground(
    modifier: Modifier = Modifier,
    darkenAlpha: Float = 0.28f,
    blurred: Boolean = false
) {
    Box(modifier = modifier.fillMaxSize().background(RoyalBackdrop)) {
        Image(
            painter = painterResource(id = R.drawable.img_candy_meadow_bg_1797003963199),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .then(if (blurred) Modifier.blur(12.dp) else Modifier)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            RoyalDeep.copy(alpha = darkenAlpha + 0.16f),
                            RoyalBackdrop.copy(alpha = darkenAlpha),
                            RoyalDeep.copy(alpha = darkenAlpha + 0.22f)
                        )
                    )
                )
        )
    }
}

@Composable
fun StrokedText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 20.sp,
    color: Color = Color.White,
    strokeColor: Color = RoyalDeep,
    strokeWidthPx: Float = 7f,
    fontFamily: FontFamily = DynaPuffFamily,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    textAlign: TextAlign = TextAlign.Center,
    maxLines: Int = 2
) {
    val baseStyle = TextStyle(
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fontSize,
        textAlign = textAlign
    )
    val boxAlign = when (textAlign) {
        TextAlign.Start, TextAlign.Left -> Alignment.CenterStart
        TextAlign.End, TextAlign.Right -> Alignment.CenterEnd
        else -> Alignment.Center
    }
    Box(modifier = modifier, contentAlignment = boxAlign) {
        // Subtle drop shadow
        Text(
            text = text,
            style = baseStyle.copy(
                color = strokeColor.copy(alpha = 0.7f),
                drawStyle = Stroke(width = strokeWidthPx, join = StrokeJoin.Round)
            ),
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.offset(y = 2.dp)
        )
        // Crisp outline
        Text(
            text = text,
            style = baseStyle.copy(
                color = strokeColor,
                drawStyle = Stroke(width = strokeWidthPx, join = StrokeJoin.Round)
            ),
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
        // Bright foreground fill
        Text(
            text = text,
            style = baseStyle.copy(color = color),
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GlossyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: CandyStyle = CandyStyle.GREEN,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    subLabel: String? = null,
    fontSize: TextUnit = 17.sp,
    cornerRadius: Dp = 26.dp,
    minHeight: Dp = 50.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    testTag: String? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null
) {
    val reducedMotion = LocalReducedMotion.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (pressed && enabled && !reducedMotion) 3.dp else 0.dp,
        label = "btnPressOffset"
    )
    val shape = RoundedCornerShape(cornerRadius)
    val effectiveTop = if (enabled) style.topColor else Color(0xFF8E83A8)
    val effectiveBottom = if (enabled) style.bottomColor else Color(0xFF63587D)
    val effectiveLip = if (enabled) style.lipColor else Color(0xFF423957)

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .heightIn(min = minHeight)
            .clip(shape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        propagateMinConstraints = true
    ) {
        // Bottom 3D bevel lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 4.dp)
                .clip(shape)
                .background(effectiveLip)
        )
        // Main glossy face — respects parent minConstraints when fillMaxWidth/weight is used,
        // and shrinks cleanly to wrap its content inside compact Row layouts!
        Box(
            modifier = Modifier
                .heightIn(min = minHeight - 2.dp)
                .offset(y = pressOffset)
                .padding(bottom = 4.dp)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(effectiveTop, effectiveBottom)))
                .border(2.5.dp, CreamWell.copy(alpha = if (enabled) 0.95f else 0.5f), shape),
            contentAlignment = Alignment.Center
        ) {
            // Top candy specular highlight bar bounded via matchParentSize so it never inflates wrap width
            Box(modifier = Modifier.matchParentSize()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth(0.86f)
                        .padding(top = 3.dp)
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.32f))
                )
            }
            Row(
                modifier = Modifier.padding(contentPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = style.contentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (style.strokeText && enabled) {
                        StrokedText(
                            text = text,
                            fontSize = fontSize,
                            color = style.contentColor,
                            strokeWidthPx = 5f,
                            maxLines = 1
                        )
                    } else {
                        Text(
                            text = text,
                            fontFamily = DynaPuffFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = fontSize,
                            color = style.contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!subLabel.isNullOrBlank()) {
                        Text(
                            text = subLabel,
                            fontFamily = RubikFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = style.contentColor.copy(alpha = 0.9f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (trailingContent != null) {
                    Spacer(Modifier.width(6.dp))
                    trailingContent()
                }
            }
        }
    }
}

@Composable
fun GlossyCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: CandyStyle = CandyStyle.BLUE,
    size: Dp = 52.dp,
    iconSize: Dp = 26.dp,
    badgeText: String? = null,
    badgeColor: Color = CandyRed,
    badgeTextColor: Color = Color.White,
    selected: Boolean = false,
    testTag: String? = null
) {
    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .size(size + 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(style.lipColor)
                .clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 3.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(style.topColor, style.bottomColor)))
                    .border(
                        width = if (selected) 3.5.dp else 2.5.dp,
                        color = if (selected) GoldCoin else CreamWell,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 3.dp)
                        .fillMaxWidth(0.55f)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.35f))
                )
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = style.contentColor,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
        if (badgeText != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(24.dp)
                    .shadow(3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(badgeColor)
                    .border(2.dp, CreamWell, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeText,
                    fontFamily = RubikFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = badgeTextColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun CandyModalShell(
    title: String,
    onDismiss: (() -> Unit)?,
    modifier: Modifier = Modifier,
    headerColor: Color = PrimaryAmethyst,
    bodyColor: Color = PrimaryContainerAmethyst,
    titleColor: Color = Color.White,
    showCloseButton: Boolean = onDismiss != null,
    headerSubtitle: String? = null,
    headerIcon: ImageVector? = null,
    headerBadge: String? = null,
    topFloatingContent: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val adaptive = LocalAdaptiveSpec.current
    val horizontalInset = if (adaptive.isNarrowPhone) 12.dp else 18.dp
    val verticalInset = adaptive.modalVerticalPadding
    val maxModalHeight = (adaptive.maxHeight - verticalInset * 2).coerceAtLeast(240.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(RoyalDeep.copy(alpha = 0.78f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onDismiss?.invoke() }
            )
            .padding(horizontal = horizontalInset, vertical = verticalInset),
        contentAlignment = Alignment.Center
    ) {
        if (topFloatingContent != null) {
            topFloatingContent()
        }

        Box(
            modifier = modifier
                .fillMaxWidth()
                .widthIn(max = adaptive.modalMaxWidth)
                .heightIn(max = maxModalHeight)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            val modalShape = RoundedCornerShape(if (adaptive.isNarrowPhone) 24.dp else 30.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .shadow(20.dp, modalShape)
                    .clip(modalShape)
                    .background(bodyColor)
                    .border(4.dp, CreamWell, modalShape)
            ) {
                // Arched glossy candy header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(headerColor.copy(alpha = 0.94f), headerColor)
                            )
                        )
                        .padding(
                            horizontal = if (adaptive.isNarrowPhone) 16.dp else 24.dp,
                            vertical = adaptive.modalHeaderVerticalPadding
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!headerBadge.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = CandyAmberTop,
                            border = BorderStroke(1.5.dp, CreamWell)
                        ) {
                            Text(
                                text = headerBadge,
                                fontFamily = RubikFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                color = OnCandyAmber,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (headerIcon != null) {
                            Icon(
                                imageVector = headerIcon,
                                contentDescription = null,
                                tint = GoldCoin,
                                modifier = Modifier.size(if (adaptive.isNarrowPhone) 24.dp else 28.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        StrokedText(
                            text = title,
                            fontSize = adaptive.modalTitleFontSize,
                            color = titleColor,
                            strokeWidthPx = 6.5f
                        )
                    }
                    if (!headerSubtitle.isNullOrBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = headerSubtitle,
                            fontFamily = RubikFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = if (adaptive.isNarrowPhone) 12.sp else 13.sp,
                            color = CreamWell.copy(alpha = 0.92f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(RoyalRim)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(if (adaptive.isNarrowPhone || adaptive.isVeryShortHeight) 12.dp else 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    content = content
                )
            }

            if (showCloseButton && onDismiss != null) {
                GlossyCircleButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Close dialog",
                    onClick = onDismiss,
                    style = CandyStyle.RED,
                    size = 44.dp,
                    iconSize = 22.dp,
                    testTag = "modal_close_button",
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-2).dp)
                )
            }
        }
    }
}

@Composable
fun CreamWellCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CreamWell,
        border = BorderStroke(2.dp, Color(0xFFDAD0EB)),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(padding),
            content = content
        )
    }
}

data class AvatarMeta(
    val id: Int,
    val name: String,
    val bgTop: Color,
    val bgBottom: Color,
    val faceColor: Color,
    val accentColor: Color
)

val CandyAvatars = listOf(
    AvatarMeta(0, "Honey Bee", Color(0xFFFFE066), Color(0xFFF59E0B), Color(0xFFFFD13B), Color(0xFF2D1E3E)),
    AvatarMeta(1, "Berry Panda", Color(0xFFA7F3D0), Color(0xFF10B981), Color(0xFFFFFFFF), Color(0xFF2D1E3E)),
    AvatarMeta(2, "Citrus Fox", Color(0xFFFDE68A), Color(0xFFEA580C), Color(0xFFFF8A3D), Color(0xFFFFFFFF)),
    AvatarMeta(3, "Sugar Bunny", Color(0xFFFBCFE8), Color(0xFFEC4899), Color(0xFFFFF5FA), Color(0xFFFF7EB6)),
    AvatarMeta(4, "Mint Cat", Color(0xFFBAE6FD), Color(0xFF0284C7), Color(0xFF8CE0FF), Color(0xFF1B0E45)),
    AvatarMeta(5, "Lime Frog", Color(0xFFBEF264), Color(0xFF16A34A), Color(0xFF53E363), Color(0xFFFEF08A)),
    AvatarMeta(6, "Gummy Bear", Color(0xFFFCA5A5), Color(0xFFDC2626), Color(0xFFFF5A5F), Color(0xFFFFD6D6)),
    AvatarMeta(7, "Royal Owl", Color(0xFFDDD6FE), Color(0xFF7C3AED), Color(0xFFA78BFA), Color(0xFFFFD732)),
    AvatarMeta(8, "Frost Penguin", Color(0xFF93C5FD), Color(0xFF2563EB), Color(0xFF334155), Color(0xFFFFB800)),
    AvatarMeta(9, "Star Unicorn", Color(0xFFF5D0FE), Color(0xFFC026D3), Color(0xFFFFFFFF), Color(0xFFFFBE1A)),
    AvatarMeta(10, "Lemon Chick", Color(0xFFFEF08A), Color(0xFFEAB308), Color(0xFFFFE14D), Color(0xFFF97316)),
    AvatarMeta(11, "Plum Koala", Color(0xFFC4B5FD), Color(0xFF6D28D9), Color(0xFF94A3B8), Color(0xFF1E293B))
)

@Composable
fun CandyAvatar(
    avatarId: Int,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    borderColor: Color = CreamWell,
    borderWidth: Dp = 2.5.dp
) {
    val meta = CandyAvatars[avatarId.coerceIn(0, CandyAvatars.lastIndex)]
    Box(
        modifier = modifier
            .size(size)
            .shadow(4.dp, CircleShape)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(meta.bgTop, meta.bgBottom)))
            .border(borderWidth, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(4.dp)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w * 0.5f
            val cy = h * 0.55f
            val r = w * 0.34f

            // Cute ears based on avatar variety
            when (meta.id % 4) {
                0 -> {
                    // Round bear/panda/koala ears
                    drawCircle(meta.accentColor, radius = r * 0.42f, center = Offset(cx - r * 0.72f, cy - r * 0.72f))
                    drawCircle(meta.accentColor, radius = r * 0.42f, center = Offset(cx + r * 0.72f, cy - r * 0.72f))
                }
                1 -> {
                    // Tall bunny/cat ears
                    drawOval(meta.faceColor, topLeft = Offset(cx - r * 0.72f, cy - r * 1.45f), size = Size(r * 0.48f, r * 1.0f))
                    drawOval(meta.faceColor, topLeft = Offset(cx + r * 0.24f, cy - r * 1.45f), size = Size(r * 0.48f, r * 1.0f))
                }
                2 -> {
                    // Pointy fox/owl ears
                    val leftEar = Path().apply {
                        moveTo(cx - r * 0.85f, cy - r * 0.25f)
                        lineTo(cx - r * 0.65f, cy - r * 1.25f)
                        lineTo(cx - r * 0.1f, cy - r * 0.75f)
                        close()
                    }
                    val rightEar = Path().apply {
                        moveTo(cx + r * 0.85f, cy - r * 0.25f)
                        lineTo(cx + r * 0.65f, cy - r * 1.25f)
                        lineTo(cx + r * 0.1f, cy - r * 0.75f)
                        close()
                    }
                    drawPath(leftEar, meta.faceColor)
                    drawPath(rightEar, meta.faceColor)
                }
                else -> {
                    // Cute crown / unicorn horn
                    val horn = Path().apply {
                        moveTo(cx, cy - r * 1.45f)
                        lineTo(cx - r * 0.26f, cy - r * 0.65f)
                        lineTo(cx + r * 0.26f, cy - r * 0.65f)
                        close()
                    }
                    drawPath(horn, meta.accentColor)
                }
            }

            // Main glossy face circle
            drawCircle(color = meta.faceColor, radius = r, center = Offset(cx, cy))
            // Specular forehead shine
            drawOval(
                color = Color.White.copy(alpha = 0.45f),
                topLeft = Offset(cx - r * 0.55f, cy - r * 0.72f),
                size = Size(r * 0.7f, r * 0.28f)
            )
            // Rosy cheeks
            drawCircle(Color(0xFFFF7EB6).copy(alpha = 0.45f), radius = r * 0.22f, center = Offset(cx - r * 0.52f, cy + r * 0.16f))
            drawCircle(Color(0xFFFF7EB6).copy(alpha = 0.45f), radius = r * 0.22f, center = Offset(cx + r * 0.52f, cy + r * 0.16f))
            // Eyes
            drawCircle(RoyalDeep, radius = r * 0.15f, center = Offset(cx - r * 0.34f, cy - r * 0.08f))
            drawCircle(RoyalDeep, radius = r * 0.15f, center = Offset(cx + r * 0.34f, cy - r * 0.08f))
            drawCircle(Color.White, radius = r * 0.055f, center = Offset(cx - r * 0.38f, cy - r * 0.13f))
            drawCircle(Color.White, radius = r * 0.055f, center = Offset(cx + r * 0.30f, cy - r * 0.13f))
            // Happy smile
            val smile = Path().apply {
                moveTo(cx - r * 0.22f, cy + r * 0.22f)
                quadraticTo(cx, cy + r * 0.46f, cx + r * 0.22f, cy + r * 0.22f)
            }
            drawPath(smile, color = RoyalDeep, style = Stroke(width = w * 0.055f))
        }
    }
}
