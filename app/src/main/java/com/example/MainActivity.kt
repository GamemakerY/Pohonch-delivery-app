package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.Language
import com.example.ui.TruckStatus
import com.example.ui.CargoItem
import com.example.ui.DryRunViewModel
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(BackgroundLight)
                        .statusBarsPadding()
                        .navigationBarsPadding(),
                    containerColor = BackgroundLight
                ) { innerPadding ->
                    PohonchDashboard(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

// Localization Helper Definition
object Loc {
    fun t(key: String, lang: Language): String {
        val en = mapEn[key] ?: key
        val hi = mapHi[key] ?: en
        return if (lang == Language.HI) hi else en
    }

    private val mapEn = mapOf(
        "title" to "Pohonch",
        "subtitle" to "Autonomous B2B Return-Freight Engine",
        "desc" to "Hyper-efficient zero-staging return cargo matching for trucks in India.",
        "role_trucker" to "🚚 Trucker",
        "role_cargo" to "🏢 Cargo",
        "language_label" to "Language (भाषा)",
        "reset" to "Reset Sim",
        "active_truck" to "ACTIVE TRUCK DETAILS",
        "vehicle" to "Vehicle:",
        "driver" to "Driver:",
        "asset_type" to "Asset Type:",
        "route_progress" to "FASTag Telemetry Route Tracker",
        "simulate_toll" to "Simulate Next Highway FASTag Toll Crossing",
        "status_label" to "Truck Status:",
        "empty_window_active" to "Arrived / Empty Window Active",
        "enroute_empty" to "En Route (Empty) / Looking for return cargo",
        "matchmaker_title" to "Predictive Return-Freight Matchmaker",
        "time_moat_title" to "Time-Optimization Moat (24h Window)",
        "time_moat_desc" to "Securing returns 24 hours prior to offload bypasses traditional multi-day parking lot staging visual delays.",
        "available_contracts" to "Available Return Cargo Matches",
        "payout" to "Payout:",
        "weight" to "Cargo Weight:",
        "accept_contract" to "Accept Contract",
        "bound_secured" to "Match Secured (Escrow Active)",
        "escrow_title" to "Trustless 60/40 Split Escrow Wallet",
        "escrow_empty" to "Awaiting Active Return Cargo Acceptance",
        "escrow_empty_tip" to "Select and accept a predictive return cargo match from the matchmaker board to initialize secure escrow billing.",
        "phase1_title" to "Phase 1: Fuel Advance Payout (60%)",
        "phase1_desc" to "Disburses 60% of guaranteed return route payout to driver wallet via integrated UPI for diesel & highway tolls.",
        "disburse_advance" to "Disburse Advance",
        "disbursed" to "DISBURSED",
        "locked" to "LOCKED",
        "phase2_title" to "Phase 2: Completion Balance (40%)",
        "phase2_desc" to "Released to driver bank upon typing the secure 4-digit Driver Proof-of-Delivery OTP.",
        "enter_otp" to "Enter 4-Digit Proof-of-Delivery OTP",
        "verify_release" to "Verify & Release Remaining 40%",
        "correct_otp_prefix" to "Driver OTP:",
        "verified_desc" to "40% Balance Released Successfully. Escrow settled completely.",
        "cargo_hubs_title" to "Post Active Return Cargo Load Offer",
        "cargo_form_headline" to "Create Live Staging Request",
        "pickup_label" to "Pickup Hub / City Name",
        "dropoff_label" to "Dropoff Terminal / Destination",
        "weight_label" to "Total Cargo Weight (Tons)",
        "payout_label" to "Target Net Payout Offer (₹)",
        "vehicle_dropdown_label" to "Vehicle Asset Type Required",
        "post_cargo" to "Post Live Return Cargo Demand Offer",
        "active_listings_title" to "Live Return-Freight Bidding Board",
        "active_listings_subtitle" to "Instant matchmaker indexing for en-route drivers",
        "active_matching" to "Active Matching Search",
        "live_pulse" to "LIVE SIGNAL",
        "system_logs" to "Pohonch Engine Event Logging Feed",
        "sim_footer" to "SIM-Consent Cell Tower Triangulation Engine Active (Low-End Smartphone & Feature Phone Fallback Layer)"
    )

    private val mapHi = mapOf(
        "title" to "पहुँच",
        "subtitle" to "स्वायत्त बी2बी रिटर्न-फ्रेट इंजन",
        "desc" to "भारतीय ट्रकों के लिए शून्य-देरी रिटर्न कार्गो अनुकूलन सेवा।",
        "role_trucker" to "🚚 ट्रक चालक",
        "role_cargo" to "🏢 कार्गो",
        "language_label" to "भाषा (Language)",
        "reset" to "रीसेट करें",
        "active_truck" to "सक्रिय ट्रक विवरण",
        "vehicle" to "वाहन संख्या:",
        "driver" to "चालक:",
        "asset_type" to "वाहन श्रेणी:",
        "route_progress" to "फास्टैग टेलीमेट्री रूट मील का पत्थर ट्रैकर",
        "simulate_toll" to "अगला टोल नाका क्रॉसिंग सिमुलेट करें",
        "status_label" to "ट्रक की स्थिति:",
        "empty_window_active" to "गंतव्य पर पहुंचे / खाली रिटर्न विंडो सक्रिय",
        "enroute_empty" to "खाली मार्ग में / रिटर्न कार्गो की खोज",
        "matchmaker_title" to "भविष्यसूचक रिटर्न-फ्रेट मैचमेकर",
        "time_moat_title" to "समय-अनुकूलन सुरक्षा ढांचा (24 घंटे पहले)",
        "time_moat_desc" to "अनलोडिंग से 24 घंटे पहले वापसी का कार्गो बुक करना ड्राइवर को यार्डों पर होने वाले पारंपरिक बहु-दिवसीय नुकसान से बचाता है।",
        "available_contracts" to "उपलब्ध वापसी कार्गो आदेश",
        "payout" to "भुगतान:",
        "weight" to "वजन क्षमता:",
        "accept_contract" to "अनुबंध स्वीकार करें",
        "bound_secured" to "मैच सुरक्षित (एस्क्रो सक्रिय)",
        "escrow_title" to "ट्रस्टलेस 60/40 स्प्लिट एस्क्रो वॉलेट",
        "escrow_empty" to "सक्रिय रिटर्न कार्गो स्वीकृति की प्रतीक्षा है",
        "escrow_empty_tip" to "सुरक्षित एस्क्रो बिलिंग प्रारंभ करने के लिए मैचमेकर बोर्ड से वापसी का कार्गो चुनें और अनुबंध स्वीकार करें।",
        "phase1_title" to "चरण 1: ईंधन अग्रिम भुगतान (60%)",
        "phase1_desc" to "डीजल और टोल के लिए सीधे यूपीआई द्वारा 60% अग्रिम सहायता तत्काल ड्राइवर वॉलेट में भेज दी जाती है।",
        "disburse_advance" to "अग्रिम भुगतान भेजें",
        "disbursed" to "वितरित",
        "locked" to "लॉक किया गया",
        "phase2_title" to "चरण 2: पूर्णता शेष भुगतान (40%)",
        "phase2_desc" to "वितरण पूर्ण होने पर स्क्रीन पर मिलने वाले सुरक्षित 4-अंकीय ओटीपी को दर्ज करते ही शेष 40% ड्राइवर बैंक खाते में ट्रांसफर हो जाता है।",
        "enter_otp" to "सुरक्षित वितरण प्रमाण (OTP) दर्ज करें",
        "verify_release" to "ओटीपी सत्यापित करें और शेष 40% जारी करें",
        "correct_otp_prefix" to "चालक ओटीपी:",
        "verified_desc" to "40% शेष राशि सफलतापूर्वक जारी की गई। एस्क्रो पूरा हुआ।",
        "cargo_hubs_title" to "नया रिटर्न कार्गो लोड ऑफर अपलोड करें",
        "cargo_form_headline" to "लाइव स्टैगिंग डिमांड बनाएं",
        "pickup_label" to "पिकअप केंद्र (हब / शहर)",
        "dropoff_label" to "ड्रॉपऑफ टर्मिनल (गंतव्य)",
        "weight_label" to "कुल वजन क्षमता (टन)",
        "payout_label" to "लक्षित शुद्ध भुगतान मूल्य (₹)",
        "vehicle_dropdown_label" to "आवश्यक वाहन श्रेणी का प्रकार",
        "post_cargo" to "लाइव रिटर्न कार्गो सेवा मांग पोस्ट करें",
        "active_listings_title" to "लाइव रिटर्न-फ्रेट बोली बोर्ड",
        "active_listings_subtitle" to "मार्ग में चल रहे ड्राइवरों के लिए तत्काल अनुक्रमणिका",
        "active_matching" to "सक्रिय मिलान खोज",
        "live_pulse" to "लाइव सिग्नल",
        "system_logs" to "पहुँच इंजन कार्यक्रम लॉग फीड",
        "sim_footer" to "विशेष सेल-टावर ट्राईंगुलेशन इंजन सक्रिय (साधारण व फीचर फोन उपयोगकर्ताओं हेतु सहायक परत)"
    )
}

@Composable
fun PohonchDashboard(
    modifier: Modifier = Modifier,
    viewModel: DryRunViewModel = viewModel()
) {
    val currentRole by viewModel.currentRole.collectAsState()
    val currentLanguage by viewModel.currentLanguage.collectAsState()
    val logFeed by viewModel.logFeed.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        // 1. PREMIUM GLOBAL CONTROL BAR
        GlobalControlBar(viewModel = viewModel, currentRole = currentRole, currentLanguage = currentLanguage)

        Divider(color = BorderZinc, thickness = 1.dp)

        // 2. MAIN LAYOUT CONTAINER WITH RESPONSIVE COLUMNS
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val isWideScreen = maxWidth >= 850.dp
            val scrollState = rememberScrollState()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header Hero Info (stripe style)
                HeaderHeroCard(currentLanguage = currentLanguage)

                if (currentRole == "trucker") {
                    // TRUCKER VIEW: 3-Column Layout
                    if (isWideScreen) {
                        Row(
                            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Column 1
                            Box(modifier = Modifier.weight(1f)) {
                                FastTagTrackerCard(viewModel = viewModel, currentLanguage = currentLanguage)
                            }
                            // Column 2
                            Box(modifier = Modifier.weight(1.2f)) {
                                MatchmakerCard(viewModel = viewModel, currentLanguage = currentLanguage)
                            }
                            // Column 3
                            Box(modifier = Modifier.weight(1f)) {
                                EscrowWalletCard(viewModel = viewModel, currentLanguage = currentLanguage)
                            }
                        }
                    } else {
                        // Narrow screen: single column stack
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FastTagTrackerCard(viewModel = viewModel, currentLanguage = currentLanguage)
                            MatchmakerCard(viewModel = viewModel, currentLanguage = currentLanguage)
                            EscrowWalletCard(viewModel = viewModel, currentLanguage = currentLanguage)
                        }
                    }
                } else {
                    // CARGO OWNER VIEW: 2-Column Layout
                    if (isWideScreen) {
                        Row(
                            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Column 1
                            Box(modifier = Modifier.weight(1.1f)) {
                                CargoPostFormCard(viewModel = viewModel, currentLanguage = currentLanguage)
                            }
                            // Column 2
                            Box(modifier = Modifier.weight(1.3f)) {
                                ActiveCargoListingsCard(viewModel = viewModel, currentLanguage = currentLanguage)
                            }
                        }
                    } else {
                        // Narrow screen: vertical stack
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CargoPostFormCard(viewModel = viewModel, currentLanguage = currentLanguage)
                            ActiveCargoListingsCard(viewModel = viewModel, currentLanguage = currentLanguage)
                        }
                    }
                }

                // Clean Modern Event Logger Console (Stripe Sandbox aesthetic)
                SystemLogsConsole(logs = logFeed, currentLanguage = currentLanguage)
            }
        }

        Divider(color = BorderZinc, thickness = 1.dp)

        // 3. SECURE REGULATORY TRIANGULATION FOOTER
        GlobalFooter(currentLanguage = currentLanguage)
    }
}

