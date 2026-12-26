package com.hubmobile.app

import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL

data class RepoHit(val fullName: String, val desc: String, val stars: Int, val lang: String)

/** GitHub 公开搜索 API 最小客户端（搜索无需令牌），线程 + 主线程回调 */
object GitHubSearch {
    fun repos(q: String, cb: (List<RepoHit>) -> Unit) {
        Thread {
            val result = try {
                val u = "https://api.github.com/search/repositories?q=" +
                    URLEncoder.encode(q, "UTF-8") + "&per_page=25"
                val conn = URL(u).openConnection() as HttpURLConnection
                conn.connectTimeout = 15000
                conn.readTimeout = 15000
                conn.setRequestProperty("Accept", "application/vnd.github+json")
                conn.setRequestProperty("User-Agent", "githup-miuix")
                val text = conn.inputStream.bufferedReader().readText()
                conn.disconnect()
                val arr = JSONObject(text).getJSONArray("items")
                val list = ArrayList<RepoHit>(arr.length())
                for (i in 0 until arr.length()) {
                    val it = arr.getJSONObject(i)
                    list.add(RepoHit(
                        it.getString("full_name"),
                        it.optString("description") ?: "",
                        it.optInt("stargazers_count", 0),
                        it.optString("language") ?: ""
                    ))
                }
                list
            } catch (e: Exception) {
                emptyList()
            }
            Handler(Looper.getMainLooper()).post { cb(result) }
        }.start()
    }
}
