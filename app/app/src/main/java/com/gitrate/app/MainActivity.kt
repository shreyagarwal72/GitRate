package com.gitrate.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

val Paper = Color(0xFF0A0B0D)
val Surface1 = Color(0xFF141519)
val Surface2 = Color(0xFF1C1E23)
val Line = Color(0xFF26282E)
val Ink = Color(0xFFEDEDEA)
val Muted = Color(0xFF8E9096)
val Accent = Color(0xFFD4FF3A)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Paper,
                    surface = Surface1,
                    primary = Accent,
                    onPrimary = Paper,
                    onBackground = Ink,
                    onSurface = Ink
                )
            ) {
                GitRateRoot()
            }
        }
    }
}

@Composable
fun GitRateRoot() {
    var showSplash by remember { mutableStateOf(true) }
    var selectedRepo by remember { mutableStateOf<String?>(null) }
    var tab by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(950)
        showSplash = false
    }

    Box(Modifier.fillMaxSize().background(Paper)) {
        if (!showSplash) {
            if (selectedRepo != null) {
                RepoDetailScreen(repo = selectedRepo!!, onBack = { selectedRepo = null })
            } else {
                Scaffold(
                    containerColor = Paper,
                    bottomBar = {
                        NavigationBar(containerColor = Paper, tonalElevation = 0.dp) {
                            val items = listOf(
                                "Explorer" to Icons.Default.Star,
                                "Browse" to Icons.Default.GridView,
                                "Ranks" to Icons.Default.Leaderboard,
                                "Compare" to Icons.Default.CompareArrows
                            )
                            items.forEachIndexed { i, (label, icon) ->
                                NavigationBarItem(
                                    selected = tab == i,
                                    onClick = { tab = i },
                                    icon = { Icon(icon, contentDescription = label) },
                                    label = { Text(label, fontSize = 11.sp) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Accent,
                                        selectedTextColor = Accent,
                                        unselectedIconColor = Muted,
                                        unselectedTextColor = Muted,
                                        indicatorColor = Surface2
                                    )
                                )
                            }
                        }
                    }
                ) { padding ->
                    Box(Modifier.padding(padding).fillMaxSize()) {
                        when (tab) {
                            0 -> ExplorerScreen(onOpenRepo = { selectedRepo = it })
                            1 -> BrowseScreen(onOpenRepo = { selectedRepo = it })
                            2 -> LeaderboardScreen(onOpenRepo = { selectedRepo = it })
                            3 -> CompareScreen(onOpenRepo = { selectedRepo = it })
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(350))
        ) {
            QuantumSplashScreen()
        }
    }
}

@Composable
fun QuantumSplashScreen() {
    val scale = remember { Animatable(0.65f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch { scale.animateTo(1f, tween(650, easing = FastOutSlowInEasing)) }
        launch { alpha.animateTo(1f, tween(500, easing = FastOutSlowInEasing)) }
    }

    Box(
        Modifier.fillMaxSize().background(Paper),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                this.alpha = alpha.value
            }
        ) {
            Canvas(Modifier.size(72.dp)) {
                val w = size.width
                val h = size.height
                val path = Path().apply {
                    moveTo(w * 0.32f, h * 0.2f)
                    lineTo(w * 0.32f, h * 0.8f)
                    moveTo(w * 0.32f, h * 0.6f)
                    cubicTo(w * 0.32f, h * 0.42f, w * 0.72f, h * 0.42f, w * 0.72f, h * 0.28f)
                }
                drawPath(path, color = Ink, style = Stroke(width = 6f, cap = StrokeCap.Round))
                drawCircle(color = Ink, radius = 6f, center = Offset(w * 0.32f, h * 0.8f))
                drawRect(color = Accent, topLeft = Offset(w * 0.62f, h * 0.18f), size = Size(w * 0.2f, h * 0.2f))
            }
            Spacer(Modifier.height(16.dp))
            Text("gitrate", fontSize = 28.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Spacer(Modifier.height(4.dp))
            Text("COMMUNITY RATINGS", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Accent)
        }
    }
}

@Composable
fun ExplorerScreen(onOpenRepo: (String) -> Unit) {
    var repos by remember { mutableStateOf<List<RepoSummary>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        repos = GitRateApi.fetchIndex()
        loading = false
    }

    val filtered = repos.filter { it.repo.contains(query, ignoreCase = true) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("gitrate", fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Ink)
        Text("COMMUNITY RATINGS FOR GITHUB & F-DROID", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Muted)
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Filter owner/repo...", color = Muted) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(14.dp))
        if (loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Accent)
            }
        } else if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No rated repositories yet.", color = Muted)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered) { r ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(Surface1, RoundedCornerShape(8.dp))
                            .border(1.dp, Line, RoundedCornerShape(8.dp))
                            .clickable { onOpenRepo(r.repo) }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(r.repo, fontWeight = FontWeight.Medium, color = Ink)
                            Text("${r.reviewCount} review(s)", fontSize = 13.sp, color = Muted)
                        }
                        Text("★ ${r.averageRating}", fontFamily = FontFamily.Monospace, color = Accent, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
fun BrowseScreen(onOpenRepo: (String) -> Unit) {
    var apps by remember { mutableStateOf<List<CatalogApp>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var query by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        apps = GitRateApi.fetchCatalog()
        loading = false
    }

    val filtered = apps.filter {
        it.name.contains(query, ignoreCase = true) || it.repo.contains(query, ignoreCase = true)
    }.take(60)

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Browse Catalog", fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Ink)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search apps or owner/repo...", color = Muted) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        if (loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Accent)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered) { a ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .background(Surface1, RoundedCornerShape(8.dp))
                            .border(1.dp, Line, RoundedCornerShape(8.dp))
                            .clickable { onOpenRepo(a.repo) }
                            .padding(14.dp)
                    ) {
                        Text(a.name, fontWeight = FontWeight.Medium, color = Ink)
                        Text(a.repo, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Accent)
                        if (a.summary.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(a.summary, fontSize = 13.sp, color = Muted, maxLines = 2)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeaderboardScreen(onOpenRepo: (String) -> Unit) {
    var repos by remember { mutableStateOf<List<RepoSummary>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        repos = GitRateApi.fetchIndex()
        loading = false
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Leaderboard", fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Ink)
        Spacer(Modifier.height(12.dp))
        if (loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Accent)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(repos.take(20)) { r ->
                    val rank = repos.indexOf(r) + 1
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(Surface1, RoundedCornerShape(8.dp))
                            .border(1.dp, Line, RoundedCornerShape(8.dp))
                            .clickable { onOpenRepo(r.repo) }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("#$rank  ${r.repo}", color = Ink, fontWeight = FontWeight.Medium)
                        Text("★ ${r.averageRating} (${r.reviewCount})", fontFamily = FontFamily.Monospace, color = Accent)
                    }
                }
            }
        }
    }
}

