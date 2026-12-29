package com.example.duitku.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.duitku.R
import com.example.duitku.ui.theme.DuitKuAmber
import com.example.duitku.ui.theme.DuitKuAmberContainer
import com.example.duitku.ui.theme.DuitKuAmberLight
import com.example.duitku.ui.theme.DuitKuAmberText
import com.example.duitku.ui.theme.DuitKuBlueContainer
import com.example.duitku.ui.theme.DuitKuBlueText
import com.example.duitku.ui.theme.DuitKuDashedBorder
import com.example.duitku.ui.theme.DuitKuDashedText
import com.example.duitku.ui.theme.DuitKuError
import com.example.duitku.ui.theme.DuitKuGreen
import com.example.duitku.ui.theme.DuitKuGreenContainer
import com.example.duitku.ui.theme.DuitKuGreenInk
import com.example.duitku.ui.theme.DuitKuGreenLight
import com.example.duitku.ui.theme.DuitKuGreenText
import com.example.duitku.ui.theme.DuitKuLine
import com.example.duitku.ui.theme.DuitKuMint
import com.example.duitku.ui.theme.DuitKuMuted
import com.example.duitku.ui.theme.DuitKuNavy
import com.example.duitku.ui.theme.DuitKuNavyDeep
import com.example.duitku.ui.theme.DuitKuNavyLight
import com.example.duitku.ui.theme.DuitKuNavyMid
import com.example.duitku.ui.theme.DuitKuOrange
import com.example.duitku.ui.theme.DuitKuOrangeContainer
import com.example.duitku.ui.theme.DuitKuOrangeDark
import com.example.duitku.ui.theme.DuitKuOrangeInk
import com.example.duitku.ui.theme.DuitKuOrangeText
import com.example.duitku.ui.theme.DuitKuPlaceholder
import com.example.duitku.ui.theme.DuitKuRedContainer
import com.example.duitku.ui.theme.DuitKuRedLight
import com.example.duitku.ui.theme.DuitKuRedText
import com.example.duitku.ui.theme.DuitKuTrack
import com.example.duitku.ui.theme.DuitKuWhite

@Composable
fun DuitKuCard(
    modifier: Modifier = Modifier,
    radius: Dp = dimensionResource(R.dimen.ds_card_radius),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentPadding: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    val border = BorderStroke(dimensionResource(R.dimen.ds_hairline), DuitKuLine.copy(alpha = 0.85f))
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = containerColor,
            border = border,
            shadowElevation = dimensionResource(R.dimen.ds_card_elevation)
        ) {
            Column(Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = containerColor,
            border = border,
            shadowElevation = dimensionResource(R.dimen.ds_card_elevation)
        ) {
            Column(Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun DuitKuHeroCard(
    modifier: Modifier = Modifier,
    contentPadding: Dp = dimensionResource(R.dimen.ds_hero_padding),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(dimensionResource(R.dimen.ds_hero_radius))
    val ringDiameter = dimensionResource(R.dimen.ds_hero_ring_diameter)
    val ringStroke = dimensionResource(R.dimen.ds_hero_ring_stroke)
    val ringOffsetX = dimensionResource(R.dimen.ds_hero_ring_offset_x)
    val ringOffsetY = dimensionResource(R.dimen.ds_hero_ring_offset_y)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = DuitKuNavy,
        shadowElevation = dimensionResource(R.dimen.ds_hero_elevation)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(DuitKuNavyMid, DuitKuNavyLight, DuitKuNavyDeep)
                    )
                )
        ) {
            Canvas(
                Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = ringOffsetX, y = ringOffsetY)
                    .size(ringDiameter)
            ) {
                drawCircle(
                    color = DuitKuWhite.copy(alpha = 0.055f),
                    style = Stroke(width = ringStroke.toPx())
                )
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                content = content
            )
        }
    }
}

