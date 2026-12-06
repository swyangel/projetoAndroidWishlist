
package com.example.listadedesejosapp

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class CotacaoResponse(
    @SerializedName("USDBRL") val usdBrl: MoedaInfo?
)

data class MoedaInfo(
    @SerializedName("bid") val bid: String
)

interface CotacaoApi {
    @GET("json/last/USD-BRL")
    suspend fun buscarDolar(): CotacaoResponse
}

object RetrofitClient {
    val api: CotacaoApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://economia.awesomeapi.com.br/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CotacaoApi::class.java)
    }
}