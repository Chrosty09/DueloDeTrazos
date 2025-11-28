package com.example.duelodetrazos

import android.app.Application
import androidx.room.Room
import com.example.duelodetrazos.data.local.AppDatabase
import com.parse.Parse

class App : Application() {

    companion object {
        lateinit var database: AppDatabase
            private set
    }

    override fun onCreate() {
        super.onCreate()

        // ----------------------------
        // Parse Init
        // ----------------------------
        Parse.initialize(
            Parse.Configuration.Builder(this)
                .applicationId("9Yys94aTSniaUJ1HipMOMEke7KPOmHimhG4IL82t")
                .clientKey("YCBtk9kxWm9T1sMs95aWblVV1msbuLvpWeJx7ubA")
                .server("https://parseapi.back4app.com/")
                .build()
        )

        // ----------------------------
        // Room Init
        // ----------------------------
        database = Room.databaseBuilder(
            applicationContext,            // <–– esto elimina tus errores
            AppDatabase::class.java,       // <–– esto elimina el Class<T> error
            "duelo_db"
        ).build()
    }
}
