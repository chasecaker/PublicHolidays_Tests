package ru.fefu.publicholidays.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import ru.fefu.publicholidays.data.model.PublicHolidayDto
import ru.fefu.publicholidays.data.repository.HolidaysRepository
import ru.fefu.publicholidays.ui.model.HolidayUi
import ru.fefu.publicholidays.ui.state.FavouriteHolidaysUiState
import ru.fefu.publicholidays.ui.state.HolidaysUiState
import javax.inject.Inject

@HiltViewModel
class HolidaysViewModel @Inject constructor(
    private val repository: HolidaysRepository
) : ViewModel() {

    var uiState by mutableStateOf<HolidaysUiState>(HolidaysUiState.Loading)
        private set

    var favouritesUiState by mutableStateOf<FavouriteHolidaysUiState>(FavouriteHolidaysUiState.Loading)
        private set

    init {
        observeFavouriteHolidays()
    }

    fun loadHolidays(year: Int = 2026, countryCode: String = "RU") {
        uiState = HolidaysUiState.Loading

        viewModelScope.launch {
            try {
                val result = repository.getHolidays(year, countryCode).map { it.toUi() }

                uiState = if (result.isEmpty()) {
                    HolidaysUiState.Empty
                } else {
                    val currentFavourites = when (val current = uiState) {
                        is HolidaysUiState.Success -> current.favourites
                        else -> emptySet()
                    }

                    HolidaysUiState.Success(
                        data = result,
                        favourites = currentFavourites
                    )
                }
            } catch (e: Exception) {
                uiState = HolidaysUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    private fun observeFavouriteHolidays() {
        viewModelScope.launch {
            try {
                repository.getFavoriteHolidays().collectLatest { favourites ->
                    val favouriteUi = favourites.map { it.toUi() }

                    favouritesUiState = if (favouriteUi.isEmpty()) {
                        FavouriteHolidaysUiState.Empty
                    } else {
                        FavouriteHolidaysUiState.Success(favouriteUi)
                    }

                    val current = uiState
                    if (current is HolidaysUiState.Success) {
                        uiState = current.copy(
                            favourites = favouriteUi.map { it.id }.toSet()
                        )
                    }
                }
            } catch (e: Exception) {
                favouritesUiState = FavouriteHolidaysUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun toggleFavourite(date: String) {
        val current = uiState
        if (current !is HolidaysUiState.Success) return

        val holidayUi = current.data.firstOrNull { it.date == date } ?: return

        viewModelScope.launch {
            repository.toggleFavorite(holidayUi.toDto())
        }
    }

    fun removeFromFavourites(date: String) {
        val current = favouritesUiState
        if (current !is FavouriteHolidaysUiState.Success) return

        val holidayUi = current.data.firstOrNull { it.date == date } ?: return

        viewModelScope.launch {
            repository.removeFromFavorites(holidayUi.toDto())
        }
    }

    private fun PublicHolidayDto.toUi(): HolidayUi {
        return HolidayUi(
            id = "$date|$countryCode|$name",
            date = date,
            localName = localName,
            name = name,
            countryCode = countryCode,
            fixed = fixed,
            global = global,
            types = types
        )
    }

    private fun HolidayUi.toDto(): PublicHolidayDto {
        return PublicHolidayDto(
            date = date,
            localName = localName,
            name = name,
            countryCode = countryCode,
            fixed = fixed,
            global = global,
            counties = null,
            launchYear = null,
            types = types
        )
    }
}