@Composable
fun GlobalControlBar(
    viewModel: DryRunViewModel,
    currentRole: String,
    currentLanguage: Language
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        val isCompact = maxWidth < 650.dp
        if (isCompact) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Top row: Logo + Reset Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Logo & App Name
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.pohonch_logo_1781241148578),
                            contentDescription = "Pohonch Logo",
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = Loc.t("title", currentLanguage),
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = TextDeepZinc
                        )
                        Box(
                            modifier = Modifier
                                .background(SurfaceSoftZinc, RoundedCornerShape(4.dp))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "B2B ENGINE",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = SecondaryTextZinc,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    // Reset button
                    IconButton(
                        onClick = { viewModel.resetSimulation() },
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(SurfaceSoftZinc)
                            .testTag("reset_simulator_button"),
                        colors = IconButtonDefaults.iconButtonColors(contentColor = TextDeepZinc)
                    ) {
                        Text(
                            text = "↺",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Bottom row: Controls (Role & Language Switcher)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        RoleSegmentedSwitcher(
                            selectedRole = currentRole,
                            onRoleSelected = { viewModel.switchRole(it) },
                            currentLanguage = currentLanguage
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    LanguageSwitcher(
                        language = currentLanguage,
                        onToggle = { viewModel.toggleLanguage() }
                    )
                }
            }
        } else {
            // Tablet or Laptop Layout (Inline single row)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // App Identity Minimal logo
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.pohonch_logo_1781241148578),
                        contentDescription = "Pohonch Logo",
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                    Text(
                        text = Loc.t("title", currentLanguage),
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = TextDeepZinc
                    )
                    Box(
                        modifier = Modifier
                            .background(SurfaceSoftZinc, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "B2B ENGINE",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = SecondaryTextZinc,
                            letterSpacing = 1.sp
                        )
                    }
                }

                // Toggles Container
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Language Selection Dropdown Mock Switch
                    LanguageSwitcher(
                        language = currentLanguage,
                        onToggle = { viewModel.toggleLanguage() }
                    )

                    // Role Switcher Segmented Control
                    RoleSegmentedSwitcher(
                        selectedRole = currentRole,
                        onRoleSelected = { viewModel.switchRole(it) },
                        currentLanguage = currentLanguage
                    )

                    // Hard reset trigger for evaluation friendliness
                    IconButton(
                        onClick = { viewModel.resetSimulation() },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceSoftZinc)
                            .testTag("reset_simulator_button"),
                        colors = IconButtonDefaults.iconButtonColors(contentColor = TextDeepZinc)
                    ) {
                        Text(
                            text = "↺",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LanguageSwitcher(
    language: Language,
    onToggle: () -> Unit
) {
    Button(
        onClick = onToggle,
        modifier = Modifier
            .height(36.dp)
            .border(1.dp, BorderZinc, RoundedCornerShape(8.dp))
            .testTag("language_dropdown"),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = TextDeepZinc
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(8.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = if (language == Language.EN) "🇺🇸 EN" else "🇮🇳 हिन्दी",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(text = "▼", fontSize = 8.sp, color = SecondaryTextZinc)
        }
    }
}

@Composable
fun RoleSegmentedSwitcher(
    selectedRole: String,
    onRoleSelected: (String) -> Unit,
    currentLanguage: Language
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceSoftZinc)
            .border(1.dp, BorderZinc, RoundedCornerShape(10.dp))
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        val roles = listOf("trucker", "cargo")
        roles.forEach { role ->
            val isSelected = selectedRole == role
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) Color.White else Color.Transparent,
                animationSpec = tween(durationMillis = 200),
                label = "bgColor"
            )
            val shadowElevation = if (isSelected) 2.dp else 0.dp

            Card(
                modifier = Modifier
                    .clickable { onRoleSelected(role) }
                    .testTag(if (role == "trucker") "role_switcher_trucker" else "role_switcher_cargo"),
                colors = CardDefaults.cardColors(containerColor = bgColor),
                shape = RoundedCornerShape(8.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = shadowElevation)
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (role == "trucker") Loc.t("role_trucker", currentLanguage) else Loc.t("role_cargo", currentLanguage),
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) TextDeepZinc else SecondaryTextZinc
                    )
                }
            }
        }
    }
}