@Composable
fun DuitKuIconBox(
    icon: ImageVector,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    size: Dp = dimensionResource(R.dimen.ds_icon_box_size),
    radius: Dp = dimensionResource(R.dimen.ds_icon_box_radius),
    iconSize: Dp = dimensionResource(R.dimen.ds_small_icon_size)
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(radius))
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun DuitKuHeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = DuitKuWhite,
    contentColor: Color = DuitKuNavy,
    bordered: Boolean = true
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .size(dimensionResource(R.dimen.ds_icon_btn_size))
            .semantics { this.contentDescription = contentDescription },
        shape = RoundedCornerShape(dimensionResource(R.dimen.ds_icon_btn_radius)),
        color = containerColor,
        contentColor = contentColor,
        border = if (bordered) BorderStroke(dimensionResource(R.dimen.ds_hairline), DuitKuLine) else null,
        shadowElevation = if (bordered) 1.dp else 3.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(dimensionResource(R.dimen.icon_size_medium))
            )
        }
    }
}

@Composable
fun DuitKuFormAppBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimensionResource(R.dimen.ds_screen_padding),
                vertical = dimensionResource(R.dimen.padding_small)
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_item))
    ) {
        DuitKuHeaderIconButton(
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = stringResource(R.string.btn_back),
            onClick = onBack
        )
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge,
            color = DuitKuNavy
        )
        if (trailing != null) trailing()
    }
}

@Composable
fun DuitKuPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.ds_cta_height)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.ds_cta_radius)),
        colors = ButtonDefaults.buttonColors(
            containerColor = DuitKuOrange,
            contentColor = DuitKuOrangeInk,
            disabledContainerColor = DuitKuOrange.copy(alpha = 0.55f),
            disabledContentColor = DuitKuOrangeInk.copy(alpha = 0.6f)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = dimensionResource(R.dimen.ds_cta_elevation),
            pressedElevation = 1.dp
        )
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(dimensionResource(R.dimen.icon_size_medium)),
                strokeWidth = 2.dp,
                color = DuitKuOrangeInk
            )
        } else {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(dimensionResource(R.dimen.ds_small_icon_size))
                )
                Spacer(Modifier.width(dimensionResource(R.dimen.spacing_small)))
            }
            Text(text = text, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
fun DuitKuGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.ds_cta_height)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.ds_cta_radius)),
        color = DuitKuWhite,
        contentColor = DuitKuNavy,
        border = BorderStroke(dimensionResource(R.dimen.ds_stroke_medium), DuitKuLine)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    modifier = Modifier.size(dimensionResource(R.dimen.ds_small_icon_size))
                )
                Spacer(Modifier.width(dimensionResource(R.dimen.spacing_small)))
            }
            Text(text = text, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@Composable
fun DuitKuSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimensionResource(R.dimen.ds_seg_radius)))
            .background(DuitKuTrack)
            .padding(dimensionResource(R.dimen.ds_seg_padding)),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_extra_small))
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Surface(
                onClick = { onSelect(index) },
                modifier = Modifier
                    .weight(1f)
                    .height(dimensionResource(R.dimen.ds_seg_item_height)),
                shape = RoundedCornerShape(dimensionResource(R.dimen.ds_seg_item_radius)),
                color = if (selected) DuitKuWhite else Color.Transparent,
                shadowElevation = if (selected) 2.dp else 0.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) DuitKuNavy else DuitKuMuted,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun DuitKuPillChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(dimensionResource(R.dimen.ds_chip_height)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.ds_chip_radius)),
        color = if (selected) DuitKuNavy else DuitKuWhite,
        contentColor = if (selected) DuitKuWhite else DuitKuMuted,
        border = if (selected) null else BorderStroke(dimensionResource(R.dimen.ds_stroke_medium), DuitKuLine),
        shadowElevation = if (selected) 2.dp else 0.dp
    ) {
        Box(
            modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.ds_chip_horizontal)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1
            )
        }
    }
}

@Composable
fun DuitKuSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val searchCd = stringResource(R.string.cd_search)
    val clearCd = stringResource(R.string.cd_clear_search)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.ds_search_height)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.ds_search_radius)),
        color = DuitKuWhite,
        border = BorderStroke(dimensionResource(R.dimen.ds_hairline), DuitKuLine)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = dimensionResource(R.dimen.ds_search_padding)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = searchCd,
                tint = DuitKuMuted,
                modifier = Modifier.size(dimensionResource(R.dimen.ds_small_icon_size))
            )
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodySmall,
                        color = DuitKuPlaceholder,
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = DuitKuNavy,
                        fontWeight = FontWeight.Bold
                    ),
                    cursorBrush = SolidColor(DuitKuOrange),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (value.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = clearCd,
                    tint = DuitKuMuted,
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.ds_small_icon_size))
                        .clickable { onValueChange("") }
                )
            }
        }
    }
}

