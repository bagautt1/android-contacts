package ru.yandex.practicum.contacts

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import ru.yandex.practicum.contacts.data.models.CountryCode
import ru.yandex.practicum.contacts.data.models.MessagingApp
import ru.yandex.practicum.contacts.data.models.SortOrder
import ru.yandex.practicum.contacts.presentation.country.CountryCodeBottomSheet
import ru.yandex.practicum.contacts.presentation.messengers.MessengersBottomSheet
import ru.yandex.practicum.contacts.presentation.sorting.SortBottomSheet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class BottomSheetsTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun countriesKeepSelectionAfterReopening() {
        val (first, second) = CountryCode.COMMON_CODES
        var codes by mutableStateOf(emptySet<CountryCode>())
        var open by mutableStateOf(true)
        compose.setContent {
            if (open) {
                CountryCodeBottomSheet(codes, { codes = it }, { open = false })
            }
        }
        compose.onNodeWithText(first.code).performClick()
        compose.onNodeWithText(second.code).performClick()
        compose.onNodeWithContentDescription("Закрыть").performClick()
        compose.runOnIdle {
            assertFalse(open)
            assertEquals(setOf(first, second), codes)
            open = true
        }
        compose.onNodeWithText(first.code).performClick()
        compose.runOnIdle { assertEquals(setOf(second), codes) }
    }

    @Test
    fun messengersToggleIndependently() {
        var apps by mutableStateOf(emptySet<MessagingApp>())
        compose.setContent {
            MessengersBottomSheet(apps, { apps = it }, {})
        }
        val (first, second) = MessagingApp.entries
        compose.onNodeWithText(first.name).performClick()
        compose.onNodeWithText(second.name).performClick()
        compose.runOnIdle { assertEquals(setOf(first, second), apps) }
        compose.onNodeWithText(second.name).performClick()
        compose.runOnIdle { assertEquals(setOf(first), apps) }
    }

    @Test
    fun tappingSortLabelChangesOrder() {
        var order by mutableStateOf(SortOrder.NAME_ASC)
        compose.setContent {
            SortBottomSheet(order, { order = it }, {})
        }
        compose.onNodeWithText(SortOrder.NAME_DESC.displayName).performClick()
        compose.runOnIdle { assertEquals(SortOrder.NAME_DESC, order) }
    }
}
