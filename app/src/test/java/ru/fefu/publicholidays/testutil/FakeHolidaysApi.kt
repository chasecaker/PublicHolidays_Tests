package ru.fefu.publicholidays.testutil

import ru.fefu.publicholidays.data.model.PublicHolidayDto
import ru.fefu.publicholidays.data.remote.HolidaysApi

class FakeHolidaysApi : HolidaysApi {

    var holidaysResult: List<PublicHolidayDto> = emptyList()
    var holidayResult: PublicHolidayDto? = null

    var holidaysException: Throwable? = null
    var holidayException: Throwable? = null

    override suspend fun getPublicHolidays(
        year: Int,
        countryCode: String
    ): List<PublicHolidayDto> {
        holidaysException?.let { throw it }
        return holidaysResult
    }

    override suspend fun getPublicHoliday(
        date: String,
        countryCode: String
    ): PublicHolidayDto {
        holidayException?.let { throw it }
        return holidayResult ?: error("holidayResult is not set")
    }
}