package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.auth.AuthManager
import com.example.auth.UserRole
import com.example.crypto.AESEncryption
import com.example.data.WalletRepository
import com.example.model.*
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
  onNavigateToExplorer: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val currentUser by AuthManager.currentUser.collectAsState()
  val isWalletCreated by WalletRepository.isWalletCreated.collectAsState()
  val isPhraseLocked by WalletRepository.isPhraseLocked.collectAsState()
  val hasProtectionPassword by WalletRepository.hasPhraseProtectionPassword.collectAsState()
  val assets by WalletRepository.assets.collectAsState()
  val escrowState by WalletRepository.escrowState.collectAsState()
  val stakingStates by WalletRepository.stakingStates.collectAsState()
  val miningState by WalletRepository.miningState.collectAsState()
  val transactions by WalletRepository.transactions.collectAsState()
  val chainStatus by com.example.network.AlchemyMultiChainService.chainStatus.collectAsState()

  var selectedTab by remember { mutableStateOf(0) }
  val tabs = listOf(
    "Vermögen & Assets",
    "Treuhand & Escrow",
    "Mining & Staking",
    "Launchpad & DEX",
    "Staking & Mining Pools",
    "NFT Marktplatz",
    "Multi-Explorer",
    "AES-Schlüssel"
  )

  // Modal dialog states
  var showDepositDialog by remember { mutableStateOf(false) }
  var showWithdrawDialog by remember { mutableStateOf(false) }
  var showSwapDialog by remember { mutableStateOf(false) }
  var showPhrasePasswordDialog by remember { mutableStateOf(false) }
  var activeChainForAction by remember { mutableStateOf(CryptoChain.ETH) }

  val totalUsdValue = remember(assets) {
    assets.sumOf { it.usdValue }
  }

  val currencyFormat = remember {
    NumberFormat.getCurrencyInstance(Locale.GERMANY)
  }

  if (currentUser.role == UserRole.GUEST) {
    Box(
      modifier = modifier
        .fillMaxSize()
        .background(BackgroundLight)
        .testTag("wallet_screen_guest_blocked"),
      contentAlignment = Alignment.Center
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(24.dp)
      ) {
        Icon(Icons.Default.Lock, contentDescription = "Gesperrt", tint = UrkundeGold, modifier = Modifier.size(48.dp))
        Text("Treuhand- und Wallet-Zugriff gesperrt", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = BlueprintNavy)
        Text("Einsicht in Treugeber-Bestände ist ausschließlich nach Authentifizierung gestattet.", style = MaterialTheme.typography.bodySmall, color = Color.Gray, textAlign = TextAlign.Center)
      }
    }
    return
  }

  if (!isWalletCreated) {
    WalletCreationView(
      currentUser = currentUser,
      onOpenPasswordManager = { showPhrasePasswordDialog = true },
      modifier = modifier
    )
    if (showPhrasePasswordDialog) {
      com.example.ui.components.ManagePhrasePasswordDialog(
        onDismiss = { showPhrasePasswordDialog = false }
      )
    }
    return
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(BackgroundLight)
      .testTag("wallet_screen")
  ) {
    // Top Wallet Hero Card
    Surface(
      color = BlueprintNavy,
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 14.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = if (currentUser.role == UserRole.ADMIN) "ESCROW & MASTER TREUHAND WALLET" else "TREUGEBER MULTI-CHAIN WALLET",
              style = MaterialTheme.typography.labelSmall,
              color = if (currentUser.role == UserRole.ADMIN) UrkundeGold else Color(0xFF94A3B8),
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.sp
            )
            Text(
              text = currentUser.username,
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
              fontWeight = FontWeight.Black
            )
          }

          Surface(
            color = if (currentUser.role == UserRole.ADMIN) UrkundeGoldBg else SignalBlueLight,
            shape = RoundedCornerShape(4.dp)
          ) {
            Text(
              text = if (currentUser.role == UserRole.ADMIN) "ADMIN: RFOF-NETWORK" else "NUTZER (USER)",
              color = if (currentUser.role == UserRole.ADMIN) UrkundeGoldDark else SignalBlue,
              fontWeight = FontWeight.Bold,
              fontSize = 10.sp,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = currencyFormat.format(totalUsdValue),
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
          fontWeight = FontWeight.Black
        )

        Text(
          text = "Gesamtportfolio • W3Connect & Multi-Chain (MTK, BTC, ETH, TON)",
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFFCBD5E1),
          fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(6.dp)
              .background(if (chainStatus.alchemyEthConnected) SignalGreen else Color(0xFFEAB308), CircleShape)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Alchemy ETH #${chainStatus.ethBlockNumber} (${String.format("%.1f", chainStatus.ethGasPriceGwei)} Gwei) • BTC #${chainStatus.btcBlockHeight} • TON #${chainStatus.tonMasterSeqno}",
            fontSize = 9.sp,
            color = Color(0xFF94A3B8)
          )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick Phrase Protection Status & Password Action
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(Color(0x1AFFFFFF), RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = if (isPhraseLocked) Icons.Default.Lock else Icons.Default.LockOpen,
              contentDescription = null,
              tint = if (isPhraseLocked) UrkundeGold else SignalGreen,
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (isPhraseLocked) "12-Wort Phrasen: GESPERRT (Passwort-Schutz)" else "12-Wort Phrasen: ENTSPERRT",
              fontSize = 10.sp,
              color = if (isPhraseLocked) UrkundeGold else SignalGreen,
              fontWeight = FontWeight.Bold
            )
          }

          Surface(
            color = if (isPhraseLocked) UrkundeGold else SignalGreen,
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier.clickable { showPhrasePasswordDialog = true }
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                Icons.Default.Key,
                contentDescription = null,
                tint = if (isPhraseLocked) BlueprintNavy else Color.White,
                modifier = Modifier.size(11.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = if (isPhraseLocked) "Entsperren / Passwort" else "Passwort ändern",
                color = if (isPhraseLocked) BlueprintNavy else Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Action Buttons (Deposit, Withdraw, Swap, Explorer)
        // Quick Action Buttons & Top Subnav Mesh (Send, Receive, Swap, Explorer, Treasury Admin)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Button(
            onClick = {
              activeChainForAction = CryptoChain.ETH
              showWithdrawDialog = true
            },
            modifier = Modifier.testTag("wallet_send_button"),
            colors = ButtonDefaults.buttonColors(containerColor = SignalBlue),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
          ) {
            Icon(Icons.Default.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("↗️ Versenden", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }

          Button(
            onClick = {
              activeChainForAction = CryptoChain.ETH
              showDepositDialog = true
            },
            modifier = Modifier.testTag("wallet_receive_button"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
          ) {
            Icon(Icons.Default.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("↙️ Empfangen", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }

          Button(
            onClick = { showSwapDialog = true },
            modifier = Modifier.testTag("wallet_swap_button"),
            colors = ButtonDefaults.buttonColors(containerColor = UrkundeGold),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
          ) {
            Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = BlueprintNavy, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("⚡ DEX Swap", color = BlueprintNavy, fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }

          // Sovereign Treasury & Supply Button (Strictly for Admin & Creator)
          if (currentUser.role == UserRole.ADMIN || currentUser.username == "Satoramy") {
            Button(
              onClick = { selectedTab = 1 }, // Navigates to Escrow & Treasury tab
              modifier = Modifier.testTag("wallet_admin_treasury_button"),
              colors = ButtonDefaults.buttonColors(containerColor = UrkundeGoldDark),
              shape = RoundedCornerShape(8.dp),
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
              Icon(Icons.Default.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("🏛️ Sovereign Supply (Admin)", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
            }
          }

          IconButton(
            onClick = onNavigateToExplorer,
            modifier = Modifier
              .background(Color(0xFF1E293B), RoundedCornerShape(8.dp))
              .size(36.dp)
              .testTag("wallet_go_explorer_button")
          ) {
            Icon(Icons.Default.Explore, contentDescription = "Explorer", tint = UrkundeGold, modifier = Modifier.size(20.dp))
          }
        }
      }
    }

    // Tab Navigation Bar
    ScrollableTabRow(
      selectedTabIndex = selectedTab,
      containerColor = Color.White,
      contentColor = BlueprintNavy,
      edgePadding = 12.dp,
      modifier = Modifier.fillMaxWidth()
    ) {
      tabs.forEachIndexed { index, title ->
        Tab(
          selected = selectedTab == index,
          onClick = { selectedTab = index },
          text = {
            Text(
              text = title,
              fontSize = 11.sp,
              fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
            )
          }
        )
      }
    }

    // Main Tab Content
    when (selectedTab) {
      0 -> AssetsTabContent(
        assets = assets,
        isAdmin = currentUser.role == UserRole.ADMIN,
        onSelectAsset = { asset ->
          activeChainForAction = asset.chain
          showDepositDialog = true
        },
        transactions = transactions
      )
      1 -> EscrowTabContent(
        escrow = escrowState,
        isAdmin = currentUser.role == UserRole.ADMIN,
        onLockMore = {
          Toast.makeText(context, "Treuhand-Hinterlegung notariell verifiziert (§ 36 BeurkG)", Toast.LENGTH_SHORT).show()
        }
      )
      2 -> MiningStakingTabContent(
        miningState = miningState,
        stakingStates = stakingStates,
        onToggleMining = { WalletRepository.toggleMining() },
        onStake = { chain, amount ->
          if (WalletRepository.stake(chain, amount)) {
            Toast.makeText(context, "$amount ${chain.symbol} erfolgreich gestaked!", Toast.LENGTH_SHORT).show()
          } else {
            Toast.makeText(context, "Ungenügendes Guthaben!", Toast.LENGTH_SHORT).show()
          }
        }
      )
      3 -> com.example.ui.components.LaunchpadTabContent()
      4 -> com.example.ui.components.StakingMiningPoolsTabContent()
      5 -> com.example.ui.components.NftMarketplaceTabContent()
      6 -> com.example.ui.components.MultiChainExplorerTabContent()
      7 -> KeyManagementTabContent(
        seedPhrase = WalletRepository.getSeedPhrase(),
        isPhraseLocked = isPhraseLocked,
        hasProtectionPassword = hasProtectionPassword,
        onOpenPasswordManager = { showPhrasePasswordDialog = true },
        onCopy = {
          clipboardManager.setText(AnnotatedString(it))
          Toast.makeText(context, "Seed-Phrase kopiert", Toast.LENGTH_SHORT).show()
        }
      )
    }
  }

  // --- MODALS ---

  // Phrase Password Management Dialog
  if (showPhrasePasswordDialog) {
    com.example.ui.components.ManagePhrasePasswordDialog(
      onDismiss = { showPhrasePasswordDialog = false }
    )
  }

  // Deposit Dialog
  if (showDepositDialog) {
    DepositDialog(
      initialChain = activeChainForAction,
      onDismiss = { showDepositDialog = false },
      onDepositSimulate = { chain, amount ->
        WalletRepository.deposit(chain, amount, "Deposit über Wallet UI")
        showDepositDialog = false
        Toast.makeText(context, "$amount ${chain.symbol} eingezahlt!", Toast.LENGTH_SHORT).show()
      }
    )
  }

  // Withdraw Dialog
  if (showWithdrawDialog) {
    WithdrawDialog(
      initialChain = activeChainForAction,
      assets = assets,
      onDismiss = { showWithdrawDialog = false },
      onWithdraw = { chain, addr, amount ->
        val success = WalletRepository.withdraw(chain, addr, amount)
        showWithdrawDialog = false
        if (success) {
          Toast.makeText(context, "$amount ${chain.symbol} ausgezahlt an $addr", Toast.LENGTH_SHORT).show()
        } else {
          Toast.makeText(context, "Guthaben unzureichend!", Toast.LENGTH_SHORT).show()
        }
      }
    )
  }

  // Swap / Trading Dialog (including Genesis Swap)
  if (showSwapDialog) {
    com.example.ui.components.TradingOverlayDialog(
      initialTab = 0,
      onDismiss = { showSwapDialog = false }
    )
  }
}

// -------------------------------------------------------------
// ASSETS TAB
// -------------------------------------------------------------
@Composable
private fun AssetsTabContent(
  assets: List<CryptoAsset>,
  isAdmin: Boolean,
  onSelectAsset: (CryptoAsset) -> Unit,
  transactions: List<WalletTransaction>
) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "UNTERSTÜTZTE KRYPTOWÄHRUNGEN",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = BlueprintNavy
        )
        Text(
          text = if (isAdmin) "Vollständige Sovereign-Sicht" else "Nutzer-Sicht (BTC, ETH, TON)",
          style = MaterialTheme.typography.labelSmall,
          color = TextMuted,
          fontSize = 10.sp
        )
      }
    }

    items(assets) { asset ->
      AssetCard(asset = asset, onClick = { onSelectAsset(asset) })
    }

    if (!isAdmin) {
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = Slate50),
          border = BorderStroke(1.dp, BlueprintBorder),
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = UrkundeGold)
            Text(
              text = "Hinweis zur Rechtskonformität: Native MTK wird ausschließlich vom Admin (RFOF-NETWORK) im Treuhand-Speicher gehalten. Nutzer halten BTC, ETH, TON und beglaubigte NEC-Urkunden. Dadurch bleibt das Modell paragrafengetreu abgesichert.",
              style = MaterialTheme.typography.bodySmall,
              color = TextSecondary,
              fontSize = 11.sp,
              lineHeight = 15.sp
            )
          }
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = "LETZTE TRANSAKTIONEN (LEDGER)",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = BlueprintNavy
      )
    }

    items(transactions.take(5)) { tx ->
      TransactionRow(tx = tx)
    }
  }
}

