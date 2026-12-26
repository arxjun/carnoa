package com.example.security

import java.util.Calendar
import java.util.UUID

enum class PaymentMethodType(val label: String) {
    CARD("Credit / Debit Card"),
    UPI("Instant UPI / Bank Pay"),
    COD("Cash on Delivery")
}

data class CardValidationResult(
    val isValid: Boolean,
    val brand: String = "Card",
    val errorMessage: String? = null
)

object PaymentValidator {
    private val upiRegex = Regex("^[a-zA-Z0-9._-]{2,}@[a-zA-Z]{2,}$")

    fun detectCardBrand(rawDigits: String): String {
        val digits = rawDigits.filter { it.isDigit() }
        return when {
            digits.startsWith("4") -> "Visa"
            digits.startsWith("51") || digits.startsWith("52") || digits.startsWith("53") ||
                digits.startsWith("54") || digits.startsWith("55") ||
                (digits.length >= 4 && (digits.take(4).toIntOrNull() in 2221..2720)) -> "Mastercard"
            digits.startsWith("34") || digits.startsWith("37") -> "Amex"
            digits.startsWith("60") || digits.startsWith("65") || digits.startsWith("81") -> "RuPay"
            else -> "Card"
        }
    }

    fun isValidLuhn(rawDigits: String): Boolean {
        val digits = rawDigits.filter { it.isDigit() }
        if (digits.length !in 13..19) return false
        var sum = 0
        var doubleDigit = false
        for (i in digits.length - 1 downTo 0) {
            var digit = digits[i] - '0'
            if (doubleDigit) {
                digit *= 2
                if (digit > 9) digit -= 9
            }
            sum += digit
            doubleDigit = !doubleDigit
        }
        return sum % 10 == 0
    }

    fun validateCard(
        cardNumber: String,
        expiryMmYy: String,
        cvv: String,
        cardHolderName: String
    ): CardValidationResult {
        val digits = cardNumber.filter { it.isDigit() }
        val brand = detectCardBrand(digits)
        if (cardHolderName.trim().length < 2) {
            return CardValidationResult(false, brand, "Enter cardholder name")
        }
        if (!isValidLuhn(digits)) {
            return CardValidationResult(false, brand, "Enter a valid card number")
        }
        val cleanExpiry = expiryMmYy.filter { it.isDigit() }
        if (cleanExpiry.length != 4) {
            return CardValidationResult(false, brand, "Enter expiry as MM/YY")
        }
        val month = cleanExpiry.substring(0, 2).toIntOrNull() ?: 0
        val yearTwoDigits = cleanExpiry.substring(2, 4).toIntOrNull() ?: -1
        if (month !in 1..12) {
            return CardValidationResult(false, brand, "Invalid expiry month")
        }
        val now = Calendar.getInstance()
        val currentYear = now.get(Calendar.YEAR) % 100
        val currentMonth = now.get(Calendar.MONTH) + 1
        if (yearTwoDigits < currentYear || (yearTwoDigits == currentYear && month < currentMonth)) {
            return CardValidationResult(false, brand, "Card is expired")
        }
        val expectedCvvLen = if (brand == "Amex") 4 else 3
        val cleanCvv = cvv.filter { it.isDigit() }
        if (cleanCvv.length < expectedCvvLen || cleanCvv.length > 4) {
            return CardValidationResult(false, brand, "Enter a valid $expectedCvvLen-digit CVV")
        }
        return CardValidationResult(true, brand)
    }

    fun validateUpi(upiId: String): Boolean = upiRegex.matches(upiId.trim())

    fun formatCardNumber(input: String): String {
        val digits = input.filter { it.isDigit() }.take(16)
        return digits.chunked(4).joinToString(" ")
    }

    fun formatExpiry(input: String): String {
        val digits = input.filter { it.isDigit() }.take(4)
        return if (digits.length <= 2) digits else "${digits.substring(0, 2)}/${digits.substring(2)}"
    }

    fun maskPaymentMethod(
        methodType: PaymentMethodType,
        cardNumber: String = "",
        upiId: String = ""
    ): String = when (methodType) {
        PaymentMethodType.CARD -> {
            val digits = cardNumber.filter { it.isDigit() }
            val last4 = if (digits.length >= 4) digits.takeLast(4) else "0000"
            "${detectCardBrand(digits)} •••• $last4"
        }
        PaymentMethodType.UPI -> {
            val trimmed = upiId.trim()
            val parts = trimmed.split("@")
            if (parts.size == 2 && parts[0].length >= 2) {
                "UPI (${parts[0].take(2)}•••@${parts[1]})"
            } else {
                "UPI Instant Pay"
            }
        }
        PaymentMethodType.COD -> "Cash on Delivery"
    }

    fun generateTransactionReference(methodType: PaymentMethodType): String {
        val prefix = when (methodType) {
            PaymentMethodType.CARD -> "GW-CARD"
            PaymentMethodType.UPI -> "GW-UPI"
            PaymentMethodType.COD -> "GW-COD"
        }
        val token = UUID.randomUUID().toString().replace("-", "").take(8).uppercase()
        return "$prefix-$token"
    }
}
