package com.fitness.personal.core.network

import com.fitness.personal.BuildConfig
import com.fitness.personal.core.model.ApiResponse
import com.fitness.personal.core.session.SessionStore
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

fun createApi(store: SessionStore): FitnessApi {
    val authInterceptor = Interceptor { chain ->
        val builder = chain.request().newBuilder()
        store.token()?.let { builder.header("Authorization", "Bearer $it") }
        chain.proceed(builder.build())
    }
    val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
    val client = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(logging)
        .build()
    return Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(FitnessApi::class.java)
}

fun <T> ApiResponse<T>.requireData(): T {
    if (code != 0 || data == null) error(message ?: "请求失败")
    return data
}

fun ApiResponse<*>.requireSuccess() {
    if (code != 0) error(message ?: "请求失败")
}

/** 是否为 HTTP 401（登录失效） */
fun Throwable.isUnauthorized(): Boolean = this is retrofit2.HttpException && code() == 401

fun Throwable.userMessage(): String = when {
    isUnauthorized() -> "用户名或密码错误，或登录已失效"
    message?.contains("Unable to resolve host") == true || message?.contains("Failed to connect") == true -> "无法连接服务器，请检查地址和网络"
    else -> message ?: "请求失败，请稍后重试"
}
