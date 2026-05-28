package com.example

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_memes")
data class SavedMeme(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val templateId: String,
    val title: String,
    val overlayTextTop: String,
    val overlayTextBottom: String,
    val stickerIds: String,
    val musicTrack: String,
    val base64Image: String, // Base64 of generated meme image
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorites")
data class FavoriteTemplate(
    @PrimaryKey val templateId: String,
    val isFavorite: Boolean = true
)

@Dao
interface MemeDao {
    @Query("SELECT * FROM saved_memes ORDER BY timestamp DESC")
    fun getAllSavedMemes(): Flow<List<SavedMeme>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedMeme(meme: SavedMeme): Long

    @Query("DELETE FROM saved_memes WHERE id = :id")
    suspend fun deleteSavedMemeById(id: Int)

    @Query("SELECT * FROM favorites")
    fun getAllFavorites(): Flow<List<FavoriteTemplate>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteTemplate)

    @Query("DELETE FROM favorites WHERE templateId = :templateId")
    suspend fun deleteFavoriteByTemplateId(templateId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE templateId = :templateId)")
    suspend fun isTemplateFavorite(templateId: String): Boolean
}

@Database(entities = [SavedMeme::class, FavoriteTemplate::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun memeDao(): MemeDao
}

class MemeRepository(private val memeDao: MemeDao) {
    val allSavedMemes: Flow<List<SavedMeme>> = memeDao.getAllSavedMemes()
    val allFavorites: Flow<List<FavoriteTemplate>> = memeDao.getAllFavorites()

    suspend fun insertSavedMeme(meme: SavedMeme): Long = memeDao.insertSavedMeme(meme)
    suspend fun deleteSavedMemeById(id: Int) = memeDao.deleteSavedMemeById(id)

    suspend fun insertFavorite(templateId: String) = memeDao.insertFavorite(FavoriteTemplate(templateId))
    suspend fun removeFavorite(templateId: String) = memeDao.deleteFavoriteByTemplateId(templateId)
    suspend fun isFavorite(templateId: String): Boolean = memeDao.isTemplateFavorite(templateId)
}
