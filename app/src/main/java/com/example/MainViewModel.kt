package com.example

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.util.Base64
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

data class MemeSticker(
    val id: String,
    val name: String,
    val emoji: String,
    val description: String,
    val defaultScale: Float = 1.0f
)

data class ActiveStickerInstance(
    val id: String,
    val sticker: MemeSticker,
    val xPos: Float, // percentage offset 0..100
    val yPos: Float,
    val scale: Float = 1.0f
)

sealed class GeminiState {
    object Idle : GeminiState()
    object Loading : GeminiState()
    data class Success(val captions: List<String>) : GeminiState()
    data class Error(val message: String) : GeminiState()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val TAG = "MainViewModel"

    // Initialize Room Database
    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            application,
            AppDatabase::class.java,
            "hriday_meme_maker_db"
        ).fallbackToDestructiveMigration().build()
    }

    private val repository: MemeRepository by lazy {
        MemeRepository(database.memeDao())
    }

    // Master list of stickers
    val stickersList = listOf(
        MemeSticker("st_khela", "খেলা হবে (Seals)", "🔥", "Khela Hobe seal"),
        MemeSticker("st_gof", "মুচকি গোঁফ (Stache)", "🥸", "Funny local mustache"),
        MemeSticker("st_glass", "সানগ্লাস (Swag)", "🕶️", "Swag black sunglasses"),
        MemeSticker("st_crown", "রাজমুকুট (Crown)", "👑", "Last Bencher King crown"),
        MemeSticker("st_heart", "ভালবাসা (Love)", "💖", "Romantic heart overlay"),
        MemeSticker("st_laugh", "হাসির বন্যা (Joy)", "😂", "Hilarious tear outline"),
        MemeSticker("st_money", "টাকা ওড়ে (Cash)", "💸", "Eid Salami coin notes"),
        MemeSticker("st_cow", "হাম্বা গরুর মুখ (Cow)", "🐂", "Angry Kurbani cow head"),
        MemeSticker("st_chili", "ঝাল মরিচ (Mejban)", "🌶️", "Chittagong spicy red chili"),
        MemeSticker("st_punch", "মাইর হবে (Punch)", "👊", "Punch action warning")
    )

    // User Profile Preferences / State
    private val _userName = MutableStateFlow("হৃদয় মেম মেকার (User)")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userLevel = MutableStateFlow("লিমিটেড মেম্বার (Standard)")
    val userLevel: StateFlow<String> = _userLevel.asStateFlow()

    private val _userCoins = MutableStateFlow(120) // Coins to buy premium elements
    val userCoins: StateFlow<Int> = _userCoins.asStateFlow()

    // Editor States
    private val _selectedTemplate = MutableStateFlow(MemeTemplates.list.first())
    val selectedTemplate: StateFlow<MemeTemplate> = _selectedTemplate.asStateFlow()

    private val _editorTextTop = MutableStateFlow("")
    val editorTextTop: StateFlow<String> = _editorTextTop.asStateFlow()

    private val _editorTextBottom = MutableStateFlow("")
    val editorTextBottom: StateFlow<String> = _editorTextBottom.asStateFlow()

    private val _activeStickers = MutableStateFlow<List<ActiveStickerInstance>>(emptyList())
    val activeStickers: StateFlow<List<ActiveStickerInstance>> = _activeStickers.asStateFlow()

    private val _activeMusicTrack = MutableStateFlow<RemixTrack?>(null)
    val activeMusicTrack: StateFlow<RemixTrack?> = _activeMusicTrack.asStateFlow()

    // Database flows (Offline mode & Favorites)
    val savedMemes: StateFlow<List<SavedMeme>> = repository.allSavedMemes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<FavoriteTemplate>> = repository.allFavorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI search & filter state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("সব")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Filtered templates list
    val filteredTemplates = combine(
        searchQuery,
        selectedCategory,
        favorites
    ) { query, category, favList ->
        MemeTemplates.list.filter { template ->
            val matchesQuery = template.title.contains(query, ignoreCase = true) ||
                    template.defaultText.contains(query, ignoreCase = true) ||
                    template.description.contains(query, ignoreCase = true)
            
            val matchesCategory = if (category == "সব") {
                true
            } else if (category == "পছন্দ (Favs)") {
                favList.any { it.templateId == template.id }
            } else {
                template.category.equals(category, ignoreCase = true)
            }
            
            matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MemeTemplates.list)

    // Gemini API State
    private val _geminiState = MutableStateFlow<GeminiState>(GeminiState.Idle)
    val geminiState: StateFlow<GeminiState> = _geminiState.asStateFlow()

    init {
        // Pre-populate editor with first template defaults
        resetEditor(MemeTemplates.list.first())
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setUserName(name: String) {
        if (name.isNotBlank()) {
            _userName.value = name
        }
    }

    fun earnsCoins(amount: Int) {
        _userCoins.value += amount
        if (_userCoins.value >= 300) {
            _userLevel.value = "মেম কিং (Elite King) 👑"
        }
    }

    fun resetEditor(template: MemeTemplate) {
        _selectedTemplate.value = template
        _editorTextTop.value = template.defaultText
        _editorTextBottom.value = ""
        _activeStickers.value = emptyList()
        _activeMusicTrack.value = null
        _geminiState.value = GeminiState.Idle
        SoundManager.stopPlayback()
    }

    fun selectTemplate(template: MemeTemplate) {
        resetEditor(template)
    }

    fun updateEditorTextTop(text: String) {
        _editorTextTop.value = text
    }

    fun updateEditorTextBottom(text: String) {
        _editorTextBottom.value = text
    }

    fun addStickerToEditor(sticker: MemeSticker) {
        val current = _activeStickers.value.toMutableList()
        // Generate coordinates randomly within bounding secure container percentages
        val x = (20..70).random().toFloat()
        val y = (25..65).random().toFloat()
        val newInstance = ActiveStickerInstance(
            id = "instance_${System.currentTimeMillis()}",
            sticker = sticker,
            xPos = x,
            yPos = y,
            scale = 1.0f
        )
        current.add(newInstance)
        _activeStickers.value = current
        earnsCoins(5) // rewarding editor progress!
    }

    fun removeSticker(instanceId: String) {
        _activeStickers.value = _activeStickers.value.filterNot { it.id == instanceId }
    }

    fun updateStickerPosition(instanceId: String, xDelta: Float, yDelta: Float) {
        _activeStickers.value = _activeStickers.value.map { inst ->
            if (inst.id == instanceId) {
                // Ensure boundaries
                val newX = (inst.xPos + xDelta).coerceIn(0f, 90f)
                val newY = (inst.yPos + yDelta).coerceIn(0f, 90f)
                inst.copy(xPos = newX, yPos = newY)
            } else {
                inst
            }
        }
    }

    fun increaseStickerScale(instanceId: String) {
        _activeStickers.value = _activeStickers.value.map { inst ->
            if (inst.id == instanceId) {
                inst.copy(scale = (inst.scale + 0.2f).coerceAtMost(3.0f))
            } else {
                inst
            }
        }
    }

    fun decreaseStickerScale(instanceId: String) {
        _activeStickers.value = _activeStickers.value.map { inst ->
            if (inst.id == instanceId) {
                inst.copy(scale = (inst.scale - 0.2f).coerceAtLeast(0.5f))
            } else {
                inst
            }
        }
    }

    fun applyMusicRemix(track: RemixTrack) {
        _activeMusicTrack.value = track
        SoundManager.playTrack(track.id)
        earnsCoins(10)
    }

    fun stopMusic() {
        _activeMusicTrack.value = null
        SoundManager.stopPlayback()
    }

    // Favorites handling
    fun toggleFavorite(templateId: String) {
        viewModelScope.launch {
            val isFav = repository.isFavorite(templateId)
            if (isFav) {
                repository.removeFavorite(templateId)
            } else {
                repository.insertFavorite(templateId)
            }
        }
    }

    // AI Caption generator with Gemini
    fun generateAICaptions(userPrompt: String) {
        viewModelScope.launch {
            _geminiState.value = GeminiState.Loading
            try {
                val template = _selectedTemplate.value
                val captions = GeminiService.generateBengaliCaptions(
                    userPrompt = userPrompt,
                    category = template.category,
                    templateTitle = template.title
                )
                _geminiState.value = GeminiState.Success(captions)
                earnsCoins(15) // earn coins for AI integrations
            } catch (e: Exception) {
                _geminiState.value = GeminiState.Error(e.message ?: "কনফিগারেশন ত্রুটি (Unknown Error)")
            }
        }
    }

    // Save Meme in Database (Offline mode)
    fun saveMemeOffline(context: Context, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val template = _selectedTemplate.value
                val topText = _editorTextTop.value
                val bottomText = _editorTextBottom.value
                val stickersCsv = _activeStickers.value.joinToString(",") { "${it.sticker.id}:${it.xPos}:${it.yPos}:${it.scale}" }
                val trackId = _activeMusicTrack.value?.id ?: ""
                
                // Build simple unique descriptor
                val finalTitle = "মেম - ${template.title}"
                
                // Construct a quick mockup PNG representation inside Base64 for rapid thumbnail renderings
                val base64Thumbnail = drawDummyBase64Thumbnail(template, topText, bottomText)
                
                val savedMeme = SavedMeme(
                    templateId = template.id,
                    title = finalTitle,
                    overlayTextTop = topText,
                    overlayTextBottom = bottomText,
                    stickerIds = stickersCsv,
                    musicTrack = trackId,
                    base64Image = base64Thumbnail
                )
                
                val insertedId = repository.insertSavedMeme(savedMeme)
                Log.d(TAG, "Meme saved offline with id: $insertedId")
                earnsCoins(25)
                onComplete(true)
            } catch (e: Exception) {
                Log.e(TAG, "Error saving meme offline: ${e.message}", e)
                onComplete(false)
            }
        }
    }

    fun deleteMeme(id: Int) {
        viewModelScope.launch {
            repository.deleteSavedMemeById(id)
        }
    }

    // Dummy helper to produce rapid self-contained mock image base64
    private fun drawDummyBase64Thumbnail(template: MemeTemplate, top: String, bottom: String): String {
        try {
            val width = 120
            val height = 120
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            
            // Draw gradient representation background
            val paint = android.graphics.Paint()
            paint.shader = android.graphics.LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                template.colorStart.toInt(), template.colorEnd.toInt(),
                android.graphics.Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
            
            // Draw emoji center
            val emojiPaint = android.graphics.Paint().apply {
                textSize = 36f
                textAlign = android.graphics.Paint.Align.CENTER
            }
            canvas.drawText(template.emoji, width/2f, height/2f + 12f, emojiPaint)
            
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 80, outputStream)
            return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
        } catch (e: Exception) {
            return ""
        }
    }

    override fun onCleared() {
        super.onCleared()
        SoundManager.stopPlayback()
    }
}
