package com.example.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

enum class Language {
    EN, HI
}

enum class TruckStatus {
    ENROUTE_EMPTY,
    MATCH_SECURED,
    ADVANCE_PAID,
    DELIVERED
}

data class CargoItem(
    val id: String,
    val pickup: String,
    val dropoff: String,
    val weight: Int,
    val payout: Double,
    val assetType: String,
    val status: String // "ACTIVE", "ACCEPTED", "COMPLETED"
)

class DryRunViewModel : ViewModel() {

    // Global Roles & Language
    private val _currentRole = MutableStateFlow("trucker") // "trucker" or "cargo"
    val currentRole: StateFlow<String> = _currentRole.asStateFlow()

    private val _currentLanguage = MutableStateFlow(Language.EN)
    val currentLanguage: StateFlow<Language> = _currentLanguage.asStateFlow()

    // FASTag Toll Corridor Route Points
    val tollRoute = listOf(
        "Gurugram Plaza",
        "Shahjahanpur Toll",
        "Kishangarh Toll",
        "Ahmedabad Hub",
        "Mumbai Terminal"
    )

    // Translated Route Points for Hindi
    val tollRouteHindi = listOf(
        "गुरुग्राम नाका",
        "शाहजहांपुर टोल",
        "किशनगढ़ टोल",
        "अहमदाबाद हब",
        "मुंबई टर्मिनल"
    )

    // Current checkpoint index (0 to 4)
    private val _tollCrossingIndex = MutableStateFlow(0)
    val tollCrossingIndex: StateFlow<Int> = _tollCrossingIndex.asStateFlow()

    // Truck status globally
    private val _truckStatus = MutableStateFlow(TruckStatus.ENROUTE_EMPTY)
    val truckStatus: StateFlow<TruckStatus> = _truckStatus.asStateFlow()

    // Global Marketplace Cargo Pool representation
    private val _cargoList = MutableStateFlow<List<CargoItem>>(
        listOf(
            CargoItem("CRG-8902", "Mumbai Terminal", "Gurugram Plaza", 14, 54000.0, "16T Open Body", "ACTIVE"),
            CargoItem("CRG-4201", "Ahmedabad Hub", "Shahjahanpur Toll", 16, 48000.0, "16T Open Body", "ACTIVE"),
            CargoItem("CRG-7731", "Kishangarh Toll", "Gurugram Plaza", 32, 85000.0, "32T Container", "ACTIVE"),
            CargoItem("CRG-1150", "Mumbai Terminal", "Ahmedabad Hub", 15, 38000.0, "16T Open Body", "ACTIVE")
        )
    )
    val cargoList: StateFlow<List<CargoItem>> = _cargoList.asStateFlow()

    // Selected / Accepted contract for the truck
    private val _acceptedCargo = MutableStateFlow<CargoItem?>(null)
    val acceptedCargo: StateFlow<CargoItem?> = _acceptedCargo.asStateFlow()

    // Trusted Escrow Flow States
    private val _phase1Paid = MutableStateFlow(false)
    val phase1Paid: StateFlow<Boolean> = _phase1Paid.asStateFlow()

    private val _phase2Paid = MutableStateFlow(false)
    val phase2Paid: StateFlow<Boolean> = _phase2Paid.asStateFlow()

    private val _generatedOtp = MutableStateFlow("")
    val generatedOtp: StateFlow<String> = _generatedOtp.asStateFlow()

    private val _otpInput = MutableStateFlow("")
    val otpInput: StateFlow<String> = _otpInput.asStateFlow()

    private val _otpError = MutableStateFlow(false)
    val otpError: StateFlow<Boolean> = _otpError.asStateFlow()

    // System Log feeds for activity tracking
    private val _logFeed = MutableStateFlow<List<String>>(
        listOf("14:41 - Cell-Tower Triangulation Initialized. DL-01-GB-4832 online.")
    )
    val logFeed: StateFlow<List<String>> = _logFeed.asStateFlow()

    init {
        generateNewOtp()
    }

    private fun generateNewOtp() {
        _generatedOtp.value = String.format("%04d", Random.nextInt(1000, 9999))
    }

    fun switchRole(role: String) {
        _currentRole.value = role
        addLog("View Context switched to ${if (role == "trucker") "Trucker (Yusuf Amin)" else "Cargo Owner Dashboard"}")
    }

