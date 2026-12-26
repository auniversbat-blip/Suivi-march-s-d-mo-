package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.state.MainUiState
import com.example.ui.theme.CyanSecondary
import com.example.ui.theme.CyanSoft
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.NavySoft
import com.example.ui.theme.OrangeSoft
import com.example.ui.theme.OrangeTertiary
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusGreenBg
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.DateUtils
import com.example.util.DemoDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    uiState: MainUiState,
    onUpdateReferenceDate: (DemoDate) -> Unit,
    onUpdateReportHeaders: (String, String) -> Unit,
    onResetDemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    var orgLabel by remember { mutableStateOf(uiState.preferences.organizationLabel) }
    var authorLabel by remember { mutableStateOf(uiState.preferences.authorLabel) }
    var showRefDatePicker by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.preferences.organizationLabel, uiState.preferences.authorLabel) {
        orgLabel = uiState.preferences.organizationLabel
        authorLabel = uiState.preferences.authorLabel
    }

    if (showRefDatePicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = uiState.referenceDate.toUtcMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showRefDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let {
                            onUpdateReferenceDate(DateUtils.fromUtcMillis(it))
                        }
                        showRefDatePicker = false
                    }
                ) {
                    Text("Valider", color = NavyPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRefDatePicker = false }) {
                    Text("Annuler", color = TextSecondary)
                }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (showResetDialog) {
        ConfirmActionDialog(
            title = "Réinitialiser la démo ?",
            message = "Toutes vos modifications et ajouts seront remplacés par les 6 marchés fictifs d'origine et la date de référence 15/06/2099.",
            confirmLabel = "Réinitialiser",
            onConfirm = {
                showResetDialog = false
                onResetDemo()
            },
            onDismiss = { showResetDialog = false }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("settings_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyPrimary)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp)
            ) {
                Text(
                    text = "Paramètres",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Text(
                    text = "Configuration locale (Room & DataStore)",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(OrangeTertiary)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Section Réinitialiser la démo
            item {
                SettingsCard(
                    title = "Données de démonstration",
                    icon = Icons.Rounded.Storage,
                    iconBg = StatusRedBg,
                    iconTint = StatusRed
                ) {
                    Text(
                        text = "Actuellement : ${uiState.allMarches.size} marché(s) enregistrés localement sur cet appareil.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Ce bouton restaure exactement les 6 marchés fictifs d'origine et leurs checklists.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { showResetDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("reset_demo_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StatusRed,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Réinitialiser la démo", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Section Date de référence
            item {
                SettingsCard(
                    title = "Date de référence du suivi",
                    icon = Icons.Rounded.CalendarMonth,
                    iconBg = CyanSoft,
                    iconTint = CyanSecondary
                ) {
                    Text(
                        text = "Les badges « Retard X j » comparent la date d'expiration (OS + délai) à cette date. La valeur par défaut 15/06/2099 correspond au jeu démo fictif 2098–2099.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = NavySoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Date active",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = uiState.referenceDate.toFr(),
                                style = MaterialTheme.typography.titleMedium,
                                color = NavyPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showRefDatePicker = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("pick_ref_date_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, CyanSecondary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyanSecondary)
                        ) {
                            Text("Modifier", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { onUpdateReferenceDate(DemoDate.DEFAULT_DEMO_REF) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("restore_ref_date_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.4f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = NavyPrimary)
                        ) {
                            Text("15/06/2099", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            // Section En-tête du rapport (DataStore)
            item {
                SettingsCard(
                    title = "En-tête du rapport (DataStore)",
                    icon = Icons.Rounded.Save,
                    iconBg = NavySoft,
                    iconTint = NavyPrimary
                ) {
                    OutlinedTextField(
                        value = orgLabel,
                        onValueChange = { orgLabel = it },
                        label = { Text("Intitulé d'organisation (fictif)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanSecondary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_org_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = authorLabel,
                        onValueChange = { authorLabel = it },
                        label = { Text("Rédacteur / Service (fictif)") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyanSecondary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_author_input")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onUpdateReportHeaders(orgLabel, authorLabel) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_save_prefs_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NavyPrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Enregistrer les préférences", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Section À propos / Hors ligne / Mode clair
            item {
                SettingsCard(
                    title = "Sécurité & fonctionnement",
                    icon = Icons.Rounded.Security,
                    iconBg = StatusGreenBg,
                    iconTint = StatusGreen
                ) {
                    Text(
                        text = "Fonctionnement 100 % local et autonome. Aucun backend, aucun appel réseau, aucune clé API, aucun compte utilisateur. Toutes les données sont fictives et stockées sur l'appareil (Room + DataStore).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(OrangeSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LightMode,
                                contentDescription = null,
                                tint = OrangeTertiary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "Mode clair uniquement · Bleu marine, cyan et orange",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 760.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyPrimary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}
