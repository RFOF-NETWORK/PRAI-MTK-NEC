package com.example.data

import com.example.auth.AuthManager
import com.example.auth.UserRole
import com.example.auth.ValidationResult
import com.example.crypto.AESEncryption
import com.example.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UserWalletData(
  val hasCreatedWallet: Boolean,
  val seedPhrase: List<String>,
  val phrasePasswordHash: String? = null,
  val isPhraseLocked: Boolean = true,
  val balances: Map<CryptoChain, Double> = emptyMap(),
  val transactions: List<WalletTransaction> = emptyList(),
  val stakingStates: Map<CryptoChain, StakingState> = emptyMap(),
  val miningState: MiningState = MiningState()
)

object WalletRepository {
  // Hardcoded sovereign verified addresses for Satoramy (APK, Web App, RFOF-NETWORK)
  const val SATORAMY_METAMASK_BTC = "bc1qkrf5rpr99v9xhqkkml9wtf7d0j7htrjy3v0ysa"
  const val SATORAMY_METAMASK_ETH = "0x554Dc4E7023B386793839Df1dFd00b13C871b2Cf"
  const val SATORAMY_KEEPER_TON = "UQDk-1Gqc4YIC22LTAAZLxomhkyp-V52B0yaeHgmk3t9Lli6" // Keeper Wallet, nicht MetaMask
  const val SATORAMY_SOVEREIGN_MTK = "0xRFOF9842A7b2F366c8B01C5D19E77F32e2A8321"

  // Master Seed phrase for creator / sovereign admin
  private val MASTER_CREATOR_SEED_PHRASE = listOf(
    "quantum", "shield", "matrix", "patent", "notary", "escrow",
    "sovereign", "montalkanio", "anchor", "circuit", "beacon", "liberty"
  )

  // In-memory multi-user wallet store (key = lowercase username)
  private val _userWallets = mutableMapOf<String, UserWalletData>()

  // Active user's current seed phrase
  private var currentSeedPhrase: List<String> = MASTER_CREATOR_SEED_PHRASE

  private val _isWalletCreated = MutableStateFlow(false)
  val isWalletCreated: StateFlow<Boolean> = _isWalletCreated.asStateFlow()

  private val _isPhraseLocked = MutableStateFlow(true)
  val isPhraseLocked: StateFlow<Boolean> = _isPhraseLocked.asStateFlow()

  private val _hasPhraseProtectionPassword = MutableStateFlow(false)
  val hasPhraseProtectionPassword: StateFlow<Boolean> = _hasPhraseProtectionPassword.asStateFlow()

  private val _assets = MutableStateFlow<List<CryptoAsset>>(emptyList())
  val assets: StateFlow<List<CryptoAsset>> = _assets.asStateFlow()

  private val _escrowState = MutableStateFlow(EscrowContractState())
  val escrowState: StateFlow<EscrowContractState> = _escrowState.asStateFlow()

  private val _stakingStates = MutableStateFlow<Map<CryptoChain, StakingState>>(emptyMap())
  val stakingStates: StateFlow<Map<CryptoChain, StakingState>> = _stakingStates.asStateFlow()

  private val _miningState = MutableStateFlow(MiningState())
  val miningState: StateFlow<MiningState> = _miningState.asStateFlow()

  private val _transactions = MutableStateFlow<List<WalletTransaction>>(emptyList())
  val transactions: StateFlow<List<WalletTransaction>> = _transactions.asStateFlow()

  init {
    initCreatorWallets()
    refreshAssetsForCurrentRole()

    // Listen to AuthManager user session switches
    CoroutineScope(Dispatchers.IO).launch {
      AuthManager.currentUser.collect { _ ->
        refreshAssetsForCurrentRole()
      }
    }

    // Listen to real live price updates from network
    CoroutineScope(Dispatchers.IO).launch {
      com.example.network.CryptoPriceService.marketData.collect { liveData ->
        refreshAssetsWithMarketData(liveData)
      }
    }
  }

