package com.northfield.depositlens.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface DepositLensDao {

    @Query("SELECT * FROM turnover_units WHERE isArchived = 0 ORDER BY updatedAtEpochMs DESC")
    fun observeActiveUnits(): Flow<List<TurnoverUnitEntity>>

    @Query("SELECT * FROM turnover_units ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllUnitsSnapshot(): List<TurnoverUnitEntity>

    @Query("SELECT * FROM room_comparisons WHERE unitId = :unitId ORDER BY sortOrder ASC")
    fun observeRoomsForUnit(unitId: String): Flow<List<RoomComparisonEntity>>

    @Query("SELECT * FROM room_comparisons ORDER BY sortOrder ASC")
    fun observeAllRooms(): Flow<List<RoomComparisonEntity>>

    @Query("SELECT * FROM room_comparisons WHERE unitId = :unitId ORDER BY sortOrder ASC")
    suspend fun getRoomsSnapshotForUnit(unitId: String): List<RoomComparisonEntity>

    @Query("SELECT * FROM room_comparisons")
    suspend fun getAllRoomsSnapshot(): List<RoomComparisonEntity>

    @Query("SELECT * FROM signatures WHERE unitId = :unitId LIMIT 1")
    fun observeSignatureForUnit(unitId: String): Flow<SignatureEntity?>

    @Query("SELECT * FROM signatures WHERE unitId = :unitId LIMIT 1")
    suspend fun getSignatureSnapshot(unitId: String): SignatureEntity?

    @Upsert
    suspend fun upsertUnit(unit: TurnoverUnitEntity)

    @Upsert
    suspend fun upsertRoom(room: RoomComparisonEntity)

    @Upsert
    suspend fun upsertRooms(rooms: List<RoomComparisonEntity>)

    @Upsert
    suspend fun upsertSignature(signature: SignatureEntity)

    @Query("DELETE FROM turnover_units WHERE id = :unitId")
    suspend fun deleteUnitById(unitId: String)

    @Query("DELETE FROM room_comparisons WHERE id = :roomId")
    suspend fun deleteRoomById(roomId: String)
}
