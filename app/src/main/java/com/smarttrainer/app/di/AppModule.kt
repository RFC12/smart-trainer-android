package com.smarttrainer.app.di

import android.content.Context
import androidx.room.Room
import com.smarttrainer.app.data.db.AppDatabase
import com.smarttrainer.app.data.db.TrainingDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun db(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "smart_trainer.db").build()

    @Provides
    fun dao(db: AppDatabase): TrainingDao = db.dao()
}