@Composable
private fun AssetCard(
  asset: CryptoAsset,
  onClick: () -> Unit
) {
  val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale.GERMANY) }

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("asset_card_${asset.chain.symbol}"),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, BlueprintBorder),
    shape = RoundedCornerShape(10.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .background(asset.chain.color.copy(alpha = 0.15f), CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = asset.chain.symbol.take(3),
            color = asset.chain.color,
            fontWeight = FontWeight.Black,
            fontSize = 12.sp
          )
        }

        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = asset.chain.fullName,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = BlueprintNavy
            )
            if (asset.isRestrictedToAdmin) {
              Spacer(modifier = Modifier.width(6.dp))
              Surface(
                color = UrkundeGoldBg,
                shape = RoundedCornerShape(4.dp)
              ) {
                Text(
                  text = "ADMIN-RESERVE",
                  color = UrkundeGoldDark,
                  fontSize = 9.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
              }
            }
          }
          Text(
            text = "${currencyFormat.format(asset.usdRate)} / ${asset.chain.symbol}",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            fontSize = 11.sp
          )
          if (asset.address.isNotBlank()) {
            Text(
              text = "Adr: ${if (asset.address.length > 20) "${asset.address.take(10)}...${asset.address.takeLast(6)}" else asset.address}",
              fontSize = 9.sp,
              fontFamily = FontFamily.Monospace,
              color = SignalBlue,
              maxLines = 1
            )
          }
        }
      }

      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = "${String.format(Locale.US, "%.4f", asset.balance)} ${asset.chain.symbol}",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Black,
          color = BlueprintNavy
        )
        Text(
          text = currencyFormat.format(asset.usdValue),
          style = MaterialTheme.typography.bodySmall,
          color = TextSecondary,
          fontSize = 11.sp
        )
      }
    }
  }
}