@Composable
fun CompareScreen(onOpenRepo: (String) -> Unit) {
    var repoA by remember { mutableStateOf("") }
    var repoB by remember { mutableStateOf("") }
    var resA by remember { mutableStateOf<Pair<Double, List<ReviewItem>>?>(null) }
    var resB by remember { mutableStateOf<Pair<Double, List<ReviewItem>>?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Compare Repos", fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = Ink)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = repoA, onValueChange = { repoA = it }, placeholder = { Text("First repo (owner/repo)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = repoB, onValueChange = { repoB = it }, placeholder = { Text("Second repo (owner/repo)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = {
                scope.launch {
                    loading = true
                    resA = GitRateApi.fetchRepoReviews(repoA.trim())
                    resB = GitRateApi.fetchRepoReviews(repoB.trim())
                    loading = false
                }
            },
            border = BorderStroke(1.dp, Accent),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Compare", color = Accent)
        }
        Spacer(Modifier.height(16.dp))
        if (loading) {
            CircularProgressIndicator(color = Accent)
        } else if (resA != null && resB != null) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(repoA.trim() to resA!!, repoB.trim() to resB!!).forEach { (name, data) ->
                    Column(
                        Modifier
                            .weight(1f)
                            .background(Surface1, RoundedCornerShape(8.dp))
                            .border(1.dp, Line, RoundedCornerShape(8.dp))
                            .clickable { onOpenRepo(name) }
                            .padding(14.dp)
                    ) {
                        Text(name, fontWeight = FontWeight.SemiBold, color = Ink)
                        Spacer(Modifier.height(6.dp))
                        Text("★ ${data.first}/5 (${data.second.size})", fontFamily = FontFamily.Monospace, color = Accent)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RepoDetailScreen(repo: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var avg by remember { mutableDoubleStateOf(0.0) }
    var reviews by remember { mutableStateOf<List<ReviewItem>>(emptyList()) }
    var ghMeta by remember { mutableStateOf<GitHubMeta?>(null) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(repo) {
        val (a, r) = GitRateApi.fetchRepoReviews(repo)
        avg = a
        reviews = r
        ghMeta = GitRateApi.fetchGitHubMeta(repo)
        loading = false
    }

    Scaffold(
        containerColor = Paper,
        topBar = {
            TopAppBar(
                title = { Text(repo, fontSize = 16.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Paper, titleContentColor = Ink),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Accent)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "https://gitrate.pages.dev/repo.html?r=${Uri.encode(repo)}")
                        }
                        context.startActivity(Intent.createChooser(intent, "Share"))
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = Ink)
                    }
                }
            )
        }
    ) { padding ->
        if (loading) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Accent)
            }
        } else {
            LazyColumn(
                Modifier.padding(padding).fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (ghMeta != null) {
                    item {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .background(Surface1, RoundedCornerShape(8.dp))
                                .border(1.dp, Line, RoundedCornerShape(8.dp))
                                .padding(14.dp)
                        ) {
                            Text(ghMeta!!.description, fontSize = 14.sp, color = Ink)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "★ ${ghMeta!!.stars} STARS" + (if (ghMeta!!.latestTag != null) " · LATEST: ${ghMeta!!.latestTag}" else ""),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                color = Accent
                            )
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GitRateApi.rateUrl(repo))))
                            },
                            border = BorderStroke(1.dp, Accent),
                            modifier = Modifier.weight(1f)
                        ) { Text("Rate this repo", color = Accent) }

                        OutlinedButton(
                            onClick = { clipboard.setText(AnnotatedString(GitRateApi.badgeMarkdown(repo))) },
                            border = BorderStroke(1.dp, Line)
                        ) { Text("Copy badge", color = Muted) }
                    }
                }
                if (reviews.isEmpty()) {
                    item { Text("No written reviews yet for $repo.", color = Muted) }
                } else {
                    items(reviews) { rev ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .background(Surface1, RoundedCornerShape(8.dp))
                                .border(1.dp, Line, RoundedCornerShape(8.dp))
                                .padding(14.dp)
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("@${rev.author}" + (if (rev.version != null) " · ${rev.version}" else ""), fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = Accent)
                                Text("★ ${rev.rating}/5", fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = Accent)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(rev.title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Ink)
                            Spacer(Modifier.height(4.dp))
                            Text(rev.body, fontSize = 14.sp, color = Muted)
                            if (rev.maintainerReplyBody != null) {
                                Spacer(Modifier.height(10.dp))
                                Column(
                                    Modifier
                                        .fillMaxWidth()
                                        .background(Surface2, RoundedCornerShape(4.dp))
                                        .padding(10.dp)
                                ) {
                                    Text("MAINTAINER REPLY (@${rev.maintainerReplyAuthor})", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Accent)
                                    Text(rev.maintainerReplyBody, fontSize = 13.sp, color = Ink)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
