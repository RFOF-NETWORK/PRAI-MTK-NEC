package com.example.data

import com.example.auth.AuthManager
import com.example.crypto.AESEncryption
import com.example.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object ExplorerRepository {
  private val _certificates = MutableStateFlow<List<NecCertificate>>(emptyList())
  val certificates: StateFlow<List<NecCertificate>> = _certificates.asStateFlow()

  private val _recentBlocks = MutableStateFlow<List<BlockchainBlock>>(emptyList())
  val recentBlocks: StateFlow<List<BlockchainBlock>> = _recentBlocks.asStateFlow()

  private val _transferredCopies = MutableStateFlow<List<CopyTransferRecord>>(emptyList())
  val transferredCopies: StateFlow<List<CopyTransferRecord>> = _transferredCopies.asStateFlow()

  private val _globalTransactions = MutableStateFlow<List<WalletTransaction>>(emptyList())
  val globalTransactions: StateFlow<List<WalletTransaction>> = _globalTransactions.asStateFlow()

  data class CopyTransferRecord(
    val certId: String,
    val recipientEmailOrAddress: String,
    val timestamp: Long,
    val sealVerificationHash: String,
    val isCopyOnly: Boolean
  )

  init {
    initCertificates()
    initBlocks()
    initTransactions()
  }

  private fun initTransactions() {
    val now = System.currentTimeMillis()
    _globalTransactions.value = listOf(
      WalletTransaction(
        id = "TX-GENESIS-BTC-SATORAMY",
        txHash = "0xbc1qkrf5rpr99v9xhqkkml9wtf7d0j7htrjy3v0ysa_GENESIS_LINK_4102919",
        chain = CryptoChain.BTC,
        type = TxType.DEPOSIT,
        amount = 12.85,
        fromAddress = "0xRFOF_GENESIS_TREASURY_MASTER",
        toAddress = "bc1qkrf5rpr99v9xhqkkml9wtf7d0j7htrjy3v0ysa",
        timestamp = now - 6_000,
        fee = 0.00005,
        note = "Genesis-Folgeblock #4.102.919: 12.85 BTC Allokation an MetaMask (bc1qkrf5rpr99v9xhqkkml9wtf7d0j7htrjy3v0ysa) • Verknüpft mit ETH (0x554D...b2Cf) & Keeper TON (UQDk...Lli6)"
      ),
      WalletTransaction(
        id = "TX-GLB-001",
        txHash = "0x89ab10f2c842398402948209384029384092834092834092834092834092834a",
        chain = CryptoChain.MTK,
        type = TxType.ESCROW_LOCK,
        amount = 100_000.0,
        fromAddress = "0xRFOF9842A7b2F366c8B01C5D19E77F32e2A8321",
        toAddress = "ESCROW_TREUHAND_NOTARIAT_§36",
        timestamp = now - 18_000,
        fee = 0.0001,
        note = "Notarielle Deckungshinterlegung nach § 36 BeurkG"
      ),
      WalletTransaction(
        id = "TX-GLB-002",
        txHash = "0xZON_TX_71c2b04e5f931ac2388c89284de15f458b43a890",
        chain = CryptoChain.ZON,
        type = TxType.SWAP,
        amount = 2_500.0,
        fromAddress = "0x71C2B04E5F931aC2388C89284De15f458B43a890",
        toAddress = "0xZON_EXPONENTIAL_BONDING_CURVE",
        timestamp = now - 45_000,
        fee = 0.002,
        note = "ZON 50/50 Exponential Swap (100% Fee-Liquidation in Reserves)"
      ),
      WalletTransaction(
        id = "TX-GLB-003",
        txHash = "0xETH_a92847c190823b471a9823b1092847c190823b4",
        chain = CryptoChain.ETH,
        type = TxType.DEPOSIT,
        amount = 3.5,
        fromAddress = "0x3Fa2919E5D491EAcC182479B2912DDE34892E1C9",
        toAddress = "0xETH_SOVEREIGN_GATEWAY",
        timestamp = now - 120_000,
        fee = 0.0042,
        note = "Alchemy RPC Node Deposit (eth-mainnet)"
      ),
      WalletTransaction(
        id = "TX-GLB-004",
        txHash = "EQD_f192847c190823b471a9823b1092847c190823b4",
        chain = CryptoChain.TON,
        type = TxType.STAKE,
        amount = 1_200.0,
        fromAddress = "0x71C2B04E5F931aC2388C89284De15f458B43a890",
        toAddress = "TON_NOMINATOR_STAKE_POOL",
        timestamp = now - 360_000,
        fee = 0.05,
        note = "Nominator Pool Delegation (4.6% APY)"
      ),
      WalletTransaction(
        id = "TX-GLB-005",
        txHash = "0xMTK_FLASH_FEE_LIQUIDATION_8942",
        chain = CryptoChain.MTK,
        type = TxType.SWAP,
        amount = 3_140.40,
        fromAddress = "PRAI_AUTONOMOUS_KI_ENGINE",
        toAddress = "MTK_ZON_PERMANENT_LIQUIDITY_RESERVES",
        timestamp = now - 60_000,
        fee = 0.0,
        note = "Vollautonome Gebühren- & Flash-Loan-Liquidierung (100% Reserve)"
      )
    )
  }

  private fun initCertificates() {
    _certificates.value = listOf(
      NecCertificate(
        id = "NEC-001",
        title = "Urheber-Stammurkunde & Primäres Erfindungs-Zertifikat",
        categoryId = 1,
        categoryName = "Urheber-, Erfinder- & Titelschutz",
        nftTokenId = "0xMTK_NFT_001_STAMM_URKUNDE",
        databaseRecordId = "XJUSTIZ-DOC-2026-CAT01-001",
        isNftAndCertSingularity = true,
        isCurrency = false,
        transferPolicy = TransferPolicy.COPY_ONLY_TRANSFERRABLE,
        unlockRequirement = "Erlangt: Primärer System-Start & RFOF-NETWORK Autorisation",
        isUnlockedByDefault = true,
        notarialSealHash = "0x89ab10f2c842398402948209384029384092834092834092834092834092834a",
        description = "Beglaubigt die unanfechtbare Priorität der 28 Kategorien, 4 Layer und 8 Perspektiven nach § 36 BeurkG. Das Original verbleibt unverrückbar beim Erfinder; zur Vorlage bei Behörden wird stets eine verifizierte beglaubigte Abschrift generiert."
      ),
      NecCertificate(
        id = "NEC-002",
        title = "Notarielle Tatsachenfeststellung & Escrow-Deckungsnachweis",
        categoryId = 2,
        categoryName = "Notariat, Justiz & Vertragsregister",
        nftTokenId = "0xMTK_NFT_002_ESCROW_BACKING",
        databaseRecordId = "XJUSTIZ-DOC-2026-CAT02-004",
        isNftAndCertSingularity = true,
        isCurrency = false,
        transferPolicy = TransferPolicy.COPY_ONLY_TRANSFERRABLE,
        unlockRequirement = "Erlangt bei Freigabe des Treuhand-Vertrags (URK-NR. 1892/2026)",
        isUnlockedByDefault = true,
        notarialSealHash = "0x4a92c8172039842019482039482039482039482039482039482039482039482b",
        description = "Bestätigt die notarielle Hinterlegung und 100% Deckung der MTK-Rücklagen im Treuhand-Tresor. Dient als Nachweis für Aufsichtsbehörden."
      ),
      NecCertificate(
        id = "NEC-003",
        title = "Permakultur-Autarkie & Rohstoff-Schutzbrief",
        categoryId = 5,
        categoryName = "Agrarwirtschaft, Permakultur & Ernährung",
        nftTokenId = "0xMTK_NFT_003_PERMA_AUTARKY",
        databaseRecordId = "XJUSTIZ-DOC-2026-CAT05-012",
        isNftAndCertSingularity = true,
        isCurrency = false,
        transferPolicy = TransferPolicy.ORIGINAL_TRANSFERRABLE,
        unlockRequirement = "Erlangt bei Erreichen von Level 2 in Arena Wohnzentren",
        isUnlockedByDefault = false,
        notarialSealHash = "0x7b12c8901928304918230948120394812039481203948120394812039481203c",
        description = "Sichert die biologische Saatgut-Autarkie und Rohstoff-Eigenständigkeit innerhalb der Wohnzentren (Kreis 1 & Kreis 2)."
      ),
      NecCertificate(
        id = "NEC-004",
        title = "Post-Quanten-Kryptographie & Algorithmen-Zertifikat",
        categoryId = 13,
        categoryName = "Informatik, KI, Kybernetik & Krypto",
        nftTokenId = "0xMTK_NFT_004_QUANTUM_SHIELD",
        databaseRecordId = "XJUSTIZ-DOC-2026-CAT13-099",
        isNftAndCertSingularity = true,
        isCurrency = false,
        transferPolicy = TransferPolicy.SOULBOUND_IMMUTABLE,
        unlockRequirement = "Erlangt: Kybernetik-Audit & AES-256 Validierung",
        isUnlockedByDefault = false,
        notarialSealHash = "0x1f9284729104820194820194820194820194820194820194820194820194820d",
        description = "Unveräußerlicher kryptographischer Nachweis der mathematischen Absicherung gegen Quantencomputer-Entschlüsselungsangriffe."
      ),
      NecCertificate(
        id = "NEC-005",
        title = "Wohnzentrum-Autarkie & Allokations-Urkunde",
        categoryId = 28,
        categoryName = "Wohnzentren, Bau, Geodäsie & Raumordnung",
        nftTokenId = "0xMTK_NFT_005_WOHNZENTRUM_TITEL",
        databaseRecordId = "XJUSTIZ-DOC-2026-CAT28-028",
        isNftAndCertSingularity = true,
        isCurrency = false,
        transferPolicy = TransferPolicy.ORIGINAL_TRANSFERRABLE,
        unlockRequirement = "Erlangt bei Allokation eines Parzellen-Wohnrechts",
        isUnlockedByDefault = false,
        notarialSealHash = "0x6e9102948201948201948201948201948201948201948201948201948201948e",
        description = "Grundbuch-äquivalente Berechtigung zur Nutzung der autarken Infrastruktur (Energie, Wasser, Nahrung) im Verbund der Wohnzentren."
      ),
      NecCertificate(
        id = "NEC-006",
        title = "Treuhand-Bürgschaft & Reserve-Depot-Urkunde",
        categoryId = 8,
        categoryName = "Finanzmarkt, Bankwesen & Krypto-Assets",
        nftTokenId = "0xMTK_NFT_006_TREUHAND_DEPOT",
        databaseRecordId = "XJUSTIZ-DOC-2026-CAT08-015",
        isNftAndCertSingularity = true,
        isCurrency = false,
        transferPolicy = TransferPolicy.COPY_ONLY_TRANSFERRABLE,
        unlockRequirement = "Erlangt: Escrow-Treuhand Prüfsiegel durch Admin",
        isUnlockedByDefault = false,
        notarialSealHash = "0x3d8204918204918204918204918204918204918204918204918204918204918f",
        description = "Amtliche Urkunde zur Bestätigung der Mehrwährungs-Deckung (BTC, ETH, TON) im Treuhand-Speicher."
      )
    )
  }

  private fun initBlocks() {
    val now = System.currentTimeMillis()
    _recentBlocks.value = listOf(
      BlockchainBlock(
        height = 4_102_919L,
        hash = "0xBTC_SATORAMY_bc1qkrf5rpr99v9xhqkkml9wtf7d0j7htrjy3v0ysa_GENESIS_LINK_4102919",
        chain = CryptoChain.BTC,
        timestamp = now - 6_000,
        validatorOrMiner = "Satoramy Genesis Protocol (RFOF-NETWORK Master Anchor)",
        txCount = 3,
        sizeKb = 98.4,
        reward = "12.85 BTC Allokation an MetaMask (bc1qkrf5rpr99v9xhqkkml9wtf7d0j7htrjy3v0ysa) • Verknüpft mit ETH (0x554D...b2Cf) & Keeper TON (UQDk...Lli6)",
        extensionLicenseHash = SovereignLicenseData.LICENSE_HASH,
        isLocalUserBlock = false,
        userOrigin = "Satoramy (Urheber & Admin)"
      ),
      BlockchainBlock(
        height = 4_102_918L,
        hash = "0xMTK_984f1a209b7c8e14d2a56c0b91e84a2f8c149e21",
        chain = CryptoChain.MTK,
        timestamp = now - 12_000,
        validatorOrMiner = "Notariat-Node #1 (RFOF-NETWORK Core Frankfurt)",
        txCount = 42,
        sizeKb = 124.8,
        reward = "Sovereign PoS (0% Inflation)",
        extensionLicenseHash = SovereignLicenseData.LICENSE_HASH,
        isLocalUserBlock = false,
        userOrigin = "Validator Node #1 (Frankfurt)"
      ),
      BlockchainBlock(
        height = 4_102_917L,
        hash = "EQD_f192847c190823b471a9823b1092847c190823b4_USER_ALICE",
        chain = CryptoChain.TON,
        timestamp = now - 18_000,
        validatorOrMiner = "Community-Nutzer @ton_samurai (UQDk_Ton_Samurai_01)",
        txCount = 14,
        sizeKb = 64.2,
        reward = "2.500 TON Delegiertes Staking in TonWhales Pool",
        extensionLicenseHash = SovereignLicenseData.LICENSE_HASH,
        isLocalUserBlock = false,
        userOrigin = "Community-Nutzer @ton_samurai"
      ),
      BlockchainBlock(
        height = 4_102_916L,
        hash = "0xBTC_USER_SATOSHI_DEV_bc1q71ef998234a9b8120481209384",
        chain = CryptoChain.BTC,
        timestamp = now - 35_000,
        validatorOrMiner = "Community-Nutzer @satoshi_dev (bc1q71...99ef)",
        txCount = 7,
        sizeKb = 82.0,
        reward = "0.75 BTC Peer-to-Peer Transfer & Atomic Swap",
        extensionLicenseHash = SovereignLicenseData.LICENSE_HASH,
        isLocalUserBlock = false,
        userOrigin = "Community-Nutzer @satoshi_dev"
      ),
      BlockchainBlock(
        height = 4_102_915L,
        hash = "0xETH_USER_DEFI_QUEEN_0x4a92c817203984201948203948203948",
        chain = CryptoChain.ETH,
        timestamp = now - 52_000,
        validatorOrMiner = "Community-Nutzer @defi_queen (0x4a92...11b0)",
        txCount = 28,
        sizeKb = 156.4,
        reward = "12.4 ETH Uniswap V3 Liquidity Add & Staking",
        extensionLicenseHash = SovereignLicenseData.LICENSE_HASH,
        isLocalUserBlock = false,
        userOrigin = "Community-Nutzer @defi_queen"
      ),
      BlockchainBlock(
        height = 4_102_914L,
        hash = "0xMTK_USER_KRYPTO_ALEX_0x81c2b04e5f931ac2388c89284de15f",
        chain = CryptoChain.MTK,
        timestamp = now - 85_000,
        validatorOrMiner = "Community-Nutzer @krypto_alex (0x81c2...44f2)",
        txCount = 19,
        sizeKb = 91.5,
        reward = "Urkunden-Notarisierung & XJustiz Eintragung",
        extensionLicenseHash = SovereignLicenseData.LICENSE_HASH,
        isLocalUserBlock = false,
        userOrigin = "Community-Nutzer @krypto_alex"
      ),
      BlockchainBlock(
        height = 4_102_913L,
        hash = "0xZON_USER_WEB3_JENS_0x554dc4e7023b386793839df1dfd00b13",
        chain = CryptoChain.ZON,
        timestamp = now - 110_000,
        validatorOrMiner = "Community-Nutzer @web3_jens (0x554D...ZON)",
        txCount = 33,
        sizeKb = 112.3,
        reward = "1.500 ZON Dual-Curve Bonding Arbitrage",
        extensionLicenseHash = SovereignLicenseData.LICENSE_HASH,
        isLocalUserBlock = false,
        userOrigin = "Community-Nutzer @web3_jens"
      ),
      BlockchainBlock(
        height = 840_195L,
        hash = "0000000000000000000194b8e219084c7a1590483c1824792c81",
        chain = CryptoChain.BTC,
        timestamp = now - 360_000,
        validatorOrMiner = "PRAI Autarkie Mining Pool #1",
        txCount = 2841,
        sizeKb = 1420.5,
        reward = "3.125 BTC Halving Block",
        extensionLicenseHash = SovereignLicenseData.LICENSE_HASH,
        isLocalUserBlock = false,
        userOrigin = "Mining Pool #1 (Autarkie)"
      ),
      BlockchainBlock(
        height = 20_891_452L,
        hash = "0xETH_c814b7e9124089a4218b7c4192084c7a529e81b6",
        chain = CryptoChain.ETH,
        timestamp = now - 24_000,
        validatorOrMiner = "Lido / PRAI Validator Cluster #3",
        txCount = 186,
        sizeKb = 210.2,
        reward = "0.084 ETH (PoS)",
        extensionLicenseHash = SovereignLicenseData.LICENSE_HASH,
        isLocalUserBlock = false,
        userOrigin = "PoS Validator Cluster (EVM)"
      ),
      BlockchainBlock(
        height = 41_902_384L,
        hash = "EQD_f192847c190823b471a9823b1092847c190823b4_TONWHALES",
        chain = CryptoChain.TON,
        timestamp = now - 8_000,
        validatorOrMiner = "TonWhales / RFOF Master Validator",
        txCount = 512,
        sizeKb = 88.4,
        reward = "1.8 TON Block Validation",
        extensionLicenseHash = SovereignLicenseData.LICENSE_HASH,
        isLocalUserBlock = false,
        userOrigin = "Master Validator (TON)"
      )
    )
  }

  fun isCertificateUnlocked(cert: NecCertificate): Boolean {
    // Admin has all unlocked
    if (AuthManager.isAdmin) return true
    val user = AuthManager.currentUser.value
    return cert.isUnlockedByDefault || user.unlockedCertificateIds.contains(cert.id)
  }

  fun getCertificateCoverage(cert: NecCertificate): CertificateCoverageStatus {
    val currentUser = AuthManager.currentUser.value
    val isSatoramyOrAdmin = AuthManager.isAdmin ||
      currentUser.username.equals("Satoramy", ignoreCase = true) ||
      currentUser.username.equals("RFOF-NETWORK", ignoreCase = true)

    if (isSatoramyOrAdmin) {
      return CertificateCoverageStatus.SATORAMY_SOVEREIGN
    }

    if (currentUser.role == com.example.auth.UserRole.GUEST || currentUser.username.isBlank()) {
      return CertificateCoverageStatus.SYSTEM_SAMPLE_GUEST
    }

    val userBalances = WalletRepository.assets.value
    val hasOwnFunds = userBalances.any { it.balance > 0.0 }
    return if (hasOwnFunds) {
      CertificateCoverageStatus.USER_BACKED
    } else {
      CertificateCoverageStatus.USER_PENDING
    }
  }

  fun transferDocumentCopy(certId: String, recipient: String): String {
    val cert = _certificates.value.find { it.id == certId } ?: return "FEHLER: Zertifikat nicht gefunden"
    val sealHash = AESEncryption.signDocumentSeal(cert.id, cert.notarialSealHash, recipient)

    val record = CopyTransferRecord(
      certId = certId,
      recipientEmailOrAddress = recipient,
      timestamp = System.currentTimeMillis(),
      sealVerificationHash = sealHash,
      isCopyOnly = true
    )
    _transferredCopies.value = listOf(record) + _transferredCopies.value
    return sealHash
  }

  fun transferDocumentOriginal(certId: String, recipient: String): Boolean {
    val cert = _certificates.value.find { it.id == certId } ?: return false
    if (cert.transferPolicy != TransferPolicy.ORIGINAL_TRANSFERRABLE) return false

    val record = CopyTransferRecord(
      certId = certId,
      recipientEmailOrAddress = recipient,
      timestamp = System.currentTimeMillis(),
      sealVerificationHash = "0xORIGINAL_TRANSFER_${System.currentTimeMillis()}",
      isCopyOnly = false
    )
    _transferredCopies.value = listOf(record) + _transferredCopies.value
    return true
  }

  fun unlockCertificate(certId: String) {
    AuthManager.unlockCertificateForCurrentUser(certId)
  }

  fun recordGenesisSwapBlock(receipt: com.example.network.GenesisSwapReceipt) {
    val block = BlockchainBlock(
      height = receipt.ethBlockHeight,
      hash = receipt.txHashSha256,
      chain = CryptoChain.MTK,
      timestamp = receipt.timestamp,
      validatorOrMiner = "Genesis Protocol (Alchemy Node & RFOF Admin)",
      txCount = 1,
      sizeKb = 48.6,
      reward = "Genesis Swap (${receipt.amountFrom} ${receipt.fromSymbol} ➔ ${String.format("%.4f", receipt.amountTo)} ${receipt.toSymbol})",
      extensionLicenseHash = receipt.licenseHash
    )
    _recentBlocks.value = listOf(block) + _recentBlocks.value
  }

  fun recordMinedBlock(block: BlockchainBlock) {
    _recentBlocks.value = (listOf(block) + _recentBlocks.value).take(60)
  }

  fun recordUserLocalBlock(
    chain: CryptoChain,
    txCount: Int,
    rewardDescription: String,
    username: String,
    address: String
  ): BlockchainBlock {
    val height = (_recentBlocks.value.maxOfOrNull { it.height } ?: 4_102_920L) + 1
    val hash = "0x" + AESEncryption.sha256("USER_BLOCK:$height:$username:$address:${System.currentTimeMillis()}").take(40)
    val block = BlockchainBlock(
      height = height,
      hash = hash,
      chain = chain,
      timestamp = System.currentTimeMillis(),
      validatorOrMiner = "Nutzer: $username ($address)",
      txCount = txCount,
      sizeKb = 42.0 + txCount * 1.5,
      reward = rewardDescription,
      extensionLicenseHash = SovereignLicenseData.LICENSE_HASH,
      isLocalUserBlock = true,
      userOrigin = "Eigener Block (Nutzer: $username)"
    )
    recordMinedBlock(block)
    return block
  }

  fun recordGlobalTransaction(tx: WalletTransaction) {
    _globalTransactions.value = (listOf(tx) + _globalTransactions.value).take(100)
  }

  fun initializeDatabase(context: android.content.Context) {
    val db = com.example.db.AppDatabase.getDatabase(context)
    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
      val entities = _certificates.value.map { cert ->
        com.example.db.NecCertificateEntity(
          id = cert.id,
          title = cert.title,
          categoryId = cert.categoryId,
          categoryName = cert.categoryName,
          nftTokenId = cert.nftTokenId,
          databaseRecordId = cert.databaseRecordId,
          transferPolicy = cert.transferPolicy.name,
          unlockRequirement = cert.unlockRequirement,
          isUnlocked = cert.isUnlockedByDefault,
          notarialSealHash = cert.notarialSealHash,
          description = cert.description,
          licenseHash = cert.extensionLicenseHash
        )
      }
      db.necCertificateDao().insertAll(entities)
    }
  }
}
