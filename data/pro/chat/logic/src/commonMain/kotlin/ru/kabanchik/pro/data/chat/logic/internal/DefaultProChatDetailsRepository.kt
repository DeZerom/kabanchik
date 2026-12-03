package ru.kabanchik.pro.data.chat.logic.internal

import ru.kabanchik.common.chat.model.CommonChatResolution
import ru.kabanchik.common.domain.chat.logic.api.repository.CommonChatDetailsRepository
import ru.kabanchik.pro.data.chat.logic.api.ProMessagesStompSource
import ru.kabanchik.pro.data.chat.logic.internal.mappers.toApiEndChat
import ru.kabanchik.pro.domain.chat.logic.api.repository.ProChatDetailsRepository

internal class DefaultProChatDetailsRepository(
    commonRepository: CommonChatDetailsRepository,
    private val stompSource: ProMessagesStompSource
) : ProChatDetailsRepository, CommonChatDetailsRepository by commonRepository {
    override suspend fun endChat(
        sessionId: String,
        resolution: CommonChatResolution,
        comment: String,
    ) {
        stompSource.endChat(resolution.toApiEndChat(sessionId, comment))
    }
}