@Composable
private fun TransactionRow(tx: WalletTransaction) {
  val typeColor = when (tx.type) {
    TxType.DEPOSIT -> SignalGreen
    TxType.WITHDRAW -> FeedbackRed
    TxType.SWAP -> SignalBlue
    TxType.STAKE -> Color(0xFF8B5CF6)
    TxType.ESCROW_LOCK -> UrkundeGold
    TxType.CERTIFICATE_MINT -> UrkundeWax
  }

  Surface(
    color = Color.White,
    shape = RoundedCornerShape(8.dp),
    border = BorderStroke(0.5.dp, BlueprintBorder),
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.weight(1f)
      ) {
        Box(
          modifier = Modifier
            .size(30.dp)
            .background(typeColor.copy(alpha = 0.12f), CircleShape),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = when (tx.type) {
              TxType.DEPOSIT -> Icons.Default.ArrowDownward
              TxType.WITHDRAW -> Icons.Default.ArrowUpward
              TxType.SWAP -> Icons.Default.SwapHoriz
              TxType.STAKE -> Icons.Default.AccountBalance
              TxType.ESCROW_LOCK -> Icons.Default.Lock
              TxType.CERTIFICATE_MINT -> Icons.Default.WorkspacePremium
            },
            contentDescription = null,
            tint = typeColor,
            modifier = Modifier.size(16.dp)
          )
        }

        Column {
          Text(
            text = tx.type.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = BlueprintNavy
          )
          Text(
            text = tx.note.ifBlank { tx.txHash.take(16) + "..." },
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = "${if (tx.type == TxType.DEPOSIT) "+" else "-"}${tx.amount} ${tx.chain.symbol}",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = typeColor
        )
        Text(
          text = "Status: Bestätigt",
          style = MaterialTheme.typography.labelSmall,
          color = SignalGreen,
          fontSize = 9.sp
        )
      }
    }
  }
}

