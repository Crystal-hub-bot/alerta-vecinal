package com.example.alertavecinal

import android.app.Application
import com.example.alertavecinal.di.cloudModule
import com.example.alertavecinal.di.databaseModule
import com.example.alertavecinal.di.locationModule
import com.example.alertavecinal.di.presentationModule
import com.example.alertavecinal.di.repositoryModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class AlertaVecinalApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@AlertaVecinalApp)
            modules(
                cloudModule,
                databaseModule,
                locationModule,
                repositoryModule,
                presentationModule
            )
        }
    }
}