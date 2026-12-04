package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MnoOperator
import com.example.data.OperatorOffer
import com.example.data.RechargeRecord
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.SysBorder
import com.example.ui.theme.SysBorderStrong
import com.example.ui.theme.SysButtonGray
import com.example.ui.theme.SysCyanDeep
import com.example.ui.theme.SysCyanLight
import com.example.ui.theme.SysInputWhite
import com.example.ui.theme.SysMainViewBlue
import com.example.ui.theme.SysPanelSurface
import com.example.ui.theme.SysStatusGreen
import com.example.ui.theme.SysStatusRed
import com.example.ui.theme.SysTableAltRow
import com.example.ui.theme.SysTableHeader
import com.example.ui.theme.SysTextHint
import com.example.ui.theme.SysTextPrimary
import com.example.ui.theme.SysTitleBlue

@Composable
fun <T> ClassicDropdownBox(
    selectedLabel: String,
    items: List<T>,
    itemLabel: (T) -> String,
    onItemSelected: (T) -> Unit,
    testTag: String,
    textStyle: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        color = SysTextPrimary
    ),
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SysInputWhite)
                .border(1.dp, SysBorder, RoundedCornerShape(4.dp))
                .clickable { expanded = true }
                .padding(horizontal = 10.dp)
                .testTag(testTag),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = selectedLabel,
                style = textStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Filled.ArrowDropDown,
                contentDescription = "Select $selectedLabel",
                tint = SysTextPrimary,
                modifier = Modifier.size(20.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = itemLabel(item),
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 14.sp
                        )
                    },
                    onClick = {
                        expanded = false
                        onItemSelected(item)
                    }
                )
            }
        }
    }
}

@Composable
fun LargeCenteredInputBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(SysInputWhite)
            .border(1.dp, SysBorder, RoundedCornerShape(4.dp))
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                color = SysTextHint,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            cursorBrush = SolidColor(SysTitleBlue),
            textStyle = TextStyle(
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = SysTextPrimary,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

@Composable
fun OperatorHelpBadge(
    onClick: () -> Unit,
    contentDescriptionText: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .semantics { contentDescription = contentDescriptionText },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(34.dp)) {
            // Cyan speech bubble (?)
            drawCircle(
                color = Color(0xFF29B6F6),
                radius = size.minDimension * 0.30f,
                center = Offset(size.width * 0.34f, size.height * 0.62f)
            )
            // Coral/red speech bubble (%)
            drawCircle(
                color = Color(0xFFEF5350),
                radius = size.minDimension * 0.28f,
                center = Offset(size.width * 0.62f, size.height * 0.36f)
            )
            // Warm yellow phone arc
            drawArc(
                color = Color(0xFFFFB300),
                startAngle = 15f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(size.width * 0.18f, size.height * 0.25f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.68f, size.height * 0.62f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f)
            )
        }
        Text(
            text = "?%",
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
    }
}

@Composable
fun ClassicActionButton(
    text: String,
    isActive: Boolean = false,
    isSendStyle: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        isActive -> SysMainViewBlue
        isSendStyle -> Color(0xFFEDF1F5)
        else -> SysButtonGray
    }
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(44.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .border(1.dp, if (isActive) SysTitleBlue.copy(alpha = 0.6f) else SysBorderStrong, RoundedCornerShape(4.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = if (isSendStyle || isActive) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = if (isSendStyle) 18.sp else 16.sp,
            color = if (enabled) SysTextPrimary else SysTextHint,
            maxLines = 1
        )
    }
}

