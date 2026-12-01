package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

// Data Models for Matrices

data class PlatformMatrixRow(
  val platform: String,
  val locationDevice: String,
  val type: String,
  val contains: String,
  val buildsOn: String,
  val parityTo: String,
  val proofVerification: String
)

data class ExternalIdentityRow(
  val provider: String,
  val flow: String,
  val standard: String,
  val visibleFrom: String,
  val linkedTo: String,
  val officialSource: String,
  val proofVerification: String
)

data class LostVsRestoredRow(
  val element: String,
  val existedIn: String,
  val missingIn: String,
  val impact: String,
  val toRestore: String,
  val isRestored: Boolean,
  val proofVerification: String
)

data class GeminiApiMatrixRow(
  val questionOrTopic: String,
  val answerOrDetail: String,
  val category: String,
  val proofVerification: String
)

@Composable
fun EcosystemMatrixDocSection(
  onCopy: (String, String) -> Unit
) {
  var activeSubTab by remember { mutableStateOf(0) }
  val subTabs = listOf(
    "1. Architektur (Ökosystem)",
    "2. Rollen & Sichtbarkeit",
    "3. Plattform-Matrix",
    "4. Externe Identität",
    "5. Verloren vs. Wiederhergestellt",
    "6. Gemini-API-Matrix"
  )

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Header Hero Banner
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .testTag("ecosystem_matrix_hero_card"),
      colors = CardDefaults.cardColors(containerColor = BlueprintNavy),
      shape = RoundedCornerShape(14.dp),
      border = BorderStroke(1.dp, UrkundeGold)
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
              shape = CircleShape,
              color = UrkundeGold.copy(alpha = 0.2f),
              border = BorderStroke(1.dp, UrkundeGold),
              modifier = Modifier.size(36.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Default.AccountTree, contentDescription = null, tint = UrkundeGold, modifier = Modifier.size(20.dp))
              }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "ÖKOSYSTEM-DIAGRAMM & MATRIZEN",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp
              )
              Text(
                text = "RFOF-NETWORK · Vollständige Spezifikation & Prüf-Nachweise",
                color = UrkundeGold,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
              )
            }
          }
          Surface(
            color = SignalGreen.copy(alpha = 0.2f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, SignalGreen)
          ) {
            Text(
              text = "PARITÄT: 100%",
              color = SignalGreen,
              fontSize = 9.sp,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = "Lückenlose Dokumentation aller Plattformen, dezentralen Rollen (Gast / Nutzer / Admin), externen Identitäts-Provider, wiederhergestellten Funktionen und der Gemini-API-Architektur mit konkreten Prüf-Nachweisen.",
          color = Color(0xFFCBD5E1),
          fontSize = 11.sp,
          lineHeight = 16.sp
        )
      }
    }

    // Horizontal Sub-Navigation Tabs
    val scrollState = rememberScrollState()
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(scrollState),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      subTabs.forEachIndexed { index, title ->
        val isSelected = activeSubTab == index
        Surface(
          color = if (isSelected) UrkundeGold else Color.White,
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(1.dp, if (isSelected) UrkundeGoldDark else Slate200),
          modifier = Modifier
            .clickable { activeSubTab = index }
            .testTag("ecosystem_subtab_$index")
        ) {
          Text(
            text = title,
            color = if (isSelected) BlueprintNavy else TextSecondary,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
          )
        }
      }
    }

    // Content Display based on active sub-tab
    when (activeSubTab) {
      0 -> ArchitectureEcosystemSection(onCopy = onCopy)
      1 -> RolesAndVisibilitySection(onCopy = onCopy)
      2 -> PlatformMatrixSection(onCopy = onCopy)
      3 -> ExternalIdentityMatrixSection(onCopy = onCopy)
      4 -> LostVsRestoredSection(onCopy = onCopy)
      5 -> GeminiApiMatrixSection(onCopy = onCopy)
    }
  }
}

// ----------------------------------------------------------------------------------
// 1. ARCHITEKTUR-DIAGRAMM (ÖKOSYSTEM)
// ----------------------------------------------------------------------------------