@Composable
fun HeaderHeroCard(currentLanguage: Language) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BoxBorder()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(OperationalLightOrange),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "⚡", fontSize = 20.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = Loc.t("subtitle", currentLanguage),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextDeepZinc
                )
                Text(
                    text = Loc.t("desc", currentLanguage),
                    fontSize = 12.sp,
                    color = SecondaryTextZinc,
                    lineHeight = 16.sp
                )
            }
            Box(
                modifier = Modifier
                    .border(1.dp, BorderZinc, RoundedCornerShape(6.dp))
                    .background(BackgroundLight)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "ID: IN-DEL-MUM-832",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = SecondaryTextZinc
                )
            }
        }
    }
}

// ---------------------- TRUCKER VIEW COMPONENT COLUMNS ----------------------

@Composable
fun FastTagTrackerCard(
    viewModel: DryRunViewModel,
    currentLanguage: Language
) {
    val tollIndex by viewModel.tollCrossingIndex.collectAsState()
    val truckStatus by viewModel.truckStatus.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trucker_fastag_tracker_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BoxBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Loc.t("active_truck", currentLanguage),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondaryTextZinc,
                    letterSpacing = 1.sp
                )
                // Live Status Badge
                StatusIndicatorBadge(status = truckStatus, currentLanguage = currentLanguage)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Yusuf Amin Details Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceSoftZinc)
                    .border(1.dp, BorderZinc, RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "🚛", fontSize = 16.sp)
                            Text(text = "DL-01-GB-4832", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDeepZinc)
                        }
                        Text(
                            text = "${Loc.t("driver", currentLanguage)} Yusuf Amin • 16T Open Body",
                            fontSize = 11.sp,
                            color = SecondaryTextZinc
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "FASTag Active",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SuccessGreen
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = Loc.t("route_progress", currentLanguage),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextDeepZinc
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Milestone Vertical Timeline
            val routeList = if (currentLanguage == Language.EN) viewModel.tollRoute else viewModel.tollRouteHindi
            routeList.forEachIndexed { idx, pointName ->
                val isCleared = idx < tollIndex
                val isCurrent = idx == tollIndex
                val isUpcoming = idx > tollIndex

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    // Left Circle and Line Connector
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(20.dp)
                    ) {
                        val dotColor = when {
                            isCleared -> SuccessGreen
                            isCurrent -> OperationalOrange
                            else -> BorderZinc
                        }
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(dotColor),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCleared) {
                                Text(text = "✓", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            } else if (isCurrent) {
                                Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(Color.White))
                            }
                        }

                        // Vertical Connect Line
                        if (idx < routeList.size - 1) {
                            val lineColor = if (idx < tollIndex) SuccessGreen else BorderZinc
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(28.dp)
                                    .background(lineColor)
                            )
                        }
                    }

                    // Text Info
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pointName,
                            fontSize = 12.sp,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                            color = if (isUpcoming) SecondaryTextZinc else TextDeepZinc
                        )
                        Text(
                            text = when {
                                isCleared -> "Cleared • Telemetry Linked"
                                isCurrent -> "ACTIVE LOCATION • GPS Pinpointed"
                                else -> "Pending toll entry detection"
                            },
                            fontSize = 10.sp,
                            color = if (isCurrent) OperationalOrange else SecondaryTextZinc
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Large Simulation Button
            val isButtonEnabled = tollIndex < viewModel.tollRoute.size - 1
            Button(
                onClick = { viewModel.simulateTollCrossing() },
                enabled = isButtonEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("simulate_toll_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TextDeepZinc,
                    disabledContainerColor = SurfaceSoftZinc,
                    disabledContentColor = SecondaryTextZinc
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "📡", fontSize = 16.sp)
                    Text(
                        text = if (isButtonEnabled) Loc.t("simulate_toll", currentLanguage) else Loc.t("empty_window_active", currentLanguage),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isButtonEnabled) Color.White else SecondaryTextZinc
                    )
                }
            }
        }
    }
}

