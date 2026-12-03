package ru.kabanchik.pro.domain.chat.logic.api

import kotlinx.coroutines.flow.Flow
import ru.kabanchik.common.chat.model.CommonAttachment
import ru.kabanchik.common.chat.model.CommonChatMessage
import ru.kabanchik.common.chat.model.CommonChatResolution
import ru.kabanchik.common.chat.model.CommonSessionStatus
import ru.kabanchik.common.files.api.ReadableFile

interface ProChatDetailsInteractor {
    suspend fun reconnect(sessionId: String)
    suspend fun listenReconnections(): Flow<Unit>
    suspend fun getMessages(sessionId: String): List<CommonChatMessage>
    suspend fun uploadFile(
        sessionId: String,
        fileName: String,
        contentType: String,
        file: ReadableFile,
    ): CommonAttachment
    suspend fun downloadFile(sessionId: String, fileId: String): ByteArray
    suspend fun sendMessage(
        sessionId: String,
        content: String?,
        attachmentIds: List<String>,
    )
    suspend fun listenMessages(sessionId: String): Flow<CommonChatMessage>
    suspend fun getStatus(sessionId: String): CommonSessionStatus

    /**
     * Эмитит, когда заявку завершили: по событию `CLOSED` или системному сообщению о завершении.
     */
    suspend fun listenClosed(sessionId: String): Flow<Unit>

    /**
     * Завершает заявку и ждет подтверждения от сервера.
     * Бросает [ExecutorOffShiftException], если оператор вне смены,
     * и [ProEndChatException], если завершить не удалось.
     */
    suspend fun endChat(
        sessionId: String,
        resolution: CommonChatResolution,
        comment: String,
    )

    /**
     * Эмитит, когда чат поставили на паузу и сняли с оператора.
     */
    suspend fun listenPaused(sessionId: String): Flow<Unit>
}