  private fun initCreatorWallets() {
    val creatorPasswordHash = AuthManager.hashSecret("SatoramyAdmin2026!")
    val adminInitialBalances = mapOf(
      CryptoChain.MTK to 1_250_000.0,
      CryptoChain.BTC to 12.85,
      CryptoChain.ETH to 84.2,
      CryptoChain.TON to 15_800.0,
      CryptoChain.ZON to 50_000.0
    )
    val adminInitialStaking = mapOf(
      CryptoChain.ETH to StakingState(
        chain = CryptoChain.ETH,
        stakedAmount = 14.5,
        aprPercent = 3.8,
        rewardsAccumulated = 0.482,
        validatorPool = "Lido / PRAI Validator Cluster #3"
      ),
      CryptoChain.TON to StakingState(
        chain = CryptoChain.TON,
        stakedAmount = 2500.0,
        aprPercent = 4.6,
        rewardsAccumulated = 78.4,
        validatorPool = "TonWhales / RFOF Nominator Pool"
      )
    )
    val adminInitialTransactions = buildAdminInitialTransactions()

    val rfofWallet = UserWalletData(
      hasCreatedWallet = true,
      seedPhrase = MASTER_CREATOR_SEED_PHRASE,
      phrasePasswordHash = creatorPasswordHash,
      isPhraseLocked = true,
      balances = adminInitialBalances,
      transactions = adminInitialTransactions,
      stakingStates = adminInitialStaking,
      miningState = MiningState(isActive = false)
    )

    val satoramyWallet = UserWalletData(
      hasCreatedWallet = true,
      seedPhrase = MASTER_CREATOR_SEED_PHRASE,
      phrasePasswordHash = creatorPasswordHash,
      isPhraseLocked = true,
      balances = adminInitialBalances,
      transactions = adminInitialTransactions,
      stakingStates = adminInitialStaking,
      miningState = MiningState(isActive = false)
    )

    _userWallets["rfof-network"] = rfofWallet
    _userWallets["satoramy"] = satoramyWallet
  }

  fun refreshAssetsForCurrentRole() {
    val currentUser = AuthManager.currentUser.value
    if (currentUser.role == UserRole.GUEST) {
      _isWalletCreated.value = false
      _isPhraseLocked.value = true
      _hasPhraseProtectionPassword.value = false
      _assets.value = emptyList()
      _transactions.value = emptyList()
      _stakingStates.value = emptyMap()
      return
    }

    val userKey = currentUser.username.lowercase()
    val isAdmin = AuthManager.isAdmin

    if (isAdmin) {
      val adminWallet = _userWallets[userKey] ?: _userWallets["satoramy"] ?: _userWallets["rfof-network"]!!
      currentSeedPhrase = adminWallet.seedPhrase
      _isWalletCreated.value = true
      _isPhraseLocked.value = adminWallet.isPhraseLocked
      _hasPhraseProtectionPassword.value = adminWallet.phrasePasswordHash != null
      _transactions.value = adminWallet.transactions
      _stakingStates.value = adminWallet.stakingStates
      _miningState.value = adminWallet.miningState
      refreshAssetsWithMarketData(com.example.network.CryptoPriceService.marketData.value)
      return
    }

    // Standard User (non-Admin, not Satoramy):
    // "0 werte 0 Interaktion bei Beginn und wallet muss noch erstellt werden"
    val userWallet = _userWallets[userKey]
    if (userWallet == null || !userWallet.hasCreatedWallet) {
      _isWalletCreated.value = false
      _isPhraseLocked.value = true
      _hasPhraseProtectionPassword.value = false
      _assets.value = emptyList()
      _transactions.value = emptyList() // 0 transactions!
      _stakingStates.value = emptyMap() // 0 staking!
      _miningState.value = MiningState()
    } else {
      currentSeedPhrase = userWallet.seedPhrase
      _isWalletCreated.value = true
      _isPhraseLocked.value = userWallet.isPhraseLocked
      _hasPhraseProtectionPassword.value = userWallet.phrasePasswordHash != null
      _transactions.value = userWallet.transactions
      _stakingStates.value = userWallet.stakingStates
      _miningState.value = userWallet.miningState
      refreshAssetsWithMarketData(com.example.network.CryptoPriceService.marketData.value)
    }
  }