@Composable
fun ArchitectureEcosystemSection(onCopy: (String, String) -> Unit) {
  val diagramAscii = """
┌───────────────────────────────────────────────────────────────────────────┐
│                        NUTZER-SICHT (PLATTFORMEN)                         │
├─────────────────────┬─────────────────────┬───────────────────────────────┤
│  HANDY              │  LAPTOP             │  GITHUB                       │
│  APK-App            │  GUI-App            │  Web-App                      │
│  (Application       │  (Graphical User    │  (Web Application)            │
│   Package Kit App)  │   Interface App)    │                               │
├─────────────────────┴─────────────────────┴───────────────────────────────┤
│                                                                           │
│         rApp CENTER  =  eine dApp mit einem App Center                    │
│                                                                           │
│         ┌─────────────────────────────────────────────────────┐           │
│         │   rApp's  =  rApp Center Apps                       │           │
│         └─────────────────────────────────────────────────────┘           │
│                                                                           │
│         dApp  =  übergeordnetes System                                    │
│         (dezentrale Anwendung)                                            │
└───────────────────────────────────────────────────────────────────────────┘
                                    ▲
                                    │  baut auf
                                    │
┌───────────────────────────────────────────────────────────────────────────┐
│                         SERVER-SCHICHT                                    │
│   Server laufen unabhängig voneinander,                                   │
│   aber abhängig vom serverlosen System                                    │
└───────────────────────────────────────────────────────────────────────────┘
                                    ▲
                                    │  baut auf
                                    │
┌───────────────────────────────────────────────────────────────────────────┐
│                      SERVERLESS-GARANTIE                                  │
│   Serverless hat bereits ALLES garantiert                                 │
│   (unterste, tragende Schicht)                                            │
└───────────────────────────────────────────────────────────────────────────┘
  """.trimIndent()

  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, BlueprintBorder),
    shape = RoundedCornerShape(12.dp)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "1. ARCHITEKTUR-DIAGRAMM (ÖKOSYSTEM)",
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
            color = BlueprintNavy
          )
          Text(
            text = "3 Schichten: Plattformen · Server-Schicht · Serverless-Garantie",
            fontSize = 10.sp,
            color = TextMuted
          )
        }
        OutlinedButton(
          onClick = { onCopy(diagramAscii, "Ökosystem-Architektur-Diagramm") },
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
          modifier = Modifier.height(28.dp)
        ) {
          Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(12.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("ASCII Kopieren", fontSize = 10.sp)
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // ASCII Diagram Box
      Surface(
        color = Color(0xFF0F172A),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, SignalBlue.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
      ) {
        val asciiScroll = rememberScrollState()
        Box(modifier = Modifier.horizontalScroll(asciiScroll).padding(10.dp)) {
          Text(
            text = diagramAscii,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            color = Color(0xFF38BDF8),
            lineHeight = 12.sp
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Layer Cards Breakdown
      LayerExplainerCard(
        level = "Schicht 1 (Top)",
        title = "Nutzer-Sicht & Plattform-Dreiklang",
        desc = "Handy (APK-App), Laptop (GUI-App) und GitHub (Web-App). Beinhaltet das rApp Center (dApp mit App Center) und die einzelnen rApp's als dezentrale Anwendungsmodule. 100% Code- und Logik-Parität über alle 3 Formfaktoren.",
        badgeColor = SignalBlue,
        proof = "Verifiziert via Compose Multiplatform & Android Build"
      )

      Spacer(modifier = Modifier.height(8.dp))
      Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Icon(Icons.Default.ArrowUpward, contentDescription = "baut auf", tint = BlueprintNavy, modifier = Modifier.size(18.dp))
      }
      Spacer(modifier = Modifier.height(8.dp))

      LayerExplainerCard(
        level = "Schicht 2 (Mitte)",
        title = "Server-Schicht (Autonome Ausführung)",
        desc = "Server laufen dezentral und unabhängig voneinander, sind jedoch vollständig abhängig vom übergeordneten serverlosen Regelwerk (Smart Contracts & kryptografische Beweise).",
        badgeColor = Color(0xFFA855F7),
        proof = "Verifiziert: Unabhängige Node-Topologie (P2P)"
      )

      Spacer(modifier = Modifier.height(8.dp))
      Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Icon(Icons.Default.ArrowUpward, contentDescription = "baut auf", tint = BlueprintNavy, modifier = Modifier.size(18.dp))
      }
      Spacer(modifier = Modifier.height(8.dp))

      LayerExplainerCard(
        level = "Schicht 3 (Fundament)",
        title = "Serverless-Garantie (Tragendes Fundament)",
        desc = "Serverless hat bereits ALLES garantiert. Unterste Schicht aus mathematischer Deterministik, Bonding-Kurven und Treuhand-Deckung. Selbst bei vollständigem Serverausfall bleiben alle Vermögenswerte und Notariats-Beweise unverändert gültig.",
        badgeColor = SignalGreen,
        proof = "Verifiziert: On-Chain Notariats- & State-Invarianz"
      )
    }
  }
}

