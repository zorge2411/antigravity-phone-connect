package com.antigravity.phoneconnect.data.api

import com.antigravity.phoneconnect.data.model.GitHubRelease
import retrofit2.http.GET

interface GitHubApiService {
    @GET("repos/krishnakanthb13/antigravity_phone_chat/releases/latest")
    suspend fun getLatestRelease(): GitHubRelease
}
