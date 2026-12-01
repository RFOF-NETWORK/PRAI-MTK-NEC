package com.example.crypto

/**
 * ISO 13616 IBAN Validator (Modulo 97) & ISO 9362 BIC Validator
 * Android / JVM implementation for DAI EURO-NETWORK GPCB.
 */
object IbanValidator {

  /**
   * Validates an IBAN according to ISO 13616 (Modulo 97 algorithm).
   */
  fun isValid(rawIban: String): Boolean = validateIban(rawIban)

  fun validateIban(rawIban: String): Boolean {
    val clean = rawIban.replace("\\s".toRegex(), "").uppercase()
    if (clean.length < 15 || clean.length > 34) return false

    // First two letters, next two digits
    if (!clean.substring(0, 2).all { it in 'A'..'Z' }) return false
    if (!clean.substring(2, 4).all { it in '0'..'9' }) return false

    // Rearrange: move 4 initial characters to end
    val rearranged = clean.substring(4) + clean.substring(0, 4)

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

    var remainder = 0
    for (char in numericString) {
      val digit = char - '0'
      remainder = (remainder * 10 + digit) % 97
    }

    return remainder == 1
  }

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
