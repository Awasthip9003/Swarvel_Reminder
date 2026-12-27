package com.example.network

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.FromJson
import com.squareup.moshi.Json
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonClass
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.Moshi
import com.squareup.moshi.ToJson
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
  @Json(name = "token") val token: String = "",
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

internal class LenientSheetTaskDtoAdapter : JsonAdapter<SheetTaskDto>() {
  @FromJson
  override fun fromJson(reader: JsonReader): SheetTaskDto? {
    if (reader.peek() == JsonReader.Token.NULL) {
      reader.nextNull<Unit>()
      return null
    }
    var id = ""
    var title = ""
    var notes = ""
    var triggerAtMillis = 0L
    var isCompleted = false
    var updatedAtMillis = 0L
    var category = ""
    var isSkipped = false
    var isDailyRepeat = false

    reader.beginObject()
    while (reader.hasNext()) {
      when (reader.nextName()) {
        "id" -> id = readLenientString(reader)
        "title" -> title = readLenientString(reader)
        "notes" -> notes = readLenientString(reader)
        "triggerAtMillis" -> triggerAtMillis = readLenientLong(reader, defaultValue = 0L)
        "isCompleted" -> isCompleted = readLenientBoolean(reader)
        "updatedAtMillis" -> updatedAtMillis = readLenientLong(reader, defaultValue = 0L)
        "category" -> category = readLenientString(reader)
        "isSkipped" -> isSkipped = readLenientBoolean(reader)
        "isDailyRepeat" -> isDailyRepeat = readLenientBoolean(reader)
        else -> reader.skipValue()
      }
    }
    reader.endObject()

    return SheetTaskDto(
      id = id,
      title = title,
      notes = notes,
      triggerAtMillis = triggerAtMillis,
      isCompleted = isCompleted,
      updatedAtMillis = updatedAtMillis,
      category = category,
      isSkipped = isSkipped,
      isDailyRepeat = isDailyRepeat,
    )
  }

  @ToJson
  override fun toJson(writer: JsonWriter, value: SheetTaskDto?) {
    if (value == null) {
      writer.nullValue()
      return
    }
    writer.beginObject()
    writer.name("id").value(value.id)
    writer.name("title").value(value.title)
    writer.name("notes").value(value.notes)
    writer.name("triggerAtMillis").value(value.triggerAtMillis)
    writer.name("isCompleted").value(value.isCompleted)
    writer.name("updatedAtMillis").value(value.updatedAtMillis)
    writer.name("category").value(value.category)
    writer.name("isSkipped").value(value.isSkipped)
    writer.name("isDailyRepeat").value(value.isDailyRepeat)
    writer.endObject()
  }

  private fun readLenientString(reader: JsonReader): String {
    return when (reader.peek()) {
      JsonReader.Token.STRING -> reader.nextString()
      JsonReader.Token.NUMBER -> reader.nextString()
      JsonReader.Token.BOOLEAN -> reader.nextBoolean().toString()
      JsonReader.Token.NULL -> {
        reader.nextNull<Unit>()
        ""
      }
      else -> {
        reader.skipValue()
        ""
      }
    }
  }

  private fun readLenientLong(reader: JsonReader, defaultValue: Long): Long {
    return when (reader.peek()) {
      JsonReader.Token.NUMBER -> runCatching { reader.nextDouble().toLong() }.getOrDefault(defaultValue)
      JsonReader.Token.STRING ->
        reader.nextString().trim().toDoubleOrNull()?.takeIf { it.isFinite() }?.toLong() ?: defaultValue
      JsonReader.Token.NULL -> {
        reader.nextNull<Unit>()
        defaultValue
      }
      else -> {
        reader.skipValue()
        defaultValue
      }
    }
  }

  private fun readLenientBoolean(reader: JsonReader): Boolean {
    return when (reader.peek()) {
      JsonReader.Token.BOOLEAN -> reader.nextBoolean()
      JsonReader.Token.STRING -> reader.nextString().trim().equals("true", ignoreCase = true)
      JsonReader.Token.NUMBER -> runCatching { reader.nextInt() != 0 }.getOrDefault(false)
      JsonReader.Token.NULL -> {
        reader.nextNull<Unit>()
        false
      }
      else -> {
        reader.skipValue()
        false
      }
    }
  }
}