  private fun refreshAssetsWithMarketData(liveMarket: Map<String, com.example.network.LiveMarketData>) {
    val currentUser = AuthManager.currentUser.value
    if (currentUser.role == UserRole.GUEST || !_isWalletCreated.value) {
      _assets.value = emptyList()
      return
    }

    val isAdmin = AuthManager.isAdmin
    val isSatoramyOrAdmin = isAdmin || currentUser.username.equals("Satoramy", ignoreCase = true) || currentUser.username.equals("RFOF-NETWORK", ignoreCase = true)
    val userKey = currentUser.username.lowercase()
    val userWallet = _userWallets[userKey]
    val balances = userWallet?.balances ?: emptyMap()

    val derived = AESEncryption.deriveAddresses(currentSeedPhrase)

    val btcInfo = liveMarket["BTC"]
    val ethInfo = liveMarket["ETH"]
    val tonInfo = liveMarket["TON"]
    val mtkInfo = liveMarket["MTK"]

    val list = mutableListOf<CryptoAsset>()

    // MTK: STRICTLY ONLY Admin holds MTK
    if (isAdmin) {
      list.add(
        CryptoAsset(
          chain = CryptoChain.MTK,
          balance = balances[CryptoChain.MTK] ?: 1_250_000.0,
          usdRate = mtkInfo?.priceUsd ?: 4.25,
          address = if (isSatoramyOrAdmin) SATORAMY_SOVEREIGN_MTK else (derived["MTK"] ?: "0xMTK_ADMIN"),
          change24h = mtkInfo?.change24hPercent ?: +5.8,
          isRestrictedToAdmin = true
        )
      )
    }

    // BTC (MetaMask Address for Satoramy / RFOF-NETWORK)
    list.add(
      CryptoAsset(
        chain = CryptoChain.BTC,
        balance = balances[CryptoChain.BTC] ?: (if (isSatoramyOrAdmin) 12.85 else 0.0),
        usdRate = btcInfo?.priceUsd ?: 64_200.0,
        address = if (isSatoramyOrAdmin) SATORAMY_METAMASK_BTC else (derived["BTC"] ?: "bc1q_demo"),
        change24h = btcInfo?.change24hPercent ?: +1.4
      )
    )

    // ETH (MetaMask Address for Satoramy / RFOF-NETWORK)
    list.add(
      CryptoAsset(
        chain = CryptoChain.ETH,
        balance = balances[CryptoChain.ETH] ?: (if (isSatoramyOrAdmin) 84.2 else 0.0),
        usdRate = ethInfo?.priceUsd ?: 3_480.0,
        address = if (isSatoramyOrAdmin) SATORAMY_METAMASK_ETH else (derived["ETH"] ?: "0x_demo"),
        change24h = ethInfo?.change24hPercent ?: -0.8
      )
    )

    // TON (Keeper Address for Satoramy / RFOF-NETWORK - Keeper Wallet, nicht MetaMask)
    list.add(
      CryptoAsset(
        chain = CryptoChain.TON,
        balance = balances[CryptoChain.TON] ?: (if (isSatoramyOrAdmin) 15_800.0 else 0.0),
        usdRate = tonInfo?.priceUsd ?: 5.60,
        address = if (isSatoramyOrAdmin) SATORAMY_KEEPER_TON else (derived["TON"] ?: "EQD_demo"),
        change24h = tonInfo?.change24hPercent ?: +8.2
      )
    )

    // ZON
    list.add(
      CryptoAsset(
        chain = CryptoChain.ZON,
        balance = balances[CryptoChain.ZON] ?: (if (isSatoramyOrAdmin) 50_000.0 else 0.0),
        usdRate = 1.48,
        address = if (isSatoramyOrAdmin) "0xZON_554Dc4E7023B386793839Df1dFd00b13C871b2Cf" else (derived["ETH"]?.replace("0x", "0xZON_") ?: "0xZON_UNIVERSAL"),
        change24h = +14.8,
        isRestrictedToAdmin = false
      )
    )

    _assets.value = list
  }

