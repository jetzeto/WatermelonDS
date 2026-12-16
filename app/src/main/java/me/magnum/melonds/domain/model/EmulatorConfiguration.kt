package me.magnum.melonds.domain.model

import android.net.Uri
import androidx.annotation.Keep

@Keep
data class EmulatorConfiguration(
        val useCustomBios: Boolean,
        val showBootScreen: Boolean,
        val dsBios7Uri: Uri?,
        val dsBios9Uri: Uri?,
        val dsFirmwareUri: Uri?,
        val dsiBios7Uri: Uri?,
        val dsiBios9Uri: Uri?,
        val dsiFirmwareUri: Uri?,
        val dsiNandUri: Uri?,
        val internalDirectory: String,
        val fastForwardSpeedMultiplier: Float,
        val frameLimitSpeedMultiplier: Float,

        val frameskipMode: Int,
        val frameskipManualValue: Int,

        val vulkanDrsEnabled: Boolean,
        val rewindEnabled: Boolean,
        val rewindPeriodSeconds: Int,
        val rewindWindowSeconds: Int,
        val useJit: Boolean,
        val hgEngineFixEnabled: Boolean,
        val consoleType: ConsoleType,
        val soundEnabled: Boolean,
        val audioInterpolation: AudioInterpolation,
        val audioBitrate: AudioBitrate,
        val volume: Int,
        val audioLatency: AudioLatency,
        val micSource: MicSource,
        val firmwareConfiguration: FirmwareConfiguration,
        val rendererConfiguration: RendererConfiguration,
        val dldiSdCardConfiguration: DldiSdCardConfiguration,
        val dsiWareAutoloadTitleId: Long = 0L,

        val muteOnFastForward: Boolean = false,
        val lowLatencyEnabled: Boolean = false,
        val rtcOffsetMinutes: Int = 0,
        val wfcSettingsPath: String? = null,
        val micGain: Int = 1,
        val pocketWalkerEnabled: Boolean = false,
        val pocketWalkerPort: Int = 8081,
        val wiiDsEnabled: Boolean = false,
        val wiiDsPeerIPv4: String = "",
        val preferOpenSlForLowLatency: Boolean = false,
)
