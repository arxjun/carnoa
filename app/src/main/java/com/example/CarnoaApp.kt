package com.example

import android.app.Application
import com.example.data.local.CarnoaDatabase
import com.example.data.local.SessionManager
import com.example.data.repository.CarnoaRepository

class CarnoaApp : Application() {
    val database: CarnoaDatabase by lazy { CarnoaDatabase.getInstance(this) }
    val sessionManager: SessionManager by lazy { SessionManager(this) }
    val repository: CarnoaRepository by lazy { CarnoaRepository(database, sessionManager) }
}
