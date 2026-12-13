package com.example.network

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Url

@JsonClass(generateAdapter = true)
data class SheetTaskDto(
  @Json(name = "id") val id: String,
  @Json(name = "title") val title: String,
  @Json(name = "notes") val notes: String = "",
  @Json(name = "triggerAtMillis") val triggerAtMillis: Long,
  @Json(name = "isCompleted") val isCompleted: Boolean = false,
  @Json(name = "updatedAtMillis") val updatedAtMillis: Long = System.currentTimeMillis(),
  @Json(name = "category") val category: String = "",
  @Json(name = "isSkipped") val isSkipped: Boolean = false,
  @Json(name = "isDailyRepeat") val isDailyRepeat: Boolean = false,
)

@JsonClass(generateAdapter = true)
data class SheetPostRequest(
  @Json(name = "action") val action: String, // "upsert" or "delete"
  @Json(name = "task") val task: SheetTaskDto,
)

@JsonClass(generateAdapter = true)
data class SheetPostResponse(
  @Json(name = "status") val status: String = "",
  @Json(name = "message") val message: String = "",
)

@JsonClass(generateAdapter = true)
data class SheetGetResponse(
  @Json(name = "status") val status: String = "",
  @Json(name = "tasks") val tasks: List<SheetTaskDto> = emptyList(),
  @Json(name = "message") val message: String? = null,
)

interface GoogleSheetService {
  @GET
  suspend fun doGet(
    @Url webAppUrl: String,
    @Query("action") action: String = "getTasks",
  ): Response<SheetGetResponse>

  @POST
  suspend fun doPost(
    @Url webAppUrl: String,
    @Body payload: SheetPostRequest,
  ): Response<SheetPostResponse>
}

class GoogleSheetApi {

  private val moshi: Moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

  private val loggingInterceptor =
    HttpLoggingInterceptor { message -> Log.d(TAG, message) }
      .apply {
        level =
          if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
          else HttpLoggingInterceptor.Level.NONE
      }

  private val okHttpClient: OkHttpClient =
    OkHttpClient.Builder()
      .followRedirects(true)
      .followSslRedirects(true)
      .connectTimeout(30, TimeUnit.SECONDS)
      .readTimeout(30, TimeUnit.SECONDS)
      .writeTimeout(30, TimeUnit.SECONDS)
      .addInterceptor(loggingInterceptor)
      .build()

  private val service: GoogleSheetService =
    Retrofit.Builder()
      // Placeholder base URL required by Retrofit; full dynamic Web App URL is passed via @Url.
      .baseUrl("https://script.google.com/")
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(GoogleSheetService::class.java)

  fun isValidWebAppUrl(url: String): Boolean {
    val trimmed = url.trim()
    return trimmed.startsWith("https://") && trimmed.contains("script.google.com")
  }

  suspend fun fetchTasks(webAppUrl: String): Result<List<SheetTaskDto>> {
    val url = webAppUrl.trim()
    if (!url.startsWith("https://")) {
      return Result.failure(IllegalArgumentException("Web App URL must start with https://"))
    }
    return runCatching {
      val response = service.doGet(webAppUrl = url)
      if (!response.isSuccessful) {
        error("GET failed with HTTP ${response.code()}: ${response.message()}")
      }
      val body = response.body() ?: error("Empty response body from Google Sheet Web App")
      if (body.status.equals("error", ignoreCase = true)) {
        error(body.message ?: "Apps Script returned an error on doGet")
      }
      body.tasks
    }
  }

  suspend fun uploadTask(webAppUrl: String, task: SheetTaskDto): Result<SheetPostResponse> {
    return executePost(webAppUrl, SheetPostRequest(action = "upsert", task = task))
  }

  suspend fun deleteTask(webAppUrl: String, task: SheetTaskDto): Result<SheetPostResponse> {
    return executePost(webAppUrl, SheetPostRequest(action = "delete", task = task))
  }

  private suspend fun executePost(
    webAppUrl: String,
    request: SheetPostRequest,
  ): Result<SheetPostResponse> {
    val url = webAppUrl.trim()
    if (!url.startsWith("https://")) {
      return Result.failure(IllegalArgumentException("Web App URL must start with https://"))
    }
    return runCatching {
      val response = service.doPost(webAppUrl = url, payload = request)
      if (!response.isSuccessful) {
        error("POST failed with HTTP ${response.code()}: ${response.message()}")
      }
      val body = response.body() ?: SheetPostResponse(status = "success", message = "Uploaded")
      if (body.status.equals("error", ignoreCase = true)) {
        error(body.message.ifBlank { "Apps Script returned an error on doPost" })
      }
      body
    }
  }

  companion object {
    private const val TAG = "GoogleSheetApi"

    val APPS_SCRIPT_TEMPLATE =
      """
      const SHEET_NAME = "Tasks";

      function getOrCreateSheet() {
        const ss = SpreadsheetApp.getActiveSpreadsheet();
        let sheet = ss.getSheetByName(SHEET_NAME);
        if (!sheet) {
          sheet = ss.insertSheet(SHEET_NAME);
          sheet.appendRow(["id", "title", "notes", "triggerAtMillis", "isCompleted", "updatedAtMillis", "category", "isSkipped", "isDailyRepeat"]);
        }
        return sheet;
      }

      function doGet(e) {
        const sheet = getOrCreateSheet();
        const rows = sheet.getDataRange().getValues();
        const tasks = [];
        for (let i = 1; i < rows.length; i++) {
          const row = rows[i];
          if (!row[0]) continue;
          tasks.push({
            id: String(row[0]),
            title: String(row[1]),
            notes: String(row[2] || ""),
            triggerAtMillis: Number(row[3]),
            isCompleted: row[4] === true || row[4] === "true",
            updatedAtMillis: Number(row[5] || 0),
            category: String(row[6] || ""),
            isSkipped: row[7] === true || row[7] === "true",
            isDailyRepeat: row[8] === true || row[8] === "true"
          });
        }
        return ContentService
          .createTextOutput(JSON.stringify({ status: "success", tasks: tasks }))
          .setMimeType(ContentService.MimeType.JSON);
      }

      function doPost(e) {
        const payload = JSON.parse(e.postData.contents);
        const sheet = getOrCreateSheet();
        const rows = sheet.getDataRange().getValues();
        const task = payload.task;
        let rowIndex = -1;
        for (let i = 1; i < rows.length; i++) {
          if (String(rows[i][0]) === String(task.id)) {
            rowIndex = i + 1;
            break;
          }
        }
        if (payload.action === "delete") {
          if (rowIndex > 0) sheet.deleteRow(rowIndex);
        } else {
          const values = [task.id, task.title, task.notes || "", task.triggerAtMillis, task.isCompleted, task.updatedAtMillis, task.category || "GENERAL", Boolean(task.isSkipped), Boolean(task.isDailyRepeat)];
          if (rowIndex > 0) {
            sheet.getRange(rowIndex, 1, 1, values.length).setValues([values]);
          } else {
            sheet.appendRow(values);
          }
        }
        return ContentService
          .createTextOutput(JSON.stringify({ status: "success", message: "Synced" }))
          .setMimeType(ContentService.MimeType.JSON);
      }
      """.trimIndent()
  }
}
