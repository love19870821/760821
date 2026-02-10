package com.toolbox.multitool.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.toolbox.multitool.data.db.SettingsEntity
import com.toolbox.multitool.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository
) : ViewModel() {
    private val _settings = MutableStateFlow(SettingsEntity())
    val settings: StateFlow<SettingsEntity> = _settings

    fun load() {
        viewModelScope.launch {
            _settings.value = repository.getSettings()
        }
    }

    fun save(settings: SettingsEntity) {
        viewModelScope.launch {
            repository.saveSettings(settings)
            _settings.value = settings
        }
    }
}
