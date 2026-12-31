package io.github.gusandrianos.diloti.feature.round_entry.impl

import androidx.lifecycle.SavedStateHandle
import io.github.gusandrianos.diloti.core.game.api.RoundChange
import io.github.gusandrianos.diloti.core.game.api.model.MostCards
import io.github.gusandrianos.diloti.core.game.api.model.Player
import io.github.gusandrianos.diloti.core.game.api.model.Score
import io.github.gusandrianos.diloti.core.game.api.model.Side
import io.github.gusandrianos.diloti.core.game.testing.FakeMatchRepository
import io.github.gusandrianos.diloti.core.game.testing.firstSweeps
import io.github.gusandrianos.diloti.core.game.testing.secondSweeps
import io.github.gusandrianos.diloti.feature.round_entry.api.RoundEntryRoute
import io.github.gusandrianos.diloti.feature.round_entry.impl.ui.RoundDraft
import io.github.gusandrianos.diloti.feature.round_entry.impl.ui.RoundEntryView
import io.github.gusandrianos.diloti.feature.round_entry.impl.ui.RoundEntryViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RoundEntryViewModelTest {
    private val repository = FakeMatchRepository()
    private val complete = RoundDraft(MostCards.FIRST, Side.FIRST, Side.SECOND, firstAces = 2)

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `total adds the draft to the current game`() = runBlocking {
        val id = newMatch()
        repository.saveRound(id, firstSweeps())
        val viewModel = viewModel(id)
        assertEquals(2, viewModel.await { it.match != null }.roundNumber)
        viewModel.onDraftChanged(complete)
        assertEquals(Score(8, 3), viewModel.state.value.draft.score)
        assertEquals(Score(19, 3), viewModel.state.value.total)
    }

    @Test
    fun `an incomplete round is not saved`() = runBlocking {
        val id = newMatch()
        val viewModel = viewModel(id)
        viewModel.await { it.match != null }
        val incomplete = listOf(
            complete.copy(mostCards = null),
            complete.copy(goodTen = null),
            complete.copy(goodTwo = null),
            complete.copy(firstAces = null)
        )
        for (draft in incomplete) assertNull(draft.toRound(id = 0))
        viewModel.onDraftChanged(incomplete.first())
        viewModel.onSave()
        assertFalse(viewModel.state.value.isClosed)
        assertEquals(0, repository.observeMatch(id).first()!!.games.size)
    }

    @Test
    fun `a double tap on save adds one round`() = runBlocking {
        val id = newMatch()
        val viewModel = viewModel(id)
        viewModel.await { it.match != null }
        viewModel.onDraftChanged(complete)
        viewModel.onSave()
        viewModel.onSave()
        viewModel.await { it.isClosed }
        assertEquals(1, repository.observeMatch(id).first()!!.games.single().rounds.size)
    }

    @Test
    fun `an unfinished round is restored after the app is stopped`() = runBlocking {
        val id = newMatch()
        val handle = SavedStateHandle()
        RoundEntryViewModel(RoundEntryRoute(id), handle, repository).onDraftChanged(complete)
        val restored = RoundEntryViewModel(RoundEntryRoute(id), handle, repository)
        assertEquals(complete, restored.await { it.match != null }.draft)
    }

    @Test
    fun `editing loads the round and can be saved after an error`() = runBlocking {
        val id = newMatch()
        repository.saveRound(id, firstSweeps())
        repository.saveRound(id, secondSweeps())
        val roundId = repository.observeMatch(id).first()!!.games.single().rounds.first().id
        val viewModel = viewModel(id, roundId)
        val loaded = viewModel.await { it.match != null }
        assertEquals(1, loaded.roundNumber)
        assertEquals(RoundDraft.from(firstSweeps()), loaded.draft)
        assertEquals(Score(11, 11), loaded.total)
        repository.refusal = RoundChange.ENDS_GAME_EARLY
        viewModel.onDraftChanged(loaded.draft.copy(firstXeris = 5))
        viewModel.onSave()
        assertEquals(RoundChange.ENDS_GAME_EARLY, viewModel.await { it.error != null }.error)
        repository.refusal = null
        viewModel.onDraftChanged(loaded.draft.copy(firstXeris = 1))
        viewModel.onSave()
        viewModel.await { it.isClosed }
        assertEquals(Score(21, 11), repository.observeMatch(id).first()!!.games.single().score)
    }

    private suspend fun newMatch() = repository.createMatch(Player("Kostas") to Player("Maria"), bestOf = 1)

    private fun viewModel(matchId: Long, roundId: Long = 0) =
        RoundEntryViewModel(RoundEntryRoute(matchId, roundId), SavedStateHandle(), repository)

    private suspend fun RoundEntryViewModel.await(condition: (RoundEntryView.State) -> Boolean) =
        withTimeout(5_000) { state.first(condition) }
}
