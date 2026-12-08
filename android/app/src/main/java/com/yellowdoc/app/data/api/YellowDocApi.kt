package com.yellowdoc.app.data.api

import com.yellowdoc.app.data.model.GenerateResponse
import com.yellowdoc.app.data.model.AuthResponse
import com.yellowdoc.app.data.model.AuthUser
import com.yellowdoc.app.data.model.ApiHealth
import com.yellowdoc.app.data.model.GoogleTokenRequest
import com.yellowdoc.app.data.model.RagAnswer
import com.yellowdoc.app.data.model.SignupRequest
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query
import retrofit2.http.Streaming
import retrofit2.http.Url

/**
 * Retrofit definition of the YellowDoc FastAPI surface used by the app.
 */
interface YellowDocApi {

    @GET("/")
    suspend fun health(): Response<ApiHealth>

    @FormUrlEncoded
    @POST("auth/login")
    suspend fun login(
        @Field("username") email: String,
        @Field("password") password: String,
    ): Response<AuthResponse>

    @POST("auth/signup")
    suspend fun signup(@Body request: SignupRequest): Response<AuthResponse>

    @POST("auth/google")
    suspend fun googleLogin(@Body request: GoogleTokenRequest): Response<AuthResponse>

    @GET("auth/me")
    suspend fun currentUser(): Response<AuthUser>

    /**
     * POST /excel/generate?excel_filename=...
     * Uploads a PDF and triggers the docling -> LLM -> Excel pipeline.
     */
    @Multipart
    @POST("excel/generate")
    suspend fun generateExcel(
        @Part file: MultipartBody.Part,
        @Query("excel_filename") excelFilename: String,
    ): Response<GenerateResponse>

    /**
     * POST /query?query=...
     * Asks the RAG pipeline a question over the indexed documents.
     */
    @POST("query")
    suspend fun ask(@Query("query") query: String): Response<RagAnswer>

    /**
     * GET /excel/download/{filename}
     * Streams the generated .xlsx workbook from the server.
     */
    @Streaming
    @GET
    suspend fun downloadFile(@Url url: String): Response<ResponseBody>
}