// -------------------------------------------------------------
// TREUHAND & ESCROW TAB
// -------------------------------------------------------------
@Composable
private fun EscrowTabContent(
  escrow: EscrowContractState,
  isAdmin: Boolean,
  onLockMore: () -> Unit
) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = Slate50),
        border = BorderStroke(1.dp, BlueprintBorder),
        shape = RoundedCornerShape(10.dp)
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "UNIFIZIERTE TREUHAND-ARCHITEKTUR",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = BlueprintNavy
            )
            Surface(
              color = UrkundeGoldBg,
              shape = RoundedCornerShape(4.dp)
            ) {
              Text(
                text = escrow.status.label,
                color = UrkundeGoldDark,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          Text(
            text = "Notar-Vertrag: ${escrow.contractId} (${escrow.notarialActNumber})",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = BlueprintNavy
          )
          Text(
            text = "Rechtsgrundlage: ${escrow.legalBase}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            fontSize = 11.sp
          )
          Text(
            text = "Treuhänder: ${escrow.treuhaender}",
            style = MaterialTheme.typography.bodySmall,
            color = SignalBlue,
            fontSize = 11.sp
          )
        }
      }
    }

    item {
      Text(
        text = "HINTERLEGTE DECKUNGS-RESERVEN (100% COLLATERAL)",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = BlueprintNavy
      )
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        ReserveCard(title = "Gesperrte MTK", value = "10.000.000 MTK", subtitle = "Sovereign Vault", modifier = Modifier.weight(1f))
        ReserveCard(title = "Gedecktes BTC", value = "${escrow.backingBtc} BTC", subtitle = "Cold Storage", modifier = Modifier.weight(1f))
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        ReserveCard(title = "Gedecktes ETH", value = "${escrow.backingEth} ETH", subtitle = "Staking Escrow", modifier = Modifier.weight(1f))
        ReserveCard(title = "Gedecktes TON", value = "${escrow.backingTon} TON", subtitle = "Nominator Pool", modifier = Modifier.weight(1f))
      }
    }

    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BlueprintBorder),
        shape = RoundedCornerShape(10.dp)
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Text(
            text = "Treuhand vs. Treugeber Rechtsverhältnis",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = BlueprintNavy
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Die Wallet integriert Escrow- und Treugeber-Funktionen in einer einzigen kohärenten Architektur: Der Admin (RFOF-NETWORK) fungiert als Treuhänder der Gesamtreserven, während alle übrigen Konten als Treugeber agieren. Alle Auszahlungen und Zertifikats-Ausgaben werden kryptographisch und notariell gegengezeichnet.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            fontSize = 11.sp,
            lineHeight = 16.sp
          )

          if (isAdmin) {
            Spacer(modifier = Modifier.height(12.dp))
            Button(
              onClick = onLockMore,
              colors = ButtonDefaults.buttonColors(containerColor = BlueprintNavy),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Icon(Icons.Default.Lock, contentDescription = null, tint = UrkundeGold, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Weitere Deckung im Notariats-Tresor hinterlegen", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ReserveCard(
  title: String,
  value: String,
  subtitle: String,
  modifier: Modifier = Modifier
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, BlueprintBorder),
    shape = RoundedCornerShape(8.dp),
    modifier = modifier
  ) {
    Column(modifier = Modifier.padding(10.dp)) {
      Text(text = title, fontSize = 10.sp, color = TextMuted, fontWeight = FontWeight.Medium)
      Spacer(modifier = Modifier.height(4.dp))
      Text(text = value, fontSize = 13.sp, color = BlueprintNavy, fontWeight = FontWeight.Black)
      Text(text = subtitle, fontSize = 9.sp, color = SignalBlue)
    }
  }
}

// -------------------------------------------------------------
// MINING & STAKING TAB
// -------------------------------------------------------------
@Composable
private fun MiningStakingTabContent(
  miningState: MiningState,
  stakingStates: Map<CryptoChain, StakingState>,
  onToggleMining: () -> Unit,
  onStake: (CryptoChain, Double) -> Unit
) {
  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      // BTC Mining Section
      Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BlueprintBorder),
        shape = RoundedCornerShape(10.dp)
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(32.dp)
                  .background(CryptoChain.BTC.color.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
              ) {
                Icon(Icons.Default.Bolt, contentDescription = null, tint = CryptoChain.BTC.color, modifier = Modifier.size(18.dp))
              }
              Column {
                Text(
                  text = "BITCOIN MINING CLUSTER",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = BlueprintNavy
                )
                Text(
                  text = miningState.poolName,
                  style = MaterialTheme.typography.bodySmall,
                  color = TextMuted,
                  fontSize = 10.sp
                )
              }
            }

            Switch(
              checked = miningState.isActive,
              onCheckedChange = { onToggleMining() }
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Column {
              Text("Hashrate", fontSize = 10.sp, color = TextMuted)
              Text("${miningState.hashrateTh} TH/s", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BlueprintNavy)
            }
            Column {
              Text("Aktive Worker", fontSize = 10.sp, color = TextMuted)
              Text("${miningState.workersCount} Einheiten", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BlueprintNavy)
            }
            Column(horizontalAlignment = Alignment.End) {
              Text("Täglicher Ertrag", fontSize = 10.sp, color = TextMuted)
              Text("${miningState.dailyRewardBtc} BTC", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SignalGreen)
            }
          }
        }
      }
    }

    item {
      Text(
        text = "PROOF-OF-STAKE VALIDATOR POOLS (ETH & TON)",
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = BlueprintNavy
      )
    }

    // ETH Staking Card
    stakingStates[CryptoChain.ETH]?.let { ethStaking ->
      item {
        StakingCard(
          staking = ethStaking,
          onAddStake = { onStake(CryptoChain.ETH, 0.5) }
        )
      }
    }

    // TON Staking Card
    stakingStates[CryptoChain.TON]?.let { tonStaking ->
      item {
        StakingCard(
          staking = tonStaking,
          onAddStake = { onStake(CryptoChain.TON, 100.0) }
        )
      }
    }
  }
}

