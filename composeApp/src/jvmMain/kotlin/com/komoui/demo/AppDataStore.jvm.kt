package com.komoui.demo

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import java.io.File

fun createDataStore(): DataStore<Preferences> = createDataStore(
    producePath = {
        File(System.getProperty("user.home"), ".komoui-demo/$DATA_STORE_FILE_NAME")
            .also { it.parentFile.mkdirs() }
            .absolutePath
    }
)