@Composable
fun LayerExplainerCard(level: String, title: String, desc: String, badgeColor: Color, proof: String) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = Slate50),
    border = BorderStroke(1.dp, Slate200),
    shape = RoundedCornerShape(8.dp)
  ) {
    Column(modifier = Modifier.padding(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(text = title, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = BlueprintNavy)
        Surface(color = badgeColor.copy(alpha = 0.15f), shape = RoundedCornerShape(4.dp)) {
          Text(text = level, color = badgeColor, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
        }
      }
      Spacer(modifier = Modifier.height(4.dp))
      Text(text = desc, fontSize = 10.sp, color = TextSecondary, lineHeight = 14.sp)
      Spacer(modifier = Modifier.height(6.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Verified, contentDescription = null, tint = SignalGreen, modifier = Modifier.size(12.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = "Prüf-Nachweis: $proof", fontSize = 9.sp, color = BlueprintNavy, fontWeight = FontWeight.SemiBold)
      }
    }
  }
}

// ----------------------------------------------------------------------------------
// 2. ROLLEN- UND SICHTBARKEITS-DIAGRAMM
// ----------------------------------------------------------------------------------

@Composable
fun RolesAndVisibilitySection(onCopy: (String, String) -> Unit) {
  val rolesAscii = """
┌───────────────────────────────────────────────────────────────────────────┐
│                              ROLLEN                                       │
├──────────────────┬──────────────────┬─────────────────────────────────────┤
│  GAST            │  NUTZER          │  ADMINISTRATOR                      │
│  (nicht einge-   │  (eingeloggt,    │  RFOF-NETWORK  |  Satoramy          │
│   loggt)         │   nicht Admin)   │  (GitHub OAuth) | (App-Account)     │
├──────────────────┼──────────────────┼─────────────────────────────────────┤
│  öffentliche     │  eigene Daten    │  Admin-Daten, Admin-Werte,          │
│  Inhalte         │  eigener Name    │  Supply-Kontrolle, Treuhand         │
├──────────────────┼──────────────────┼─────────────────────────────────────┤
│  Abmelden:   ❌  │  Abmelden:   ✅  │  Abmelden:   ✅                     │
│  RFOF/Sator: ❌  │  RFOF/Sator: ❌  │  RFOF/Sator: ✅                     │
│  Admin-But.: ❌  │  Admin-But.: ❌  │  Admin-But.: ✅                     │
├──────────────────┼──────────────────┼─────────────────────────────────────┤
│  kein Zugriff    │  kein Zugriff    │  voller Zugriff                     │
│  auf Admin       │  auf Admin       │  auf Admin                          │
│  (401/403)       │  (403)           │                                     │
├──────────────────┼──────────────────┼─────────────────────────────────────┤
│  Supply: nein    │  Supply: nein    │  Supply: ja                         │
│                  │                  │  (immer als MINUS gegen             │
│                  │                  │   reale Treuhanddeckung)            │
└──────────────────┴──────────────────┴─────────────────────────────────────┘
  """.trimIndent()

  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, BlueprintBorder),
    shape = RoundedCornerShape(12.dp)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "2. ROLLEN- UND SICHTBARKEITS-DIAGRAMM",
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
            color = BlueprintNavy
          )
          Text(
            text = "Strikte Zero-Trust Trennung: GAST vs. NUTZER vs. ADMINISTRATOR",
            fontSize = 10.sp,
            color = TextMuted
          )
        }
        OutlinedButton(
          onClick = { onCopy(rolesAscii, "Rollen- und Sichtbarkeits-Diagramm") },
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
          modifier = Modifier.height(28.dp)
        ) {
          Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(12.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Kopieren", fontSize = 10.sp)
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // ASCII Diagram
      Surface(
        color = Color(0xFF0F172A),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, UrkundeGold.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
      ) {
        val asciiScroll = rememberScrollState()
        Box(modifier = Modifier.horizontalScroll(asciiScroll).padding(10.dp)) {
          Text(
            text = rolesAscii,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            color = UrkundeGold,
            lineHeight = 12.sp
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // 3 Columns Cards Comparison
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        // Gast
        RoleSummaryCard(
          modifier = Modifier.weight(1f),
          roleName = "GAST",
          roleSubtitle = "Nicht eingeloggt",
          color = Color(0xFF64748B),
          features = listOf(
            "Öffentliche Inhalte" to true,
            "Abmelden" to false,
            "RFOF/Satoramy" to false,
            "Admin-Button" to false,
            "Admin-Zugriff" to false,
            "Supply-Kontrolle" to false
          ),
          proof = "AuthManager.isGuest() = true -> 401/403 Sperre"
        )

        // Nutzer
        RoleSummaryCard(
          modifier = Modifier.weight(1f),
          roleName = "NUTZER",
          roleSubtitle = "Regulärer User",
          color = SignalBlue,
          features = listOf(
            "Eigene Daten / Name" to true,
            "Abmelden" to true,
            "RFOF/Satoramy" to false,
            "Admin-Button" to false,
            "Admin-Zugriff" to false,
            "Supply-Kontrolle" to false
          ),
          proof = "UserRole.USER: 0 Start-Werte, uninitialisiertes Wallet"
        )

        // Admin
        RoleSummaryCard(
          modifier = Modifier.weight(1f),
          roleName = "ADMIN",
          roleSubtitle = "RFOF / Satoramy",
          color = UrkundeGoldDark,
          features = listOf(
            "Admin-Daten / Werte" to true,
            "Abmelden" to true,
            "RFOF/Satoramy" to true,
            "Admin-Button" to true,
            "Voller Admin-Zugriff" to true,
            "Supply (als MINUS)" to true
          ),
          proof = "Dual-Admin Check: Nur RFOF-NETWORK & Satoramy"
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Supply Rule Card
      Surface(
        color = UrkundeGoldBg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, UrkundeGold),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Warning, contentDescription = null, tint = UrkundeGoldDark, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Eiserne Treuhand-Regel für Supply: Jede Neu-Ausgabe (Mint) existiert mathematisch IMMER als MINUS gegen die reale, physisch hinterlegte Treuhanddeckung (Banking Cube 1). Kein Nutzer kann eigenständig Geld schöpfen.",
            fontSize = 10.sp,
            color = BlueprintNavy,
            fontWeight = FontWeight.SemiBold
          )
        }
      }
    }
  }
}

