package ru.kabanchik.pro.domain.chat.logic.api.repository

import kotlinx.coroutines.flow.Flow
import ru.kabanchik.common.chat.model.CommonAttachment
import ru.kabanchik.common.chat.model.CommonChatError
import ru.kabanchik.common.chat.model.CommonChatResolution
import ru.kabanchik.common.chat.model.CommonMessage
import ru.kabanchik.common.chat.model.CommonSessionMessage
import ru.kabanchik.common.chat.model.CommonSessionStatus
import ru.kabanchik.common.files.api.ReadableFile

interface ProChatDetailsRepository {
    suspend fun reconnect(sessionId: String)
    suspend fun getMessages(sessionId: String): List<CommonMessage>
    suspend fun uploadFile(
        sessionId: String,
        fileName: String,
        contentType: String,
        file: ReadableFile,
    ): CommonAttachment
    suspend fun downloadFile(sessionId: String, fileId: String): ByteArray
    suspend fun listenSession(): Flow<CommonSessionMessage>
    suspend fun sendMessage(
        sessionId: String,
        clientMessageId: String,
        content: String?,
        attachmentIds: List<String>,
    )
    suspend fun listenMessages(): Flow<CommonMessage>
    suspend fun endChat(
        sessionId: String,
        resolution: CommonChatResolution,
        comment: String,
    )
    suspend fun listenSessionEnd(): Flow<CommonMessage>
    suspend fun listenErrors(): Flow<CommonChatError>
    suspend fun getChatStatus(sessionId: String): CommonSessionStatus
}
