package app.revanced.patches.m6plus

import app.revanced.patcher.extensions.InstructionExtensions.addInstructions
import app.revanced.patcher.fingerprint
import app.revanced.patcher.patch.bytecodePatch

// Hides LBanner display ads (image banners shown at mid-roll cue points during playback).
// LBannerManagerImpl.d(InterfaceC3816a, long) is called by the player timeline listener
// whenever the position reaches a cue point with a banner ad. No-opping it prevents the
// image from being fetched and the banner view from appearing.
//
// Verified against v5.104.14 (base.apk, classes.dex).
// Class: com.bedrockstreaming.feature.adengine.domain.lbanner.LBannerManagerImpl
// Method: d(gf.InterfaceC3816a, long) → void
internal val showBannerFingerprint = fingerprint {
    custom { method, classDef ->
        classDef.type == "Lcom/bedrockstreaming/feature/adengine/domain/lbanner/LBannerManagerImpl;" &&
            method.name == "d" &&
            method.returnType == "V" &&
            method.parameterTypes.size == 2
    }
}

@Suppress("unused")
val hideDisplayAdsPatch = bytecodePatch(
    name = "Hide display ads",
    description = "Masque les bannières publicitaires image (LBanner) dans le lecteur.",
) {
    compatibleWith("fr.m6.m6replay")

    execute {
        // Return immediately when the player tries to display a banner at a cue point.
        showBannerFingerprint.method.addInstructions(0, "return-void")
    }
}
