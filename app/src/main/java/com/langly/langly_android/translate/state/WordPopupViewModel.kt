package com.langly.langly_android.translate.state

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.langly.langly_android.core.database.AppDatabase
import com.langly.langly_android.dictionary.data.ViEnDatabase
import com.langly.langly_android.dictionary.lookup.DictionaryRepository
import com.langly.langly_android.dictionary.lookup.VietnameseText
import com.langly.langly_android.dictionary.lookup.ViEnLookup
import com.langly.langly_android.dictionary.lookup.ViEnResult
import com.langly.langly_android.translate.engine.PhraseTranslator
import com.langly.langly_android.translate.engine.TranslateDirection
import com.langly.langly_android.vocab.data.VocabRepository
import com.langly.langly_android.vocab.data.VocabWord
import com.langly.langly_android.vocab.data.joinMeanings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WordPopupViewModel(application: Application) : AndroidViewModel(application) {

    private val vocabRepository = VocabRepository(
        AppDatabase.getInstance(application).vocabWordDao()
    )
    private val dictionaryRepository = DictionaryRepository(application)
    private val viEnLookup = ViEnLookup(
        findExact = { ViEnDatabase.findExact(application, it) },
        findByPlain = { ViEnDatabase.findByPlain(application, it) }
    )

    private val _direction = MutableStateFlow(TranslateDirection.EN_TO_VI)
    val direction: StateFlow<TranslateDirection> = _direction

    val savedWords: StateFlow<Set<String>> = vocabRepository.words
        .map { list -> list.map { it.word.lowercase() }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    private val _state = MutableStateFlow<WordPopupState?>(null)
    val state: StateFlow<WordPopupState?> = _state
    private val _isCardOpen = MutableStateFlow(false)
    val isCardOpen: StateFlow<Boolean> = _isCardOpen

    private var lookupJob: Job? = null

    fun onTextSelected(raw: String) = lookup(raw, fromInput = false)

    fun onTextTyped(raw: String) {
        when (_direction.value) {
            TranslateDirection.EN_TO_VI -> lookup(raw, fromInput = true)
            TranslateDirection.VI_TO_EN -> lookupVietnamese(raw)
        }
    }

    fun switchDirection() {
        _direction.value = when (_direction.value) {
            TranslateDirection.EN_TO_VI -> TranslateDirection.VI_TO_EN
            TranslateDirection.VI_TO_EN -> TranslateDirection.EN_TO_VI
        }
        newLookup()
    }

    private fun lookupVietnamese(raw: String) {
        val text = VietnameseText.normalize(raw).trim { !it.isLetterOrDigit() }
        if (text.isEmpty()) return

        lookupJob?.cancel()
        _isCardOpen.value = true
        val loading = WordPopupState(
            text = text,
            fromInput = true,
            direction = TranslateDirection.VI_TO_EN
        )
        _state.value = loading

        lookupJob = viewModelScope.launch {
            val result = try {
                viEnLookup.search(text)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ViEnLookup", "search failed", e)
                _state.value = loading.copy(isLoading = false, isError = true)
                return@launch
            }

            val translateAsSentence = result == ViEnResult.NotFound && ' ' in text
            if (translateAsSentence) {
                _state.value = loading.copy(
                    isLoading = false,
                    isPhrase = true,
                    phraseState = PhraseState.Translating
                )
                translatePhrase(text, TranslateDirection.VI_TO_EN)
            } else {
                _state.value = loading.copy(isLoading = false, viResult = result)
            }
        }
    }

    fun openBaseWord() {
        val current = _state.value ?: return
        val base = current.baseWord ?: return
        lookup(base, current.fromInput)
    }

    private fun lookup(raw: String, fromInput: Boolean) {
        val text = raw.trim { !it.isLetterOrDigit() }
        if (text.isEmpty()) return

        val isPhrase = text.any { it.isWhitespace() }

        lookupJob?.cancel()
        _isCardOpen.value = true
        _state.value = WordPopupState(
            text = text,
            isLoading = !isPhrase,
            isPhrase = isPhrase,
            fromInput = fromInput,
            phraseState = if (isPhrase) PhraseState.Translating else PhraseState.Idle
        )

        lookupJob = viewModelScope.launch {
            if (isPhrase) {
                translatePhrase(text)
                return@launch
            }
            val result = try {
                val found = dictionaryRepository.lookup(text)
                val popup = WordPopupState(
                    text = text,
                    meanings = found.meanings,
                    isLoading = false,
                    isPhrase = isPhrase,
                    fromInput = fromInput,
                    baseWord = found.baseWord
                )
                popup.copy(savedCount = vocabRepository.countByWord(popup.entryWord))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                WordPopupState(
                    text = text,
                    isLoading = false,
                    isPhrase = isPhrase,
                    isError = true,
                    fromInput = fromInput
                )
            }

            _state.update { current -> if (current?.text == text) result else current }
        }
    }

    private suspend fun translatePhrase(
        text: String,
        direction: TranslateDirection = TranslateDirection.EN_TO_VI
    ) {
        fun push(phrase: PhraseState) {
            _state.update { current ->
                if (current?.text == text) current.copy(phraseState = phrase) else current
            }
        }

        try {
            if (!PhraseTranslator.isReady()) {
                push(PhraseState.Downloading)
                PhraseTranslator.download()
            }
            push(PhraseState.Translating)
            push(PhraseState.Done(PhraseTranslator.translate(text, direction)))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("PhraseTranslator", "translatePhrase failed", e)
            push(PhraseState.Error)
        }
    }

    fun saveCurrent() {
        val current = _state.value ?: return
        if (!current.canSave) return

        val entryWord = current.entryWord
        val meaning = joinMeanings(current.meanings.map { it.definition })

        viewModelScope.launch {
            vocabRepository.add(
                VocabWord(
                    word = entryWord,
                    meaning = meaning,
                    note = "",
                    savedAt = System.currentTimeMillis()
                )
            )
            _state.update { cur ->
                if (cur != null && cur.text == current.text) cur.copy(savedCount = cur.savedCount + 1)
                else cur
            }
        }
    }

    fun save(word: String, meaning: String, note: String) {
        val trimmedWord = word.trim()
        if (trimmedWord.isEmpty()) return
        viewModelScope.launch {
            vocabRepository.add(
                VocabWord(
                    word = trimmedWord,
                    meaning = meaning.trim(),
                    note = note.trim(),
                    savedAt = System.currentTimeMillis()
                )
            )
            _state.value = null
        }
    }

    fun openCard() {
        _isCardOpen.value = true
    }

    fun newLookup() {
        lookupJob?.cancel()
        _state.value = null
    }

    fun dismiss() {
        lookupJob?.cancel()
        _state.value = null
        _isCardOpen.value = false
    }
}