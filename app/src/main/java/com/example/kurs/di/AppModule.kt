package com.example.kurs.di

import com.example.kurs.data.datastore.SettingsDataStore
import com.example.kurs.data.db.DoseLogDao
import com.example.kurs.data.db.MedicationDao
import com.example.kurs.data.repository.MedicationRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideMedicationRepository(
        medicationDao: MedicationDao,
        doseLogDao: DoseLogDao
    ): MedicationRepository = MedicationRepository(medicationDao, doseLogDao)
}
