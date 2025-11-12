package com.example.aplicacionclimamovil

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest

object Supabase {
    val client: SupabaseClient = createSupabaseClient(
        supabaseUrl = "https://arszexlkekmjypndxqte.supabase.co", // https://xxxxx.supabase.co
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImFyc3pleGxrZWttanlwbmR4cXRlIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjI3MDgxMzIsImV4cCI6MjA3ODI4NDEzMn0.4OQkcH7LQih8wScoUsayPSEfj6T3aTd1JvhjxpIz_Og" // tu clave pública anon
    ) {
        install(Auth)
        install(Postgrest)
    }
}