  fun createWalletForCurrentUser(protectionPassword: String? = null): ValidationResult {
    val currentUser = AuthManager.currentUser.value
    if (currentUser.role == UserRole.GUEST) {
      return ValidationResult(success = false, message = "Gäste können kein Wallet erstellen. Bitte melde dich an.")
    }

    val userKey = currentUser.username.lowercase()
    val newSeed = AESEncryption.generateSeedPhrase(12)
    val passwordHash = if (!protectionPassword.isNullOrBlank()) AuthManager.hashSecret(protectionPassword.trim()) else null

    // For standard users: 0 values at start (0 BTC, 0 ETH, 0 TON, 0 ZON)
    val initialBalances = mapOf(
      CryptoChain.BTC to 0.0,
      CryptoChain.ETH to 0.0,
      CryptoChain.TON to 0.0,
      CryptoChain.ZON to 0.0
    )

    val newWallet = UserWalletData(
      hasCreatedWallet = true,
      seedPhrase = newSeed,
      phrasePasswordHash = passwordHash,
      isPhraseLocked = passwordHash != null,
      balances = initialBalances,
      transactions = emptyList(), // 0 interactions at begin!
      stakingStates = emptyMap(),
      miningState = MiningState()
    )

    _userWallets[userKey] = newWallet
    currentSeedPhrase = newSeed
    _isWalletCreated.value = true
    _hasPhraseProtectionPassword.value = passwordHash != null
    _isPhraseLocked.value = passwordHash != null
    _transactions.value = emptyList()
    _stakingStates.value = emptyMap()

    refreshAssetsForCurrentRole()

    return ValidationResult(
      success = true,
      message = "Multi-Chain Wallet für ${currentUser.username} erfolgreich erstellt! Startwerte: 0.00 €, 0 Transaktionen."
    )
  }

  fun importSeedPhraseForCurrentUser(words: List<String>, protectionPassword: String? = null): ValidationResult {
    val currentUser = AuthManager.currentUser.value
    if (currentUser.role == UserRole.GUEST) {
      return ValidationResult(success = false, message = "Gäste können kein Wallet importieren.")
    }
    if (words.size != 12) {
      return ValidationResult(success = false, message = "Die Seedphrase muss genau 12 Wörter enthalten.")
    }

    val userKey = currentUser.username.lowercase()
    val passwordHash = if (!protectionPassword.isNullOrBlank()) AuthManager.hashSecret(protectionPassword.trim()) else null

    val initialBalances = mapOf(
      CryptoChain.BTC to 0.0,
      CryptoChain.ETH to 0.0,
      CryptoChain.TON to 0.0,
      CryptoChain.ZON to 0.0
    )

    val newWallet = UserWalletData(
      hasCreatedWallet = true,
      seedPhrase = words,
      phrasePasswordHash = passwordHash,
      isPhraseLocked = passwordHash != null,
      balances = initialBalances,
      transactions = emptyList(),
      stakingStates = emptyMap(),
      miningState = MiningState()
    )

    _userWallets[userKey] = newWallet
    currentSeedPhrase = words
    _isWalletCreated.value = true
    _hasPhraseProtectionPassword.value = passwordHash != null
    _isPhraseLocked.value = passwordHash != null
    _transactions.value = emptyList()
    _stakingStates.value = emptyMap()

    refreshAssetsForCurrentRole()
    return ValidationResult(success = true, message = "Wallet mit 12 Wörtern erfolgreich importiert!")
  }