@Composable
fun DuitKuDashedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val radius = dimensionResource(R.dimen.ds_dashed_radius)
    val strokeWidth = dimensionResource(R.dimen.ds_dashed_stroke)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(radius))
            .background(DuitKuWhite.copy(alpha = 0.6f))
            .clickable(onClick = onClick)
    ) {
        Canvas(Modifier.matchParentSize()) {
            drawRoundRect(
                color = DuitKuDashedBorder,
                cornerRadius = CornerRadius(radius.toPx(), radius.toPx()),
                style = Stroke(
                    width = strokeWidth.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.ds_dashed_padding)),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = DuitKuDashedText,
                modifier = Modifier.size(dimensionResource(R.dimen.ds_small_icon_size))
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.spacing_small)))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = DuitKuDashedText
            )
        }
    }
}

@Composable
fun DuitKuInfoBanner(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Rounded.Info,
    containerColor: Color = DuitKuGreenContainer,
    contentColor: Color = DuitKuGreenInk
) {
    val infoCd = stringResource(R.string.cd_info)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(dimensionResource(R.dimen.ds_info_radius)))
            .background(containerColor)
            .padding(dimensionResource(R.dimen.ds_info_padding)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
    ) {
        Icon(
            imageVector = icon,
            contentDescription = infoCd,
            tint = contentColor,
            modifier = Modifier.size(dimensionResource(R.dimen.ds_small_icon_size))
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = contentColor,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun DuitKuPillBadge(
    text: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(dimensionResource(R.dimen.ds_pill_radius)))
            .background(backgroundColor)
            .padding(
                horizontal = dimensionResource(R.dimen.ds_pill_horizontal),
                vertical = dimensionResource(R.dimen.ds_pill_vertical)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun DuitKuProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    startColor: Color = DuitKuGreenLight,
    endColor: Color = DuitKuGreen,
    trackColor: Color = DuitKuTrack,
    height: Dp = dimensionResource(R.dimen.ds_progress_height)
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(dimensionResource(R.dimen.ds_progress_radius)))
            .background(trackColor)
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .height(height)
                    .clip(RoundedCornerShape(dimensionResource(R.dimen.ds_progress_radius)))
                    .background(Brush.horizontalGradient(listOf(startColor, endColor)))
            )
        }
    }
}

@Composable
fun DuitKuProgressRing(
    progress: Float,
    label: String,
    modifier: Modifier = Modifier,
    size: Dp = dimensionResource(R.dimen.dashboard_ring_size),
    strokeWidth: Dp = dimensionResource(R.dimen.dashboard_ring_stroke),
    progressColor: Color = DuitKuOrange,
    trackColor: Color = DuitKuWhite.copy(alpha = 0.16f)
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            val inset = strokeWidth.toPx() / 2f
            val arcSize = Size(this.size.width - strokeWidth.toPx(), this.size.height - strokeWidth.toPx())
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = stroke
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = 360f * clamped,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = stroke
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = DuitKuWhite
        )
    }
}

data class CategoryVisual(
    val icon: ImageVector,
    val background: Color,
    val foreground: Color
)