@Composable
fun MatchmakerCard(
    viewModel: DryRunViewModel,
    currentLanguage: Language
) {
    val cargoList by viewModel.cargoList.collectAsState()
    val acceptedCargo by viewModel.acceptedCargo.collectAsState()
    val truckStatus by viewModel.truckStatus.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trucker_matchmaker_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BoxBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Text(
                text = Loc.t("matchmaker_title", currentLanguage),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SecondaryTextZinc,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // TIME-OPTIMIZATION MOAT BANNER
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(OperationalLightOrange)
                    .border(1.dp, OperationalOrange.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = "🛡️", fontSize = 14.sp)
                        Text(
                            text = Loc.t("time_moat_title", currentLanguage),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = OperationalOrange
                        )
                    }
                    Text(
                        text = Loc.t("time_moat_desc", currentLanguage),
                        fontSize = 10.sp,
                        color = Color(0xFF9A3412),
                        lineHeight = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = Loc.t("available_contracts", currentLanguage),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextDeepZinc
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Cargo lists
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val activeCargoItems = cargoList.filter { it.status == "ACTIVE" }
                if (activeCargoItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No active return matches available. Try creating one in 'Cargo Owner View'.",
                            fontSize = 12.sp,
                            color = SecondaryTextZinc,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    activeCargoItems.forEach { cargo ->
                        CargoMatchRow(
                            cargo = cargo,
                            onAccept = { viewModel.acceptContract(cargo) },
                            isBlocked = truckStatus != TruckStatus.ENROUTE_EMPTY,
                            currentLanguage = currentLanguage
                        )
                    }
                }

                // If cargo is already accepted, show committed detail
                if (acceptedCargo != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SuccessLightGreen)
                            .border(1.dp, SuccessGreen.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "🤝", fontSize = 16.sp)
                            Column {
                                Text(
                                    text = Loc.t("bound_secured", currentLanguage),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = SuccessGreen
                                )
                                Text(
                                    text = "Committed: ${acceptedCargo?.id} • ₹${acceptedCargo?.payout?.toInt()} for Yusuf Amin",
                                    fontSize = 10.sp,
                                    color = SuccessGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CargoMatchRow(
    cargo: CargoItem,
    onAccept: () -> Unit,
    isBlocked: Boolean,
    currentLanguage: Language
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .border(1.dp, BorderZinc, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(OperationalOrange)
                    )
                    Text(
                        text = cargo.id,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TextDeepZinc
                    )
                }

                Box(
                    modifier = Modifier
                        .background(SurfaceSoftZinc, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = cargo.assetType,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryTextZinc
                    )
                }
            }

            // Route Points
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = "📍", fontSize = 11.sp)
                Text(
                    text = "${cargo.pickup} ➔ ${cargo.dropoff}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDeepZinc,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Weight and Payout Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${Loc.t("weight", currentLanguage)} ${cargo.weight}T",
                        fontSize = 11.sp,
                        color = SecondaryTextZinc
                    )
                    Text(
                        text = "${Loc.t("payout", currentLanguage)} ₹${cargo.payout.toInt()}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SuccessGreen
                    )
                }

                Button(
                    onClick = onAccept,
                    enabled = !isBlocked,
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("accept_contract_button_${cargo.id}")
                        .border(
                            width = 1.dp,
                            color = if (!isBlocked) BorderZinc else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isBlocked) Color.White else SurfaceSoftZinc,
                        contentColor = if (!isBlocked) TextDeepZinc else SecondaryTextZinc,
                        disabledContainerColor = SurfaceSoftZinc,
                        disabledContentColor = SecondaryTextZinc
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = Loc.t("accept_contract", currentLanguage),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (!isBlocked) TextDeepZinc else SecondaryTextZinc
                    )
                }
            }
        }
    }
}