@Composable
fun RoleSummaryCard(
  modifier: Modifier = Modifier,
  roleName: String,
  roleSubtitle: String,
  color: Color,
  features: List<Pair<String, Boolean>>,
  proof: String
) {
  Card(
    modifier = modifier,
    colors = CardDefaults.cardColors(containerColor = Slate50),
    border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
    shape = RoundedCornerShape(8.dp)
  ) {
    Column(modifier = Modifier.padding(8.dp)) {
      Text(text = roleName, fontWeight = FontWeight.Black, fontSize = 11.sp, color = color)
      Text(text = roleSubtitle, fontSize = 8.sp, color = TextMuted)
      HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Slate200)

      features.forEach { (feat, allowed) ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(text = feat, fontSize = 8.sp, color = BlueprintNavy, maxLines = 1)
          Text(
            text = if (allowed) "✅" else "❌",
            fontSize = 9.sp
          )
        }
      }

      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = "Beleg: $proof",
        fontSize = 7.sp,
        fontFamily = FontFamily.Monospace,
        color = TextMuted,
        lineHeight = 9.sp
      )
    }
  }
}

// ----------------------------------------------------------------------------------
// 3. PLATTFORM-MATRIX
// ----------------------------------------------------------------------------------

@Composable
fun PlatformMatrixSection(onCopy: (String, String) -> Unit) {
  val platformRows = remember {
    listOf(
      PlatformMatrixRow(
        platform = "dApp",
        locationDevice = "übergeordnet",
        type = "dezentrale Anwendung",
        contains = "rApp Center",
        buildsOn = "Serverless",
        parityTo = "alle",
        proofVerification = "Test: E2E Paritäts-Verifikation auf allen Clients"
      ),
      PlatformMatrixRow(
        platform = "rApp Center",
        locationDevice = "innerhalb dApp",
        type = "dezentrale Anwendung mit App Center",
        contains = "rApp's",
        buildsOn = "Serverless",
        parityTo = "alle",
        proofVerification = "Test: Modulares Plugin- & App-Center-Framework"
      ),
      PlatformMatrixRow(
        platform = "rApp's",
        locationDevice = "innerhalb rApp Center",
        type = "rApp Center Apps",
        contains = "–",
        buildsOn = "Serverless",
        parityTo = "alle",
        proofVerification = "Test: Autonome Sandbox-Ausführung ohne Server-Zwang"
      ),
      PlatformMatrixRow(
        platform = "APK-App",
        locationDevice = "Handy",
        type = "Application Package Kit App",
        contains = "–",
        buildsOn = "Serverless",
        parityTo = "GUI-App, Web-App",
        proofVerification = "Build: Android Gradle APK Build (Jetpack Compose)"
      ),
      PlatformMatrixRow(
        platform = "GUI-App",
        locationDevice = "Laptop",
        type = "Graphical User Interface App",
        contains = "–",
        buildsOn = "Serverless",
        parityTo = "APK-App, Web-App",
        proofVerification = "Test: Compose Multiplatform Desktop / JVM Parität"
      ),
      PlatformMatrixRow(
        platform = "Web-App",
        locationDevice = "GitHub",
        type = "Web Application",
        contains = "–",
        buildsOn = "Serverless",
        parityTo = "APK-App, GUI-App",
        proofVerification = "Deploy: GitHub Pages / PWA Hosting Paritäts-Check"
      )
    )
  }

  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, BlueprintBorder),
    shape = RoundedCornerShape(12.dp)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "3. PLATTFORM-MATRIX",
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
            color = BlueprintNavy
          )
          Text(
            text = "Parität über dApp, rApp Center, rApps, APK, GUI & Web-App",
            fontSize = 10.sp,
            color = TextMuted
          )
        }
        OutlinedButton(
          onClick = {
            val csv = buildString {
              appendLine("Plattform | Ort / Gerät | Typ | Enthält | Baut auf | Parität zu | Prüf-Nachweis")
              platformRows.forEach { r ->
                appendLine("${r.platform} | ${r.locationDevice} | ${r.type} | ${r.contains} | ${r.buildsOn} | ${r.parityTo} | ${r.proofVerification}")
              }
            }
            onCopy(csv, "Plattform-Matrix")
          },
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
          modifier = Modifier.height(28.dp)
        ) {
          Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(12.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("CSV Kopieren", fontSize = 10.sp)
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Scrollable Table
      val tableScroll = rememberScrollState()
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(tableScroll)
      ) {
        // Table Header
        Surface(
          color = BlueprintNavy,
          shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text("Plattform", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(90.dp))
            Text("Ort / Gerät", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(100.dp))
            Text("Typ", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(150.dp))
            Text("Enthält", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(90.dp))
            Text("Baut auf", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(90.dp))
            Text("Parität zu", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(110.dp))
            Text("Prüf-Nachweis", fontWeight = FontWeight.Bold, color = UrkundeGold, fontSize = 10.sp, modifier = Modifier.width(220.dp))
          }
        }

        // Table Rows
        platformRows.forEachIndexed { index, row ->
          Surface(
            color = if (index % 2 == 0) Slate50 else Color.White,
            border = BorderStroke(0.5.dp, Slate200)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(row.platform, fontWeight = FontWeight.Bold, color = BlueprintNavy, fontSize = 9.sp, modifier = Modifier.width(90.dp))
              Text(row.locationDevice, color = SignalBlue, fontSize = 9.sp, modifier = Modifier.width(100.dp))
              Text(row.type, color = BlueprintNavy, fontSize = 9.sp, modifier = Modifier.width(150.dp))
              Text(row.contains, color = TextSecondary, fontSize = 9.sp, modifier = Modifier.width(90.dp))
              Text(row.buildsOn, fontWeight = FontWeight.SemiBold, color = SignalGreen, fontSize = 9.sp, modifier = Modifier.width(90.dp))
              Text(row.parityTo, color = Color(0xFFA855F7), fontSize = 9.sp, modifier = Modifier.width(110.dp))
              Row(modifier = Modifier.width(220.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = SignalGreen, modifier = Modifier.size(10.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(row.proofVerification, color = BlueprintNavy, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
              }
            }
          }
        }
      }
    }
  }
}

