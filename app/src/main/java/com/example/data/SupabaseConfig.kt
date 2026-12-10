package com.example.data

import com.example.BuildConfig

/** Public client configuration. Access is restricted by Supabase Auth and row-level security. */
object SupabaseConfig {
    val isConfigured: Boolean
        get() = BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_PUBLISHABLE_KEY.isNotBlank()

    val baseUrl: String
        get() = BuildConfig.SUPABASE_URL.trimEnd('/') + "/"

    val publishableKey: String
        get() = BuildConfig.SUPABASE_PUBLISHABLE_KEY
}
