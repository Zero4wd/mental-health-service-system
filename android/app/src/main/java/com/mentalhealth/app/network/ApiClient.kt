package com.mentalhealth.app.network

import android.util.Log
import com.google.gson.Gson
import com.mentalhealth.app.BuildConfig
import com.mentalhealth.app.data.local.TokenStore
import com.mentalhealth.app.model.ApiResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import javax.net.ssl.HttpsURLConnection
import java.util.concurrent.TimeUnit

sealed class ApiResult<out T> {
    abstract val isSuccess: Boolean
    abstract val isFailure: Boolean
    abstract val data: T?
    abstract val message: String?
    abstract val unauthorized: Boolean

    data class Success<T>(override val data: T) : ApiResult<T>() {
        override val isSuccess = true
        override val isFailure = false
        override val message: String? = null
        override val unauthorized = false
    }

    data class Failure(
        override val message: String,
        override val unauthorized: Boolean = false
    ) : ApiResult<Nothing>() {
        override val isSuccess = false
        override val isFailure = true
        override val data: Nothing? = null
    }
}

object ApiClient {
    private const val TAG = "ApiClient"

    /** IP 字面量主机名（debug 下放宽主机名校验时用于判定） */
    private val IP_HOST_REGEX = Regex("^\\d{1,3}(\\.\\d{1,3}){3}$")

    /**
     * BASE_URL 由 Gradle buildConfigField 在编译期注入，区分 debug / release：
     * - debug：连开发机后端（模拟器 10.0.2.2:8080 / 真机 adb reverse 后 localhost:8080）
     * - release：连真实服务器 HTTPS 域名
     * 不再硬编码常量，详见 app/build.gradle.kts 的 buildTypes。
     */
    val BASE_URL: String = BuildConfig.BASE_URL

    // 注意：以下组件全部改为惰性初始化（by lazy）。
    // 原因：若放在 object 的 <clinit> 里，一旦构造失败，异常会以
    // ExceptionInInitializerError / NoClassDefFoundError 形式在「调用 ApiClient 的那一行」抛出，
    // 早于 safeCall 的 try 块，导致真实原因被吞掉、排查极其困难。
    // 惰性化后构造发生在 safeCall 内部，配合下方 Throwable 兜底即可拿到完整堆栈。
    private val gson: Gson by lazy { Gson() }

    private val loggingInterceptor: HttpLoggingInterceptor by lazy {
        HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
    }

    private val authInterceptor: Interceptor by lazy {
        Interceptor { chain ->
            val original = chain.request()
            val token = TokenStore.token
            val request = if (!token.isNullOrEmpty()) {
                original.newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            } else {
                original
            }
            chain.proceed(request)
        }
    }

    private val client: OkHttpClient by lazy {
        try {
            OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(authInterceptor)
                // 仅 debug 构建打印请求/响应体：BODY 级别日志会把登录密码与令牌写进 logcat
                .apply { if (BuildConfig.DEBUG) addInterceptor(loggingInterceptor) }
                .apply {
                    // 【仅 debug 联调】当 BASE_URL 的主机是 IP 字面量时放宽主机名校验。
                    // 背景：Let's Encrypt 不签发 IP 证书，证书 SAN 里只有域名；
                    // 而走 IP 直连可避免客户端发出域名 SNI，从而绕开云厂商「未备案域名」拦截。
                    // 安全边界：证书链本身仍由系统 CA 严格校验（只放开「主机名必须等于 SAN」这一项），
                    // 且仅对 IP 字面量生效，域名主机一律走标准校验。release 构建不启用。
                    if (BuildConfig.DEBUG) {
                        hostnameVerifier { host, session ->
                            if (IP_HOST_REGEX.matches(host)) {
                                true
                            } else {
                                HttpsURLConnection.getDefaultHostnameVerifier().verify(host, session)
                            }
                        }
                    }
                }
                .build()
        } catch (t: Throwable) {
            Log.e(TAG, "OkHttpClient 初始化失败", t)
            throw t
        }
    }

    val service: ApiService by lazy {
        try {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()
                .create(ApiService::class.java)
        } catch (t: Throwable) {
            Log.e(TAG, "Retrofit 初始化失败, BASE_URL=$BASE_URL", t)
            throw t
        }
    }

    suspend fun <T> safeCall(call: suspend () -> ApiResponse<T>): ApiResult<T> {
        return try {
            withContext(Dispatchers.IO) {
                val resp = call()
                if (resp.isSuccess) {
                    ApiResult.Success(resp.data as T)
                } else {
                    // 带着令牌仍被判 401 → 令牌已过期或失效：清除本地登录态并通知页面回登录页。
                    // 未带令牌的请求（登录页等）不触发，避免在登录页形成跳转循环。
                    if (resp.isUnauthorized && !TokenStore.token.isNullOrEmpty()) {
                        TokenStore.clear()
                        AuthEvents.notifyExpired()
                    }
                    ApiResult.Failure(resp.message.ifBlank { "操作失败" }, unauthorized = resp.isUnauthorized)
                }
            }
        } catch (e: CancellationException) {
            // 页面关闭/ViewModel 销毁导致协程被取消，属于正常流程：原样抛出，不记错误、不提示用户
            throw e
        } catch (e: IOException) {
            Log.e(TAG, "网络请求失败: ${e.javaClass.simpleName}: ${e.message}", e)
            ApiResult.Failure("网络连接失败，请检查网络或后端服务")
        } catch (e: Throwable) {
            // 注意：类初始化失败会以 ExceptionInInitializerError / NoClassDefFoundError
            // 形式抛出（属于 Error，不被上面的 Exception 分支捕获），必须单独兜底并打印完整堆栈。
            Log.e(TAG, "请求异常: ${e.javaClass.name}: ${e.message}", e)
            // 提示语不暴露异常类名/堆栈等技术信息（联调包也一样），完整原因只写日志
            val friendly = when (e) {
                is com.google.gson.JsonSyntaxException, is IllegalStateException ->
                    "数据格式异常，请稍后重试"
                is retrofit2.HttpException -> "服务异常（${e.code()}），请稍后重试"
                else -> "服务异常，请稍后重试"
            }
            ApiResult.Failure(friendly)
        }
    }
}
