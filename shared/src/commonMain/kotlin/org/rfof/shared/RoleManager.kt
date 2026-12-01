package org.rfof.shared

enum class UserRoleType {
  GUEST,
  USER,
  RFOF_NETWORK,
  SATORAMY
}

enum class KycStatus {
  UNVERIFIED,
  PENDING,
  VERIFIED
}

data class AuthContext(
  val username: String,
  val role: UserRoleType,
  val kycStatus: KycStatus = KycStatus.UNVERIFIED,
  val walletAddress: String = "",
  val customClaims: Map<String, Any> = emptyMap()
)

object RoleManager {
  fun isAdmin(role: UserRoleType): Boolean {
    return role == UserRoleType.SATORAMY || role == UserRoleType.RFOF_NETWORK
  }

  fun canAccessAdminData(authContext: AuthContext): Boolean {
    return isAdmin(authContext.role)
  }

  fun canAccessBankingAndEscrow(authContext: AuthContext): Boolean {
    // Admin always has access; regular users require KYC verification
    if (isAdmin(authContext.role)) return true
    return authContext.role == UserRoleType.USER && authContext.kycStatus == KycStatus.VERIFIED
  }

  fun canViewWallet(authContext: AuthContext): Boolean {
    return authContext.role != UserRoleType.GUEST
  }

  fun canPerformMintOrBurn(authContext: AuthContext): Boolean {
    return isAdmin(authContext.role)
  }

  fun validateActionPermission(authContext: AuthContext, requiredRole: UserRoleType): Boolean {
    return when (requiredRole) {
      UserRoleType.GUEST -> true
      UserRoleType.USER -> authContext.role != UserRoleType.GUEST
      UserRoleType.RFOF_NETWORK, UserRoleType.SATORAMY -> isAdmin(authContext.role)
    }
  }
}