@Composable
fun IcyWaveBanner(
    walletBalanceTaka: Int,
    activeRuleCount: Int,
    onWalletTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(4.dp))
            .border(1.dp, SysBorder.copy(alpha = 0.65f), RoundedCornerShape(4.dp))
            .clickable(onClick = onWalletTap)
            .testTag("wallet_banner_button")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFF6FBFF), Color(0xFFD5F0FB), Color(0xFF9BE0F8))
                )
            )
            val wave1 = Path().apply {
                moveTo(0f, size.height * 0.55f)
                cubicTo(
                    size.width * 0.28f, size.height * 0.25f,
                    size.width * 0.62f, size.height * 0.85f,
                    size.width, size.height * 0.35f
                )
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(
                path = wave1,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        SysCyanLight.copy(alpha = 0.55f),
                        SysCyanDeep.copy(alpha = 0.35f),
                        Color(0xFF4FC3F7).copy(alpha = 0.6f)
                    )
                )
            )
            val wave2 = Path().apply {
                moveTo(0f, size.height * 0.78f)
                cubicTo(
                    size.width * 0.35f, size.height * 0.95f,
                    size.width * 0.68f, size.height * 0.45f,
                    size.width, size.height * 0.68f
                )
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(
                path = wave2,
                color = Color(0xFF0288D1).copy(alpha = 0.28f)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Wallet: $walletBalanceTaka Tk",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF0A3A58)
                )
                Text(
                    text = "$activeRuleCount Auto Rules Armed · Tap to Manage",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 11.sp,
                    color = Color(0xFF145276)
                )
            }
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = Color.White.copy(alpha = 0.85f)
            ) {
                Text(
                    text = "+ Add Tk",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = SysTitleBlue,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun WorldMapPanel(
    contentDescriptionText: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(Color(0xFFF3F6F9))
            .border(1.dp, SysBorderStrong, RoundedCornerShape(3.dp))
            .semantics { contentDescription = contentDescriptionText }
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val w = size.width
            val h = size.height

            fun continent(color: Color, vararg pts: Pair<Float, Float>) {
                if (pts.isEmpty()) return
                val p = Path().apply {
                    moveTo(pts[0].first * w, pts[0].second * h)
                    for (i in 1 until pts.size) {
                        lineTo(pts[i].first * w, pts[i].second * h)
                    }
                    close()
                }
                drawPath(p, color)
            }

            // North America (Canada red, USA yellow, Alaska green, Mexico teal)
            continent(Color(0xFF2E7D32), 0.04f to 0.14f, 0.13f to 0.10f, 0.14f to 0.25f, 0.06f to 0.27f)
            continent(Color(0xFFEF5350), 0.11f to 0.10f, 0.25f to 0.08f, 0.28f to 0.26f, 0.12f to 0.28f)
            continent(Color(0xFFFDD835), 0.12f to 0.28f, 0.26f to 0.26f, 0.24f to 0.42f, 0.14f to 0.40f)
            continent(Color(0xFF26A69A), 0.15f to 0.40f, 0.22f to 0.41f, 0.21f to 0.52f, 0.17f to 0.48f)

            // Greenland
            continent(Color(0xFF8E24AA), 0.28f to 0.04f, 0.37f to 0.03f, 0.35f to 0.18f, 0.29f to 0.16f)

            // South America
            continent(Color(0xFF43A047), 0.23f to 0.54f, 0.31f to 0.56f, 0.34f to 0.72f, 0.25f to 0.72f)
            continent(Color(0xFFFB8C00), 0.25f to 0.72f, 0.31f to 0.72f, 0.28f to 0.94f, 0.24f to 0.88f)

            // Europe
            continent(Color(0xFF1E88E5), 0.44f to 0.14f, 0.54f to 0.12f, 0.55f to 0.28f, 0.44f to 0.30f)
            continent(Color(0xFFE53935), 0.45f to 0.24f, 0.52f to 0.24f, 0.51f to 0.34f, 0.43f to 0.33f)

            // Africa
            continent(Color(0xFFFBC02D), 0.42f to 0.37f, 0.55f to 0.37f, 0.58f to 0.52f, 0.41f to 0.52f)
            continent(Color(0xFF4CAF50), 0.45f to 0.52f, 0.57f to 0.52f, 0.55f to 0.70f, 0.48f to 0.68f)
            continent(Color(0xFF00ACC1), 0.48f to 0.68f, 0.55f to 0.69f, 0.52f to 0.84f, 0.49f to 0.80f)

            // Russia / Northern Asia
            continent(Color(0xFFD32F2F), 0.55f to 0.08f, 0.88f to 0.12f, 0.85f to 0.32f, 0.55f to 0.30f)
            // Middle East & South Asia (including Bangladesh / India highlight)
            continent(Color(0xFF00897B), 0.56f to 0.30f, 0.66f to 0.32f, 0.65f to 0.48f, 0.57f to 0.44f)
            continent(Color(0xFF7CB342), 0.66f to 0.34f, 0.75f to 0.34f, 0.73f to 0.54f, 0.67f to 0.48f)
            // East Asia / China
            continent(Color(0xFFF9A825), 0.72f to 0.28f, 0.85f to 0.29f, 0.82f to 0.48f, 0.72f to 0.44f)
            // SE Asia islands
            continent(Color(0xFF8E24AA), 0.76f to 0.53f, 0.86f to 0.55f, 0.84f to 0.64f, 0.75f to 0.60f)

            // Australia
            continent(Color(0xFFFB8C00), 0.79f to 0.69f, 0.91f to 0.68f, 0.90f to 0.86f, 0.80f to 0.84f)
        }
    }
}

