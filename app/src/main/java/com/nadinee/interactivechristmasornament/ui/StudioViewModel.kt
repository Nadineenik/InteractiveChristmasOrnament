package com.nadinee.interactivechristmasornament.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nadinee.interactivechristmasornament.data.OrnamentRepository
import com.nadinee.interactivechristmasornament.model.AppScreen
import com.nadinee.interactivechristmasornament.model.OrnamentColor
import com.nadinee.interactivechristmasornament.model.OrnamentConfig
import com.nadinee.interactivechristmasornament.model.OrnamentDecoration
import com.nadinee.interactivechristmasornament.model.OrnamentFinish
import com.nadinee.interactivechristmasornament.model.OrnamentPattern
import com.nadinee.interactivechristmasornament.model.OrnamentPreset
import com.nadinee.interactivechristmasornament.model.OrnamentShape
import com.nadinee.interactivechristmasornament.model.SavedOrnament
import com.nadinee.interactivechristmasornament.model.StudioTab
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StudioUiState(
    val config: OrnamentConfig = OrnamentConfig.DEFAULT,
    val activeTab: StudioTab = StudioTab.SHAPE,
    val snowEnabled: Boolean = true,
    val currentScreen: AppScreen = AppScreen.STUDIO,
    val savedOrnaments: List<SavedOrnament> = emptyList(),
    val showSaveDialog: Boolean = false,
    val showPresetsSheet: Boolean = false,
    val saveToastVisible: Boolean = false,
    val pulseToken: Int = 0,
    val pulseStrength: Float = 0.4f,
    val spinBoost: Float = 0f,
    val activePresetTitle: String? = null,
    val lastDeleted: SavedOrnament? = null
)

class StudioViewModel(
    private val repository: OrnamentRepository
) : ViewModel() {

    private val _config = MutableStateFlow(repository.loadActiveConfig())
    private val _activeTab = MutableStateFlow(StudioTab.SHAPE)
    private val _snowEnabled = MutableStateFlow(repository.loadSnowEnabled())
    private val _currentScreen = MutableStateFlow(AppScreen.STUDIO)
    private val _showSaveDialog = MutableStateFlow(false)
    private val _showPresetsSheet = MutableStateFlow(false)
    private val _saveToastVisible = MutableStateFlow(false)
    private val _pulse = MutableStateFlow(Triple(0, 0.4f, 0f))
    private val _activePresetTitle = MutableStateFlow<String?>(null)
    private val _lastDeleted = MutableStateFlow<SavedOrnament?>(null)

    private val savedOrnamentsFlow = repository.savedOrnaments

    val uiState: StateFlow<StudioUiState> = combine(
        _config,
        _activeTab,
        _snowEnabled,
        _currentScreen,
        savedOrnamentsFlow,
        _showSaveDialog,
        _showPresetsSheet,
        _saveToastVisible,
        _pulse,
        _activePresetTitle,
        _lastDeleted
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val saved = values[4] as List<SavedOrnament>
        @Suppress("UNCHECKED_CAST")
        val pulse = values[8] as Triple<Int, Float, Float>
        StudioUiState(
            config = values[0] as OrnamentConfig,
            activeTab = values[1] as StudioTab,
            snowEnabled = values[2] as Boolean,
            currentScreen = values[3] as AppScreen,
            savedOrnaments = saved,
            showSaveDialog = values[5] as Boolean,
            showPresetsSheet = values[6] as Boolean,
            saveToastVisible = values[7] as Boolean,
            pulseToken = pulse.first,
            pulseStrength = pulse.second,
            spinBoost = pulse.third,
            activePresetTitle = values[9] as String?,
            lastDeleted = values[10] as SavedOrnament?
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StudioUiState(
            config = _config.value,
            snowEnabled = _snowEnabled.value
        )
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private fun updateConfig(next: OrnamentConfig, pulseStrength: Float = 0.4f, spinBoost: Float = 0f, presetTitle: String? = null) {
        _config.value = next
        _activePresetTitle.value = presetTitle
        repository.saveActiveConfig(next)
        triggerPulse(pulseStrength, spinBoost)
    }

    private fun triggerPulse(strength: Float, spinBoost: Float = 0f) {
        val current = _pulse.value.first
        _pulse.value = Triple(current + 1, strength, spinBoost)
    }

    fun selectTab(tab: StudioTab) {
        _activeTab.value = tab
    }

    fun updateShape(shape: OrnamentShape) {
        updateConfig(_config.value.copy(shape = shape), pulseStrength = 0.42f)
    }

    fun updateColor(color: OrnamentColor) {
        updateConfig(_config.value.copy(color = color), pulseStrength = 0.42f)
    }

    fun updateFinish(finish: OrnamentFinish) {
        updateConfig(_config.value.copy(finish = finish), pulseStrength = 0.36f)
    }

    fun updatePattern(pattern: OrnamentPattern) {
        updateConfig(_config.value.copy(pattern = pattern), pulseStrength = 0.36f)
    }

    fun updateDecoration(decoration: OrnamentDecoration) {
        updateConfig(_config.value.copy(decoration = decoration), pulseStrength = 0.38f)
    }

    fun applyPreset(preset: OrnamentPreset) {
        updateConfig(preset.config, pulseStrength = 0.78f, spinBoost = 0.08f, presetTitle = preset.title)
        _showPresetsSheet.value = false
    }

    fun randomize() {
        val dir = if (System.nanoTime() % 2L == 0L) 1f else -1f
        updateConfig(
            OrnamentConfig.random(),
            pulseStrength = 0.90f,
            spinBoost = dir * 0.14f,
            presetTitle = null
        )
    }

    fun reset() {
        updateConfig(OrnamentConfig.DEFAULT, pulseStrength = 0.45f, spinBoost = 0.02f)
    }

    fun toggleSnow() {
        val next = !_snowEnabled.value
        _snowEnabled.value = next
        repository.saveSnowEnabled(next)
    }

    fun openSaveDialog() {
        _showSaveDialog.value = true
    }

    fun dismissSaveDialog() {
        _showSaveDialog.value = false
    }

    fun saveOrnament(name: String) {
        val configSnapshot = _config.value
        _showSaveDialog.value = false
        viewModelScope.launch {
            repository.saveOrnament(name, configSnapshot)
            triggerPulse(1.0f, 0.06f)
            _saveToastVisible.value = true
            delay(2000L)
            _saveToastVisible.value = false
        }
    }

    fun openPresetsSheet() {
        _showPresetsSheet.value = true
    }

    fun dismissPresetsSheet() {
        _showPresetsSheet.value = false
    }

    fun navigateToCollection() {
        _currentScreen.value = AppScreen.MY_ORNAMENTS
    }

    fun navigateToStudio() {
        _currentScreen.value = AppScreen.STUDIO
    }

    fun openOrnament(item: SavedOrnament) {
        updateConfig(item.config, pulseStrength = 0.75f, spinBoost = 0.06f)
        _currentScreen.value = AppScreen.STUDIO
    }

    fun deleteOrnament(item: SavedOrnament) {
        _lastDeleted.value = item
        viewModelScope.launch {
            repository.deleteOrnament(item.id)
        }
    }

    fun undoDelete() {
        val item = _lastDeleted.value ?: return
        _lastDeleted.value = null
        viewModelScope.launch {
            repository.restoreOrnament(item)
        }
    }

    fun clearLastDeleted() {
        _lastDeleted.value = null
    }

    class Factory(private val repository: OrnamentRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StudioViewModel(repository) as T
        }
    }
}
