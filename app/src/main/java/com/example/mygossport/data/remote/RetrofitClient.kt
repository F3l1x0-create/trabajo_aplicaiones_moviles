
package com.example.mygossport.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL =
        "https://x8ki-letl-twmt.n7.xano.io/api:YIXp_YMr/"

    val api: MygosApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MygosApi::class.java)
    }
}
