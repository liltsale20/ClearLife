package com.example.clearlife.data.supabase

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.storage.Storage

object SupabaseClientProvider {

    val client = createSupabaseClient(
        supabaseUrl = "https://bzfpigkiyqdomncujlel.supabase.co",
        supabaseKey = "sb_publishable_E5C3ZYFEOjsZeqx3gUl5Gw_W7B6Hz_F"
    ) {
        install(Storage)
    }
}