interface GoogleSheetService {
  @GET
  suspend fun doGet(
    @Url webAppUrl: String,
    @Query("action") action: String = "getTasks",
    @Query("token") token: String = "",
  ): Response<SheetGetResponse>

  @POST
  suspend fun doPost(
    @Url webAppUrl: String,
    @Body payload: SheetPostRequest,
  ): Response<SheetPostResponse>
}

class GoogleSheetApi {

  private val moshi: Moshi =
    Moshi.Builder()
      .add(SheetTaskDto::class.java, LenientSheetTaskDtoAdapter())
      .addLast(KotlinJsonAdapterFactory())
      .build()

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

  suspend fun fetchTasks(
    webAppUrl: String,
    syncToken: String = "",
  ): Result<List<SheetTaskDto>> {
    val url = webAppUrl.trim()
    if (!url.startsWith("https://")) {
      return Result.failure(IllegalArgumentException("Web App URL must start with https://"))
    }
    return runCatching {
      val response = service.doGet(webAppUrl = url, token = syncToken.trim())
      if (!response.isSuccessful) {
        val errDetail = runCatching { response.errorBody()?.string()?.take(180) }.getOrNull().orEmpty()
        error("GET failed with HTTP ${response.code()}: ${response.message()} $errDetail".trim())
      }
      val body = response.body() ?: error("Empty response body from Google Sheet Web App")
      if (body.status.equals("error", ignoreCase = true)) {
        error(body.message ?: "Apps Script returned an error on doGet")
      }
      body.tasks
    }
  }

  suspend fun uploadTask(
    webAppUrl: String,
    task: SheetTaskDto,
    syncToken: String = "",
  ): Result<SheetPostResponse> {
    return executePost(
      webAppUrl,
      SheetPostRequest(action = "upsert", task = task, token = syncToken.trim()),
    )
  }

  suspend fun deleteTask(
    webAppUrl: String,
    task: SheetTaskDto,
    syncToken: String = "",
  ): Result<SheetPostResponse> {
    return executePost(
      webAppUrl,
      SheetPostRequest(action = "delete", task = task, token = syncToken.trim()),
    )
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
        val errDetail = runCatching { response.errorBody()?.string()?.take(180) }.getOrNull().orEmpty()
        error("POST failed with HTTP ${response.code()}: ${response.message()} $errDetail".trim())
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
      const SYNC_TOKEN = ""; // Optional: set a secret token matching SwarVel app

      function isAuthorized_(token) {
        if (!SYNC_TOKEN) return true;
        return String(token || "").trim() === SYNC_TOKEN;
      }

      function unauthorizedResponse_() {
        return ContentService
          .createTextOutput(JSON.stringify({ status: "error", message: "401 Unauthorized: invalid sync token" }))
          .setMimeType(ContentService.MimeType.JSON);
      }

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
        const token = e && e.parameter ? e.parameter.token : "";
        if (!isAuthorized_(token)) return unauthorizedResponse_();
        const sheet = getOrCreateSheet();
        const rows = sheet.getDataRange().getValues();
        const tasks = [];
        for (let i = 1; i < rows.length; i++) {
          const row = rows[i];
          if (!row[0] || !row[1]) continue;
          const trig = Number(row[3]);
          const upd = Number(row[5]);
          tasks.push({
            id: String(row[0]),
            title: String(row[1]),
            notes: String(row[2] || ""),
            triggerAtMillis: Number.isFinite(trig) && trig > 0 ? trig : Date.now(),
            isCompleted: row[4] === true || row[4] === "true",
            updatedAtMillis: Number.isFinite(upd) && upd > 0 ? upd : 0,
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
        const token = payload.token || (e && e.parameter ? e.parameter.token : "");
        if (!isAuthorized_(token)) return unauthorizedResponse_();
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
