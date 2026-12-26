package com.kingfebri.febritok.minivids

import android.app.Application
import com.kingfebri.febritok.minivids.data.cache.MediaCacheManager

class MiniVidsApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Warm up single SimpleCache instance safely on internal storage
        MediaCacheManager.getCache(this)
    }
}