    fun toggleLanguage() {
        _currentLanguage.value = if (_currentLanguage.value == Language.EN) Language.HI else Language.EN
        addLog("Language preference updated.")
    }

    fun simulateTollCrossing() {
        val currentIndex = _tollCrossingIndex.value
        if (currentIndex < tollRoute.size - 1) {
            val nextIndex = currentIndex + 1
            _tollCrossingIndex.value = nextIndex
            val tollNameEn = tollRoute[nextIndex]
            val tollNameHi = tollRouteHindi[nextIndex]
            addLog("FASTag Telemetry: Crossed $tollNameEn / $tollNameHi.")

            if (nextIndex == tollRoute.size - 1) {
                addLog("Truck arrived at destination. Empty return-freight window is now ACTIVE.")
            }
        }
    }

    fun acceptContract(cargo: CargoItem) {
        if (_truckStatus.value != TruckStatus.ENROUTE_EMPTY) {
            addLog("Cannot accept contract: Current shipment is active.")
            return
        }
        _acceptedCargo.value = cargo
        _truckStatus.value = TruckStatus.MATCH_SECURED
        _cargoList.value = _cargoList.value.map {
            if (it.id == cargo.id) it.copy(status = "ACCEPTED") else it
        }
        generateNewOtp()
        addLog("Contract Accepted: ${cargo.id} (${cargo.pickup} -> ${cargo.dropoff}) secured.")
    }

    fun disburseFuelAdvance() {
        if (_truckStatus.value != TruckStatus.MATCH_SECURED) return
        _phase1Paid.value = true
        _truckStatus.value = TruckStatus.ADVANCE_PAID
        addLog("UPI Push Triggered: 60% fuel advance disbursed to Yusuf Amin's wallet.")
    }

    fun setOtpInput(otp: String) {
        if (otp.length <= 4) {
            _otpInput.value = otp
            _otpError.value = false
        }
    }

    fun verifyOtp(): Boolean {
        if (_otpInput.value == _generatedOtp.value) {
            _phase2Paid.value = true
            _truckStatus.value = TruckStatus.DELIVERED
            // Mark cargo as completed
            val cargo = _acceptedCargo.value
            if (cargo != null) {
                _cargoList.value = _cargoList.value.map {
                    if (it.id == cargo.id) it.copy(status = "COMPLETED") else it
                }
            }
            addLog("Escrow Closed: 40% balance released to Trucker bank account.")
            return true
        } else {
            _otpError.value = true
            addLog("Security Verification: Incorrect delivery OTP.")
            return false
        }
    }

    fun postCargo(pickup: String, dropoff: String, assetType: String, weight: Int, payout: Double) {
        val newId = "CRG-${Random.nextInt(1000, 9999)}"
        val newCargo = CargoItem(
            id = newId,
            pickup = pickup,
            dropoff = dropoff,
            weight = weight,
            payout = payout,
            assetType = assetType,
            status = "ACTIVE"
        )
        _cargoList.value = listOf(newCargo) + _cargoList.value
        addLog("New freight uploaded: $newId ($pickup -> $dropoff) for ₹${payout.toInt()}.")
    }

    fun resetSimulation() {
        _tollCrossingIndex.value = 0
        _truckStatus.value = TruckStatus.ENROUTE_EMPTY
        _acceptedCargo.value = null
        _phase1Paid.value = false
        _phase2Paid.value = false
        _otpInput.value = ""
        _otpError.value = false
        _cargoList.value = listOf(
            CargoItem("CRG-8902", "Mumbai Terminal", "Gurugram Plaza", 14, 54000.0, "16T Open Body", "ACTIVE"),
            CargoItem("CRG-4201", "Ahmedabad Hub", "Shahjahanpur Toll", 16, 48000.0, "16T Open Body", "ACTIVE"),
            CargoItem("CRG-7731", "Kishangarh Toll", "Gurugram Plaza", 32, 85000.0, "32T Container", "ACTIVE"),
            CargoItem("CRG-1150", "Mumbai Terminal", "Ahmedabad Hub", 15, 38000.0, "16T Open Body", "ACTIVE")
        )
        generateNewOtp()
        addLog("Simulation state hard reset successful.")
    }

    private fun addLog(message: String) {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val timeString = sdf.format(Date())
        _logFeed.value = listOf("$timeString - $message") + _logFeed.value
    }
}
