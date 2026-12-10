package it.dnd.scheda

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

private val CenteredButtonTextStyle = TextStyle(
    lineHeightStyle = LineHeightStyle(
        alignment = LineHeightStyle.Alignment.Center,
        trim = LineHeightStyle.Trim.Both
    )
)

@Composable
fun SectionCard(
    title: String,
    icon: String,
    accent: Color,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    actionColor: Color = accent,
    onAction: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AppColors.Card, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = icon,
                fontSize = 22.sp,
                lineHeight = 22.sp,
                color = accent,
                style = CenteredButtonTextStyle,
                modifier = Modifier.width(34.dp)
            )
            Text(
                text = title,
                fontSize = 14.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Bold,
                color = accent,
                style = CenteredButtonTextStyle,
                modifier = Modifier.weight(1f)
            )
            if (actionLabel != null && onAction != null) {
                SectionActionButton(
                    label = actionLabel,
                    color = actionColor,
                    onClick = onAction
                )
            }
        }
        HorizontalDivider(
            color = AppColors.CardLight,
            thickness = 1.dp,
            modifier = Modifier.padding(top = 10.dp, bottom = 12.dp)
        )
        content()
    }
}

@Composable
fun SmallActionButton(
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 44.dp
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        color = AppColors.CardLight,
        modifier = modifier.heightIn(min = height)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .defaultMinSize(minHeight = height)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = label,
                color = if (enabled) color else AppColors.Muted.copy(alpha = 0.5f),
                fontSize = 12.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                style = CenteredButtonTextStyle
            )
        }
    }
}

@Composable
fun SectionActionButton(
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = AppColors.CardLight,
        modifier = Modifier.height(32.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 10.dp)
        ) {
            Text(
                text = label,
                color = color,
                fontSize = 10.sp,
                lineHeight = 10.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                style = CenteredButtonTextStyle
            )
        }
    }
}

@Composable
fun StepIconButton(
    label: String,
    color: Color,
    onClick: () -> Unit,
    size: Dp = 36.dp
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = AppColors.CardLight,
        modifier = Modifier.size(size)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = label,
                color = color,
                fontSize = 15.sp,
                lineHeight = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                style = CenteredButtonTextStyle
            )
        }
    }
}

@Composable
fun CharacterPortrait(
    uriOrPath: String,
    bridge: PlatformBridge,
    size: Dp = 64.dp
) {
    val bitmap = remember(uriOrPath) { bridge.decodePortrait(uriOrPath) }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(AppColors.CardLight)
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Ritratto del personaggio",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = "✦",
                color = AppColors.Muted,
                fontSize = (size.value * 0.36f).sp,
                style = CenteredButtonTextStyle
            )
        }
    }
}

@Composable
fun ItemOptionsMenu(
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(
            onClick = { expanded = true },
            modifier = Modifier.size(34.dp)
        ) {
            Text(
                text = "⋮",
                color = AppColors.Teal,
                fontSize = 18.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Bold,
                style = CenteredButtonTextStyle
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = AppColors.Card
        ) {
            DropdownMenuItem(
                text = { Text("Modifica", color = AppColors.Text) },
                onClick = {
                    expanded = false
                    onEdit()
                }
            )
            DropdownMenuItem(
                text = { Text("Elimina", color = AppColors.RedAccent) },
                onClick = {
                    expanded = false
                    onDelete()
                }
            )
        }
    }
}

