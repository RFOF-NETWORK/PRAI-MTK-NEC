package org.rfof.shared

/**
 * SupplyController enforcing the 50:50 rule and bit-byte prefix exponential scaling.
 * Currency starts at 0.0 and cannot fall below zero.
 * Minting is strictly locked to RFOF-NETWORK and SATORAMY roles.
 */
class SupplyController(
  initialSupply: Double = 0.0,
  initialPriceUsd: Double = 0.0
) {
  var currentSupply: Double = initialSupply
    private set

  var currentPriceUsd: Double = initialPriceUsd
    private set

  var roundTrips: Int = 0
    private set

  // Exponential scaling factor per round-trip: 1.5 (50% increase)
  private val scalingFactor: Double = 1.5

  /**
   * Applies n round trips with 50%:50% exponential growth.
   */
  fun applyRoundTrips(rounds: Int) {
    require(rounds >= 0) { "Round trips cannot be negative" }
    for (i in 0 until rounds) {
      if (currentSupply == 0.0) currentSupply = 1.0
      if (currentPriceUsd == 0.0) currentPriceUsd = 1.0
      currentSupply *= scalingFactor
      currentPriceUsd *= scalingFactor
      roundTrips++
    }
  }

  /**
   * Mints new supply. Strictly role-gated.
   */
  fun mint(role: UserRoleType, amount: Double, memo: String = "") {
    require(role == UserRoleType.SATORAMY || role == UserRoleType.RFOF_NETWORK) {
      "SECURITY_VIOLATION: Minting is strictly restricted to SATORAMY or RFOF-NETWORK. Role $role is unauthorized."
    }
    require(amount > 0.0) { "Mint amount must be positive" }
    currentSupply += amount
  }

  /**
   * Burns supply. Cannot decrease below 0.0.
   */
  fun burn(role: UserRoleType, amount: Double) {
    require(role == UserRoleType.SATORAMY || role == UserRoleType.RFOF_NETWORK) {
      "SECURITY_VIOLATION: Burning is strictly restricted to SATORAMY or RFOF-NETWORK."
    }
    require(amount > 0.0) { "Burn amount must be positive" }
    require(currentSupply >= amount) {
      "UNDERFLOW_PROTECTION: Cannot burn $amount. Current supply is $currentSupply (cannot drop below 0.0)."
    }
    currentSupply -= amount
  }

  /**
   * Registers a deposit or withdrawal fee with 50%:50% Supply / Price adjustment
   */
  fun processTransactionFee(feeAmount: Double) {
    if (feeAmount <= 0.0) return
    val half = feeAmount / 2.0
    currentSupply += half
    currentPriceUsd += half * 0.1
  }
}
