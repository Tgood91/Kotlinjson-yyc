package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "player_save")
data class PlayerSaveEntity(
    @PrimaryKey val id: Int = 1,
    val x: Float,
    val y: Float,
    val heading: Float,
    val inVehicle: Boolean,
    val currentVehicleModel: String,
    val hp: Float,
    val armor: Float,
    val hunger: Float,
    val energy: Float,
    val cash: Int,
    val bankSilver: Int,
    val lumberApplied: Boolean,
    val onLumberDuty: Boolean,
    val logsDelivered: Int,
    val carryingLog: Boolean,
    val equippedWeaponId: String,
    val totalDriven: Int,
    val swDriven: Int,
    val nwDriven: Int,
    val neDriven: Int,
    val seDriven: Int,
    val canadaDriven: Int,
    val gpNsDriven: Int,
    val atlantaDriven: Int,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "owned_vehicles")
data class OwnedVehicleEntity(
    @PrimaryKey val modelName: String,
    val purchasedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "driven_segments")
data class DrivenSegmentEntity(
    @PrimaryKey val segmentId: String,
    val discoveredAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "weapon_loadouts")
data class WeaponLoadoutEntity(
    @PrimaryKey val weaponId: String,
    val owned: Boolean,
    val opticId: String,
    val muzzleId: String,
    val magId: String,
    val gripId: String,
    val finishId: String,
    val ammoInMag: Int,
    val reserveAmmo: Int,
)

@Dao
interface GameSaveDao {
    @Query("SELECT * FROM player_save WHERE id = 1")
    fun observePlayerSave(): Flow<PlayerSaveEntity?>

    @Query("SELECT * FROM player_save WHERE id = 1")
    suspend fun getPlayerSave(): PlayerSaveEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePlayer(entity: PlayerSaveEntity)

    @Query("SELECT modelName FROM owned_vehicles")
    suspend fun getOwnedVehicleModels(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOwnedVehicle(entity: OwnedVehicleEntity)

    @Query("SELECT segmentId FROM driven_segments")
    suspend fun getDrivenSegmentIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrivenSegment(entity: DrivenSegmentEntity)

    @Query("SELECT * FROM weapon_loadouts")
    suspend fun getWeaponLoadouts(): List<WeaponLoadoutEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveWeaponLoadout(entity: WeaponLoadoutEntity)
}

@Database(
    entities = [
        PlayerSaveEntity::class,
        OwnedVehicleEntity::class,
        DrivenSegmentEntity::class,
        WeaponLoadoutEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class GameDatabase : RoomDatabase() {
    abstract fun gameSaveDao(): GameSaveDao

    companion object {
        @Volatile
        private var INSTANCE: GameDatabase? = null

        fun getInstance(context: Context): GameDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "calgary_gta_save.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}

class GameRepository(private val dao: GameSaveDao) {
    suspend fun loadSave(): PlayerSaveEntity? = dao.getPlayerSave()
    suspend fun persistSave(entity: PlayerSaveEntity) = dao.savePlayer(entity)

    suspend fun loadOwnedVehicles(): Set<String> = dao.getOwnedVehicleModels().toSet()
    suspend fun addOwnedVehicle(modelName: String) = dao.insertOwnedVehicle(OwnedVehicleEntity(modelName))

    suspend fun loadDrivenSegments(): Set<String> = dao.getDrivenSegmentIds().toSet()
    suspend fun markSegmentDriven(segmentId: String) = dao.insertDrivenSegment(DrivenSegmentEntity(segmentId))

    suspend fun loadWeaponLoadouts(): List<WeaponLoadoutEntity> = dao.getWeaponLoadouts()
    suspend fun persistWeaponLoadout(entity: WeaponLoadoutEntity) = dao.saveWeaponLoadout(entity)
}