fun categoryVisual(name: String, isIncome: Boolean = false): CategoryVisual {
    val lower = name.lowercase()
    return when {
        isIncome && (lower.contains("beasiswa") || lower.contains("bonus") || lower.contains("hadiah")) ->
            CategoryVisual(Icons.Rounded.CardGiftcard, DuitKuGreenContainer, DuitKuGreenText)
        isIncome && (lower.contains("freelance") || lower.contains("kerja") || lower.contains("proyek")) ->
            CategoryVisual(Icons.Rounded.Laptop, DuitKuNavy, DuitKuWhite)
        isIncome ->
            CategoryVisual(Icons.Rounded.Payments, DuitKuGreenContainer, DuitKuGreenText)
        lower.contains("makan") || lower.contains("minum") || lower.contains("kopi") || lower.contains("food") ->
            CategoryVisual(Icons.Rounded.Coffee, DuitKuOrangeContainer, DuitKuOrangeText)
        lower.contains("transport") || lower.contains("grab") || lower.contains("gojek") || lower.contains("bensin") ->
            CategoryVisual(Icons.Rounded.DirectionsCar, DuitKuBlueContainer, DuitKuBlueText)
        lower.contains("belanja") || lower.contains("shop") || lower.contains("grocer") ->
            CategoryVisual(Icons.Rounded.ShoppingCart, DuitKuGreenContainer, DuitKuGreenText)
        lower.contains("hiburan") || lower.contains("game") || lower.contains("nonton") ->
            CategoryVisual(Icons.Rounded.AutoAwesome, DuitKuRedContainer, DuitKuRedText)
        lower.contains("tagihan") || lower.contains("listrik") || lower.contains("pulsa") || lower.contains("internet") ->
            CategoryVisual(Icons.Rounded.PhoneAndroid, DuitKuMint, DuitKuGreenInk)
        else ->
            CategoryVisual(Icons.Rounded.ReceiptLong, DuitKuOrangeContainer, DuitKuOrangeText)
    }
}

fun walletVisual(type: String): CategoryVisual {
    return when (type.lowercase()) {
        "bank" -> CategoryVisual(Icons.Rounded.AccountBalance, DuitKuBlueContainer, DuitKuBlueText)
        "e-wallet", "ewallet" -> CategoryVisual(Icons.Rounded.Smartphone, DuitKuGreenContainer, DuitKuGreenText)
        "tunai", "cash" -> CategoryVisual(Icons.Rounded.Payments, DuitKuOrangeContainer, DuitKuOrangeText)
        else -> CategoryVisual(Icons.Rounded.AccountBalanceWallet, DuitKuMint, DuitKuGreenInk)
    }
}

fun budgetProgressColors(status: String): Triple<Color, Color, Color> {
    return when (status) {
        "danger" -> Triple(DuitKuRedLight, DuitKuError, DuitKuRedContainer)
        "warning" -> Triple(DuitKuAmberLight, DuitKuAmber, DuitKuAmberContainer)
        else -> Triple(DuitKuGreenLight, DuitKuGreen, DuitKuGreenContainer)
    }
}

fun budgetStatusTextColor(status: String): Color {
    return when (status) {
        "danger" -> DuitKuRedText
        "warning" -> DuitKuAmberText
        else -> DuitKuGreenText
    }
}

fun goalIconForName(name: String): ImageVector {
    val lower = name.lowercase()
    return when {
        lower.contains("laptop") || lower.contains("komputer") || lower.contains("gadget") -> Icons.Rounded.Laptop
        lower.contains("darurat") || lower.contains("sehat") || lower.contains("asuransi") -> Icons.Rounded.WorkOutline
        lower.contains("liburan") || lower.contains("trip") || lower.contains("jalan") -> Icons.Rounded.TrendingUp
        else -> Icons.Rounded.Category
    }
}

@Composable
fun DuitKuAmountPill(
    label: String,
    amountText: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(dimensionResource(R.dimen.dashboard_cash_card_radius)))
            .background(DuitKuWhite.copy(alpha = 0.09f))
            .padding(
                horizontal = dimensionResource(R.dimen.dashboard_cash_card_padding),
                vertical = dimensionResource(R.dimen.padding_small)
            )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = DuitKuWhite.copy(alpha = 0.65f)
        )
        Text(
            text = amountText,
            style = MaterialTheme.typography.labelLarge,
            color = DuitKuOrangeDark
        )
    }
}

@Composable
fun DuitKuSheetGrabber(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = dimensionResource(R.dimen.spacing_item)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .width(dimensionResource(R.dimen.ds_sheet_grabber_width))
                .height(dimensionResource(R.dimen.ds_sheet_grabber_height))
                .clip(CircleShape)
                .background(com.example.duitku.ui.theme.DuitKuGrabber)
        )
    }
}
