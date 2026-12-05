package moe.matsuri.nb4a.proxy

import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.ktx.readableMessage

object Type {
    const val Text = 0
    const val TextToInt = 1
    const val Int = 2
    const val Bool = 3
    const val TextToDouble = 4
}

class PreferenceBinding(
    val type: Int = Type.Text,
    var fieldName: String,
    var bean: Any? = null,
) {

    var cacheName = fieldName
    var disable = false

    fun readStringFromCache(): String = DataStore.profileCacheStore.getString(cacheName) ?: ""

    fun readBoolFromCache(): Boolean = DataStore.profileCacheStore.getBoolean(cacheName, false)

    fun readIntFromCache(): Int = DataStore.profileCacheStore.getInt(cacheName, 0)

    fun readStringToIntFromCache(): Int = DataStore.profileCacheStore.getString(cacheName)?.toIntOrNull() ?: 0

    fun readStringToDoubleFromCache(): Double = DataStore.profileCacheStore.getString(cacheName)?.trim()?.replace(',', '.')?.toDoubleOrNull() ?: 0.0

    fun fromCache() {
        if (disable) return
        val f = try {
            bean!!.javaClass.getField(fieldName)
        } catch (e: Exception) {
            Logs.d("binding no field: ${e.readableMessage}")
            return
        }
        when (type) {
            Type.Text -> f.set(bean, readStringFromCache())
            Type.TextToInt -> f.set(bean, readStringToIntFromCache())
            Type.Int -> f.set(bean, readIntFromCache())
            Type.Bool -> f.set(bean, readBoolFromCache())
            Type.TextToDouble -> f.set(bean, readStringToDoubleFromCache())
        }
    }

    fun writeToCache() {
        if (disable) return
        val f = try {
            bean!!.javaClass.getField(fieldName) ?: return
        } catch (e: Exception) {
            Logs.d("binding no field: ${e.readableMessage}")
            return
        }
        val value = f.get(bean)
        when (type) {
            Type.Text -> {
                if (value is String) {
                    DataStore.profileCacheStore.putString(cacheName, value)
                }
            }

            Type.TextToInt -> {
                if (value is Int) {
                    DataStore.profileCacheStore.putString(cacheName, value.toString())
                }
            }

            Type.Int -> {
                if (value is Int) {
                    DataStore.profileCacheStore.putInt(cacheName, value)
                }
            }

            Type.Bool -> {
                if (value is Boolean) {
                    DataStore.profileCacheStore.putBoolean(cacheName, value)
                }
            }

            Type.TextToDouble -> {
                if (value is Double) {
                    DataStore.profileCacheStore.putString(cacheName, value.toString())
                }
            }
        }
    }
}
