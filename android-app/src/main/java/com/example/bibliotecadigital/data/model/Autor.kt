package com.example.bibliotecadigital.data.model

import com.google.gson.annotations.SerializedName

data class Autor(
    @SerializedName("_id")       val id: String?            = null,
    @SerializedName("nome")      val nome: String           = "",
    @SerializedName("email")     val email: String          = "",
    @SerializedName("nacionalidade") val nacionalidade: String? = null,
    @SerializedName("dataNascimento") val dataNascimento: String? = null,
    @SerializedName("biografia") val biografia: String?     = null,
    @SerializedName("criadoEm") val criadoEm: String?       = null,
    @SerializedName("atualizadoEm") val atualizadoEm: String? = null
)