@Composable
fun EscrowWalletCard(
    viewModel: DryRunViewModel,
    currentLanguage: Language
) {
    val acceptedCargo by viewModel.acceptedCargo.collectAsState()
    val phase1Paid by viewModel.phase1Paid.collectAsState()
    val phase2Paid by viewModel.phase2Paid.collectAsState()
    val generatedOtp by viewModel.generatedOtp.collectAsState()
    val otpInput by viewModel.otpInput.collectAsState()
    val otpError by viewModel.otpError.collectAsState()
    val focusManager = LocalFocusManager.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trucker_escrow_wallet_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BoxBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Title
            Text(
                text = Loc.t("escrow_title", currentLanguage),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SecondaryTextZinc,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (acceptedCargo == null) {
                // Empty state
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "🛡️", fontSize = 36.sp)
                    Text(
                        text = Loc.t("escrow_empty", currentLanguage),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = TextDeepZinc,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = Loc.t("escrow_empty_tip", currentLanguage),
                        fontSize = 11.sp,
                        color = SecondaryTextZinc,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
                }
            } else {
                val cargo = acceptedCargo!!
                val advanceVal = cargo.payout * 0.60
                val completionVal = cargo.payout * 0.40

                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {

                    // Step 1: Fuel Advance module
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (phase1Paid) SuccessLightGreen.copy(alpha = 0.4f) else BackgroundLight)
                            .border(1.dp, if (phase1Paid) SuccessGreen.copy(alpha = 0.3f) else BorderZinc, RoundedCornerShape(12.dp))
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = Loc.t("phase1_title", currentLanguage),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (phase1Paid) SuccessGreen else TextDeepZinc
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (phase1Paid) SuccessLightGreen else SurfaceSoftZinc)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (phase1Paid) Loc.t("disbursed", currentLanguage) else "PENDING MATCH",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (phase1Paid) SuccessGreen else SecondaryTextZinc
                                    )
                                }
                            }

                            Text(
                                text = Loc.t("phase1_desc", currentLanguage),
                                fontSize = 11.sp,
                                color = SecondaryTextZinc,
                                lineHeight = 14.sp
                            )

                            // Show advance amount
                            Text(
                                text = "Advance Pool Value: ₹${advanceVal.toInt()}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDeepZinc
                            )

                            if (!phase1Paid) {
                                Button(
                                    onClick = { viewModel.disburseFuelAdvance() },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(38.dp)
                                        .testTag("disburse_advance_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "${Loc.t("disburse_advance", currentLanguage)} (₹${advanceVal.toInt()})",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Step 2: Completion Balance module
                    val isStep2Unlocked = phase1Paid
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    phase2Paid -> SuccessLightGreen.copy(alpha = 0.4f)
                                    isStep2Unlocked -> BackgroundLight
                                    else -> SurfaceSoftZinc.copy(alpha = 0.6f)
                                }
                            )
                            .border(
                                width = 1.dp,
                                color = when {
                                    phase2Paid -> SuccessGreen.copy(alpha = 0.3f)
                                    isStep2Unlocked -> BorderZinc
                                    else -> BorderZinc.copy(alpha = 0.5f)
                                },
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = Loc.t("phase2_title", currentLanguage),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (phase2Paid) SuccessGreen else if (isStep2Unlocked) TextDeepZinc else SecondaryTextZinc
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (phase2Paid) SuccessLightGreen else SurfaceSoftZinc)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (phase2Paid) Loc.t("disbursed", currentLanguage) else Loc.t("locked", currentLanguage),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (phase2Paid) SuccessGreen else SecondaryTextZinc
                                    )
                                }
                            }

                            Text(
                                text = Loc.t("phase2_desc", currentLanguage),
                                fontSize = 11.sp,
                                color = SecondaryTextZinc,
                                lineHeight = 14.sp
                            )

                            Text(
                                text = "Completion Pool Value: ₹${completionVal.toInt()}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isStep2Unlocked) TextDeepZinc else SecondaryTextZinc
                            )

                            if (isStep2Unlocked && !phase2Paid) {
                                // Pin showcase for simulation
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(OperationalLightOrange, RoundedCornerShape(6.dp))
                                        .padding(8.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = Loc.t("correct_otp_prefix", currentLanguage),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = OperationalOrange
                                        )
                                        Text(
                                            text = generatedOtp,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontFamily = FontFamily.Monospace,
                                            color = OperationalOrange,
                                            letterSpacing = 2.sp
                                        )
                                    }
                                }

                                // OTP Input form
                                OutlinedTextField(
                                    value = otpInput,
                                    onValueChange = { viewModel.setOtpInput(it) },
                                    label = { Text(Loc.t("enter_otp", currentLanguage), fontSize = 11.sp) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("otp_input"),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = if (otpError) Color.Red else TextDeepZinc,
                                        unfocusedBorderColor = if (otpError) Color.Red else BorderZinc,
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                )

                                if (otpError) {
                                    Text(
                                        text = "Verification failed. Incorrect OTP.",
                                        color = Color.Red,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Button(
                                    onClick = {
                                        viewModel.verifyOtp()
                                        focusManager.clearFocus()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(38.dp)
                                        .testTag("verify_otp_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = TextDeepZinc),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = Loc.t("verify_release", currentLanguage),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else if (phase2Paid) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SuccessLightGreen, RoundedCornerShape(6.dp))
                                        .padding(10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = Loc.t("verified_desc", currentLanguage),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SuccessGreen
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

// ---------------------- CARGO OWNER VIEW COMPONENT COLUMNS ----------------------

@Composable
fun CargoPostFormCard(
    viewModel: DryRunViewModel,
    currentLanguage: Language
) {
    var pickup by remember { mutableStateOf("Mumbai Terminal") }
    var dropoff by remember { mutableStateOf("Gurugram Plaza") }
    var assetType by remember { mutableStateOf("16T Open Body") }
    var weightStr by remember { mutableStateOf("15") }
    var payoutStr by remember { mutableStateOf("52000") }

    val focusManager = LocalFocusManager.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cargo_post_form_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BoxBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Header
            Text(
                text = Loc.t("cargo_hubs_title", currentLanguage),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = SecondaryTextZinc,
                letterSpacing = 1.sp
            )

            Text(
                text = Loc.t("cargo_form_headline", currentLanguage),
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextDeepZinc
            )

            // Input fields
            OutlinedTextField(
                value = pickup,
                onValueChange = { pickup = it },
                label = { Text(Loc.t("pickup_label", currentLanguage), fontSize = 11.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pickup_input"),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TextDeepZinc,
                    unfocusedBorderColor = BorderZinc
                ),
                shape = RoundedCornerShape(8.dp)
            )

            OutlinedTextField(
                value = dropoff,
                onValueChange = { dropoff = it },
                label = { Text(Loc.t("dropoff_label", currentLanguage), fontSize = 11.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dropoff_input"),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TextDeepZinc,
                    unfocusedBorderColor = BorderZinc
                ),
                shape = RoundedCornerShape(8.dp)
            )

            // Asset selection segement control instead of heavy dropdown
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = Loc.t("vehicle_dropdown_label", currentLanguage),
                    fontSize = 11.sp,
                    color = SecondaryTextZinc,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceSoftZinc)
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    listOf("16T Open Body", "32T Container").forEach { option ->
                        val isSelected = assetType == option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) Color.White else Color.Transparent)
                                .clickable { assetType = option }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = option,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) TextDeepZinc else SecondaryTextZinc
                            )
                        }
                    }
                }
            }

            // Weight and Payout fields in a row
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = weightStr,
                    onValueChange = { weightStr = it },
                    label = { Text(Loc.t("weight_label", currentLanguage), fontSize = 11.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("weight_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TextDeepZinc,
                        unfocusedBorderColor = BorderZinc
                    ),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = payoutStr,
                    onValueChange = { payoutStr = it },
                    label = { Text(Loc.t("payout_label", currentLanguage), fontSize = 11.sp) },
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("payout_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TextDeepZinc,
                        unfocusedBorderColor = BorderZinc
                    ),
                    shape = RoundedCornerShape(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Post button
            Button(
                onClick = {
                    val weight = weightStr.toIntOrNull() ?: 15
                    val payout = payoutStr.toDoubleOrNull() ?: 50000.0
                    viewModel.postCargo(
                        pickup = pickup,
                        dropoff = dropoff,
                        assetType = assetType,
                        weight = weight,
                        payout = payout
                    )
                    focusManager.clearFocus()
                    // Reset fields with random mock value to make dynamic uploads easy
                    weightStr = (10..32).random().toString()
                    payoutStr = ((30..90).random() * 1000).toString()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("post_cargo_button"),
                colors = ButtonDefaults.buttonColors(containerColor = TextDeepZinc),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = Loc.t("post_cargo", currentLanguage),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun ActiveCargoListingsCard(
    viewModel: DryRunViewModel,
    currentLanguage: Language
) {
    val cargoList by viewModel.cargoList.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cargo_live_listings_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BoxBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = Loc.t("active_listings_title", currentLanguage),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = SecondaryTextZinc,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = Loc.t("active_listings_subtitle", currentLanguage),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDeepZinc
                    )
                }

                // Ambient Pulsing Badge
                PulsingSignalBadge(currentLanguage = currentLanguage)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Live rows scroll feed
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                cargoList.forEach { cargo ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SurfaceSoftZinc)
                            .border(1.dp, BorderZinc, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(text = "📦", fontSize = 14.sp)
                                    Text(
                                        text = cargo.id,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = TextDeepZinc
                                    )
                                }

                                // Custom mini status
                                val statusBgColor = when (cargo.status) {
                                    "ACTIVE" -> OperationalLightOrange
                                    "ACCEPTED" -> SuccessLightGreen
                                    else -> InfoLightBlue
                                }
                                val statusTextColor = when (cargo.status) {
                                    "ACTIVE" -> OperationalOrange
                                    "ACCEPTED" -> SuccessGreen
                                    else -> InfoBlue
                                }
                                Box(
                                    modifier = Modifier
                                        .background(statusBgColor, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = cargo.status,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = statusTextColor
                                    )
                                }
                            }

                            Text(
                                text = "${cargo.pickup} ➔ ${cargo.dropoff}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDeepZinc
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Asset Type: ${cargo.assetType} • Weight: ${cargo.weight}T",
                                    fontSize = 10.sp,
                                    color = SecondaryTextZinc
                                )
                                Text(
                                    text = "₹${cargo.payout.toInt()}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SuccessGreen
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PulsingSignalBadge(currentLanguage: Language) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .background(OperationalLightOrange, RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(OperationalOrange.copy(alpha = alpha))
        )
        Text(
            text = Loc.t("live_pulse", currentLanguage),
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            color = OperationalOrange
        )
    }
}

// ---------------------- STATUS & DETAILS HELPERS ----------------------

@Composable
fun StatusIndicatorBadge(status: TruckStatus, currentLanguage: Language) {
    val (text, bgColor, textColor) = when (status) {
        TruckStatus.ENROUTE_EMPTY -> Triple(
            Loc.t("enroute_empty", currentLanguage),
            OperationalLightOrange,
            OperationalOrange
        )
        TruckStatus.MATCH_SECURED -> Triple(
            Loc.t("bound_secured", currentLanguage),
            InfoLightBlue,
            InfoBlue
        )
        TruckStatus.ADVANCE_PAID -> Triple(
            "Fuel Adv Paid (60%)",
            SuccessLightGreen,
            SuccessGreen
        )
        TruckStatus.DELIVERED -> Triple(
            Loc.t("verified_desc", currentLanguage),
            SuccessLightGreen,
            SuccessGreen
        )
    }

    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(textColor)
            )
            Text(
                text = text,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
        }
    }
}

@Composable
fun SystemLogsConsole(
    logs: List<String>,
    currentLanguage: Language
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("system_logs_card"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = TextDeepZinc),
        border = BoxBorder(color = TextDeepZinc)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = Loc.t("system_logs", currentLanguage),
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Box(
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "CONSOLE STAGE",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Scrollable terminal feed log lines
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(Color.Black.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                    .padding(8.dp)
            ) {
                val scrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    logs.forEach { line ->
                        Text(
                            text = line,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = Color(0xFF10B981), // matrix terminal green
                            lineHeight = 14.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GlobalFooter(currentLanguage: Language) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(SuccessGreen)
            )
            Text(
                text = Loc.t("sim_footer", currentLanguage),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = SecondaryTextZinc,
                textAlign = TextAlign.Center
            )
        }
    }
}

// Visual layout card border utility inside the Stripe system
@Composable
fun BoxBorder(color: Color = BorderZinc) = androidx.compose.foundation.BorderStroke(1.dp, color)
