package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.model.TaxiBooking
import java.net.URLEncoder

object ConfirmationHelper {

    fun buildBookingMessage(booking: TaxiBooking): String {
        val referralLine = if (booking.referralRewardAmount > 0L) {
            "\nReferral: ${booking.referralCodeUsed ?: "DRIVEBEE"} (₹${booking.referralRewardAmount} pending trip verification)"
        } else ""
        val fareText = if (booking.estimatedFare > 0L) {
            "₹${booking.estimatedFare}"
        } else {
            "As per tariff"
        }
        return buildString {
            append("DRIVE BEE CABS - Booking Confirmation\n")
            append("Ref: ${booking.bookingRef}\n")
            append("Passenger: ${booking.customerName} (${booking.customerMobile})\n")
            append("Trip: ${booking.tripTypeEnum.label} | ${booking.vehicleEnum.displayName}\n")
            append("Pickup: ${booking.pickupAddress}\n")
            append("Drop: ${booking.dropAddress}\n")
            append("Distance: ${booking.distanceKm} km\n")
            append("Date & Time: ${booking.pickupDateLabel}\n")
            append("Estimated Fare: $fareText")
            append(referralLine)
        }
    }

    fun launchCallDispatch(context: Context, dispatchPhone: String): Boolean {
        val cleaned = dispatchPhone.filter { it.isDigit() || it == '+' }
        if (cleaned.length < 7) {
            Toast.makeText(
                context,
                "Please set the Drive Bee Dispatch Phone in the Tariff / Settings tab first.",
                Toast.LENGTH_LONG
            ).show()
            return false
        }
        return try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned"))
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No phone dialer available on this device.", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun launchWhatsAppBooking(context: Context, whatsappNumber: String, booking: TaxiBooking): Boolean {
        val message = buildBookingMessage(booking)
        val encodedText = URLEncoder.encode(message, "UTF-8")
        val digits = whatsappNumber.filter { it.isDigit() }
        val formattedDigits = when {
            digits.length == 10 -> "91$digits"
            else -> digits
        }
        val url = if (formattedDigits.length >= 10) {
            "https://wa.me/$formattedDigits?text=$encodedText"
        } else {
            "https://wa.me/?text=$encodedText"
        }
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            // Fallback to generic share sheet so customer can send via any messaging app
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            context.startActivity(Intent.createChooser(share, "Send Booking Confirmation"))
            true
        }
    }

    fun shareReferralCode(context: Context, referralCode: String, customerName: String) {
        val text = "Book luxury rides across Tamil Nadu with DRIVE BEE CABS (Drive Bee Taxi)! " +
            "Use my referral code $referralCode on every eligible booking for a ₹10 verified reward. " +
            "Shared by $customerName."
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share Drive Bee Referral Code"))
    }
}