  fun setOrChangePhrasePassword(currentPassword: String?, newPassword: String): ValidationResult {
    val currentUser = AuthManager.currentUser.value
    if (currentUser.role == UserRole.GUEST) {
      return ValidationResult(success = false, message = "Nicht im Gast-Modus verfügbar.")
    }
    val cleanNew = newPassword.trim()
    if (cleanNew.length < 4) {
      return ValidationResult(success = false, message = "Das Phrasen-Passwort muss mindestens 4 Zeichen lang sein.")
    }

    val userKey = currentUser.username.lowercase()
    var wallet = _userWallets[userKey]

    if (wallet == null) {
      val initialBalances = if (AuthManager.isAdmin) mapOf(
        CryptoChain.MTK to 1_250_000.0,
        CryptoChain.BTC to 12.85,
        CryptoChain.ETH to 84.2,
        CryptoChain.TON to 15_800.0,
        CryptoChain.ZON to 50_000.0
      ) else mapOf(
        CryptoChain.BTC to 0.0,
        CryptoChain.ETH to 0.0,
        CryptoChain.TON to 0.0,
        CryptoChain.ZON to 0.0
      )
      wallet = UserWalletData(
        hasCreatedWallet = true,
        seedPhrase = currentSeedPhrase,
        phrasePasswordHash = null,
        isPhraseLocked = false,
        balances = initialBalances,
        transactions = if (AuthManager.isAdmin) buildAdminInitialTransactions() else emptyList()
      )
      _userWallets[userKey] = wallet
      _isWalletCreated.value = true
    }

    if (wallet.phrasePasswordHash != null) {
      val cleanOld = currentPassword?.trim() ?: ""
      if (cleanOld.isBlank()) {
        return ValidationResult(success = false, message = "Bitte bisheriges Phrasen-Passwort eingeben.")
      }
      val oldHash = AuthManager.hashSecret(cleanOld)
      val isSatoramyOrAdmin = userKey == "satoramy" || userKey == "rfof-network"
      val matches = (oldHash == wallet.phrasePasswordHash) ||
        (isSatoramyOrAdmin && (cleanOld == "SatoramyAdmin2026!" || oldHash == AuthManager.MASTER_CREATOR_PHRASE_HASH))

      if (!matches) {
        return ValidationResult(success = false, message = "Bisheriges Phrasen-Passwort ist falsch.")
      }
    }

    val newHash = AuthManager.hashSecret(cleanNew)
    val updated = wallet.copy(
      phrasePasswordHash = newHash,
      isPhraseLocked = true
    )
    _userWallets[userKey] = updated
    _hasPhraseProtectionPassword.value = true
    _isPhraseLocked.value = true
    return ValidationResult(success = true, message = "Passwort für Phrasen-Sperre erfolgreich aktualisiert!")
  }

  fun unlockSeedPhrase(password: String): ValidationResult {
    val currentUser = AuthManager.currentUser.value
    if (currentUser.role == UserRole.GUEST) {
      return ValidationResult(success = false, message = "Gäste können keine Phrasen einsehen.")
    }
    val userKey = currentUser.username.lowercase()
    val wallet = _userWallets[userKey] ?: return ValidationResult(success = false, message = "Kein Wallet vorhanden.")

    if (wallet.phrasePasswordHash == null) {
      _isPhraseLocked.value = false
      _userWallets[userKey] = wallet.copy(isPhraseLocked = false)
      return ValidationResult(success = true, message = "Phrasen entsperrt (kein Passwort gesetzt).")
    }

    val cleanPass = password.trim()
    val passHash = AuthManager.hashSecret(cleanPass)
    val isSatoramyOrAdmin = userKey == "satoramy" || userKey == "rfof-network"
    val matches = (passHash == wallet.phrasePasswordHash) ||
      (isSatoramyOrAdmin && (cleanPass == "SatoramyAdmin2026!" || passHash == AuthManager.MASTER_CREATOR_PHRASE_HASH))

    if (matches) {
      _isPhraseLocked.value = false
      _userWallets[userKey] = wallet.copy(isPhraseLocked = false)
      return ValidationResult(success = true, message = "Phrasen erfolgreich entsperrt!")
    } else {
      return ValidationResult(success = false, message = "Falsches Phrasen-Passwort. Entsperrung verweigert.")
    }
  }

  fun lockSeedPhrase() {
    val currentUser = AuthManager.currentUser.value
    val userKey = currentUser.username.lowercase()
    val wallet = _userWallets[userKey]
    if (wallet != null) {
      _userWallets[userKey] = wallet.copy(isPhraseLocked = true)
    }
    _isPhraseLocked.value = true
  }

  fun getVisibleSeedPhrase(): List<String>? {
    return if (_isPhraseLocked.value) null else currentSeedPhrase
  }

  fun getSeedPhrase(): List<String> = currentSeedPhrase

