package ru.kabanchik.pro.feature.chat.internal.details

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import ru.kabanchik.common.chat.model.CommonAttachment
import ru.kabanchik.common.chat.model.CommonChatMessage
import ru.kabanchik.common.chat.model.CommonChatResolution
import ru.kabanchik.common.chat.model.CommonSessionStatus
import ru.kabanchik.common.domain.user.logic.api.UserInteractor
import ru.kabanchik.common.errorHandler.logic.api.ErrorHandler
import ru.kabanchik.common.errorHandler.logic.api.ErrorType
import ru.kabanchik.common.files.api.FileOpener
import ru.kabanchik.common.files.api.ReadableFile
import ru.kabanchik.pro.domain.chat.logic.api.ProChatDetailsInteractor

internal class FakeProChatDetailsInteractor(
    private val upload: suspend (fileName: String) -> CommonAttachment,
    private val messages: List<CommonChatMessage> = emptyList(),
    private val send: suspend (SentMessage) -> Unit = {},
    private val paused: Flow<Unit> = emptyFlow(),
    private val status: CommonSessionStatus = CommonSessionStatus.Open,
    private val closed: Flow<Unit> = emptyFlow(),
    private val end: suspend () -> Unit = {},
) : ProChatDetailsInteractor {
    var reconnectedSessionId: String? = null
    var endedSessionId: String? = null
    var endedResolution: CommonChatResolution? = null
    var endedComment: String? = null

    val uploadedFileNames = mutableListOf<String>()
    val sentMessages = mutableListOf<SentMessage>()

    override suspend fun reconnect(sessionId: String) {
        reconnectedSessionId = sessionId
    }

    override suspend fun listenReconnections(): Flow<Unit> = emptyFlow()

    override suspend fun getMessages(sessionId: String): List<CommonChatMessage> {
        return messages
    }

    override suspend fun uploadFile(
        sessionId: String,
        fileName: String,
        contentType: String,
        file: ReadableFile,
    ): CommonAttachment {
        uploadedFileNames += fileName
        return upload(fileName)
    }

    override suspend fun downloadFile(sessionId: String, fileId: String): ByteArray {
        return byteArrayOf()
    }

    override suspend fun sendMessage(
        sessionId: String,
        content: String?,
        attachmentIds: List<String>,
    ) {
        val message = SentMessage(content = content, attachmentIds = attachmentIds)
        send(message)
        sentMessages += message
    }

    override suspend fun listenMessages(sessionId: String): Flow<CommonChatMessage> {
        return emptyFlow()
    }

    override suspend fun endChat(
        sessionId: String,
        resolution: CommonChatResolution,
        comment: String,
    ) {
        end()
        endedSessionId = sessionId
        endedResolution = resolution
        endedComment = comment
    }

    override suspend fun getStatus(sessionId: String): CommonSessionStatus = status

    override suspend fun listenClosed(sessionId: String): Flow<Unit> = closed

    override suspend fun listenPaused(sessionId: String): Flow<Unit> = paused

    data class SentMessage(
        val content: String?,
        val attachmentIds: List<String>,
    )
}

internal class ProFakeFileOpener(
    private val openFile: suspend (url: String, fileName: String) -> Unit = { _, _ -> },
) : FileOpener {
    override suspend fun open(url: String, fileName: String) {
        openFile(url, fileName)
    }
}

internal object ProFakeUserInteractor : UserInteractor {
    override suspend fun getUserLogin(): String? = null

    override suspend fun setUserLogin(login: String): Unit = Unit
}

internal object ProFakeErrorHandler : ErrorHandler {
    override fun handleError(error: Throwable): ErrorType = ErrorType.Unknown
}
