package it.dnd.scheda.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.dnd.scheda.domain.rules.CharacterRules
import it.dnd.scheda.domain.rules.ConditionInfo
import it.dnd.scheda.domain.rules.DND_CONDITIONS
import it.dnd.scheda.ui.theme.AppColors

@Composable
fun HpDamageOrHealDialog(
    hpCurrent: Int,
    hpMax: Int,
    tempHp: Int,
    title: String = "Punti Ferita",
    setTempHpLabel: String = "AGGIUNGI COME PF TEMPORANEI",
    onDismiss: () -> Unit,
    onApplyDamage: (Int) -> Unit,
    onApplyHeal: (Int) -> Unit,
    onSetTempHp: (Int) -> Unit
) {
    var amountText by remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.Card,
        title = {
            Text(
                text = title,
                color = AppColors.Text,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Attuali: $hpCurrent / $hpMax",
                        color = AppColors.Muted,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Temporanei: $tempHp",
                        color = if (tempHp > 0) AppColors.Teal else AppColors.Muted,
                        fontSize = 13.sp,
                        fontWeight = if (tempHp > 0) FontWeight.Bold else FontWeight.Normal
                    )
                }

                AppTextField(
                    label = "Quantità",
                    value = amountText,
                    onValueChange = { amountText = it },
                    isNumber = true
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SmallActionButton(
                        label = "DANNI (−)",
                        color = AppColors.RedAccent,
                        onClick = {
                            val amount = maxOf(0, amountText.trim().toIntOrNull() ?: 0)
                            onApplyDamage(amount)
                        },
                        modifier = Modifier.weight(1f),
                        height = 42.dp
                    )
                    SmallActionButton(
                        label = "GUARISCI (+)",
                        color = AppColors.Teal,
                        onClick = {
                            val amount = maxOf(0, amountText.trim().toIntOrNull() ?: 0)
                            onApplyHeal(amount)
                        },
                        modifier = Modifier.weight(1f),
                        height = 42.dp
                    )
                }

                SmallActionButton(
                    label = setTempHpLabel,
                    color = AppColors.Gold,
                    onClick = {
                        val amount = maxOf(0, amountText.trim().toIntOrNull() ?: 0)
                        onSetTempHp(amount)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    height = 42.dp
                )

                if (tempHp > 0) {
                    SmallActionButton(
                        label = "AZZERA PF TEMPORANEI",
                        color = AppColors.Muted,
                        onClick = { onSetTempHp(0) },
                        modifier = Modifier.fillMaxWidth(),
                        height = 38.dp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("CHIUDI", color = AppColors.Muted)
            }
        }
    )
}

