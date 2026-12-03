package com.komoui.demo

import androidx.datastore.core.DataStore
import androidx.datastore.core.okio.WebLocalStorage
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesSerializer

// localStorage keeps the theme across reloads; createWithPath on web uses sessionStorage, which a closed tab loses.
fun createDataStore(): DataStore<Preferences> = PreferenceDataStoreFactory.create(
    storage = WebLocalStorage(PreferencesSerializer, DATA_STORE_FILE_NAME)
)
