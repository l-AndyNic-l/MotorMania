package com.example.motormania.data.remote

import com.example.motormania.model.NoticiasResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApiService {

    @GET("v2/everything")
    suspend fun getNoticias(
        @Query("q") query: String = "repuestos autos",
        @Query("language") language: String = "es",
        @Query("sortBy") sortBy: String = "publishedAt",
        @Query("apiKey") apiKey: String = "05dedb8e92644234beab108f6885099a"
    ): NoticiasResponse
}