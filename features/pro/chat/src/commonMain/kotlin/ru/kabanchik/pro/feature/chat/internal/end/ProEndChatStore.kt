package ru.kabanchik.pro.feature.chat.internal.end

import kabanchik.features.pro.chat.generated.resources.Res
import kabanchik.features.pro.chat.generated.resources.chat_end_error
import kabanchik.features.pro.chat.generated.resources.chat_end_off_shift_error
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import ru.kabanchik.common.errorHandler.logic.api.ErrorHandler
import ru.kabanchik.common.store.BaseCoroutineStore
import ru.kabanchik.common.tools.extensions.asTextResource
import ru.kabanchik.pro.domain.chat.logic.api.ExecutorOffShiftException
import ru.kabanchik.pro.domain.chat.logic.api.ProChatDetailsInteractor
import ru.kabanchik.pro.domain.chat.logic.api.ProEndChatException
import ru.kabanchik.pro.feature.chat.api.end.ProEndChatContract.Event
import ru.kabanchik.pro.feature.chat.api.end.ProEndChatContract.SideEffect
import ru.kabanchik.pro.feature.chat.api.end.ProEndChatContract.State

internal class ProEndChatStore(
    private val chatDetailsInteractor: ProChatDetailsInteractor,
    private val errorHandler: ErrorHandler,
    private val sessionId: String,
) : BaseCoroutineStore<Event, State, SideEffect>() {
    override fun initState(): State {
        return State()
    }

    override fun handleEvent(event: Event) {
        when (event) {
            is Event.ResolutionSelected -> selectResolution(event)
            is Event.CommentChanged -> changeComment(event)
            Event.EndClicked -> endChat()
        }
    }

    private fun selectResolution(event: Event.ResolutionSelected) {
        if (currentState.isEnding) return
        reduceState { copy(selectedResolution = event.resolution) }
    }

    private fun changeComment(event: Event.CommentChanged) {
        if (currentState.isEnding) return
        reduceState { copy(comment = event.comment, isCommentError = false) }
    }

    private fun endChat() {
        if (currentState.isEnding) return

        // Сервер отклоняет пустой комментарий: показываем ошибку поля до отправки
        val comment = currentState.comment.trim()
        if (comment.isEmpty()) {
            reduceState { copy(isCommentError = true) }
            return
        }

        reduceState { copy(isEnding = true) }
        coroutineScope.launch {
            try {
                chatDetailsInteractor.endChat(
                    sessionId = sessionId,
                    resolution = currentState.selectedResolution,
                    comment = comment,
                )
                pushSideEffect(SideEffect.Finished)
            } catch (e: CancellationException) {
                throw e
            } catch (_: ExecutorOffShiftException) {
                pushSideEffect(SideEffect.Error(Res.string.chat_end_off_shift_error.asTextResource()))
            } catch (_: ProEndChatException) {
                pushSideEffect(SideEffect.Error(Res.string.chat_end_error.asTextResource()))
            } catch (e: Throwable) {
                pushSideEffect(SideEffect.Error(errorHandler.handleError(e).defaultMessage))
            } finally {
                reduceState { copy(isEnding = false) }
            }
        }
    }
}