@Composable
fun TempAcDialog(
    baseAc: Int,
    currentBonus: Int,
    currentNote: String,
    showFullQuickEffects: Boolean = true,
    onDismiss: () -> Unit,
    onSave: (Int, String) -> Unit
) {
    var bonus by remember { mutableIntStateOf(currentBonus) }
    var note by remember { mutableStateOf(currentNote) }

    FormDialog(
        title = "Modifica temporanea CA",
        onDismiss = onDismiss,
        onSave = { onSave(bonus.coerceIn(-20, 30), note.trim()) }
    ) {
        Text(
            text = "CA base: $baseAc  ·  CA totale: ${baseAc + bonus}",
            color = AppColors.Text,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.CardLight, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = "Modificatore temporaneo",
                color = AppColors.Text,
                fontSize = 13.sp,
                modifier = Modifier.weight(1f)
            )
            StepIconButton("−", AppColors.Muted, size = 34.dp, onClick = {
                if (bonus > -20) bonus--
            })
            Text(
                text = CharacterRules.formatModifier(bonus),
                color = when {
                    bonus > 0 -> AppColors.Teal
                    bonus < 0 -> AppColors.RedAccent
                    else -> AppColors.Text
                },
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(52.dp)
            )
            StepIconButton("+", AppColors.Gold, size = 34.dp, onClick = {
                if (bonus < 30) bonus++
            })
        }

        Spacer(Modifier.height(10.dp))

        if (showFullQuickEffects) {
            Text(
                text = "EFFETTI RAPIDI",
                color = AppColors.Gold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 6.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
            ) {
                SmallActionButton(
                    label = "+2 Scudo della fede",
                    color = AppColors.Teal,
                    onClick = {
                        bonus = 2
                        note = "Scudo della fede"
                    },
                    modifier = Modifier.weight(1f),
                    height = 38.dp
                )
                SmallActionButton(
                    label = "+2 Mezza copertura",
                    color = AppColors.Teal,
                    onClick = {
                        bonus = 2
                        note = "Mezza copertura"
                    },
                    modifier = Modifier.weight(1f),
                    height = 38.dp
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
            ) {
                SmallActionButton(
                    label = "+5 Scudo",
                    color = AppColors.Gold,
                    onClick = {
                        bonus = 5
                        note = "Scudo"
                    },
                    modifier = Modifier.weight(1f),
                    height = 38.dp
                )
                SmallActionButton(
                    label = "Azzera (0)",
                    color = AppColors.Muted,
                    onClick = {
                        bonus = 0
                        note = ""
                    },
                    modifier = Modifier.weight(1f),
                    height = 38.dp
                )
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
            ) {
                SmallActionButton(
                    label = "+2 Scudo della fede",
                    color = AppColors.Teal,
                    onClick = {
                        bonus = 2
                        note = "Scudo della fede"
                    },
                    modifier = Modifier.weight(1f),
                    height = 38.dp
                )
                SmallActionButton(
                    label = "Azzera (0)",
                    color = AppColors.Muted,
                    onClick = {
                        bonus = 0
                        note = ""
                    },
                    modifier = Modifier.weight(1f),
                    height = 38.dp
                )
            }
        }

        AppTextField(
            label = if (showFullQuickEffects) "Nota (facoltativa, es. Scudo della fede)" else "Nota (facoltativa)",
            value = note,
            onValueChange = { note = it }
        )
    }
}

@Composable
fun ConditionsSelectionDialog(
    activeConditions: List<String>,
    title: String = "Condizioni",
    headerText: (Int) -> String = { count -> "Seleziona le condizioni attive sul personaggio ($count):" },
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    var selectedConditions by remember { mutableStateOf(activeConditions.toSet()) }
    var inspectCondition by remember { mutableStateOf<ConditionInfo?>(null) }

    FormDialog(
        title = title,
        onDismiss = onDismiss,
        onSave = {
            val ordered = DND_CONDITIONS
                .map { it.name }
                .filter { it in selectedConditions }
            onSave(ordered)
        }
    ) {
        Text(
            text = headerText(selectedConditions.size),
            color = AppColors.Muted,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DND_CONDITIONS.forEach { condition ->
                val isSelected = condition.name in selectedConditions

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) AppColors.CardEquipped else AppColors.CardLight,
                    border = if (isSelected) BorderStroke(1.dp, AppColors.RedAccent) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedConditions = if (isSelected) {
                                selectedConditions - condition.name
                            } else {
                                selectedConditions + condition.name
                            }
                        }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { checked ->
                                selectedConditions = if (checked) {
                                    selectedConditions + condition.name
                                } else {
                                    selectedConditions - condition.name
                                }
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = AppColors.RedAccent,
                                uncheckedColor = AppColors.Muted,
                                checkmarkColor = AppColors.Bg
                            )
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = condition.name,
                                color = if (isSelected) AppColors.RedAccent else AppColors.Text,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Mostra tutto",
                                color = AppColors.Teal,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { inspectCondition = condition }
                                    .padding(top = 2.dp, bottom = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    inspectCondition?.let { cond ->
        DetailsOverlayDialog(
            title = cond.name,
            subtitle = if (cond.name in selectedConditions) "Condizione attiva" else "Condizione · D&D 5e 2014",
            metadata = emptyList(),
            description = cond.effect,
            onDismiss = { inspectCondition = null }
        )
    }
}
