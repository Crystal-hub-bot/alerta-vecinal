package com.example.alertavecinal.di

import com.example.alertavecinal.data.remote.FirestoreIncidentDataSource
import com.example.alertavecinal.data.remote.StoragePhotoDataSource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import org.koin.dsl.module

val cloudModule = module {
    single { FirebaseAuth.getInstance() }
    single { FirebaseFirestore.getInstance() }
    single { FirebaseStorage.getInstance() }

    single { FirestoreIncidentDataSource(get()) }
    single { StoragePhotoDataSource(get()) }
}