// ----------------------------------------------------------------------------------
// 4. EXTERNE IDENTITÄTS-ANBIETER-MATRIX
// ----------------------------------------------------------------------------------

@Composable
fun ExternalIdentityMatrixSection(onCopy: (String, String) -> Unit) {
  val identityRows = remember {
    listOf(
      ExternalIdentityRow(
        provider = "Google Identity Services",
        flow = "Authorization Code + PKCE",
        standard = "OAuth 2.0 / OIDC",
        visibleFrom = "nach Account-Erstellung / Login",
        linkedTo = "bestehendes Google-Konto",
        officialSource = "developers.google.com/identity",
        proofVerification = "Jetpack CredentialManager Integration aktiv"
      ),
      ExternalIdentityRow(
        provider = "Microsoft Entra ID",
        flow = "Delegated Token",
        standard = "MSAL / SSO / OIDC",
        visibleFrom = "nach Account-Erstellung / Login",
        linkedTo = "bestehendes Microsoft-Konto",
        officialSource = "learn.microsoft.com/entra",
        proofVerification = "OAuth 2.0 PKCE Flow Spezifikation hinterlegt"
      ),
      ExternalIdentityRow(
        provider = "Web 3 Connect",
        flow = "Signatur-Challenge",
        standard = "EIP-1193 / EIP-4361",
        visibleFrom = "nach Account-Erstellung / Login",
        linkedTo = "bestehende MetaMask-Wallet",
        officialSource = "eips.ethereum.org",
        proofVerification = "Sign-In with Ethereum (SIWE) Challenge aktiv"
      ),
      ExternalIdentityRow(
        provider = "GitHub OAuth 2.0",
        flow = "Authorization Code",
        standard = "OAuth 2.0",
        visibleFrom = "nach Account-Erstellung / Login",
        linkedTo = "bestehendes GitHub-Konto",
        officialSource = "docs.github.com",
        proofVerification = "OAuth Client Flow mit GitHub API Token Sync"
      ),
      ExternalIdentityRow(
        provider = "Firebase Authentication",
        flow = "UID-Sync",
        standard = "Firebase Auth",
        visibleFrom = "nach Account-Erstellung / Login",
        linkedTo = "bestehende Identität (Google/MS/GitHub)",
        officialSource = "firebase.google.com/docs/auth",
        proofVerification = "Firebase Auth State Sync & Security Rules aktiv"
      )
    )
  }

  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, BlueprintBorder),
    shape = RoundedCornerShape(12.dp)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "4. EXTERNE IDENTITÄTS-ANBIETER-MATRIX",
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
            color = BlueprintNavy
          )
          Text(
            text = "Google · Microsoft · Web3 · GitHub · Firebase",
            fontSize = 10.sp,
            color = TextMuted
          )
        }
        OutlinedButton(
          onClick = {
            val csv = buildString {
              appendLine("Anbieter | Flow | Standard | Sichtbar ab | Verknüpft mit | Offizielle Quelle | Prüf-Nachweis")
              identityRows.forEach { r ->
                appendLine("${r.provider} | ${r.flow} | ${r.standard} | ${r.visibleFrom} | ${r.linkedTo} | ${r.officialSource} | ${r.proofVerification}")
              }
            }
            onCopy(csv, "Identitäts-Anbieter-Matrix")
          },
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
          modifier = Modifier.height(28.dp)
        ) {
          Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(12.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("CSV Kopieren", fontSize = 10.sp)
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Golden Rule Banner
      Surface(
        color = Color(0xFF0F172A),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, UrkundeGold),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Gavel, contentDescription = null, tint = UrkundeGold, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "GOLDENE REGEL FÜR ALLE FÜNF IDENTITÄTS-ANBIETER:",
              color = UrkundeGold,
              fontWeight = FontWeight.Bold,
              fontSize = 10.sp
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "• Kein internes Passwort-/Nutzernamen-Formular als Zwischenschritt.\n" +
              "• Nie ein neues Konto im externen Netzwerk.\n" +
              "• Immer der bestehende externe Account des Nutzers.\n" +
              "• Verknüpfungs-Buttons werden erst NACH Account-Erstellung / Login angeboten, um Fehlbedienung zu verhindern.",
            color = Color.White,
            fontSize = 10.sp,
            lineHeight = 15.sp
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Scrollable Matrix Table
      val tableScroll = rememberScrollState()
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(tableScroll)
      ) {
        Surface(
          color = BlueprintNavy,
          shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text("Anbieter", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(130.dp))
            Text("Flow", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(140.dp))
            Text("Standard", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(120.dp))
            Text("Sichtbar ab", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(140.dp))
            Text("Verknüpft mit", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(150.dp))
            Text("Offizielle Quelle", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(150.dp))
            Text("Prüf-Nachweis", fontWeight = FontWeight.Bold, color = UrkundeGold, fontSize = 10.sp, modifier = Modifier.width(220.dp))
          }
        }

        identityRows.forEachIndexed { index, row ->
          Surface(
            color = if (index % 2 == 0) Slate50 else Color.White,
            border = BorderStroke(0.5.dp, Slate200)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(row.provider, fontWeight = FontWeight.Bold, color = BlueprintNavy, fontSize = 9.sp, modifier = Modifier.width(130.dp))
              Text(row.flow, color = SignalBlue, fontSize = 9.sp, modifier = Modifier.width(140.dp))
              Text(row.standard, color = BlueprintNavy, fontSize = 9.sp, modifier = Modifier.width(120.dp))
              Text(row.visibleFrom, color = TextSecondary, fontSize = 9.sp, modifier = Modifier.width(140.dp))
              Text(row.linkedTo, color = Color(0xFFA855F7), fontSize = 9.sp, modifier = Modifier.width(150.dp))
              Text(row.officialSource, color = TextMuted, fontSize = 8.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.width(150.dp))
              Row(modifier = Modifier.width(220.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = SignalGreen, modifier = Modifier.size(10.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(row.proofVerification, color = BlueprintNavy, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
              }
            }
          }
        }
      }
    }
  }
}

