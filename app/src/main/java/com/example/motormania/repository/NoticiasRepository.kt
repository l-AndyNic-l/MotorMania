package com.example.motormania.repository

import com.example.motormania.data.remote.NewsRetrofitInstance
import com.example.motormania.model.Noticia
import com.example.motormania.model.NoticiasResponse

class NoticiasRepository {

    suspend fun getNoticias(): List<Noticia> {
        val noticias: NoticiasResponse = NewsRetrofitInstance.api.getNoticias()

        if (noticias.articles != null ) {
            return noticias.articles

        } else {
            return emptyList()
        }
    }

}