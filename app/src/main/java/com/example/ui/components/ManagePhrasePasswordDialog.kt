package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.auth.AuthManager
import com.example.data.WalletRepository
import com.example.ui.theme.*

@Composable
fun ManagePhrasePasswordDialog(
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  val currentUser by AuthManager.currentUser.collectAsState()
  val isPhraseLocked by WalletRepository.isPhraseLocked.collectAsState()
  val hasProtectionPassword by WalletRepository.hasPhraseProtectionPassword.collectAsState()

  var mode by remember { mutableStateOf(if (isPhraseLocked && hasProtectionPassword) "unlock" else "change") }
  var currentPasswordInput by remember { mutableStateOf("") }
  var newPasswordInput by remember { mutableStateOf("") }
  var confirmPasswordInput by remember { mutableStateOf("") }
  var unlockPasswordInput by remember { mutableStateOf("") }

  var showCurrentPassword by remember { mutableStateOf(false) }
  var showNewPassword by remember { mutableStateOf(false) }
  var showUnlockPassword by remember { mutableStateOf(false) }

  var errorMessage by remember { mutableStateOf<String?>(null) }
  var successMessage by remember { mutableStateOf<String?>(null) }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = Color.White,
      border = BorderStroke(1.dp, BlueprintBorder),
      modifier = Modifier
        .fillMaxWidth(0.92f)
        .padding(16.dp)
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(20.dp)
          .verticalScroll(rememberScrollState())
      ) {
        // Header
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
              color = if (isPhraseLocked) UrkundeGoldBg else SignalGreenLight,
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.size(36.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = if (isPhraseLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                  contentDescription = null,
                  tint = if (isPhraseLocked) UrkundeGoldDark else SignalGreen,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "Phrasen-Schutzpasswort",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = BlueprintNavy
              )
              Text(
                text = if (isPhraseLocked) "12-Wort Recovery Phrasen sind GESPERRT" else "12-Wort Recovery Phrasen sind ENTSPERRT",
                fontSize = 11.sp,
                color = if (isPhraseLocked) UrkundeGoldDark else SignalGreen,
                fontWeight = FontWeight.Medium
              )
            }
          }

          IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Default.Close, contentDescription = "Schließen", tint = TextSecondary)
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Tab Selector between Unlock and Change/Create
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(Slate50, RoundedCornerShape(8.dp))
            .padding(4.dp),
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Surface(
            color = if (mode == "change") BlueprintNavy else Color.Transparent,
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier
              .weight(1f)
              .height(34.dp),
            onClick = {
              mode = "change"
              errorMessage = null
              successMessage = null
            }
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = if (hasProtectionPassword) "Passwort bearbeiten" else "Passwort erstellen",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (mode == "change") Color.White else TextSecondary
              )
            }
          }

          Surface(
            color = if (mode == "unlock") BlueprintNavy else Color.Transparent,
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier
              .weight(1f)
              .height(34.dp),
            onClick = {
              mode = "unlock"
              errorMessage = null
              successMessage = null
            }
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = if (isPhraseLocked) "Phrasen entsperren" else "Phrasen sperren",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (mode == "unlock") Color.White else TextSecondary
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Error and Success Feedback
        if (errorMessage != null) {
          Surface(
            color = Color(0xFFFEF2F2),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 12.dp)
          ) {
            Text(
              text = errorMessage!!,
              color = Color(0xFFB91C1C),
              fontSize = 11.sp,
              modifier = Modifier.padding(10.dp)
            )
          }
        }

        if (successMessage != null) {
          Surface(
            color = SignalGreenLight,
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, SignalGreen),
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 12.dp)
          ) {
            Text(
              text = successMessage!!,
              color = SignalGreen,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(10.dp)
            )
          }
        }

        if (mode == "change") {
          // Password create / edit form
          Text(
            text = "Mit diesem Passwort wird der 12-Wort PBKDF2/AES-Keystore geschützt. Ohne dieses Passwort kann niemand deine Phrasen einsehen oder exportieren.",
            fontSize = 11.sp,
            color = TextSecondary,
            lineHeight = 15.sp
          )

          Spacer(modifier = Modifier.height(12.dp))

          if (hasProtectionPassword) {
            OutlinedTextField(
              value = currentPasswordInput,
              onValueChange = {
                currentPasswordInput = it
                errorMessage = null
              },
              label = { Text("Bisheriges Phrasen-Passwort", fontSize = 11.sp) },
              modifier = Modifier.fillMaxWidth(),
              singleLine = true,
              visualTransformation = if (showCurrentPassword) VisualTransformation.None else PasswordVisualTransformation(),
              trailingIcon = {
                IconButton(onClick = { showCurrentPassword = !showCurrentPassword }) {
                  Icon(
                    imageVector = if (showCurrentPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                  )
                }
              }
            )
            Spacer(modifier = Modifier.height(10.dp))
          }

          OutlinedTextField(
            value = newPasswordInput,
            onValueChange = {
              newPasswordInput = it
              errorMessage = null
            },
            label = { Text(if (hasProtectionPassword) "Neues Phrasen-Passwort" else "Neues Passwort festlegen", fontSize = 11.sp) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = if (showNewPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
              IconButton(onClick = { showNewPassword = !showNewPassword }) {
                Icon(
                  imageVector = if (showNewPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp)
                )
              }
            }
          )

          Spacer(modifier = Modifier.height(10.dp))

          OutlinedTextField(
            value = confirmPasswordInput,
            onValueChange = {
              confirmPasswordInput = it
              errorMessage = null
            },
            label = { Text("Neues Passwort wiederholen", fontSize = 11.sp) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation()
          )

          Spacer(modifier = Modifier.height(16.dp))

          Button(
            onClick = {
              if (newPasswordInput.length < 4) {
                errorMessage = "Das neue Passwort muss mindestens 4 Zeichen lang sein."
                return@Button
              }
              if (newPasswordInput != confirmPasswordInput) {
                errorMessage = "Die Passwörter stimmen nicht überein."
                return@Button
              }

              val res = WalletRepository.setOrChangePhrasePassword(
                currentPassword = if (hasProtectionPassword) currentPasswordInput else null,
                newPassword = newPasswordInput
              )
              if (res.success) {
                successMessage = res.message
                currentPasswordInput = ""
                newPasswordInput = ""
                confirmPasswordInput = ""
                Toast.makeText(context, res.message, Toast.LENGTH_SHORT).show()
              } else {
                errorMessage = res.message
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = BlueprintNavy),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (hasProtectionPassword) "Passwort aktualisieren" else "Passwort speichern & Sperren",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold
            )
          }
        } else {
          // Unlock / Lock view
          if (isPhraseLocked) {
            Text(
              text = "Gib dein Phrasen-Passwort ein, um die 12 Wörter temporär zu entschlüsseln und einzusehen.",
              fontSize = 11.sp,
              color = TextSecondary,
              lineHeight = 15.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
              value = unlockPasswordInput,
              onValueChange = {
                unlockPasswordInput = it
                errorMessage = null
              },
              label = { Text("Phrasen-Passwort eingeben...", fontSize = 11.sp) },
              modifier = Modifier.fillMaxWidth(),
              singleLine = true,
              visualTransformation = if (showUnlockPassword) VisualTransformation.None else PasswordVisualTransformation(),
              trailingIcon = {
                IconButton(onClick = { showUnlockPassword = !showUnlockPassword }) {
                  Icon(
                    imageVector = if (showUnlockPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                  )
                }
              }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
              onClick = {
                val res = WalletRepository.unlockSeedPhrase(unlockPasswordInput)
                if (res.success) {
                  successMessage = res.message
                  unlockPasswordInput = ""
                  Toast.makeText(context, res.message, Toast.LENGTH_SHORT).show()
                } else {
                  errorMessage = res.message
                }
              },
              colors = ButtonDefaults.buttonColors(containerColor = SignalGreen),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Phrasen entsperren", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          } else {
            // Already unlocked
            Surface(
              color = SignalGreenLight,
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(12.dp)) {
                Text(
                  text = "✅ Phrasen sind aktuell entsperrt.",
                  color = SignalGreen,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold
                )
                Text(
                  text = "Du kannst die 12 Wörter jetzt in der Wallet einsehen und exportieren. Klicke unten, um sie sofort wieder sicher zu sperren.",
                  color = BlueprintNavy,
                  fontSize = 11.sp,
                  modifier = Modifier.padding(top = 4.dp)
                )
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
              onClick = {
                WalletRepository.lockSeedPhrase()
                successMessage = "Phrasen wurden wieder sicher gesperrt."
                Toast.makeText(context, "Phrasen gesperrt", Toast.LENGTH_SHORT).show()
              },
              colors = ButtonDefaults.buttonColors(containerColor = BlueprintNavy),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Phrasen jetzt sperren", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}
