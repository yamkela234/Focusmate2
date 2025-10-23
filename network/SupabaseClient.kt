package com.focusmate.network

import io.supabase.postgrest.Postgrest
import io.supabase.supabase
import kotlinx.coroutines.runBlocking

object SupabaseClient {
    private const val SUPABASE_URL = "https://wyrjgstmzhjezpgqzmwa.supabase.co"
    private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Ind5cmpnc3RtemhqZXpwZ3F6bXdhIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTk5NjI1MDEsImV4cCI6MjA3NTUzODUwMX0.qeAK1beQ153t9telqcGWybiiKCd-OQwqBVhYRZtp_nA"

    val client = supabase {
        url = SUPABASE_URL
        key = SUPABASE_KEY
    }

    // Example query
    fun getAllSessions() = runBlocking {
        val response = client.postgrest["sessions"].select()
        println(response.body)
    }
}
