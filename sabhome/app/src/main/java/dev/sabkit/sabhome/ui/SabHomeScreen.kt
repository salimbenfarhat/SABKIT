package dev.sabkit.sabhome.ui

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MovieFilter
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import dev.sabkit.sabhome.R
import dev.sabkit.sabhome.SabAccent
import dev.sabkit.sabhome.SabAccentSoft
import dev.sabkit.sabhome.SabAccentText
import dev.sabkit.sabhome.SabBg
import dev.sabkit.sabhome.SabBorder
import dev.sabkit.sabhome.SabBorderControl
import dev.sabkit.sabhome.SabOnAccent
import dev.sabkit.sabhome.SabSurface
import dev.sabkit.sabhome.SabSurfaceElevated
import dev.sabkit.sabhome.SabTextMuted
import dev.sabkit.sabhome.SabTextPrimary
import dev.sabkit.sabhome.SabTextSecondary
import dev.sabkit.sabhome.helper.AppHelper
import dev.sabkit.sabhome.helper.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class LauncherScreen { LOCK, HOME, ALL_APPS }

@Composable
fun SabHomeWallpaperBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SabBg)
    ) {
        Image(
            painter = painterResource(id = R.drawable.sabhome_wallpaper),
            contentDescription = "Fond d'écran SABHOME",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        content()
    }
}

@Composable
fun SabHomeScreen() {
    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf(LauncherScreen.HOME) }
    var installedApps by remember { mutableStateOf(emptyList<AppInfo>()) }

    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.FRANCE) }
    val dateFormat = remember { SimpleDateFormat("EEEE d MMMM yyyy", Locale.FRANCE) }
    val initialNow = remember { Date() }

    var searchQuery by remember { mutableStateOf("") }
    var currentTimeString by remember { mutableStateOf(timeFormat.format(initialNow)) }
    var currentDateString by remember { mutableStateOf(dateFormat.format(initialNow).replaceFirstChar { it.uppercase() }) }

    val filteredApps = remember(installedApps, searchQuery) {
        if (searchQuery.isBlank()) {
            installedApps
        } else {
            installedApps.filter { it.label.contains(searchQuery, ignoreCase = true) }
        }
    }

    BackHandler(enabled = currentScreen != LauncherScreen.HOME) {
        currentScreen = LauncherScreen.HOME
    }

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val apps = AppHelper.getInstalledApps(context)
            withContext(Dispatchers.Main) {
                installedApps = apps
            }
        }
        AppHelper.applySablabWallpaperToLockScreen(context)

        while (true) {
            val now = Date()
            currentTimeString = timeFormat.format(now)
            currentDateString = dateFormat.format(now).replaceFirstChar { it.uppercase() }
            delay(1000L)
        }
    }

    SabHomeWallpaperBackground {
        when (currentScreen) {
            LauncherScreen.LOCK -> {
                LockScreenView(
                    currentTimeString = currentTimeString,
                    currentDateString = currentDateString,
                    onUnlock = { currentScreen = LauncherScreen.HOME }
                )
            }
            LauncherScreen.HOME -> {
                HomeMainLayout(
                    currentTimeString = currentTimeString,
                    currentDateString = currentDateString,
                    installedAppCount = installedApps.size,
                    onOpenAllApps = { currentScreen = LauncherScreen.ALL_APPS },
                    onLockScreen = { currentScreen = LauncherScreen.LOCK }
                )
            }
            LauncherScreen.ALL_APPS -> {
                AllAppsScreen(
                    installedApps = filteredApps,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    onBack = { currentScreen = LauncherScreen.HOME }
                )
            }
        }
    }
}

@Composable
fun LockScreenView(
    currentTimeString: String,
    currentDateString: String,
    onUnlock: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -20f) {
                        onUnlock()
                    }
                }
            }
            .clickable { onUnlock() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Centered Official SABLAB PNG Logo & Clock
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_sablab_gold_on_transparent),
                    contentDescription = "Logo SABLAB Gold",
                    modifier = Modifier.height(84.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = currentTimeString.ifEmpty { "--:--" },
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 76.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                )

                Text(
                    text = currentDateString,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = SabTextSecondary,
                        fontSize = 16.sp
                    )
                )
            }

            // Swipe Up / Tap Unlock Indicator
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LockOpen,
                    contentDescription = "Déverrouiller",
                    tint = SabAccent,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Toucher ou glisser vers le haut pour déverrouiller",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = SabTextMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                )
            }
        }
    }
}

