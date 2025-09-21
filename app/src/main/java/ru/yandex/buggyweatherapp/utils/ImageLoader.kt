package ru.yandex.buggyweatherapp.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.ImageView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

/**
 * Захардкоженные значения заменены на константы
 */

private const val CONNECT_TIMEOUT = 5000
private const val READ_TIMEOUT = 5000

object ImageLoader {
    
    private lateinit var appContext: Context
    
    
    private val imageCache = ConcurrentHashMap<String, Bitmap>()
    
    
    private val viewReferences = HashMap<String, ImageView>()
    
    fun initialize(context: Context) {
        appContext = context.applicationContext
    }
    
    
    suspend fun loadImage(url: String): Bitmap? {
        return if (imageCache.containsKey(url)) {
            imageCache[url]
        } else {
            try {
                
                val bitmap = withContext(Dispatchers.IO) {
                    val connection = URL(url).openConnection()
                    connection.connectTimeout = CONNECT_TIMEOUT
                    connection.readTimeout = READ_TIMEOUT
                    connection.connect()
                    
                    val inputStream = connection.getInputStream()
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    inputStream.close()
                    
                    
                    imageCache[url] = bitmap
                    bitmap
                }
                bitmap
            } catch (e: Exception) {
                
                null
            }
        }
    }
    
    
    fun loadImageSync(url: String): Bitmap? {
        return if (imageCache.containsKey(url)) {
            imageCache[url]
        } else {
            try {
                val connection = URL(url).openConnection()
                connection.connectTimeout = CONNECT_TIMEOUT
                connection.readTimeout = READ_TIMEOUT
                connection.connect()
                
                val inputStream = connection.getInputStream()
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream.close()
                
                imageCache[url] = bitmap
                bitmap
            } catch (e: Exception) {
                null
            }
        }
    }
    
    
    fun loadInto(url: String, imageView: ImageView) {
        viewReferences[url] = imageView
        
        if (imageCache.containsKey(url)) {
            imageView.setImageBitmap(imageCache[url])
        } else {
            
            Thread {
                val bitmap = loadImageSync(url)
                
                
                imageView.post {
                    imageView.setImageBitmap(bitmap)
                }
            }.start()
        }
    }
    
    
}