package com.example.motormania.model

data class NoticiasResponse(
    val status: String,
    val totalResults: Int,
    val articles: List<Noticia>?
)