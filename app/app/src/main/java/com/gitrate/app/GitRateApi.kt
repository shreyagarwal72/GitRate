package com.gitrate.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class RepoSummary(
    val repo: String,
    val averageRating: Double,
    val reviewCount: Int,
    val updatedAt: String
)

data class CatalogApp(
    val name: String,
    val repo: String,
    val summary: String
)

data class ReviewItem(
    val author: String,
    val rating: Int,
    val title: String,
    val body: String,
    val version: String?,
    val contributor: Boolean,
    val helpfulCount: Int,
    val tags: List<String>,
    val maintainerReplyAuthor: String?,
    val maintainerReplyBody: String?
)

data class GitHubMeta(
    val description: String,
    val stars: Int,
    val pushedAt: String,
    val latestTag: String?
)

object GitRateApi {
    private const val DB_REPO = "shreyagarwal72/foss-reviews-db"
    private const val RAW_BASE = "https://raw.githubusercontent.com/$DB_REPO/main"
    private const val EDGE_BASE = "https://gitrate.pages.dev"

    private suspend fun getJson(urlStr: String): JSONObject? = withContext(Dispatchers.IO) {
        try {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
            }
            if (conn.responseCode != 200) return@withContext null
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            JSONObject(text)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchIndex(): List<RepoSummary> {
        val obj = getJson("$RAW_BASE/index.json?t=${System.currentTimeMillis()}") ?: return emptyList()
        val arr = obj.optJSONArray("repos") ?: return emptyList()
        return (0 until arr.length()).map { i ->
            val r = arr.getJSONObject(i)
            RepoSummary(
                repo = r.getString("repo"),
                averageRating = r.optDouble("averageRating", 0.0),
                reviewCount = r.optInt("reviewCount", 0),
                updatedAt = r.optString("updatedAt", "")
            )
        }
    }

    suspend fun fetchCatalog(): List<CatalogApp> {
        val obj = getJson("$RAW_BASE/catalog.json?t=${System.currentTimeMillis()}") ?: return emptyList()
        val arr = obj.optJSONArray("apps") ?: return emptyList()
        return (0 until arr.length()).map { i ->
            val a = arr.getJSONObject(i)
            CatalogApp(
                name = a.optString("name", a.optString("repo")),
                repo = a.optString("repo"),
                summary = a.optString("summary", "")
            )
        }
    }

    suspend fun fetchRepoReviews(repo: String): Pair<Double, List<ReviewItem>> {
        val obj = getJson("$RAW_BASE/reviews/$repo.json?t=${System.currentTimeMillis()}") ?: return 0.0 to emptyList()
        val avg = obj.optDouble("averageRating", 0.0)
        val arr = obj.optJSONArray("reviews") ?: return avg to emptyList()
        val list = (0 until arr.length()).map { i ->
            val rev = arr.getJSONObject(i)
            val tagsArr = rev.optJSONArray("tags")
            val tags = if (tagsArr != null) (0 until tagsArr.length()).map { tagsArr.getString(it) } else emptyList()
            val reply = rev.optJSONObject("maintainerReply")
            ReviewItem(
                author = rev.optString("author", "unknown"),
                rating = rev.optInt("rating", 5),
                title = rev.optString("title", ""),
                body = rev.optString("body", ""),
                version = rev.optString("version").takeIf { it.isNotBlank() && it != "null" },
                contributor = rev.optBoolean("contributor", false),
                helpfulCount = rev.optInt("helpfulCount", 0),
                tags = tags,
                maintainerReplyAuthor = reply?.optString("author"),
                maintainerReplyBody = reply?.optString("body")
            )
        }
        return avg to list
    }

    suspend fun fetchGitHubMeta(repo: String): GitHubMeta? {
        val gh = getJson("$EDGE_BASE/repos/$repo") ?: return null
        val rel = getJson("$EDGE_BASE/repos/$repo/releases/latest")
        return GitHubMeta(
            description = gh.optString("description", "No description").takeIf { it != "null" } ?: "No description",
            stars = gh.optInt("stargazers_count", 0),
            pushedAt = gh.optString("pushed_at", ""),
            latestTag = rel?.optString("tag_name")?.takeIf { it.isNotBlank() && it != "null" }
        )
    }

    fun rateUrl(repo: String): String {
        val t = URLEncoder.encode("[Review] $repo", "UTF-8")
        val r = URLEncoder.encode(repo, "UTF-8")
        return "https://github.com/$DB_REPO/issues/new?template=submit-review.yml&title=$t&repo=$r"
    }

    fun badgeMarkdown(repo: String): String {
        val url = "https://img.shields.io/endpoint?url=https://raw.githubusercontent.com/$DB_REPO/main/badges/$repo.json&labelColor=0A0B0D&color=D4FF3A&style=flat-square"
        return "[![GitRate]($url)](https://gitrate.pages.dev/repo.html?r=${URLEncoder.encode(repo, "UTF-8")})"
    }
}