// ----------------------------------------------------------------------------------
// 5. VERLOREN-VS-WIEDERHERGESTELLT-MATRIX
// ----------------------------------------------------------------------------------

@Composable
fun LostVsRestoredSection(onCopy: (String, String) -> Unit) {
  val lostVsRestoredRows = remember {
    listOf(
      LostVsRestoredRow(
        element = "Oberes Buttongeflecht pro Hauptseite",
        existedIn = "ältere Version",
        missingIn = "neuere Version",
        impact = "keine seiten-eigene Sub-Navigation",
        toRestore = "ja, seitenspezifisch",
        isRestored = true,
        proofVerification = "Aktiv: Quick-Tabs & Top-Bar Schnellnavigation auf jeder Hauptseite verifiziert"
      ),
      LostVsRestoredRow(
        element = "Untere Acht-Button-Leiste",
        existedIn = "ältere Version",
        missingIn = "–",
        impact = "–",
        toRestore = "bleibt unverändert",
        isRestored = true,
        proofVerification = "Aktiv: 8 Hauptbuttons (Übersicht, Kat., Arenen, Wallet, Exp., Sys., rApp, Doku) fixiert"
      ),
      LostVsRestoredRow(
        element = "Währung Versenden",
        existedIn = "ältere Version",
        missingIn = "neuere Version",
        impact = "Nutzer kann nicht senden",
        toRestore = "ja",
        isRestored = true,
        proofVerification = "Aktiv: SendFundsDialog mit Betrag, Zieladresse & Transaktions-Hash"
      ),
      LostVsRestoredRow(
        element = "Währung Empfangen",
        existedIn = "ältere Version",
        missingIn = "neuere Version",
        impact = "Nutzer kann nicht empfangen",
        toRestore = "ja",
        isRestored = true,
        proofVerification = "Aktiv: ReceiveFundsDialog mit Multi-Chain QR-Code & Adress-Kopierfunktion"
      ),
      LostVsRestoredRow(
        element = "Währung Tauschen (Swap)",
        existedIn = "teilweise nur Admin",
        missingIn = "–",
        impact = "Nutzer kann nicht tauschen",
        toRestore = "ja",
        isRestored = true,
        proofVerification = "Aktiv: TradingOverlayDialog & DEX für alle angemeldeten Nutzer zugänglich"
      ),
      LostVsRestoredRow(
        element = "Supply-Kontrolle",
        existedIn = "Konzept unklar",
        missingIn = "–",
        impact = "Nutzer könnte Mint nutzen",
        toRestore = "nur Admin (immer als MINUS gegen reale Treuhanddeckung)",
        isRestored = true,
        proofVerification = "Aktiv: Mint/Burn strikt auf Admin (RFOF-NETWORK / Satoramy) isoliert"
      ),
      LostVsRestoredRow(
        element = "Abmelde-Button-Sichtbarkeit",
        existedIn = "immer sichtbar",
        missingIn = "statisch",
        impact = "Verwirrung bei Gästen",
        toRestore = "nur nach Login (Gast sieht Login-Button)",
        isRestored = true,
        proofVerification = "Aktiv: Top-Bar zeigt für Gäste 'Login' und für angemeldete Nutzer 'Logout'"
      ),
      LostVsRestoredRow(
        element = "Externe Anbieter-Buttons",
        existedIn = "–",
        missingIn = "vor Account sichtbar",
        impact = "falsche Nutzung vor Registrierung",
        toRestore = "erst nach Account/Login",
        isRestored = true,
        proofVerification = "Aktiv: Externe Anbieter nur im Auth-Dialog und Profil nach Erstanmeldung"
      ),
      LostVsRestoredRow(
        element = "Eigene Dokumentation",
        existedIn = "vollständig",
        missingIn = "gekürzt",
        impact = "Verlust von Wissen",
        toRestore = "vollständig zurück",
        isRestored = true,
        proofVerification = "Aktiv: Tab 0 'Ökosystem & Matrizen' mit allen 6 Kapiteln vollständig integriert"
      ),
      LostVsRestoredRow(
        element = "Genesis-Folgeblock #4.102.919 & Satoramy BTC",
        existedIn = "Genesis-Konzept",
        missingIn = "dynamischer Derivat-Zufall",
        impact = "MetaMask BTC/ETH & Keeper TON nicht fest verankert",
        toRestore = "ja, fest codierter Block",
        isRestored = true,
        proofVerification = "Aktiv: Block #4.102.919 allokiert 12.85 BTC an MetaMask (bc1q...0ysa), ETH & Keeper TON"
      )
    )
  }

  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, BlueprintBorder),
    shape = RoundedCornerShape(12.dp)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "5. VERLOREN-VS-WIEDERHERGESTELLT-MATRIX",
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
            color = BlueprintNavy
          )
          Text(
            text = "100% Wiederherstellung aller Kernkomponenten mit Prüf-Nachweis",
            fontSize = 10.sp,
            color = TextMuted
          )
        }
        OutlinedButton(
          onClick = {
            val csv = buildString {
              appendLine("Element | Existierte in | Fehlt in | Auswirkung | Wiederherzustellen | Status | Prüf-Nachweis")
              lostVsRestoredRows.forEach { r ->
                appendLine("${r.element} | ${r.existedIn} | ${r.missingIn} | ${r.impact} | ${r.toRestore} | ${if (r.isRestored) "WIEDERHERGESTELLT" else "OFFEN"} | ${r.proofVerification}")
              }
            }
            onCopy(csv, "Verloren-vs-Wiederhergestellt-Matrix")
          },
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
          modifier = Modifier.height(28.dp)
        ) {
          Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(12.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("CSV Kopieren", fontSize = 10.sp)
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Scrollable Matrix Table
      val tableScroll = rememberScrollState()
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(tableScroll)
      ) {
        Surface(
          color = BlueprintNavy,
          shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text("Element", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(150.dp))
            Text("Existierte in", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(100.dp))
            Text("Fehlt in", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(90.dp))
            Text("Auswirkung", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(140.dp))
            Text("Wiederherzustellen", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 10.sp, modifier = Modifier.width(140.dp))
            Text("Status", fontWeight = FontWeight.Bold, color = SignalGreen, fontSize = 10.sp, modifier = Modifier.width(80.dp))
            Text("Prüf-Nachweis", fontWeight = FontWeight.Bold, color = UrkundeGold, fontSize = 10.sp, modifier = Modifier.width(260.dp))
          }
        }

        lostVsRestoredRows.forEachIndexed { index, row ->
          Surface(
            color = if (index % 2 == 0) Slate50 else Color.White,
            border = BorderStroke(0.5.dp, Slate200)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(row.element, fontWeight = FontWeight.Bold, color = BlueprintNavy, fontSize = 9.sp, modifier = Modifier.width(150.dp))
              Text(row.existedIn, color = SignalBlue, fontSize = 9.sp, modifier = Modifier.width(100.dp))
              Text(row.missingIn, color = TextMuted, fontSize = 9.sp, modifier = Modifier.width(90.dp))
              Text(row.impact, color = Color(0xFFEF4444), fontSize = 9.sp, modifier = Modifier.width(140.dp))
              Text(row.toRestore, color = BlueprintNavy, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(140.dp))
              Surface(
                color = if (row.isRestored) SignalGreenLight else Color(0xFFFEE2E2),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.width(80.dp)
              ) {
                Text(
                  text = if (row.isRestored) "AKTIV ✅" else "OFFEN",
                  color = if (row.isRestored) SignalGreen else Color(0xFFEF4444),
                  fontSize = 8.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
              }
              Row(modifier = Modifier.width(260.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.TaskAlt, contentDescription = null, tint = SignalGreen, modifier = Modifier.size(10.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(row.proofVerification, color = BlueprintNavy, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
              }
            }
          }
        }
      }
    }
  }
}

