package com.magway.keyboard.engine

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class VoiceLanguageOption(
    val tag: String,
    val label: String,
    val shortLabel: String
)

data class VoiceCapabilityInfo(
    val hasMicPermission: Boolean = false,
    val isRecognitionAvailable: Boolean = false,
    val isOnDeviceAvailable: Boolean = false,
    val isNetworkConnected: Boolean = false
) {
    val requiresOnlineFallback: Boolean
        get() = !isOnDeviceAvailable
}

sealed interface VoiceState {
    data object Idle : VoiceState
    data object PermissionRequired : VoiceState
    data class Unavailable(val reason: String) : VoiceState
    data class Listening(val languageTag: String, val rmsDb: Float = 0f, val partialText: String = "") : VoiceState
    data class Processing(val languageTag: String, val partialText: String = "") : VoiceState
    data class Result(val text: String, val languageTag: String, val isFinal: Boolean = true) : VoiceState
    data class Error(val errorCode: Int, val message: String) : VoiceState
}

/**
 * Real Android SpeechRecognizer wrapper for Myanmar & multi-language voice typing.
 * Never simulates speech recognition or stores recorded audio on disk.
 * All SpeechRecognizer calls run strictly on the main Looper thread.
 */
class VoiceTypingManager(private val context: Context) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var speechRecognizer: SpeechRecognizer? = null
    private var currentLanguageTag: String = "my-MM"
    private var latestPartialText: String = ""

    private val _state = MutableStateFlow<VoiceState>(VoiceState.Idle)
    val state: StateFlow<VoiceState> = _state.asStateFlow()

    private val _capability = MutableStateFlow(checkCapability(context))
    val capability: StateFlow<VoiceCapabilityInfo> = _capability.asStateFlow()

    fun refreshCapability(): VoiceCapabilityInfo {
        val info = checkCapability(context)
        _capability.value = info
        return info
    }

    fun startListening(languageTag: String = "my-MM") {
        currentLanguageTag = languageTag.ifBlank { "my-MM" }
        latestPartialText = ""

        runOnMain {
            val cap = refreshCapability()
            if (!cap.hasMicPermission) {
                _state.value = VoiceState.PermissionRequired
                return@runOnMain
            }
            if (!cap.isRecognitionAvailable) {
                _state.value = VoiceState.Unavailable(
                    "ဤစက်တွင် Android Speech Recognition Service မတွေ့ပါ (Google / Speech Services ထည့်သွင်းထားရန် လိုအပ်ပါသည်)"
                )
                return@runOnMain
            }
            if (!cap.isOnDeviceAvailable && !cap.isNetworkConnected) {
                _state.value = VoiceState.Error(
                    SpeechRecognizer.ERROR_NETWORK,
                    "အင်တာနက် ချိတ်ဆက်မှုမရှိပါ — ဤစက်တွင် Offline Myanmar Voice Model မရှိသောကြောင့် အွန်လိုင်းချိတ်ဆက်မှု လိုအပ်ပါသည်"
                )
                return@runOnMain
            }

            destroyRecognizerInternal()
            val recognizer = runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
            if (recognizer == null) {
                _state.value = VoiceState.Unavailable("SpeechRecognizer စတင်၍ မရပါ")
                return@runOnMain
            }
            speechRecognizer = recognizer
            recognizer.setRecognitionListener(createListener())

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, currentLanguageTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, currentLanguageTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
            }

            _state.value = VoiceState.Listening(languageTag = currentLanguageTag, rmsDb = 0f, partialText = "")
            runCatching {
                recognizer.startListening(intent)
            }.onFailure { err ->
                _state.value = VoiceState.Error(
                    SpeechRecognizer.ERROR_CLIENT,
                    err.message ?: "အသံဖမ်းစနစ် စတင်ရာတွင် အမှားဖြစ်ပေါ်ပါသည်"
                )
            }
        }
    }

    fun stopListening() {
        runOnMain {
            runCatching { speechRecognizer?.stopListening() }
            if (_state.value is VoiceState.Listening) {
                _state.value = VoiceState.Processing(currentLanguageTag, latestPartialText)
            }
        }
    }

    fun cancel() {
        runOnMain {
            runCatching { speechRecognizer?.cancel() }
            latestPartialText = ""
            _state.value = VoiceState.Idle
        }
    }

    fun resetToIdle() {
        latestPartialText = ""
        _state.value = VoiceState.Idle
    }

    fun destroy() {
        mainHandler.removeCallbacksAndMessages(null)
        runOnMain {
            destroyRecognizerInternal()
            _state.value = VoiceState.Idle
        }
    }

    private fun destroyRecognizerInternal() {
        runCatching { speechRecognizer?.cancel() }
        runCatching { speechRecognizer?.destroy() }
        speechRecognizer = null
    }

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    private fun createListener(): RecognitionListener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            _state.value = VoiceState.Listening(currentLanguageTag, 0f, latestPartialText)
        }

        override fun onBeginningOfSpeech() {
            _state.value = VoiceState.Listening(currentLanguageTag, 0.25f, latestPartialText)
        }

        override fun onRmsChanged(rmsdB: Float) {
            val current = _state.value
            if (current is VoiceState.Listening) {
                val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                _state.value = current.copy(rmsDb = normalized)
            }
        }

        override fun onBufferReceived(buffer: ByteArray?) = Unit

        override fun onEndOfSpeech() {
            _state.value = VoiceState.Processing(currentLanguageTag, latestPartialText)
        }

        override fun onError(error: Int) {
            if (error == SpeechRecognizer.ERROR_NO_MATCH && latestPartialText.isNotBlank()) {
                _state.value = VoiceState.Result(latestPartialText, currentLanguageTag, isFinal = true)
                return
            }
            _state.value = VoiceState.Error(error, mapErrorMessage(error))
        }

        override fun onResults(results: Bundle?) {
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
            val best = matches.firstOrNull { it.isNotBlank() } ?: latestPartialText
            if (best.isBlank()) {
                _state.value = VoiceState.Error(
                    SpeechRecognizer.ERROR_NO_MATCH,
                    mapErrorMessage(SpeechRecognizer.ERROR_NO_MATCH)
                )
            } else {
                latestPartialText = best
                _state.value = VoiceState.Result(text = best, languageTag = currentLanguageTag, isFinal = true)
            }
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val partial = partialResults
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull { it.isNotBlank() }
                .orEmpty()
            if (partial.isNotBlank()) {
                latestPartialText = partial
                val cur = _state.value
                if (cur is VoiceState.Listening) {
                    _state.value = cur.copy(partialText = partial)
                } else if (cur is VoiceState.Processing) {
                    _state.value = cur.copy(partialText = partial)
                }
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) = Unit
    }

    companion object {
        val supportedVoiceLanguages: List<VoiceLanguageOption> = listOf(
            VoiceLanguageOption("my-MM", "မြန်မာ (my-MM)", "မြန်မာ"),
            VoiceLanguageOption("en-US", "English (US)", "EN"),
            VoiceLanguageOption("th-TH", "ไทย (th-TH)", "ไทย"),
            VoiceLanguageOption("ja-JP", "日本語 (ja-JP)", "日本語"),
            VoiceLanguageOption("ko-KR", "한국어 (ko-KR)", "한국어"),
            VoiceLanguageOption("zh-CN", "中文 (zh-CN)", "中文")
        )

        fun hasMicPermission(context: Context): Boolean {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        }

        fun checkCapability(context: Context): VoiceCapabilityInfo {
            val hasPerm = hasMicPermission(context)
            val recAvailable = runCatching {
                SpeechRecognizer.isRecognitionAvailable(context)
            }.getOrDefault(false)
            val onDevice = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                runCatching { SpeechRecognizer.isOnDeviceRecognitionAvailable(context) }.getOrDefault(false)
            } else {
                false
            }
            val networkConnected = isNetworkOnline(context)
            return VoiceCapabilityInfo(
                hasMicPermission = hasPerm,
                isRecognitionAvailable = recAvailable,
                isOnDeviceAvailable = onDevice,
                isNetworkConnected = networkConnected
            )
        }

        private fun isNetworkOnline(context: Context): Boolean {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val active = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(active) ?: return false
            return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }

        fun mapErrorMessage(errorCode: Int): String = when (errorCode) {
            SpeechRecognizer.ERROR_AUDIO -> "မိုက်ခရိုဖုန်း အသံဖမ်းယူရာတွင် အမှားဖြစ်ပေါ်ပါသည်"
            SpeechRecognizer.ERROR_CLIENT -> "စနစ်ပိုင်း အမှားဖြစ်ပေါ်ပါသည် — ထပ်မံကြိုးစားပါ"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "မိုက်ခရိုဖုန်း ခွင့်ပြုချက် (RECORD_AUDIO) လိုအပ်ပါသည်"
            SpeechRecognizer.ERROR_NETWORK -> "ကွန်ရက် ချိတ်ဆက်မှု မရရှိပါ — အင်တာနက် စစ်ဆေးပါ"
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "ကွန်ရက် တုံ့ပြန်ချိန် ကျော်လွန်သွားပါသည်"
            SpeechRecognizer.ERROR_NO_MATCH -> "စကားသံ မဖတ်ရှုနိုင်ပါ — ကြည်လင်စွာ ထပ်မံပြောကြည့်ပါ"
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Speech service အလုပ်များနေပါသည် — ခဏစောင့်ပြီး ထပ်စမ်းပါ"
            SpeechRecognizer.ERROR_SERVER -> "Speech server ချိတ်ဆက်မှု မအောင်မြင်ပါ"
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "စကားသံ မကြားရပါ — မိုက်ခလုတ်နှိပ်ပြီး ပြန်ပြောပါ"
            SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED -> "ရွေးချယ်ထားသော ဘာသာစကားကို စက်၏ Speech engine မှ မပံ့ပိုးသေးပါ"
            else -> "အသံဖြင့် စာရိုက်ရာတွင် အမှားဖြစ်ပေါ်ပါသည် (Code $errorCode)"
        }
    }
}
