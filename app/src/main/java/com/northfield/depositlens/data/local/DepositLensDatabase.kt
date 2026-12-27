package com.northfield.depositlens.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TurnoverUnitEntity::class,
        RoomComparisonEntity::class,
        SignatureEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class DepositLensDatabase : RoomDatabase() {
    abstract fun depositLensDao(): DepositLensDao

    companion object {
        @Volatile
        private var instance: DepositLensDatabase? = null

        fun getInstance(context: Context): DepositLensDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    DepositLensDatabase::class.java,
                    "deposit_lens.db",
                ).build().also { instance = it }
            }
        }
    }
}