@Composable
fun AppTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    isNumber: Boolean = false
) {
    Column(modifier = modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            text = label,
            color = AppColors.Muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = if (isNumber) {
                KeyboardOptions(keyboardType = KeyboardType.Number)
            } else {
                KeyboardOptions.Default
            },
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = AppColors.CardLight,
                unfocusedContainerColor = AppColors.CardLight,
                focusedTextColor = AppColors.Text,
                unfocusedTextColor = AppColors.Text,
                focusedBorderColor = AppColors.Teal,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = AppColors.Teal
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun AppIntField(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var textValue by remember(value) { mutableStateOf(value.toString()) }
    AppTextField(
        label = label,
        value = textValue,
        onValueChange = { raw ->
            textValue = raw
            raw.trim().toIntOrNull()?.let(onValueChange)
        },
        modifier = modifier,
        singleLine = true,
        isNumber = true
    )
}

@Composable
fun DropdownSelector(
    label: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val safeIndex = selectedIndex.coerceIn(0, maxOf(0, options.lastIndex))

    Column(modifier = modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            text = label,
            color = AppColors.Muted,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Box {
            Surface(
                onClick = { expanded = true },
                shape = RoundedCornerShape(10.dp),
                color = AppColors.CardLight,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = options.getOrElse(safeIndex) { "" },
                        color = AppColors.Text,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "▾",
                        color = AppColors.Teal,
                        fontSize = 14.sp
                    )
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = AppColors.Card
            ) {
                options.forEachIndexed { idx, option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option,
                                color = if (idx == safeIndex) AppColors.Teal else AppColors.Text,
                                fontWeight = if (idx == safeIndex) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            expanded = false
                            onSelect(idx)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AppCheckRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = AppColors.Teal,
                uncheckedColor = AppColors.Muted,
                checkmarkColor = AppColors.Bg
            )
        )
        Text(
            text = label,
            color = AppColors.Text,
            fontSize = 14.sp
        )
    }
}

@Composable
fun NumberInputDialog(
    title: String,
    initialValue: Int,
    min: Int,
    max: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var rawText by remember { mutableStateOf(initialValue.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Card,
        title = { Text(title, color = AppColors.Text, fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = rawText,
                onValueChange = { rawText = it },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = AppColors.CardLight,
                    unfocusedContainerColor = AppColors.CardLight,
                    focusedTextColor = AppColors.Text,
                    unfocusedTextColor = AppColors.Text,
                    focusedBorderColor = AppColors.Teal,
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = {
                val parsed = rawText.trim().toIntOrNull() ?: initialValue
                onConfirm(parsed.coerceIn(min, max))
            }) {
                Text("SALVA", color = AppColors.Teal, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("ANNULLA", color = AppColors.Muted)
            }
        }
    )
}

@Composable
fun FormDialog(
    title: String,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onDelete: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = AppColors.Card,
            border = BorderStroke(1.dp, AppColors.CardLight),
            modifier = Modifier.fillMaxWidth().heightIn(max = 640.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = title,
                    color = AppColors.Text,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                ) {
                    content()
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (onDelete != null) {
                        TextButton(onClick = onDelete) {
                            Text("ELIMINA", color = AppColors.RedAccent, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.weight(1f))
                    }
                    TextButton(onClick = onDismiss) {
                        Text("ANNULLA", color = AppColors.Muted)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onSave,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColors.Teal,
                            contentColor = AppColors.Bg
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("SALVA", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DetailsOverlayDialog(
    title: String,
    subtitle: String,
    metadata: List<Pair<String, String>>,
    description: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = AppColors.Card,
            border = BorderStroke(1.dp, AppColors.CardLight),
            modifier = Modifier.fillMaxWidth().heightIn(max = 600.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(AppColors.Muted)
                        .align(Alignment.CenterHorizontally)
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = title,
                    color = AppColors.Text,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        color = AppColors.Teal,
                        fontSize = 13.sp,
                        fontStyle = FontStyle.Italic,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
                HorizontalDivider(
                    color = AppColors.CardLight,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                ) {
                    metadata.filter { it.second.isNotBlank() }.forEach { (label, value) ->
                        Row(modifier = Modifier.padding(bottom = 6.dp)) {
                            Text(
                                text = "$label: ",
                                color = AppColors.Text,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = value,
                                color = AppColors.Muted,
                                fontSize = 14.sp
                            )
                        }
                    }
                    if (description.isNotBlank()) {
                        if (metadata.isNotEmpty()) Spacer(Modifier.height(8.dp))
                        Text(
                            text = description.trim(),
                            color = AppColors.Text,
                            fontSize = 15.sp,
                            lineHeight = 21.sp
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                SmallActionButton(
                    label = "CHIUDI",
                    color = AppColors.Teal,
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    height = 46.dp
                )
            }
        }
    }
}

@Composable
fun AdaptiveMasonryColumns(
    blocks: List<@Composable () -> Unit>,
    maxDesktopColumns: Int = 2,
    spacing: Dp = 14.dp
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columnCount = when {
            maxWidth >= 1380.dp -> maxDesktopColumns.coerceIn(1, 3)
            maxWidth >= 900.dp -> minOf(2, maxDesktopColumns)
            else -> 1
        }

        if (columnCount == 1) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
                blocks.forEach { block -> block() }
            }
        } else {
            val buckets = List(columnCount) { mutableListOf<@Composable () -> Unit>() }
            blocks.forEachIndexed { index, block ->
                buckets[index % columnCount].add(block)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing),
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                buckets.forEach { colBlocks ->
                    Column(
                        verticalArrangement = Arrangement.spacedBy(spacing),
                        modifier = Modifier.weight(1f)
                    ) {
                        colBlocks.forEach { block -> block() }
                    }
                }
            }
        }
    }
}