@Composable
fun HomeMainLayout(
    currentTimeString: String,
    currentDateString: String,
    installedAppCount: Int,
    onOpenAllApps: () -> Unit,
    onLockScreen: () -> Unit
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(pageCount = { 2 })

    Scaffold(
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(16.dp))

                // Official SABLAB Logo & Digital Clock Hero Section (Prominent Centered Logo)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SabSurfaceElevated.copy(alpha = 0.85f))
                        .border(1.5.dp, SabAccent.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_sablab_white_on_transparent),
                            contentDescription = "Logo SABLAB Grand",
                            modifier = Modifier
                                .height(56.dp)
                                .align(Alignment.Center)
                        )

                        IconButton(
                            onClick = onLockScreen,
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Verrouiller Écran",
                                tint = SabAccent
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = currentTimeString.ifEmpty { "--:--" },
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 54.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SabAccent
                        )
                    )

                    Text(
                        text = currentDateString,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = SabTextSecondary,
                            fontSize = 14.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Section 1: SABKIT Core Applications Showcase (Swipable Horizontal Pager)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ÉCOSYSTÈME SABKIT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = SabAccentText,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                    )

                    Text(
                        text = "Glisser ◄ ► pour défiler",
                        style = MaterialTheme.typography.bodySmall.copy(color = SabTextMuted)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Swipable App Grid Pager
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (page == 0) {
                            // Page 0: Core Apps (SABBOX, SABBRAIN, SABPROMPTER, SABNOTES)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                SabkitAppCard(
                                    title = "SABBOX",
                                    subtitle = "Chatbox & Orchestrateur IA",
                                    icon = Icons.Default.SmartToy,
                                    modifier = Modifier.weight(1f),
                                    onLaunch = { AppHelper.launchSabkitApp(context, "sabbox") }
                                )
                                SabkitAppCard(
                                    title = "SABBRAIN",
                                    subtitle = "Second Cerveau Markdown",
                                    icon = Icons.Default.Psychology,
                                    modifier = Modifier.weight(1f),
                                    onLaunch = { AppHelper.launchSabkitApp(context, "sabbrain") }
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                SabkitAppCard(
                                    title = "SABPROMPTER",
                                    subtitle = "Téléprompteur Vidéo 1080p",
                                    icon = Icons.Default.Videocam,
                                    modifier = Modifier.weight(1f),
                                    onLaunch = { AppHelper.launchSabkitApp(context, "sabprompter") }
                                )
                                SabkitAppCard(
                                    title = "SABNOTES",
                                    subtitle = "Capture & Dictée Vocale 🎙️",
                                    icon = Icons.Default.NoteAdd,
                                    modifier = Modifier.weight(1f),
                                    onLaunch = { AppHelper.launchSabkitApp(context, "sabnotes") }
                                )
                            }
                        } else {
                            // Page 1: Satellites & Extensions (SABFORGE, SABSTUDIO, SABVISION, SABFLOW)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                SabkitAppCard(
                                    title = "SABFORGE",
                                    subtitle = "VPS & Serveur Cloud",
                                    icon = Icons.Default.CloudQueue,
                                    modifier = Modifier.weight(1f),
                                    onLaunch = { Toast.makeText(context, "SABFORGE : Serveur VPS connecté", Toast.LENGTH_SHORT).show() }
                                )
                                SabkitAppCard(
                                    title = "SABSTUDIO",
                                    subtitle = "Studio Création Média",
                                    icon = Icons.Default.MovieFilter,
                                    modifier = Modifier.weight(1f),
                                    onLaunch = { Toast.makeText(context, "SABSTUDIO : Module Média", Toast.LENGTH_SHORT).show() }
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                SabkitAppCard(
                                    title = "SABVISION",
                                    subtitle = "Analyse Visuelle Multimodale",
                                    icon = Icons.Default.Visibility,
                                    modifier = Modifier.weight(1f),
                                    onLaunch = { AppHelper.launchSabkitApp(context, "sabbox") }
                                )
                                SabkitAppCard(
                                    title = "SABFLOW",
                                    subtitle = "Automatisation & Workflows",
                                    icon = Icons.Default.AutoAwesome,
                                    modifier = Modifier.weight(1f),
                                    onLaunch = { Toast.makeText(context, "SABFLOW : Workflows actifs", Toast.LENGTH_SHORT).show() }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Page Indicator Dots (● ○)
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    repeat(2) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(if (active) 10.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (active) SabAccent else SabBorder)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp, top = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Return to OS System Home Screen Button
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_HOME)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        }
                        try {
                            context.startActivity(intent)
                        } catch (_: Exception) {
                            val settingsIntent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            try { context.startActivity(settingsIntent) } catch (_: Exception) {}
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SabAccent,
                        contentColor = SabOnAccent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "🏠 Revenir à l'Accueil Système (EMUI / OS)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                // All Installed Apps Button
                OutlinedButton(
                    onClick = onOpenAllApps,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Apps,
                        contentDescription = null,
                        tint = SabAccentText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Toutes les Applications ($installedAppCount)",
                        color = SabTextPrimary,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllAppsScreen(
    installedApps: List<AppInfo>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Apps,
                            contentDescription = null,
                            tint = SabAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Toutes les Applications",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = SabTextPrimary
                            )
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour",
                            tint = SabTextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SabBg)
            )
        },
        containerColor = SabBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Rechercher une application...", color = SabTextMuted) },
                singleLine = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = SabTextMuted
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SabAccent,
                    unfocusedBorderColor = SabBorderControl,
                    focusedTextColor = SabTextPrimary,
                    unfocusedTextColor = SabTextPrimary,
                    focusedContainerColor = SabSurface,
                    unfocusedContainerColor = SabSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (installedApps.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Aucune application trouvée.",
                        color = SabTextMuted,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(installedApps, key = { it.packageName }) { app ->
                        AppIconGridItem(
                            app = app,
                            onClick = { AppHelper.launchApp(context, app.packageName) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SabkitAppCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onLaunch: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SabSurface),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .border(1.dp, SabAccent.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .clickable { onLaunch() }
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(SabAccent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = SabAccent,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = SabTextPrimary,
                    fontSize = 16.sp
                )
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = SabTextMuted,
                    fontSize = 11.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ouvrir",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = SabAccentText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = SabAccentText,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun AppIconGridItem(
    app: AppInfo,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bitmap = remember(app.icon) { app.icon?.toBitmap(48, 48) }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(SabSurfaceElevated.copy(alpha = 0.7f))
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = app.label,
                modifier = Modifier.size(40.dp)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SabSurface),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = app.label.take(1).uppercase(),
                    color = SabAccentText,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = app.label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.sp,
                color = SabTextSecondary,
                textAlign = TextAlign.Center
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