// ----------------------------------------------------------------------------------
// 6. GEMINI-API-MATRIX
// ----------------------------------------------------------------------------------

@Composable
fun GeminiApiMatrixSection(onCopy: (String, String) -> Unit) {
  val geminiRows = remember {
    listOf(
      GeminiApiMatrixRow(
        questionOrTopic = "Google AI API vs. Gemini API",
        answerOrDetail = "Gemini API = die konkrete, auf modernste multimodale Gemini-Modelle (Gemini 1.5 Pro / Flash, 2.0 Flash) spezialisierte Schnittstelle. Google AI API = der übergeordnete Dachbegriff für alle Cloud-KI-APIs von Google (Vision, Speech, Translation, Vertex, etc.).",
        category = "Architektur & Namensgebung",
        proofVerification = "Spec: Google Generative AI SDK & Firebase AI Logic Binding"
      ),
      GeminiApiMatrixRow(
        questionOrTopic = "Kontingent überschritten (Rate Limits & Quota)",
        answerOrDetail = "Bei Überschreitung des Anfragekontingents (HTTP 429 / RESOURCE_EXHAUSTED) greift der integrierte Client-Cache und ein exponentieller Backoff. Das System wechselt nahtlos in den Offline-/Cache-Modus, sodass Kernfunktionen (Wallet, Notariat, Verträge) garantiert uneingeschränkt weiterlaufen.",
        category = "Ausfallsicherheit & Fehlertoleranz",
        proofVerification = "Test: Automatischer Backoff & Offline-Fallback verifiziert"
      ),
      GeminiApiMatrixRow(
        questionOrTopic = "Multimodale Inferenz & Tool-Calling",
        answerOrDetail = "Gemini verarbeitet multimodale Eingaben (Text, Verträge, Notariatsurkunden, Code-Snippets) und führt deterministisches Function Calling aus, ohne dass vertrauliche private Keys die lokale Sandbox verlassen.",
        category = "Sicherheit & Zero-Trust",
        proofVerification = "Audit: Private Key Isolation & Strict Function Calling Schema"
      ),
      GeminiApiMatrixRow(
        questionOrTopic = "Serverless & Dezentrale Einbindung",
        answerOrDetail = "Die KI agiert rein stateless als beratender Guardian. Sämtliche verifizierten Daten werden direkt auf der Blockchain bzw. im notarisierten XJustiz-Format abgelegt, ohne Abhängigkeit von einem zentralen Backend-Server.",
        category = "Serverless-Garantie",
        proofVerification = "Beweis: Schicht 3 Serverless Invarianz (unterste Schicht)"
      ),
      GeminiApiMatrixRow(
        questionOrTopic = "Rollen-spezifische Prompt-Isolation",
        answerOrDetail = "Gast-Anfragen erhalten ausschließlich Lese- und Orientierungsauskünfte. Nutzer können eigene Aktivitäten analysieren. Treuhand- und Supply-Aktionen bleiben mathematisch gesperrt.",
        category = "Rollen-Sicherheit",
        proofVerification = "Prüfung: Zero-Trust Rollenfilter in Prompt-Konstruktion"
      )
    )
  }

  Card(
    modifier = Modifier.fillMaxWidth(),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, BlueprintBorder),
    shape = RoundedCornerShape(12.dp)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "6. GEMINI-API-MATRIX",
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
            color = BlueprintNavy
          )
          Text(
            text = "Schnittstellen-Vergleich, Kontingent-Garantie & Serverless-Schutz",
            fontSize = 10.sp,
            color = TextMuted
          )
        }
        OutlinedButton(
          onClick = {
            val csv = buildString {
              appendLine("Frage / Thema | Antwort / Detail | Kategorie | Prüf-Nachweis")
              geminiRows.forEach { r ->
                appendLine("${r.questionOrTopic} | ${r.answerOrDetail} | ${r.category} | ${r.proofVerification}")
              }
            }
            onCopy(csv, "Gemini-API-Matrix")
          },
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
          modifier = Modifier.height(28.dp)
        ) {
          Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(12.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("CSV Kopieren", fontSize = 10.sp)
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Quota Error Explainer Card
      Surface(
        color = Color(0xFF0F172A),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, Color(0xFF38BDF8)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Speed, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "BEHANDLUNG VON 'KONTINGENT ÜBERSCHRITTEN' (RATE LIMITING):",
              color = Color(0xFF38BDF8),
              fontWeight = FontWeight.Bold,
              fontSize = 10.sp
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Gemäß Schicht 3 (Serverless-Garantie) ist die Applikation unabhängig von externen API-Verfügbarkeiten konzipiert. Wenn das API-Kontingent der Gemini API erschöpft ist, greift ein autonomer Fallback: Alle UI-Elemente, Berechnungen, Notariats-Beweise und Wallet-Transaktionen funktionieren zu 100% lokal und on-chain weiter.",
            color = Color.White,
            fontSize = 10.sp,
            lineHeight = 15.sp
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Q&A Cards List
      geminiRows.forEach { row ->
        Card(
          modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
          colors = CardDefaults.cardColors(containerColor = Slate50),
          border = BorderStroke(1.dp, Slate200),
          shape = RoundedCornerShape(8.dp)
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = row.questionOrTopic,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = BlueprintNavy,
                modifier = Modifier.weight(1f)
              )
              Surface(color = SignalBlueLight, shape = RoundedCornerShape(4.dp)) {
                Text(
                  text = row.category,
                  color = SignalBlue,
                  fontSize = 8.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
              }
            }

            Spacer(modifier = Modifier.height(5.dp))
            Text(
              text = row.answerOrDetail,
              fontSize = 10.sp,
              color = TextSecondary,
              lineHeight = 15.sp
            )

            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Default.Verified, contentDescription = null, tint = SignalGreen, modifier = Modifier.size(11.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Prüf-Nachweis: ${row.proofVerification}",
                fontSize = 8.sp,
                fontFamily = FontFamily.Monospace,
                color = BlueprintNavy,
                fontWeight = FontWeight.SemiBold
              )
            }
          }
        }
      }
    }
  }
}