@Composable
fun TransactionDataGrid(
    records: List<RechargeRecord>,
    onRowClick: (RechargeRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val hScroll = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(2.dp))
            .background(SysInputWhite)
            .border(1.dp, SysBorderStrong, RoundedCornerShape(2.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(hScroll)
        ) {
            Column(modifier = Modifier.fillMaxHeight()) {
                // Header Row
                Row(
                    modifier = Modifier
                        .background(SysTableHeader)
                        .height(32.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GridHeaderCell("ID No.", 58.dp)
                    GridHeaderCell("Number", 108.dp)
                    GridHeaderCell("Amount", 62.dp)
                    GridHeaderCell("Status", 66.dp)
                    GridHeaderCell("Time", 92.dp)
                    GridHeaderCell("Type", 72.dp)
                    GridHeaderCell("Transaction ID", 148.dp)
                    GridHeaderCell("MNO", 86.dp)
                }
                HorizontalDivider(color = SysBorderStrong, thickness = 1.dp)

                if (records.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .width(692.dp)
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No transactions yet. Enter Mobile No. & Taka and tap SEND.",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 13.sp,
                            color = SysTextHint
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .width(692.dp)
                            .fillMaxHeight()
                    ) {
                        itemsIndexed(records, key = { idx, r -> "${r.idNo}_$idx" }) { index, record ->
                            val rowBg = if (index % 2 == 0) SysInputWhite else SysTableAltRow
                            val isSuccess = record.status.equals("Success", ignoreCase = true)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(30.dp)
                                    .background(rowBg)
                                    .clickable { onRowClick(record) }
                                    .testTag("record_row_${record.idNo}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GridBodyCell(record.idNo.toString(), 58.dp)
                                GridBodyCell(record.number, 108.dp)
                                GridBodyCell(record.amount.toString(), 62.dp)
                                GridBodyCell(
                                    text = record.status,
                                    width = 66.dp,
                                    color = if (isSuccess) SysStatusGreen else SysStatusRed,
                                    bold = true
                                )
                                GridBodyCell(record.time, 92.dp)
                                GridBodyCell(record.type, 72.dp)
                                GridBodyCell(record.transactionId, 148.dp)
                                GridBodyCell(record.mno, 86.dp)
                            }
                            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 0.75.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GridHeaderCell(text: String, width: Dp) {
    Row(
        modifier = Modifier
            .width(width)
            .fillMaxHeight(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = SysTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(SysBorder)
        )
    }
}

@Composable
private fun GridBodyCell(
    text: String,
    width: Dp,
    color: Color = SysTextPrimary,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier
            .width(width)
            .fillMaxHeight(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
            fontSize = 11.5.sp,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(Color(0xFFE6ECF2))
        )
    }
}

@Composable
fun OffersGridPanel(
    offers: List<OperatorOffer>,
    selectedMnoFilter: MnoOperator?,
    onFilterChange: (MnoOperator?) -> Unit,
    onFillOffer: (OperatorOffer) -> Unit,
    onSendOffer: (OperatorOffer) -> Unit,
    modifier: Modifier = Modifier
) {
    val filtered = remember(offers, selectedMnoFilter) {
        if (selectedMnoFilter == null || selectedMnoFilter == MnoOperator.AUTO) {
            offers
        } else {
            offers.filter { it.mno == selectedMnoFilter }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(2.dp))
            .background(SysInputWhite)
            .border(1.dp, SysBorderStrong, RoundedCornerShape(2.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedMnoFilter == null,
                onClick = { onFilterChange(null) },
                label = { Text("All MNO") }
            )
            MnoOperator.entries.filter { it != MnoOperator.AUTO }.forEach { mno ->
                FilterChip(
                    selected = selectedMnoFilter == mno,
                    onClick = { onFilterChange(mno) },
                    label = { Text(mno.shortName) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            items(filtered, key = { it.id }) { offer ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(SysPanelSurface)
                        .border(1.dp, SysBorder, RoundedCornerShape(4.dp))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(3.dp),
                                color = SysMainViewBlue
                            ) {
                                Text(
                                    text = offer.mno.shortName,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = SysTextPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = offer.title,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = SysTextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${offer.details} · Validity: ${offer.validity}",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.sp,
                            color = SysTextHint
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onFillOffer(offer) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("${offer.priceTaka} Tk", fontSize = 12.sp)
                        }
                        Button(
                            onClick = { onSendOffer(offer) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SysTitleBlue),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bolt,
                                contentDescription = "Send offer",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("Send", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