  private fun saveCurrentStateForUser() {
    val currentUser = AuthManager.currentUser.value
    if (currentUser.role == UserRole.GUEST) return
    val userKey = currentUser.username.lowercase()
    val wallet = _userWallets[userKey] ?: return
    val balanceMap = _assets.value.associate { it.chain to it.balance }
    _userWallets[userKey] = wallet.copy(
      balances = balanceMap,
      transactions = _transactions.value,
      stakingStates = _stakingStates.value,
      miningState = _miningState.value
    )
  }

  fun deposit(chain: CryptoChain, amount: Double, note: String = "Deposit") {
    val tx = WalletTransaction(
      id = "TX-${System.currentTimeMillis() % 10000}",
      txHash = "0x" + AESEncryption.sha256("DEP:$chain:$amount:${System.currentTimeMillis()}").take(40),
      chain = chain,
      type = TxType.DEPOSIT,
      amount = amount,
      fromAddress = "External Source",
      toAddress = getAddressForChain(chain),
      timestamp = System.currentTimeMillis(),
      note = note
    )
    _transactions.value = listOf(tx) + _transactions.value
    ExplorerRepository.recordGlobalTransaction(tx)
    val user = AuthManager.currentUser.value
    ExplorerRepository.recordUserLocalBlock(
      chain = chain,
      txCount = 1,
      rewardDescription = "Einzahlung: +$amount ${chain.symbol}",
      username = user.username,
      address = getAddressForChain(chain)
    )

    _assets.value = _assets.value.map {
      if (it.chain == chain) it.copy(balance = it.balance + amount) else it
    }
    saveCurrentStateForUser()
  }

  fun withdraw(chain: CryptoChain, toAddress: String, amount: Double): Boolean {
    val current = _assets.value.find { it.chain == chain } ?: return false
    if (current.balance < amount) return false

    val tx = WalletTransaction(
      id = "TX-${System.currentTimeMillis() % 10000}",
      txHash = "0x" + AESEncryption.sha256("WTH:$chain:$amount:$toAddress").take(40),
      chain = chain,
      type = TxType.WITHDRAW,
      amount = amount,
      fromAddress = getAddressForChain(chain),
      toAddress = toAddress,
      timestamp = System.currentTimeMillis(),
      note = "Auszahlung autorisiert"
    )
    _transactions.value = listOf(tx) + _transactions.value
    ExplorerRepository.recordGlobalTransaction(tx)
    val user = AuthManager.currentUser.value
    ExplorerRepository.recordUserLocalBlock(
      chain = chain,
      txCount = 1,
      rewardDescription = "Auszahlung: -$amount ${chain.symbol}",
      username = user.username,
      address = getAddressForChain(chain)
    )

    _assets.value = _assets.value.map {
      if (it.chain == chain) it.copy(balance = it.balance - amount) else it
    }
    saveCurrentStateForUser()
    return true
  }

  fun swap(fromChain: CryptoChain, toChain: CryptoChain, amountFrom: Double): Double? {
    val fromAsset = _assets.value.find { it.chain == fromChain } ?: return null
    if (fromAsset.balance < amountFrom) return null

    val toAsset = _assets.value.find { it.chain == toChain } ?: return null

    val valueUsd = amountFrom * fromAsset.usdRate
    val amountTo = if (toAsset.usdRate > 0) valueUsd / toAsset.usdRate else 0.0

    val tx = WalletTransaction(
      id = "TX-${System.currentTimeMillis() % 10000}",
      txHash = "0x" + AESEncryption.sha256("SWAP:$fromChain:$toChain:$amountFrom").take(40),
      chain = fromChain,
      type = TxType.SWAP,
      amount = amountFrom,
      fromAddress = getAddressForChain(fromChain),
      toAddress = getAddressForChain(toChain),
      timestamp = System.currentTimeMillis(),
      note = "Tausch von ${fromChain.symbol} zu ${toChain.symbol} ($amountTo ${toChain.symbol})"
    )
    _transactions.value = listOf(tx) + _transactions.value
    ExplorerRepository.recordGlobalTransaction(tx)
    val user = AuthManager.currentUser.value
    ExplorerRepository.recordUserLocalBlock(
      chain = fromChain,
      txCount = 1,
      rewardDescription = "Swap: $amountFrom ${fromChain.symbol} ➔ ${String.format(java.util.Locale.US, "%.4f", amountTo)} ${toChain.symbol}",
      username = user.username,
      address = getAddressForChain(fromChain)
    )

    _assets.value = _assets.value.map {
      when (it.chain) {
        fromChain -> it.copy(balance = it.balance - amountFrom)
        toChain -> it.copy(balance = it.balance + amountTo)
        else -> it
      }
    }
    saveCurrentStateForUser()
    return amountTo
  }