@Composable
private fun StakingCard(
  staking: StakingState,
  onAddStake: () -> Unit
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, BlueprintBorder),
    shape = RoundedCornerShape(10.dp)
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Box(
            modifier = Modifier
              .size(32.dp)
              .background(staking.chain.color.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = staking.chain.symbol,
              color = staking.chain.color,
              fontWeight = FontWeight.Black,
              fontSize = 10.sp
            )
          }
          Column {
            Text(
              text = "${staking.chain.fullName} Staking",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = BlueprintNavy
            )
            Text(
              text = staking.validatorPool,
              style = MaterialTheme.typography.bodySmall,
              color = TextMuted,
              fontSize = 10.sp
            )
          }
        }

        Surface(
          color = SignalGreenLight,
          shape = RoundedCornerShape(4.dp)
        ) {
          Text(
            text = "${staking.aprPercent}% APR",
            color = SignalGreen,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text("Gestaked", fontSize = 10.sp, color = TextMuted)
          Text("${staking.stakedAmount} ${staking.chain.symbol}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BlueprintNavy)
        }
        Column {
          Text("Erträge erwirtschaftet", fontSize = 10.sp, color = TextMuted)
          Text("+${staking.rewardsAccumulated} ${staking.chain.symbol}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SignalGreen)
        }
        OutlinedButton(
          onClick = onAddStake,
          shape = RoundedCornerShape(6.dp),
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
        ) {
          Text("+ Stake", fontSize = 11.sp)
        }
      }
    }
  }
}

// -------------------------------------------------------------
// AES KEY MANAGEMENT TAB
// -------------------------------------------------------------
@Composable
private fun KeyManagementTabContent(
  seedPhrase: List<String>,
  isPhraseLocked: Boolean,
  hasProtectionPassword: Boolean,
  onOpenPasswordManager: () -> Unit,
  onCopy: (String) -> Unit
) {
  var passphraseInput by remember { mutableStateOf("") }
  var encryptedBackupString by remember { mutableStateOf<String?>(null) }
  val context = LocalContext.current

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .padding(14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    // 1. Phrasen-Sperrstatus & Schnellaktion
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = if (isPhraseLocked) UrkundeGoldBg else SignalGreenLight),
        border = BorderStroke(1.dp, if (isPhraseLocked) UrkundeGold else SignalGreen),
        shape = RoundedCornerShape(10.dp)
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = if (isPhraseLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                contentDescription = null,
                tint = if (isPhraseLocked) UrkundeGoldDark else SignalGreen,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (isPhraseLocked) "PHRASEN GESPERRT (PASSWORT-SCHUTZ)" else "PHRASEN ENTSPERRT",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = if (isPhraseLocked) UrkundeGoldDark else SignalGreen
              )
            }

            Surface(
              color = if (hasProtectionPassword) BlueprintNavy else Color(0xFFDC2626),
              shape = RoundedCornerShape(4.dp)
            ) {
              Text(
                text = if (hasProtectionPassword) "Passwort vergeben" else "Kein Passwort",
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
              )
            }
          }

          Text(
            text = if (isPhraseLocked)
              "Deine 12-Wort Recovery Seedphrase ist mit deinem Schutzpasswort gesperrt und vor unbefugtem Zugriff geschützt."
            else
              "Die Phrasen sind aktuell im Klartext einsehbar. Du kannst dein Passwort jederzeit bearbeiten oder die Phrasen sofort wieder sperren.",
            fontSize = 11.sp,
            color = BlueprintNavy,
            lineHeight = 15.sp
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Button(
              onClick = onOpenPasswordManager,
              colors = ButtonDefaults.buttonColors(containerColor = BlueprintNavy),
              shape = RoundedCornerShape(6.dp),
              modifier = Modifier.weight(1f)
            ) {
              Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = if (isPhraseLocked) "Entsperren / Passwort" else "Passwort bearbeiten",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
              )
            }

            if (!isPhraseLocked) {
              OutlinedButton(
                onClick = {
                  WalletRepository.lockSeedPhrase()
                  Toast.makeText(context, "Phrasen wurden gesperrt", Toast.LENGTH_SHORT).show()
                },
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.weight(1f)
              ) {
                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Jetzt sperren", fontSize = 11.sp)
              }
            }
          }
        }
      }
    }

    // 2. Seed Phrase Grid
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BlueprintBorder),
        shape = RoundedCornerShape(10.dp)
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "AES-256 KRYPTOGRAPHISCHE KEYSTORE-SICHERUNG",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = BlueprintNavy
            )
            Text(
              text = if (isPhraseLocked) "🔒 Maskiert" else "🔓 Sichtbar",
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = if (isPhraseLocked) UrkundeGoldDark else SignalGreen
            )
          }

          Spacer(modifier = Modifier.height(8.dp))

          // Seed Phrase Grid (12 words)
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(Slate50, RoundedCornerShape(8.dp))
              .border(1.dp, BlueprintBorder, RoundedCornerShape(8.dp))
              .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            for (i in 0 until 4) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                for (j in 0 until 3) {
                  val index = i * 3 + j
                  val word = if (isPhraseLocked) "••••••" else seedPhrase.getOrElse(index) { "" }
                  Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(0.5.dp, BlueprintBorder),
                    modifier = Modifier.weight(1f)
                  ) {
                    Text(
                      text = "${index + 1}. $word",
                      fontSize = 11.sp,
                      color = BlueprintNavy,
                      fontWeight = FontWeight.Medium,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          if (!isPhraseLocked) {
            Button(
              onClick = { onCopy(seedPhrase.joinToString(" ")) },
              colors = ButtonDefaults.buttonColors(containerColor = BlueprintNavy),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Seed-Phrase in Zwischenablage kopieren", fontSize = 11.sp)
            }
          } else {
            OutlinedButton(
              onClick = onOpenPasswordManager,
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(14.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Passwort eingeben, um Wörter freizuschalten", fontSize = 11.sp)
            }
          }
        }
      }
    }

    // 3. Backup Card
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, BlueprintBorder),
        shape = RoundedCornerShape(10.dp)
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Text(
            text = "AES-GCM Verschlüsseltes Backup generieren",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = BlueprintNavy
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = "Erstellt ein mit AES-256 geschütztes Backup des Keystores. Nur mit dem vergebenen Passwort wiederherstellbar.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            fontSize = 11.sp
          )

          Spacer(modifier = Modifier.height(10.dp))

          OutlinedTextField(
            value = passphraseInput,
            onValueChange = { passphraseInput = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("AES Passwort vergeben...") },
            singleLine = true
          )

          Spacer(modifier = Modifier.height(10.dp))

          Button(
            onClick = {
              if (passphraseInput.isNotBlank()) {
                val encrypted = AESEncryption.encrypt(seedPhrase.joinToString(" "), passphraseInput)
                encryptedBackupString = encrypted.cipherTextBase64.take(48) + "... (AES-GCM Authenticated)"
              }
            },
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SignalBlue),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text("Verschlüsseltes Backup erzeugen", fontSize = 11.sp, fontWeight = FontWeight.Bold)
          }

          if (encryptedBackupString != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
              color = SignalGreenLight,
              shape = RoundedCornerShape(6.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                text = "Backup bereit: $encryptedBackupString",
                color = SignalGreen,
                fontSize = 11.sp,
                modifier = Modifier.padding(8.dp)
              )
            }
          }
        }
      }
    }
  }
}

