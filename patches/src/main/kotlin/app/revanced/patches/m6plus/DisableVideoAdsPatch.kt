package app.revanced.patches.m6plus

import app.revanced.patcher.extensions.InstructionExtensions.addInstructions
import app.revanced.patcher.fingerprint
import app.revanced.patcher.patch.bytecodePatch

// Disables pre-roll and mid-roll video ads by making CreateAdHandlerUseCase.a() always
// return null. When null is returned, AddReplayQueueItemUseCase and AddLiveQueueItemUseCase
// never create an AdEngineAdRequester, so no VAST/VMAP request is made and no ads play.
//
// Verified against v5.104.14 (base.apk, classes3.dex).
// Class: com.bedrockstreaming.feature.player.domain.mediaplayer.usecase.CreateAdHandlerUseCase
// Method: a(Context, MediaItem, nk.c) → a9.b (ad handler)
internal val createAdHandlerFingerprint = fingerprint {
    custom { method, classDef ->
        classDef.type == "Lcom/bedrockstreaming/feature/player/domain/mediaplayer/usecase/CreateAdHandlerUseCase;" &&
            method.name == "a" &&
            method.returnType != "V" &&
            method.parameterTypes.size == 3
    }
}

@Suppress("unused")
val disableVideoAdsPatch = bytecodePatch(
    name = "Disable video ads",
    description = "Désactive les publicités vidéo pré-roll et mid-roll (replay et direct).",
) {
    compatibleWith("fr.m6.m6replay")

    execute {
        // Return null at the very start of CreateAdHandlerUseCase.a().
        // The callers (AddReplayQueueItemUseCase, AddLiveQueueItemUseCase) handle null
        // gracefully — no ad handler means no ads, playback continues normally.
        createAdHandlerFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )
    }
}
