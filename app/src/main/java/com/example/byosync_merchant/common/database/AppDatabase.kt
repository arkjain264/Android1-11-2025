package com.example.byosync_merchant.common.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.byosync_merchant.common.database.entities.CachedDevice
import com.example.byosync_merchant.common.database.entities.CachedMerchantProfile
import com.example.byosync_merchant.common.database.entities.CachedUserProfile
import com.example.byosync_merchant.common.database.entities.ProfileTypeConverters
import dagger.Provides

@Database(
    entities = [
        CachedMerchantProfile::class,
        CachedUserProfile::class,
        CachedDevice::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(ProfileTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun merchantProfileDao(): MerchantProfileDao
    abstract fun userProfileDao(): UserProfileDao

    abstract fun linkedDevicesDao(): LinkedDevicesDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "byosync_app_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

/**
 * Hilt Module for Database Injection
 */
@dagger.Module
@dagger.hilt.InstallIn(dagger.hilt.components.SingletonComponent::class)
object DatabaseModule {

    @dagger.Provides
    @javax.inject.Singleton
    fun provideDatabase(@dagger.hilt.android.qualifiers.ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getInstance(context)
    }

    @dagger.Provides
    fun provideMerchantProfileDao(database: AppDatabase): MerchantProfileDao {
        return database.merchantProfileDao()
    }

    @dagger.Provides
    fun provideUserProfileDao(database: AppDatabase): UserProfileDao {
        return database.userProfileDao()
    }

    @Provides
    fun provideLinkedDevicesDao(database: AppDatabase): LinkedDevicesDao {
        return database.linkedDevicesDao()
    }
}