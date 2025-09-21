package ru.yandex.buggyweatherapp

import android.app.Application
import android.content.Context
import ru.yandex.buggyweatherapp.utils.ImageLoader
import ru.yandex.buggyweatherapp.utils.LocationTracker

/**
* Удалена ссылка на контекст
* */

class WeatherApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()

        ImageLoader.initialize(this)
        LocationTracker.getInstance(this)
    }
}