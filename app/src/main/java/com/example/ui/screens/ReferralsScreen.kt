package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CustomerProfile
import com.example.model.ReferralReward
import com.example.model.ReferralStatus
import com.example.ui.ReferralSummary
import com.example.ui.UiState
import com.example.ui.components.ConfirmationHelper
import com.example.ui.theme.AmberPending
import com.example.ui.theme.AmberSurface
import com.example.ui.theme.BrushedSilver
import com.example.ui.theme.CardSlateBlue
import com.example.ui.theme.ChromeBorder
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.CrimsonSurface
import com.example.ui.theme.DeepRoyalNavy
import com.example.ui.theme.ElectricRoyalBlue
import com.example.ui.theme.ElevatedSapphire
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.EmeraldSurface
import com.example.ui.theme.IceCobalt
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.PlatinumWhite

@Composable
fun ReferralsScreen(
    profile: CustomerProfile,
    summary: ReferralSummary,
    referralsState: UiState<List<ReferralReward>>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Text(
            text = "Referral Rewards",
            style = MaterialTheme.typography.headlineMedium,
            color = PlatinumWhite
        )
        Text(
            text = "Earn on every eligible completed booking — pending until verified",
            style = MaterialTheme.typography.bodySmall,
            color = MutedSilver
        )
        Spacer(Modifier.height(12.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Reward Balance Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ElevatedSapphire,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, IceCobalt.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(listOf(DeepRoyalNavy, CardSlateBlue))
                            )
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = IceCobalt)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Reward Balance",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrushedSilver
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Verified Balance", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                                Text(
                                    text = "₹${summary.verifiedBalanceInr}",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = EmeraldSuccess,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${summary.verifiedCount} verified trips",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrushedSilver
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Pending Verification", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                                Text(
                                    text = "₹${summary.pendingBalanceInr}",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = AmberPending,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${summary.pendingCount} pending trips",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrushedSilver
                                )
                            }
                        }
                    }
                }
            }

            // Personal Referral Code Card
            item {
                Surface(
                    color = ElevatedSapphire,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ChromeBorder, RoundedCornerShape(20.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Your Drive Bee Referral Code",
                            style = MaterialTheme.typography.titleSmall,
                            color = BrushedSilver
                        )
                        Surface(
                            color = DeepRoyalNavy,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, IceCobalt.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        ) {
                            Text(
                                text = profile.referralCode,
                                style = MaterialTheme.typography.headlineMedium,
                                color = IceCobalt,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(vertical = 14.dp, horizontal = 16.dp)
                                    .testTag("my_referral_code_text")
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("Referral Code", profile.referralCode))
                                    Toast.makeText(context, "Copied ${profile.referralCode}", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).testTag("copy_referral_button")
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Copy Code")
                            }
                            Button(
                                onClick = {
                                    ConfirmationHelper.shareReferralCode(
                                        context,
                                        profile.referralCode,
                                        profile.fullName
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricRoyalBlue),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).testTag("share_referral_button")
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share")
                            }
                        }
                    }
                }
            }

            // Reward Rules & Fraud Protection Card
            item {
                Surface(
                    color = CardSlateBlue,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ChromeBorder, RoundedCornerShape(18.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Shield, contentDescription = null, tint = IceCobalt, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Verified Referral Rules", style = MaterialTheme.typography.titleSmall, color = PlatinumWhite)
                        }
                        Text(
                            text = "• ₹5 reward for every eligible booking with Verified App Referral.\n" +
                                "• ₹10 reward for every eligible booking with a Customer-to-Customer referral code.\n" +
                                "• Repeatable on every eligible completed trip (not limited to first ride).\n" +
                                "• One reward per booking ID; self-referrals blocked; rewards stay Pending until trip verification.",
                            style = MaterialTheme.typography.bodySmall,
                            color = BrushedSilver
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Referral History",
                    style = MaterialTheme.typography.titleLarge,
                    color = PlatinumWhite
                )
            }

            when (referralsState) {
                is UiState.Loading -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = IceCobalt)
                        }
                    }
                }
                is UiState.Error -> {
                    item { Text(referralsState.message, color = CrimsonError) }
                }
                is UiState.Success -> {
                    val items = referralsState.data
                    if (items.isEmpty()) {
                        item {
                            Surface(
                                color = ElevatedSapphire,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Stars, contentDescription = null, tint = IceCobalt)
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = "No referral rewards yet. Book a cab with a referral code to earn ₹5 or ₹10 per completed trip.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSilver
                                    )
                                }
                            }
                        }
                    } else {
                        items(items, key = { it.id }) { reward ->
                            val (bg, fg) = when (reward.statusEnum) {
                                ReferralStatus.PENDING -> AmberSurface to AmberPending
                                ReferralStatus.CREDITED -> EmeraldSurface to EmeraldSuccess
                                ReferralStatus.CANCELLED -> CrimsonSurface to CrimsonError
                            }
                            Surface(
                                color = ElevatedSapphire,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, ChromeBorder, RoundedCornerShape(16.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = reward.typeEnum.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = PlatinumWhite
                                        )
                                        Text(
                                            text = "Booking ${reward.bookingRef} • Code ${reward.referralCodeUsed}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MutedSilver
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "+₹${reward.rewardAmount}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = fg,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
                                            Text(
                                                text = reward.statusEnum.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = fg,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