// -------------------------------------------------------------
// DEPOSIT DIALOG
// -------------------------------------------------------------
@Composable
private fun DepositDialog(
  initialChain: CryptoChain,
  onDismiss: () -> Unit,
  onDepositSimulate: (CryptoChain, Double) -> Unit
) {
  var selectedChain by remember { mutableStateOf(initialChain) }
  var depositAmount by remember { mutableStateOf("0.5") }
  val clipboardManager = LocalClipboardManager.current
  val targetDepositAddress = com.example.data.WalletRepository.getAddressForChain(selectedChain)

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = Color.White,
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      Column(modifier = Modifier.padding(18.dp)) {
        Text(
          text = "EINZAHLUNG / DEPOSIT",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Black,
          color = BlueprintNavy
        )
        Text(
          text = "Krypto über externe Wallet oder W3Connect senden",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted,
          fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Chain selector chips
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          CryptoChain.entries.forEach { chain ->
            FilterChip(
              selected = selectedChain == chain,
              onClick = { selectedChain = chain },
              label = { Text(chain.symbol, fontSize = 11.sp) }
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Address Card
        Surface(
          color = Slate50,
          shape = RoundedCornerShape(8.dp),
          border = BorderStroke(1.dp, BlueprintBorder),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text("Empfangsadresse (${selectedChain.symbol}):", fontSize = 10.sp, color = TextMuted)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = targetDepositAddress,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = BlueprintNavy,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            TextButton(
              onClick = {
                clipboardManager.setText(AnnotatedString(targetDepositAddress))
              },
              contentPadding = PaddingValues(0.dp)
            ) {
              Text("Adresse kopieren", fontSize = 10.sp, color = SignalBlue)
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
          value = depositAmount,
          onValueChange = { depositAmount = it },
          label = { Text("Betrag (${selectedChain.symbol})") },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically
        ) {
          TextButton(onClick = onDismiss) {
            Text("Abbrechen")
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = {
              val amt = depositAmount.toDoubleOrNull() ?: 0.5
              onDepositSimulate(selectedChain, amt)
            },
            colors = ButtonDefaults.buttonColors(containerColor = SignalBlue)
          ) {
            Text("Einzahlung bestätigen")
          }
        }
      }
    }
  }
}

// -------------------------------------------------------------
// WITHDRAW DIALOG
// -------------------------------------------------------------
@Composable
private fun WithdrawDialog(
  initialChain: CryptoChain,
  assets: List<CryptoAsset>,
  onDismiss: () -> Unit,
  onWithdraw: (CryptoChain, String, Double) -> Unit
) {
  var selectedChain by remember { mutableStateOf(initialChain) }
  var targetAddress by remember { mutableStateOf("") }
  var withdrawAmount by remember { mutableStateOf("0.1") }

  val currentAsset = assets.find { it.chain == selectedChain }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = Color.White,
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      Column(modifier = Modifier.padding(18.dp)) {
        Text(
          text = "AUSZAHLUNG / WITHDRAW",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Black,
          color = BlueprintNavy
        )
        Text(
          text = "An externe Blockchain-Adresse überweisen",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted,
          fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Chain selector
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          CryptoChain.entries.forEach { chain ->
            FilterChip(
              selected = selectedChain == chain,
              onClick = { selectedChain = chain },
              label = { Text(chain.symbol, fontSize = 11.sp) }
            )
          }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "Verfügbar: ${currentAsset?.balance ?: 0.0} ${selectedChain.symbol}",
          fontSize = 11.sp,
          color = TextSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
          value = targetAddress,
          onValueChange = { targetAddress = it },
          label = { Text("Ziel-Adresse (z.B. 0x... oder bc1q...)") },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true
        )

        val currentUser = com.example.auth.AuthManager.currentUser.value
        val isSatoramyOrAdmin = com.example.auth.AuthManager.isAdmin || currentUser.username.equals("Satoramy", ignoreCase = true)
        if (isSatoramyOrAdmin) {
          Spacer(modifier = Modifier.height(4.dp))
          Text("Schnell-Auswahl verifizierte Adressen:", fontSize = 9.sp, color = TextMuted)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            AssistChip(
              onClick = { targetAddress = com.example.data.WalletRepository.SATORAMY_METAMASK_BTC },
              label = { Text("MetaMask BTC", fontSize = 8.sp) }
            )
            AssistChip(
              onClick = { targetAddress = com.example.data.WalletRepository.SATORAMY_METAMASK_ETH },
              label = { Text("MetaMask ETH", fontSize = 8.sp) }
            )
            AssistChip(
              onClick = { targetAddress = com.example.data.WalletRepository.SATORAMY_KEEPER_TON },
              label = { Text("Keeper TON", fontSize = 8.sp) }
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = withdrawAmount,
          onValueChange = { withdrawAmount = it },
          label = { Text("Betrag (${selectedChain.symbol})") },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically
        ) {
          TextButton(onClick = onDismiss) {
            Text("Abbrechen")
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = {
              val amt = withdrawAmount.toDoubleOrNull() ?: 0.1
              onWithdraw(selectedChain, targetAddress.ifBlank { "0xExternalVault" }, amt)
            },
            colors = ButtonDefaults.buttonColors(containerColor = BlueprintNavy)
          ) {
            Text("Auszahlen")
          }
        }
      }
    }
  }
}

// -------------------------------------------------------------
// SWAP DIALOG
// -------------------------------------------------------------
@Composable
private fun SwapDialog(
  assets: List<CryptoAsset>,
  onDismiss: () -> Unit,
  onSwap: (CryptoChain, CryptoChain, Double) -> Unit
) {
  var fromChain by remember { mutableStateOf(CryptoChain.ETH) }
  var toChain by remember { mutableStateOf(CryptoChain.BTC) }
  var swapAmount by remember { mutableStateOf("1.0") }

  val fromAsset = assets.find { it.chain == fromChain }
  val toAsset = assets.find { it.chain == toChain }

  val estimatedOutput = remember(swapAmount, fromAsset, toAsset) {
    val amt = swapAmount.toDoubleOrNull() ?: 0.0
    val fromUsd = amt * (fromAsset?.usdRate ?: 1.0)
    val toRate = toAsset?.usdRate ?: 1.0
    fromUsd / toRate
  }

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(14.dp),
      color = Color.White,
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      Column(modifier = Modifier.padding(18.dp)) {
        Text(
          text = "KRYPTO TAUSCHEN (SWAP)",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Black,
          color = BlueprintNavy
        )
        Text(
          text = "Direkter dezentraler Tausch mit Echtzeit-Kursen",
          style = MaterialTheme.typography.bodySmall,
          color = TextMuted,
          fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text("Von Krypto:", fontSize = 11.sp, color = TextMuted)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          CryptoChain.entries.forEach { chain ->
            FilterChip(
              selected = fromChain == chain,
              onClick = { fromChain = chain },
              label = { Text(chain.symbol, fontSize = 11.sp) }
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
          value = swapAmount,
          onValueChange = { swapAmount = it },
          label = { Text("Einsatz (${fromChain.symbol})") },
          modifier = Modifier.fillMaxWidth(),
          singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text("Zu Krypto:", fontSize = 11.sp, color = TextMuted)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          CryptoChain.entries.forEach { chain ->
            FilterChip(
              selected = toChain == chain,
              onClick = { toChain = chain },
              label = { Text(chain.symbol, fontSize = 11.sp) }
            )
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Surface(
          color = Slate50,
          shape = RoundedCornerShape(8.dp),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text("Geschätzter Erhalt:", fontSize = 10.sp, color = TextMuted)
            Text(
              text = "≈ ${String.format(Locale.US, "%.5f", estimatedOutput)} ${toChain.symbol}",
              fontSize = 14.sp,
              fontWeight = FontWeight.Black,
              color = SignalGreen
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically
        ) {
          TextButton(onClick = onDismiss) {
            Text("Abbrechen")
          }
          Spacer(modifier = Modifier.width(8.dp))
          Button(
            onClick = {
              val amt = swapAmount.toDoubleOrNull() ?: 1.0
              onSwap(fromChain, toChain, amt)
            },
            colors = ButtonDefaults.buttonColors(containerColor = SignalBlue)
          ) {
            Text("Jetzt Tauschen")
          }
        }
      }
    }
  }
}

// -------------------------------------------------------------
// WALLET CREATION VIEW (FÜR STANDARD-NUTZER BEI 0 WERTEN / 0 INTERAKTIONEN)
// -------------------------------------------------------------
@Composable
private fun WalletCreationView(
  currentUser: com.example.auth.UserProfile,
  onOpenPasswordManager: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var passwordInput by remember { mutableStateOf("") }
  var confirmPasswordInput by remember { mutableStateOf("") }
  var showImportField by remember { mutableStateOf(false) }
  var importWordsInput by remember { mutableStateOf("") }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(BackgroundLight)
      .testTag("wallet_screen_not_created")
  ) {
    // Top Hero Card
    Surface(
      color = BlueprintNavy,
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 14.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "TREUGEBER MULTI-CHAIN WALLET",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF94A3B8),
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.sp
            )
            Text(
              text = currentUser.username,
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
              fontWeight = FontWeight.Black
            )
          }

          Surface(
            color = SignalBlueLight,
            shape = RoundedCornerShape(4.dp)
          ) {
            Text(
              text = "NUTZER (USER)",
              color = SignalBlue,
              fontWeight = FontWeight.Bold,
              fontSize = 10.sp,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
          text = "0,00 €",
          style = MaterialTheme.typography.headlineMedium,
          color = Color.White,
          fontWeight = FontWeight.Black
        )

        Text(
          text = "Status: 0 Werte • 0 Interaktionen bei Beginn • Wallet muss noch erstellt werden",
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFFCBD5E1),
          fontSize = 11.sp
        )
      }
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = Color.White),
          border = BorderStroke(1.5.dp, BlueprintBorder),
          shape = RoundedCornerShape(12.dp)
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Surface(
                color = SignalBlueLight,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.size(40.dp)
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = SignalBlue, modifier = Modifier.size(24.dp))
                }
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = "Wallet muss noch erstellt werden",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = BlueprintNavy
                )
                Text(
                  text = "RFOF-Network: Kein Admin-Zugriff, Standard-User Status",
                  fontSize = 11.sp,
                  color = TextSecondary
                )
              }
            }

            HorizontalDivider()

            Text(
              text = "Als Standard-Nutzer startest du mit 0 Werten und 0 Interaktionen im System. Um Transaktionen empfangen oder versenden zu können, erstelle jetzt dein persönliches Multi-Chain Wallet (BTC, ETH, TON, ZON).",
              fontSize = 12.sp,
              color = BlueprintNavy,
              lineHeight = 16.sp
            )

            if (errorMessage != null) {
              Surface(
                color = Color(0xFFFEF2F2),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                modifier = Modifier.fillMaxWidth()
              ) {
                Text(
                  text = errorMessage!!,
                  color = Color(0xFFB91C1C),
                  fontSize = 11.sp,
                  modifier = Modifier.padding(8.dp)
                )
              }
            }

            if (!showImportField) {
              Text(
                text = "🔐 Passwort zum Sperren & Schützen der 12-Wort Recovery Phrasen festlegen:",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = BlueprintNavy
              )

              OutlinedTextField(
                value = passwordInput,
                onValueChange = {
                  passwordInput = it
                  errorMessage = null
                },
                label = { Text("Phrasen-Schutzpasswort (mind. 4 Zeichen)", fontSize = 11.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
              )

              OutlinedTextField(
                value = confirmPasswordInput,
                onValueChange = {
                  confirmPasswordInput = it
                  errorMessage = null
                },
                label = { Text("Passwort wiederholen", fontSize = 11.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
              )

              Spacer(modifier = Modifier.height(6.dp))

              Button(
                onClick = {
                  if (passwordInput.isNotBlank() && passwordInput.length < 4) {
                    errorMessage = "Das Passwort muss mindestens 4 Zeichen lang sein."
                    return@Button
                  }
                  if (passwordInput != confirmPasswordInput) {
                    errorMessage = "Die Passwörter stimmen nicht überein."
                    return@Button
                  }
                  val res = WalletRepository.createWalletForCurrentUser(passwordInput.ifBlank { null })
                  if (res.success) {
                    Toast.makeText(context, res.message, Toast.LENGTH_SHORT).show()
                  } else {
                    errorMessage = res.message
                  }
                },
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("create_wallet_button"),
                colors = ButtonDefaults.buttonColors(containerColor = SignalBlue),
                shape = RoundedCornerShape(8.dp)
              ) {
                Icon(Icons.Default.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("✨ Neues Multi-Chain Wallet erstellen", fontWeight = FontWeight.Bold, fontSize = 12.sp)
              }

              OutlinedButton(
                onClick = { showImportField = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
              ) {
                Text("Vorhandene 12 Wörter importieren", fontSize = 11.sp)
              }
            } else {
              Text(
                text = "Bestehende 12 Wörter eingeben (getrennt durch Leerzeichen):",
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = BlueprintNavy
              )

              OutlinedTextField(
                value = importWordsInput,
                onValueChange = {
                  importWordsInput = it
                  errorMessage = null
                },
                label = { Text("12 Wörter eingeben...", fontSize = 11.sp) },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
              )

              OutlinedTextField(
                value = passwordInput,
                onValueChange = { passwordInput = it },
                label = { Text("Optional: Schutzpasswort festlegen", fontSize = 11.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
              )

              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                  onClick = {
                    val words = importWordsInput.trim().split("\\s+".toRegex())
                    if (words.size != 12) {
                      errorMessage = "Bitte genau 12 Wörter eingeben (aktuell: ${words.size})."
                      return@Button
                    }
                    val res = WalletRepository.importSeedPhraseForCurrentUser(words, passwordInput.ifBlank { null })
                    if (res.success) {
                      Toast.makeText(context, res.message, Toast.LENGTH_SHORT).show()
                    } else {
                      errorMessage = res.message
                    }
                  },
                  modifier = Modifier.weight(1f),
                  colors = ButtonDefaults.buttonColors(containerColor = SignalGreen),
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Text("Importieren", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                  onClick = { showImportField = false },
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(8.dp)
                ) {
                  Text("Zurück", fontSize = 12.sp)
                }
              }
            }
          }
        }
      }

      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = Color.White),
          border = BorderStroke(1.dp, BlueprintBorder),
          shape = RoundedCornerShape(10.dp)
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
              text = "ℹ️ SOUVERÄNE ARCHITEKTUR-INFORMATION",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = BlueprintNavy
            )
            Text(
              text = "• Admin-Rechte auf dem RFOF-NETWORK sind strikt für Satoramy / RFOF-NETWORK reserviert.\n• Alle anderen Accounts haben Nutzer-Status (0 Werte, 0 Transaktionen bei Beginn).\n• Sobald du eingeloggt bist, kannst du das Schutzpasswort für deine Phrasen jederzeit erstellen und bearbeiten.",
              fontSize = 11.sp,
              color = TextSecondary,
              lineHeight = 15.sp
            )
          }
        }
      }
    }
  }
}

