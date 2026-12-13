package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class TripoUploadResponse(
  val code: Int = 0,
  val data: TripoUploadData? = null,
  val message: String? = null,
)

@JsonClass(generateAdapter = true)
data class TripoUploadData(
  @Json(name = "image_token") val imageToken: String? = null,
)

@JsonClass(generateAdapter = true)
data class TripoFileSpec(
  val type: String = "png",
  @Json(name = "file_token") val fileToken: String? = null,
)

@JsonClass(generateAdapter = true)
data class TripoCreateTaskRequest(
  val type: String,
  val prompt: String? = null,
  @Json(name = "negative_prompt") val negativePrompt: String? = null,
  @Json(name = "model_version") val modelVersion: String? = "v2.5-20250123",
  val file: TripoFileSpec? = null,
  val files: List<TripoFileSpec>? = null,
  val texture: Boolean? = true,
  val pbr: Boolean? = true,
  @Json(name = "face_limit") val faceLimit: Int? = null,
  val style: String? = null,
  @Json(name = "auto_size") val autoSize: Boolean? = true,
)

@JsonClass(generateAdapter = true)
data class TripoTaskCreateResponse(
  val code: Int = 0,
  val data: TripoTaskIdData? = null,
  val message: String? = null,
)

@JsonClass(generateAdapter = true)
data class TripoTaskIdData(
  @Json(name = "task_id") val taskId: String = "",
)

@JsonClass(generateAdapter = true)
data class TripoTaskStatusResponse(
  val code: Int = 0,
  val data: TripoTaskData? = null,
  val message: String? = null,
)

@JsonClass(generateAdapter = true)
data class TripoTaskData(
  @Json(name = "task_id") val taskId: String = "",
  val type: String = "",
  val status: String = "",
  val progress: Int = 0,
  val output: TripoTaskOutput? = null,
)

@JsonClass(generateAdapter = true)
data class TripoTaskOutput(
  val model: String? = null,
  @Json(name = "pbr_model") val pbrModel: String? = null,
  @Json(name = "base_model") val baseModel: String? = null,
  @Json(name = "rendered_image") val renderedImage: String? = null,
)

interface TripoApi {
  @Multipart
  @POST("upload")
  suspend fun uploadImage(
    @Header("Authorization") authorization: String,
    @Part file: MultipartBody.Part,
  ): TripoUploadResponse

  @POST("task")
  suspend fun createTask(
    @Header("Authorization") authorization: String,
    @Body request: TripoCreateTaskRequest,
  ): TripoTaskCreateResponse

  @GET("task/{taskId}")
  suspend fun getTask(
    @Header("Authorization") authorization: String,
    @Path("taskId") taskId: String,
  ): TripoTaskStatusResponse
}

object TripoApiClient {
  private const val BASE_URL = "https://api.tripo3d.ai/v2/openapi/"

  val okHttp: OkHttpClient by lazy {
    val logging = HttpLoggingInterceptor().apply {
      level = HttpLoggingInterceptor.Level.BASIC
    }
    OkHttpClient.Builder()
      .connectTimeout(30, TimeUnit.SECONDS)
      .readTimeout(60, TimeUnit.SECONDS)
      .writeTimeout(60, TimeUnit.SECONDS)
      .addInterceptor(logging)
      .build()
  }

  val api: TripoApi by lazy {
    Retrofit.Builder()
      .baseUrl(BASE_URL)
      .client(okHttp)
      .addConverterFactory(MoshiConverterFactory.create())
      .build()
      .create(TripoApi::class.java)
  }

  fun downloadBytes(url: String): ByteArray {
    val req = Request.Builder().url(url).build()
    okHttp.newCall(req).execute().use { resp ->
      if (!resp.isSuccessful) {
        error("HTTP ${resp.code} while downloading model")
      }
      return resp.body?.bytes() ?: error("Empty model response")
    }
  }
}
