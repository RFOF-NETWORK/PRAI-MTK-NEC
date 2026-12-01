package com.example

import com.example.auth.AuthManager
import com.example.auth.UserRole
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class AuthSecurityTest {

  @Before
  fun setUp() {
    AuthManager.logout()
  }

  @Test
  fun testNoAutoLoginWithoutPassword() {
    val resultEmpty = AuthManager.loginWithCredentials("RFOF-NETWORK", "")
    assertFalse(resultEmpty.success)
    assertEquals(UserRole.GUEST, AuthManager.currentUser.value.role)

    val resultBlank = AuthManager.loginWithCredentials("Satoramy", "   ")
    assertFalse(resultBlank.success)
    assertEquals(UserRole.GUEST, AuthManager.currentUser.value.role)
  }

  @Test
  fun testFailedPasswordRejectsAndDoesNotCreateSession() {
    val resultWrong = AuthManager.loginWithCredentials("Satoramy", "WrongPassword123")
    assertFalse(resultWrong.success)
    assertEquals(UserRole.GUEST, AuthManager.currentUser.value.role)
  }

  @Test
  fun testPublicProfilesDoNotExposeEmail() {
    assertNull(AuthManager.currentUser.value.email)
    assertNull(AuthManager.RFOF_ADMIN_PROFILE.email)
    assertNull(AuthManager.SATORAMY_PROFILE.email)
    assertNull(AuthManager.GUEST_PROFILE.email)
    assertNull(AuthManager.DEFAULT_USER_PROFILE.email)
  }

  @Test
  fun testSuccessfulLoginWithValidPasswordOnly() {
    val result = AuthManager.loginWithCredentials("Satoramy", "SatoramyAdmin2026!")
    assertTrue(result.success)
    assertEquals("Satoramy", AuthManager.currentUser.value.username)
    assertEquals(UserRole.ADMIN, AuthManager.currentUser.value.role)
    assertTrue(AuthManager.isAdmin)
    assertNull(AuthManager.currentUser.value.email)
  }

  @Test
  fun testRfofNetworkPasswordLoginSharesPasswordWithSatoramy() {
    val result = AuthManager.loginWithCredentials("RFOF-NETWORK", "SatoramyAdmin2026!")
    assertTrue(result.success)
    assertEquals("RFOF-NETWORK", AuthManager.currentUser.value.username)
    assertEquals(UserRole.ADMIN, AuthManager.currentUser.value.role)
    assertTrue(AuthManager.isAdmin)
  }

  @Test
  fun testDualIdentityMasterPhrasesAuth() {
    val phrase = "vault alpha omega genesis 2026 rfof sovereign guardian"
    val result = AuthManager.loginWithCredentials("Satoramy", phrase)
    assertTrue(result.success)
    assertEquals("Satoramy", AuthManager.currentUser.value.username)
    assertTrue(AuthManager.isAdmin)
  }

  @Test
  fun testRateLimitingLocksOutAfterFiveFailedAttempts() {
    for (i in 1..4) {
      val res = AuthManager.loginWithCredentials("Satoramy", "BadPass$i")
      assertFalse(res.success)
      assertEquals(UserRole.GUEST, AuthManager.currentUser.value.role)
    }
    val res5 = AuthManager.loginWithCredentials("Satoramy", "BadPass5")
    assertFalse(res5.success)
    assertTrue(AuthManager.isLockedOut())

    // Even correct password is now blocked during active lockout window
    val resLocked = AuthManager.loginWithCredentials("Satoramy", "SatoramyAdmin2026!")
    assertFalse(resLocked.success)
    assertTrue(resLocked.message.contains("Sicherheits-Lockout aktiv"))
  }

  @Test
  fun testGuestCannotSeeWalletOrTreugeberBalances() {
    // Guest starts with empty assets and no transaction visibility
    AuthManager.logout()
    com.example.data.WalletRepository.refreshAssetsForCurrentRole()
    assertTrue(com.example.data.WalletRepository.assets.value.isEmpty())
    assertTrue(com.example.data.WalletRepository.transactions.value.isEmpty())
    assertEquals(UserRole.GUEST, AuthManager.currentUser.value.role)
  }

  @Test
  fun testCurrencyOperationsSendReceiveSwapWorkProperly() {
    // Authenticate as verified user to perform wallet operations
    val loginRes = AuthManager.loginWithCredentials("Satoramy", "SatoramyAdmin2026!")
    assertTrue(loginRes.success)
    com.example.data.WalletRepository.refreshAssetsForCurrentRole()

    // 1. Test Deposit (Empfangen)
    val initialEth = com.example.data.WalletRepository.assets.value.find { it.chain == com.example.model.CryptoChain.ETH }?.balance ?: 0.0
    com.example.data.WalletRepository.deposit(com.example.model.CryptoChain.ETH, 1.5, "Test Empfangen")
    val afterDeposit = com.example.data.WalletRepository.assets.value.find { it.chain == com.example.model.CryptoChain.ETH }?.balance ?: 0.0
    assertTrue(afterDeposit >= initialEth + 1.49)

    // 2. Test Withdraw (Versenden)
    val beforeWithdraw = com.example.data.WalletRepository.assets.value.find { it.chain == com.example.model.CryptoChain.ETH }?.balance ?: 0.0
    val withdrawSuccess = com.example.data.WalletRepository.withdraw(com.example.model.CryptoChain.ETH, "0xRecipientVault", 0.5)
    assertTrue(withdrawSuccess)
    val afterWithdraw = com.example.data.WalletRepository.assets.value.find { it.chain == com.example.model.CryptoChain.ETH }?.balance ?: 0.0
    assertEquals(beforeWithdraw - 0.5, afterWithdraw, 0.01)

    // 3. Test Swap
    val swapResult = com.example.data.WalletRepository.swap(
      fromChain = com.example.model.CryptoChain.ETH,
      toChain = com.example.model.CryptoChain.BTC,
      amountFrom = 0.5
    )
    assertNotNull(swapResult)
    assertTrue(swapResult!! > 0.0)
  }

  @Test
  fun testRegularUserCannotMintSupplyOutOfThinAir() {
    // Normal user registers and logs in
    val regResult = AuthManager.registerAccount("TestNutzer", "NutzerPass123!", com.example.auth.UserType.KUNDE)
    assertTrue(regResult.success)
    assertEquals(UserRole.USER, AuthManager.currentUser.value.role)
    assertFalse(AuthManager.isAdmin)
    assertFalse(AuthManager.currentUser.value.isMtkHolderAllowed)
    assertFalse(AuthManager.currentUser.value.isEscrowAuthorized)

    // Regular user cannot hold or mint MTK from thin air
    assertFalse(AuthManager.currentUser.value.role == UserRole.ADMIN)
    assertNotEquals("Satoramy", AuthManager.currentUser.value.username)
    assertNotEquals("RFOF-NETWORK", AuthManager.currentUser.value.username)
  }

  @Test
  fun testGuestCannotAccessOrBindProviders() = kotlinx.coroutines.runBlocking {
    AuthManager.logout()
    // 1. Guest cannot access providers
    assertFalse(AuthManager.canAccessProviders())
    assertEquals(UserRole.GUEST, AuthManager.currentUser.value.role)
    assertNull(AuthManager.currentUser.value.email)

    // 2. All 5 providers are in standby and unlinked for guest
    val providers = AuthManager.parallelProviders.value
    assertEquals(5, providers.size)
    providers.values.forEach { state ->
      assertFalse(state.isEnabled)
      assertEquals("Nicht verknüpft", state.accountIdentifier)
      assertNull(state.activeToken)
    }

    // 3. Guest cannot authenticate or bind providers
    val bindAttempt = AuthManager.authenticateProvider(com.example.auth.AuthProviderType.GOOGLE, "hacker@test.com")
    assertFalse(bindAttempt.success)
    assertTrue(bindAttempt.message.contains("Gäste dürfen keine Fremdanbieter-Verbindungen"))

    // 4. Guest cannot link Google account
    val linkAttempt = AuthManager.linkGoogleAccount("guest@test.com")
    assertFalse(linkAttempt.success)
  }

  @Test
  fun testGoogleLoginAndProviderLinking() {
    AuthManager.logout()
    // 1. Login with Google (standard OAuth like Spotify / GitHub)
    val loginRes = AuthManager.loginWithGoogle("erfinder@gmail.com")
    assertTrue(loginRes.success)
    assertEquals(UserRole.USER, AuthManager.currentUser.value.role)
    assertEquals("erfinder@gmail.com", AuthManager.currentUser.value.email)
    assertTrue(AuthManager.canAccessProviders())

    // 2. Google provider is now connected for this authenticated user
    val googleState = AuthManager.parallelProviders.value[com.example.auth.AuthProviderType.GOOGLE]
    assertNotNull(googleState)
    assertTrue(googleState!!.isEnabled)
    assertEquals("erfinder@gmail.com", googleState.accountIdentifier)

    // 3. On logout, all providers are reset to standby
    AuthManager.logout()
    assertFalse(AuthManager.canAccessProviders())
    assertNull(AuthManager.currentUser.value.email)
    assertFalse(AuthManager.parallelProviders.value[com.example.auth.AuthProviderType.GOOGLE]!!.isEnabled)
  }

  @Test
  fun testNonSatoramyUserZeroValuesAndPhrasePasswordManagement() {
    AuthManager.logout()

    // 1. Register & login with a custom user (NOT Satoramy, NOT RFOF-NETWORK)
    val reg = AuthManager.registerAccount("MaxMustermann", "MeinSicheresPasswort2026!")
    assertTrue(reg.success)

    // 2. Verified: Role is strictly USER, NEVER ADMIN
    assertEquals(UserRole.USER, AuthManager.currentUser.value.role)
    assertFalse(AuthManager.isAdmin)
    assertNotEquals("Satoramy", AuthManager.currentUser.value.username)
    assertNotEquals("RFOF-NETWORK", AuthManager.currentUser.value.username)

    // 3. Verified: At begin: 0 values, 0 interactions, and wallet must be created!
    com.example.data.WalletRepository.refreshAssetsForCurrentRole()
    assertFalse(com.example.data.WalletRepository.isWalletCreated.value)
    assertTrue(com.example.data.WalletRepository.assets.value.isEmpty())
    assertTrue(com.example.data.WalletRepository.transactions.value.isEmpty())
    assertFalse(com.example.data.WalletRepository.hasPhraseProtectionPassword.value)

    // 4. Create wallet with phrase protection password
    val createRes = com.example.data.WalletRepository.createWalletForCurrentUser("PhrasenPass123!")
    assertTrue(createRes.success)
    assertTrue(com.example.data.WalletRepository.isWalletCreated.value)
    assertTrue(com.example.data.WalletRepository.hasPhraseProtectionPassword.value)
    assertTrue(com.example.data.WalletRepository.isPhraseLocked.value)

    // 5. Verified after creation: All balances start at strictly 0.0 (0 values) & 0 transactions
    val assets = com.example.data.WalletRepository.assets.value
    assertFalse(assets.isEmpty())
    val totalUsd = assets.sumOf { it.usdValue }
    assertEquals(0.0, totalUsd, 0.001)
    assets.forEach { asset ->
      assertEquals(0.0, asset.balance, 0.0001)
    }
    assertTrue(com.example.data.WalletRepository.transactions.value.isEmpty())

    // 6. Phrases are locked: getVisibleSeedPhrase() returns null
    assertNull(com.example.data.WalletRepository.getVisibleSeedPhrase())

    // 7. Wrong password fails to unlock
    val wrongUnlock = com.example.data.WalletRepository.unlockSeedPhrase("FalschesPasswort")
    assertFalse(wrongUnlock.success)
    assertTrue(com.example.data.WalletRepository.isPhraseLocked.value)
    assertNull(com.example.data.WalletRepository.getVisibleSeedPhrase())

    // 8. Correct password unlocks phrases
    val correctUnlock = com.example.data.WalletRepository.unlockSeedPhrase("PhrasenPass123!")
    assertTrue(correctUnlock.success)
    assertFalse(com.example.data.WalletRepository.isPhraseLocked.value)
    val words = com.example.data.WalletRepository.getVisibleSeedPhrase()
    assertNotNull(words)
    assertEquals(12, words!!.size)

    // 9. Re-lock phrases
    com.example.data.WalletRepository.lockSeedPhrase()
    assertTrue(com.example.data.WalletRepository.isPhraseLocked.value)
    assertNull(com.example.data.WalletRepository.getVisibleSeedPhrase())

    // 10. Edit / change phrase protection password
    val changeRes = com.example.data.WalletRepository.setOrChangePhrasePassword(
      currentPassword = "PhrasenPass123!",
      newPassword = "NeuesPhrasenPasswort999!"
    )
    assertTrue(changeRes.success)

    // 11. Old password no longer works, new password unlocks
    val oldAttempt = com.example.data.WalletRepository.unlockSeedPhrase("PhrasenPass123!")
    assertFalse(oldAttempt.success)

    val newAttempt = com.example.data.WalletRepository.unlockSeedPhrase("NeuesPhrasenPasswort999!")
    assertTrue(newAttempt.success)
    assertFalse(com.example.data.WalletRepository.isPhraseLocked.value)
  }

  @Test
  fun testIbanValidationIso13616() {
    // Valid German IBANs (Sparkasse & Deutsche Bank formats)
    val validIban = "DE89370400440532013000"
    assertTrue(com.example.crypto.IbanValidator.isValid(validIban))
    assertTrue(com.example.crypto.IbanValidator.validateIban("DE89 3704 0044 0532 0130 00"))

    // Invalid IBANs (checksum failure or invalid characters)
    assertFalse(com.example.crypto.IbanValidator.isValid("DE89370400440532013001"))
    assertFalse(com.example.crypto.IbanValidator.isValid("INVALID_IBAN"))

    // BIC validation (ISO 9362)
    assertTrue(com.example.crypto.IbanValidator.validateBic("DBEUDD33XXX"))
    assertTrue(com.example.crypto.IbanValidator.validateBic("DEUTDEDD"))
    assertFalse(com.example.crypto.IbanValidator.validateBic("SHORT"))
  }

  @Test
  fun testStartWalletHdDerivation() {
    // 1. ID Cryptography: Username + Password Entropy -> System ID
    val systemId = com.example.crypto.StartWallet.deriveSystemId("Satoramy", "SecretEntropy2026!")
    assertTrue(systemId.startsWith("SID-"))
    assertEquals(20, systemId.length)

    // 2. BIP-39 Mnemonic -> HD Wallet Derivation (ETH, BTC SegWit, TON)
    val mnemonic = listOf(
      "abandon", "ability", "able", "about", "above", "absent",
      "absorb", "abstract", "absurd", "abuse", "access", "accident"
    )
    val wallet = com.example.crypto.StartWallet.deriveAddressesFromMnemonic(mnemonic)
    assertTrue(wallet.ethAddress.startsWith("0x"))
    assertEquals(42, wallet.ethAddress.length)
    assertTrue(wallet.btcAddress.startsWith("bc1q"))
    assertTrue(wallet.tonAddress.startsWith("EQ"))
    assertTrue(wallet.systemId.startsWith("ID-"))
  }

  @Test
  fun testGenesisFolgeblockHardcodedAddresses() {
    val btcMetaMask = "bc1qkrf5rpr99v9xhqkkml9wtf7d0j7htrjy3v0ysa"
    val ethMetaMask = "0x554Dc4E7023B386793839Df1dFd00b13C871b2Cf"
    val tonKeeper = "UQDk-1Gqc4YIC22LTAAZLxomhkyp-V52B0yaeHgmk3t9Lli6"

    // Verify constant addresses in WalletRepository
    assertEquals(btcMetaMask, com.example.data.WalletRepository.SATORAMY_METAMASK_BTC)
    assertEquals(ethMetaMask, com.example.data.WalletRepository.SATORAMY_METAMASK_ETH)
    assertEquals(tonKeeper, com.example.data.WalletRepository.SATORAMY_KEEPER_TON)

    // Verify recent blocks contains Genesis Folgeblock #4.102.919
    val genesisBlock = com.example.data.ExplorerRepository.recentBlocks.value.find { it.height == 4_102_919L }
    assertNotNull(genesisBlock)
    assertTrue(genesisBlock!!.hash.contains(btcMetaMask))
    assertTrue(genesisBlock.reward.contains("12.85 BTC"))
  }
}