  fun executeGenesisSwap(
    fromChain: CryptoChain,
    toChain: CryptoChain,
    amountFrom: Double
  ): com.example.network.GenesisSwapReceipt? {
    val currentUser = AuthManager.currentUser.value
    val fromAsset = _assets.value.find { it.chain == fromChain } ?: return null
    if (fromAsset.balance < amountFrom) return null

    val toAsset = _assets.value.find { it.chain == toChain } ?: return null
    val valueUsd = amountFrom * fromAsset.usdRate
    val amountTo = if (toAsset.usdRate > 0) valueUsd / toAsset.usdRate else 0.0

    val receipt = com.example.network.AlchemyMultiChainService.executeGenesisSwap(
      fromSymbol = fromChain.symbol,
      toSymbol = toChain.symbol,
      amountFrom = amountFrom,
      amountTo = amountTo,
      executor = currentUser.username
    )

    _assets.value = _assets.value.map {
      when (it.chain) {
        fromChain -> it.copy(balance = it.balance - amountFrom)
        toChain -> it.copy(balance = it.balance + amountTo)
        else -> it
      }
    }

    val tx = WalletTransaction(
      id = receipt.swapId,
      txHash = receipt.txHashSha256,
      chain = fromChain,
      type = TxType.SWAP,
      amount = amountFrom,
      fromAddress = getAddressForChain(fromChain),
      toAddress = getAddressForChain(toChain),
      timestamp = receipt.timestamp,
      note = "GENESIS-SWAP: ${fromChain.symbol} ➔ ${toChain.symbol} | Block #${receipt.ethBlockHeight} | ${receipt.dualParityNotarialSeal.take(28)}"
    )
    _transactions.value = listOf(tx) + _transactions.value
    ExplorerRepository.recordGlobalTransaction(tx)
    saveCurrentStateForUser()

    ExplorerRepository.recordGenesisSwapBlock(receipt)
    return receipt
  }

  fun toggleMining() {
    val current = _miningState.value
    _miningState.value = current.copy(isActive = !current.isActive)
    saveCurrentStateForUser()
  }

  fun stake(chain: CryptoChain, amount: Double): Boolean {
    val asset = _assets.value.find { it.chain == chain } ?: return false
    if (asset.balance < amount) return false

    val currentStaking = _stakingStates.value[chain] ?: StakingState(
      chain = chain,
      stakedAmount = 0.0,
      aprPercent = 4.0,
      rewardsAccumulated = 0.0,
      validatorPool = "${chain.symbol} Validator Pool"
    )
    _stakingStates.value = _stakingStates.value + (chain to currentStaking.copy(
      stakedAmount = currentStaking.stakedAmount + amount
    ))

    _assets.value = _assets.value.map {
      if (it.chain == chain) it.copy(balance = it.balance - amount) else it
    }
    saveCurrentStateForUser()
    return true
  }

  fun updatePricesFromKiEngine(newMtkPrice: Double, newZonPrice: Double) {
    val current = _assets.value
    _assets.value = current.map { asset ->
      when (asset.chain) {
        CryptoChain.MTK -> asset.copy(usdRate = newMtkPrice)
        CryptoChain.ZON -> asset.copy(usdRate = newZonPrice)
        else -> asset
      }
    }
  }

  fun importSeedPhrase(words: List<String>) {
    if (words.size == 12) {
      importSeedPhraseForCurrentUser(words, null)
    }
  }

