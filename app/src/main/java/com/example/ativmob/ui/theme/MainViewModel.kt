package com.example.ativmob

import android.app.Application
import android.content.Context
import android.location.Geocoder
import android.os.Looper
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.android.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.util.*

// Modelos de dados para API do IBGE
@Serializable
data class Estado(
    val id: Int,
    val sigla: String,
    val nome: String,
    val regiao: Regiao
)

@Serializable
data class Regiao(
    val id: Int,
    val sigla: String,
    val nome: String
)

// UiState integrado combinando ambas as funcionalidades
data class MainUiState(
    // Funcionalidades do segundo ViewModel (geolocalização + saudações)
    val currentLocation: LocationData? = null,
    val isLoadingLocation: Boolean = false,
    val locationError: String? = null,
    val locationAddress: String? = null,
    val greeting: String = "Android",

    // Funcionalidades do primeiro ViewModel (Estados IBGE)
    val displayTitle: String = "Bem-vindo ao AtivMob!",
    val isLoading: Boolean = false,
    val error: String? = null,
    val estados: List<Estado> = emptyList()
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    // Cliente HTTP do primeiro ViewModel
    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
                isLenient = true
            })
        }
    }

    private val ibgeApiUrl = "https://servicodados.ibge.gov.br/api/v1/localidades/estados"

    // StateFlow para gerenciar o estado da UI
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    // ThemeManager (estrutura básica se não existir)
    private val themeManager = ThemeManager(application)
    val isDarkTheme: Flow<Boolean> = themeManager.isDarkTheme

    // --- Saudação ---
    fun updateGreeting(newGreeting: String) {
        _uiState.value = _uiState.value.copy(
            greeting = newGreeting,
            displayTitle = "Olá, $newGreeting! Explore as funcionalidades abaixo."
        )
    }

    fun toggleTheme() {
        viewModelScope.launch {
            val currentThemeValue = isDarkTheme.firstOrNull() ?: false
            themeManager.setDarkTheme(!currentThemeValue)
        }
    }

    // --- Estados IBGE ---
    fun fetchStatesData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                displayTitle = "Buscando dados dos estados..."
            )

            try {
                val states: List<Estado> = client.get(ibgeApiUrl).body()

                if (states.isNotEmpty()) {
                    val stateNames = states.take(3).joinToString(", ") { it.nome }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        displayTitle = "✅ ${states.size} estados carregados: $stateNames...",
                        estados = states,
                        error = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        displayTitle = "⚠️ Nenhum estado encontrado",
                        estados = emptyList(),
                        error = "Nenhum dado retornado pela API do IBGE"
                    )
                }

            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Erro de conexão: ${e.localizedMessage ?: "Erro desconhecido"}",
                    displayTitle = "❌ Erro ao buscar dados do IBGE",
                    estados = emptyList()
                )
            }
        }
    }

    // --- Localização usando FusedLocationProviderClient ---
    private var fusedLocationClient: FusedLocationProviderClient? = null
    private var locationCallback: LocationCallback? = null

    fun startLocationUpdates(client: FusedLocationProviderClient) {
        fusedLocationClient = client

        val context = getApplication<Application>().applicationContext

        _uiState.value = _uiState.value.copy(
            isLoadingLocation = true,
            locationError = null
        )

        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L)
            .setMinUpdateDistanceMeters(1f)
            .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation
                if (loc != null) {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    val address = try {
                        geocoder.getFromLocation(loc.latitude, loc.longitude, 1)
                            ?.firstOrNull()?.getAddressLine(0)
                    } catch (e: Exception) {
                        null
                    }

                    _uiState.value = _uiState.value.copy(
                        currentLocation = LocationData(
                            latitude = loc.latitude,
                            longitude = loc.longitude,
                            accuracy = loc.accuracy,
                            timestamp = loc.time
                        ),
                        isLoadingLocation = false,
                        locationError = null,
                        locationAddress = address
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoadingLocation = false,
                        locationError = "Não foi possível obter localização"
                    )
                }
                // Stop updates after first location
                fusedLocationClient?.removeLocationUpdates(this)
            }
        }

        try {
            fusedLocationClient?.requestLocationUpdates(locationRequest, locationCallback!!, Looper.getMainLooper())
        } catch (e: SecurityException) {
            _uiState.value = _uiState.value.copy(
                isLoadingLocation = false,
                locationError = "Permissão de localização necessária"
            )
        }
    }

    fun clearLocationError() {
        _uiState.value = _uiState.value.copy(locationError = null)
    }

    // --- Limpeza ---
    override fun onCleared() {
        super.onCleared()
        client.close()
        locationCallback?.let {
            fusedLocationClient?.removeLocationUpdates(it)
        }
    }
}

// --- Classes Auxiliares ---
data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float? = null,
    val timestamp: Long = System.currentTimeMillis()
)

class ThemeManager(private val application: Application) {
    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: Flow<Boolean> = _isDarkTheme.asStateFlow()

    fun setDarkTheme(isDark: Boolean) {
        _isDarkTheme.value = isDark
        // Persistência local pode ser adicionada
    }
}