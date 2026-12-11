package com.codeclub.loop

import android.content.Context
import com.codeclub.loop.data.ApiClient
import com.codeclub.loop.extras.UserPreferences

/**
 * Ruční „dependency injection“: jedno místo, kde vznikají sdílené objekty.
 * Každý ViewModel si odsud vezme, co potřebuje, např. `AppContainer.apiClient`.
 *
 * `by lazy` = objekt se vytvoří až při prvním použití a pak se už jen znovu používá.
 */
object AppContainer {

    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    val apiClient: ApiClient by lazy { ApiClient() }

    /** BONUS: uložení přezdívky (viz extras/UserPreferences.kt). */
    val userPreferences: UserPreferences by lazy { UserPreferences(appContext) }
}