  fun getAddressForChain(chain: CryptoChain): String {
    val currentUser = AuthManager.currentUser.value
    val isSatoramyOrAdmin = AuthManager.isAdmin || currentUser.username.equals("Satoramy", ignoreCase = true) || currentUser.username.equals("RFOF-NETWORK", ignoreCase = true)
    if (isSatoramyOrAdmin) {
      return when (chain) {
        CryptoChain.BTC -> SATORAMY_METAMASK_BTC
        CryptoChain.ETH -> SATORAMY_METAMASK_ETH
        CryptoChain.TON -> SATORAMY_KEEPER_TON
        CryptoChain.MTK -> SATORAMY_SOVEREIGN_MTK
        CryptoChain.ZON -> "0xZON_554Dc4E7023B386793839Df1dFd00b13C871b2Cf"
        else -> "0x_demo"
      }
    }
    val derived = AESEncryption.deriveAddresses(currentSeedPhrase)
    return derived[chain.symbol] ?: "0x_demo"
  }

  private fun buildAdminInitialTransactions(): List<WalletTransaction> {
    val now = System.currentTimeMillis()
    return listOf(
      WalletTransaction(
        id = "TX-GENESIS-BTC-SATORAMY",
        txHash = "0xbc1qkrf5rpr99v9xhqkkml9wtf7d0j7htrjy3v0ysa_GENESIS_LINK_4102919",
        chain = CryptoChain.BTC,
        type = TxType.DEPOSIT,
        amount = 12.85,
        fromAddress = "0xRFOF_GENESIS_TREASURY_MASTER",
        toAddress = SATORAMY_METAMASK_BTC,
        timestamp = now - 3600_000 * 1,
        fee = 0.00005,
        note = "Genesis-Folgeblock #4.102.919: 12.85 BTC Erhalt & Allokation in Satoramys MetaMask Wallet (bc1qkrf5rpr99v9xhqkkml9wtf7d0j7htrjy3v0ysa). Fest codiert & verknüpft mit MetaMask ETH & Keeper TON"
      ),
      WalletTransaction(
        id = "TX-001",
        txHash = "0x89f2c7a6e1248039d9b734892c5e7b218491a0c4",
        chain = CryptoChain.MTK,
        type = TxType.ESCROW_LOCK,
        amount = 50_000.0,
        fromAddress = SATORAMY_SOVEREIGN_MTK,
        toAddress = "ESCROW_TREUHAND_NOTARIAT_§36",
        timestamp = now - 3600_000 * 2,
        note = "Notarielle Deckung nach § 36 BeurkG hinterlegt"
      ),
      WalletTransaction(
        id = "TX-002",
        txHash = "0x554Dc4E7023B386793839Df1dFd00b13C871b2Cf_LINK_002",
        chain = CryptoChain.ETH,
        type = TxType.DEPOSIT,
        amount = 84.2,
        fromAddress = "0xRFOF_ETH_GENESIS_ANCHOR",
        toAddress = SATORAMY_METAMASK_ETH,
        timestamp = now - 3600_000 * 14,
        note = "MetaMask ETH Sovereign Verknüpfung (0x554Dc4E7023B386793839Df1dFd00b13C871b2Cf)"
      ),
      WalletTransaction(
        id = "TX-003",
        txHash = "0xTON_KEEPER_UQDk_LINK_003",
        chain = CryptoChain.TON,
        type = TxType.DEPOSIT,
        amount = 15_800.0,
        fromAddress = "0xRFOF_TON_GENESIS_GATEWAY",
        toAddress = SATORAMY_KEEPER_TON,
        timestamp = now - 3600_000 * 28,
        note = "Keeper TON Sovereign Verknüpfung (UQDk...Lli6 - von Keeper, nicht MetaMask)"
      ),
      WalletTransaction(
        id = "TX-004",
        txHash = "EQD4a918237b0192847c190823b471a9823b1092",
        chain = CryptoChain.TON,
        type = TxType.STAKE,
        amount = 500.0,
        fromAddress = SATORAMY_KEEPER_TON,
        toAddress = "TON_NOMINATOR_POOL",
        timestamp = now - 3600_000 * 52,
        note = "Nominator Pool Delegation (4.6% APY)"
      )
    )
  }
}
