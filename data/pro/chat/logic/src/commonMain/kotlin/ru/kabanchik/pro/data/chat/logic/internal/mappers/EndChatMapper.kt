package ru.kabanchik.pro.data.chat.logic.internal.mappers

import ru.kabanchik.common.chat.model.CommonChatResolution
import ru.kabanchik.common.data.chatDetails.model.CommonApiEndChat
import ru.kabanchik.common.data.chatDetails.model.CommonApiSessionStatus

fun CommonChatResolution.toApiEndChat(sessionId: String, comment: String): CommonApiEndChat {
    return CommonApiEndChat(
        sessionId = sessionId,
        status = when (this) {
            CommonChatResolution.Closed -> CommonApiSessionStatus.Closed
        },
        comment = comment,
    )
}
