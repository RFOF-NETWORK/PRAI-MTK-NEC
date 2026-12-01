package org.rfof.shared

/**
 * ISO 13616 IBAN Validator (Modulo 97) and ISO 9362 BIC Validator
 * for DAI EURO-NETWORK GPCB (Goldenphoenixcentralbank).
 */
object IbanValidator {

  /**
   * Validates an IBAN according to ISO 13616 (Modulo 97 algorithm).
   */
  fun validateIban(rawIban: String): Boolean {
    val clean = rawIban.replace("\\s".toRegex(), "").uppercase()
    if (clean.length < 15 || clean.length > 34) return false

    // First two must be letters, next two digits
    if (!clean.substring(0, 2).all { it in 'A'..'Z' }) return false
    if (!clean.substring(2, 4).all { it in '0'..'9' }) return false

    // Move first 4 characters to the end
    val rearranged = clean.substring(4) + clean.substring(0, 4)

    // Convert letters to digits (A=10, B=11 ... Z=35)
    val numericString = buildString {
      for (char in rearranged) {
        if (char in '0'..'9') {
          append(char)
        } else if (char in 'A'..'Z') {
          append(char - 'A' + 10)
        } else {
          return false
        }
      }
    }

    // Compute mod 97 on large numeric string piece-by-piece
    var remainder = 0
    for (char in numericString) {
      val digit = char - '0'
      remainder = (remainder * 10 + digit) % 97
    }

    return remainder == 1
  }

  /**
   * Validates a BIC / SWIFT code according to ISO 9362 (8 or 11 characters).
   * Format: 4 letters (bank code) + 2 letters (country code) + 2 alphanumeric (location) + optional 3 alphanumeric (branch)
   */
  fun validateBic(rawBic: String): Boolean {
    val clean = rawBic.replace("\\s".toRegex(), "").uppercase()
    if (clean.length != 8 && clean.length != 11) return false

    val bankCode = clean.substring(0, 4)
    val countryCode = clean.substring(4, 6)
    val locationCode = clean.substring(6, 8)

    if (!bankCode.all { it in 'A'..'Z' }) return false
    if (!countryCode.all { it in 'A'..'Z' }) return false
    if (!locationCode.all { it in 'A'..'Z' || it in '0'..'9' }) return false

    if (clean.length == 11) {
      val branchCode = clean.substring(8, 11)
      if (!branchCode.all { it in 'A'..'Z' || it in '0'..'9' }) return false
    }

    return true
  }

  /**
   * Generates a sample GPCB DAI Bank account for sovereign users.
   */
  fun formatGpcbIban(countryCode: String = "DE", bankCode: String = "10050000", accountNumber: String = "1234567890"): String {
    val bban = bankCode + accountNumber.padStart(10, '0')
    val testRearranged = bban + countryCode + "00"
    val numericString = buildString {
      for (char in testRearranged) {
        if (char in '0'..'9') append(char)
        else if (char in 'A'..'Z') append(char - 'A' + 10)
      }
    }
    var remainder = 0
    for (char in numericString) {
      remainder = (remainder * 10 + (char - '0')) % 97
    }
    val checkDigits = (98 - remainder).toString().padStart(2, '0')
    return "$countryCode$checkDigits$bban"
  }
}
