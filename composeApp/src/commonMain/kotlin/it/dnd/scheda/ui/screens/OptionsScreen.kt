package it.dnd.scheda.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.dnd.scheda.domain.model.AppSettings
import it.dnd.scheda.domain.model.DistanceUnit
import it.dnd.scheda.domain.model.WeightUnit
import it.dnd.scheda.ui.components.SectionCard
import it.dnd.scheda.ui.components.SmallActionButton
import it.dnd.scheda.ui.theme.AppColors

@Composable
fun OptionsScreen(
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth()
        ) {
            Column {
                Text(
                    text = "AVVENTURE • 5E 2014",
                    color = AppColors.Teal,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp
                )

                Spacer(Modifier.height(8.dp))

                SmallActionButton(
                    label = "‹ PERSONAGGI",
                    color = AppColors.Teal,
                    onClick = onBack,
                    height = 36.dp
                )

                Text(
                    text = "Opzioni",
                    color = AppColors.Text,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 12.dp)
                )
                Text(
                    text = "Preferenze globali della scheda.",
                    color = AppColors.Muted,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                SectionCard(
                    title = "UNITÀ DI DISTANZA",
                    icon = "⌖",
                    accent = AppColors.Gold
                ) {
                    Text(
                        text = "Scegli come visualizzare e inserire velocità, portate e gittate. Internamente tutti i valori sono memorizzati in celle (1 cella = 5 piedi = 1,5 metri).",
                        color = AppColors.Muted,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DistanceUnit.entries.forEach { unit ->
                            val isSelected = settings.distanceUnit == unit
                            val example = when (unit) {
                                DistanceUnit.CELLS -> "Es. movimento standard: 6 celle · portata: 1 cella"
                                DistanceUnit.METERS -> "Es. movimento standard: 9 m · portata: 1,5 m"
                                DistanceUnit.FEET -> "Es. movimento standard: 30 ft · portata: 5 ft"
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) AppColors.CardEquipped else AppColors.CardLight,
                                border = if (isSelected) BorderStroke(1.dp, AppColors.Teal) else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onUpdateSettings(settings.copy(distanceUnit = unit))
                                    }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            onUpdateSettings(settings.copy(distanceUnit = unit))
                                        },
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = AppColors.Teal,
                                            unselectedColor = AppColors.Muted
                                        )
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = unit.label,
                                            color = if (isSelected) AppColors.Teal else AppColors.Text,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = example,
                                            color = AppColors.Muted,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                SectionCard(
                    title = "UNITÀ DI PESO",
                    icon = "⚖",
                    accent = AppColors.Teal
                ) {
                    Text(
                        text = "Scegli come visualizzare e inserire il peso degli oggetti. Internamente tutti i pesi sono memorizzati in libbre secondo la conversione di D&D (1 kg = 2 lb).",
                        color = AppColors.Muted,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        WeightUnit.entries.forEach { unit ->
                            val isSelected = settings.weightUnit == unit
                            val example = when (unit) {
                                WeightUnit.POUNDS -> "Es. spada lunga: 3 lb · armatura di piastre: 65 lb"
                                WeightUnit.KILOGRAMS -> "Es. spada lunga: 1,5 kg · armatura di piastre: 32,5 kg"
                            }

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) AppColors.CardEquipped else AppColors.CardLight,
                                border = if (isSelected) BorderStroke(1.dp, AppColors.Teal) else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onUpdateSettings(settings.copy(weightUnit = unit))
                                    }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            onUpdateSettings(settings.copy(weightUnit = unit))
                                        },
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = AppColors.Teal,
                                            unselectedColor = AppColors.Muted
                                        )
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = unit.label,
                                            color = if (isSelected) AppColors.Teal else AppColors.Text,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = example,
                                            color = AppColors.Muted,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
