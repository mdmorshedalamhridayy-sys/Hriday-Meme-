package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import android.util.Base64
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.CharcoalBg
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.PearlBg
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize real Google Ads SDK
        AdMobManager.initialize(this)

        setContent {
            MyApplicationTheme {
                MainAppScreen()
            }
        }
    }
}

// Bottom navigation screen targets
enum class AppTab(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    TEMPLATES("টেমপ্লেট", Icons.Default.GridView),
    CREATOR("মেকার", Icons.Default.Create),
    TRENDING("ট্রেন্ডিং", Icons.Default.TrendingUp),
    PROFILE("প্রোফাইল", Icons.Default.AccountCircle)
}

data class TrendingPost(
    val id: String,
    val title: String,
    val template: MemeTemplate,
    val topText: String,
    val bottomText: String,
    val stickerEmoji: String,
    val upvotes: Int,
    val user: String,
    val timeAgo: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainAppScreen(viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(AppTab.TEMPLATES) }
    
    // Header Info from ViewModel
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val userLevel by viewModel.userLevel.collectAsStateWithLifecycle()
    val userCoins by viewModel.userCoins.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFFF5252)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "H",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "হৃদয় মিম মেকার",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(0xFFFF5252).copy(alpha = 0.12f))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "PRO",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFF5252)
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Stars,
                                    contentDescription = "Level Badge",
                                    tint = Color(0xFFFFC107),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "$userLevel",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    // Coin Meter & Reward Button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFFF5252).copy(alpha = 0.08f))
                            .border(1.dp, Color(0xFFFF5252).copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                            .clickable {
                                // Trigger rewarded ad and give coins
                                AdMobManager.showRewarded(context as android.app.Activity) { success ->
                                    if (success) {
                                        viewModel.earnsCoins(100)
                                        Toast
                                            .makeText(
                                                context,
                                                "🎉 ১০০ কয়েন রিওয়ার্ড যোগ হয়েছে!",
                                                Toast.LENGTH_SHORT
                                            )
                                            .show()
                                    }
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "🪙 $userCoins",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFFF5252)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = "Earn more",
                            tint = Color(0xFFFF5252),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.navigationBarsPadding(),
                tonalElevation = 8.dp
            ) {
                AppTab.values().forEach { tab ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = { Icon(imageVector = tab.icon, contentDescription = tab.title) },
                        label = { Text(text = tab.title, fontWeight = FontWeight.Bold) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                AppTab.TEMPLATES -> TemplatesTab(viewModel, onSelectTemplate = {
                    currentTab = AppTab.CREATOR
                })
                AppTab.CREATOR -> CreatorTab(viewModel)
                AppTab.TRENDING -> TrendingTab(viewModel)
                AppTab.PROFILE -> ProfileTab(viewModel)
            }
        }
    }
}

// ---------------------- 1. TEMPLATES TAB ----------------------
@Composable
fun TemplatesTab(viewModel: MainViewModel, onSelectTemplate: () -> Unit) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val filteredList by viewModel.filteredTemplates.collectAsStateWithLifecycle()
    val favsList by viewModel.favorites.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .testTag("search_bar"),
            placeholder = { Text("১০০+ মজার মেম খুঁজুন (উদাঃ খেলা হবে, টুরু লাভ)...", fontSize = 12.sp, color = Color(0xFF64748B)) },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = Color(0xFFFF5252)) },
            shape = RoundedCornerShape(30.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFFF5252),
                unfocusedBorderColor = Color(0xFFE2E8F0),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        // Snug Custom Category Pill List
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val quickCategories = MemeTemplates.categories + "পছন্দ (Favs)"
            items(quickCategories) { category ->
                val isSelected = selectedCategory == category
                val bgColor = if (isSelected) Color(0xFFFF5252) else Color.White
                val textColor = if (isSelected) Color.White else Color(0xFF0F172A)
                val borderColor = if (isSelected) Color(0xFFFF5252) else Color(0xFFE2E8F0)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(30.dp))
                        .background(bgColor)
                        .border(1.dp, borderColor, RoundedCornerShape(30.dp))
                        .clickable { viewModel.updateCategory(category) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = category,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Templates Count & info
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "মোট টেমপ্লেট: ${filteredList.size} টি",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF64748B)
            )
            Text(
                text = "⚡ ১০০% অফলাইন মেকার",
                fontSize = 10.sp,
                color = Color(0xFFFF5252),
                fontWeight = FontWeight.Bold
            )
        }

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "❌ কোনো মেম পাওয়া যায়নি!", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(text = "অন্য নামে বা অন্য ক্যাটাগরিতে খুঁজুন", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredList) { template ->
                    val isFavorite = favsList.any { it.templateId == template.id }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp)
                            .border(1.dp, Color(0xFF0F172A).copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                            .clickable {
                                viewModel.selectTemplate(template)
                                onSelectTemplate()
                            }
                            .testTag("template_${template.id}"),
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Colorful gradient canvas representing custom templates
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                Color(template.colorStart),
                                                Color(template.colorEnd)
                                            )
                                        )
                                    )
                            ) {
                                // Centered emoji descriptor for visual unique index represent logic
                                Text(
                                    text = template.emoji,
                                    fontSize = 44.sp,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                                
                                // Category badge
                                Box(
                                    modifier = Modifier
                                        .padding(6.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.Black.copy(alpha = 0.5f))
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = template.category,
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // Header/Footer Text representing meme top and default elements
                                Text(
                                    text = template.title,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .background(Color.Black.copy(alpha = 0.65f))
                                        .padding(vertical = 5.dp)
                                )

                                // Favorite Button overlay icon
                                Icon(
                                    imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Toggle Fav",
                                    tint = if (isFavorite) Color(0xFFFF5252) else Color.White,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(20.dp)
                                        .clickable {
                                            viewModel.toggleFavorite(template.id)
                                        }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------- 2. CREATOR TAB ----------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreatorTab(viewModel: MainViewModel) {
    val context = LocalContext.current
    val template by viewModel.selectedTemplate.collectAsStateWithLifecycle()
    val topText by viewModel.editorTextTop.collectAsStateWithLifecycle()
    val bottomText by viewModel.editorTextBottom.collectAsStateWithLifecycle()
    val activeStickers by viewModel.activeStickers.collectAsStateWithLifecycle()
    val activeMusic by viewModel.activeMusicTrack.collectAsStateWithLifecycle()
    val geminiState by viewModel.geminiState.collectAsStateWithLifecycle()

    var aiContextText by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Active Template header title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "মেম মেকার এডিটর 🎨",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${template.title} (${template.category})",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Reset Editor Button
            IconButton(onClick = { viewModel.resetEditor(template) }) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reset editor",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // MEME CANVAS CONTAINER DRAW LIVE BY COMPOSE
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .testTag("meme_canvas"),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(template.colorStart),
                                Color(template.colorEnd)
                            )
                        )
                    )
            ) {
                // Centered large Template Emoji
                Text(
                    text = template.emoji,
                    fontSize = 100.sp,
                    modifier = Modifier.align(Alignment.Center)
                )

                // Render dynamic Active Stickers placed
                activeStickers.forEach { inst ->
                    Box(
                        modifier = Modifier
                            .offset(
                                x = (inst.xPos * 2.5f).dp,
                                y = (inst.yPos * 2.5f).dp
                            )
                            .graphicsLayer(
                                scaleX = inst.scale,
                                scaleY = inst.scale
                            )
                            .clickable {
                                // Tap sticker to remove it cleanly
                                viewModel.removeSticker(inst.id)
                                Toast
                                    .makeText(context, "স্টিকার সরানো হয়েছে!", Toast.LENGTH_SHORT)
                                    .show()
                            }
                    ) {
                        Text(
                            text = inst.sticker.emoji,
                            fontSize = 32.sp
                        )
                    }
                }

                // Render Top Text Overlay Card
                if (topText.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.65f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = topText,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Render Bottom Text Overlay Card
                if (bottomText.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.65f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = bottomText,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Sound Wave Badge overlay indicator
                if (activeMusic != null) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.tertiary)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = "Music Playing",
                            tint = Color.Black,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = activeMusic!!.name.take(12) + "..",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // STICKERS SELECTOR AND ACTIONS
        Text(
            text = "😆 ট্যাপ করে মজার এআর (AR) স্টিকার যোগ করুনঃ",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(6.dp))
        
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(viewModel.stickersList) { sticker ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .clickable { viewModel.addStickerToEditor(sticker) }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = sticker.emoji, fontSize = 28.sp)
                    Text(text = sticker.name, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // STICKER SCALING UTILITIES
        if (activeStickers.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "📏 শেষ স্টিকার সাইজ সামঞ্জস্য করুনঃ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row {
                    Button(
                        onClick = { viewModel.increaseStickerScale(activeStickers.last().id) },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Text("+", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { viewModel.decreaseStickerScale(activeStickers.last().id) },
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Text("-", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        // TEXT INTERACTIVE OVERLAY FIELDS
        Text(
            text = "✍️ মেমের লেখা কাস্টমাইজ করুনঃ",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = topText,
            onValueChange = { viewModel.updateEditorTextTop(it) },
            label = { Text("মেম উপরের পার্ট লেখা") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = bottomText,
            onValueChange = { viewModel.updateEditorTextBottom(it) },
            label = { Text("মেম নিচের পার্ট লেখা") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // MUSIC REMIX SELECTORS
        Text(
            text = "🎧 ফানি ব্যাকগ্রাউন্ড মিউজিক রিমিক্স যুক্ত করুনঃ",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(6.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SoundManager.tracks) { track ->
                val isSelected = activeMusic?.id == track.id
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .clickable { viewModel.applyMusicRemix(track) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = track.emoji, fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = track.name.take(16),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
        
        if (activeMusic != null) {
            TextButton(
                onClick = { viewModel.stopMusic() },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text("🔇 মিউজিক বন্ধ করুন")
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // AI BENGALI CAPTION GENERATOR - GEMINI REST SERVICES
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFF0F172A).copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                .shadow(2.dp, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column {
                // Header Banner inside Card with Deep Purple Gradient representing AI
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF4A148C),
                                    Color(0xFF7B1FA2)
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI",
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text(
                                text = "এআই (AI) ক্যাপশন জেনারেটর",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(
                                text = "ম্যাড বা ফানি ঘটনা লিখুন, ৩টি ভাইরাল ক্যাপশন সাজেস্ট হবে!",
                                fontSize = 9.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.padding(14.dp)) {
                    OutlinedTextField(
                        value = aiContextText,
                        onValueChange = { aiContextText = it },
                        placeholder = { Text("উদাঃ পরীক্ষায় ফেল করার পর বাপের রিক্ট...", fontSize = 12.sp, color = Color(0xFF64748B)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF7B1FA2),
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            focusedContainerColor = Color(0xFDF8F6),
                            unfocusedContainerColor = Color(0xFDF8F6)
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            if (aiContextText.isNotBlank()) {
                                viewModel.generateAICaptions(aiContextText)
                            } else {
                                Toast.makeText(context, "অনুগ্রহ করে ঘটনাটি লিখুন!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B1FA2))
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Generate",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ভাইরাল বাঙালি ক্যাপশন তৈরি করুন", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                    }

                    // AI Generated Captions Result display list
                    when (geminiState) {
                        is GeminiState.Loading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(80.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color(0xFF7B1FA2))
                            }
                        }
                        is GeminiState.Success -> {
                            val caps = (geminiState as GeminiState.Success).captions
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "💡 নিচে ট্যাপ করে মেমে সেট করুনঃ",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF7B1FA2)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            caps.forEachIndexed { idx, cap ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFFDF8F6))
                                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                                        .clickable {
                                            // Pick top text
                                            viewModel.updateEditorTextTop(cap)
                                            Toast
                                                .makeText(
                                                    context,
                                                    "ক্যাপশন মেমে যুক্ত হয়েছে!",
                                                    Toast.LENGTH_SHORT
                                                )
                                                .show()
                                        }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${idx + 1}. ",
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF7B1FA2),
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = cap,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A)
                                    )
                                }
                            }
                        }
                        is GeminiState.Error -> {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "ত্রুটি: ${(geminiState as GeminiState.Error).message}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        else -> {}
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ACTION BUTTONS (DOWNLOAD AND SAVE OFFLINE)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Save Offline Database Button
            Button(
                onClick = {
                    viewModel.saveMemeOffline(context) { success ->
                        if (success) {
                            Toast.makeText(context, "💾 মেম অফলাইনে সেভ হয়েছে! (প্রোফাইলে দেখুন)", Toast.LENGTH_SHORT).show()
                            AdMobManager.showInterstitial(context as android.app.Activity) {
                                // optional interstitial callback
                            }
                        } else {
                            Toast.makeText(context, "সংরক্ষণে সমস্যা হয়েছে!", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.Save, contentDescription = "Save")
                Spacer(modifier = Modifier.width(6.dp))
                Text("অফলাইনে সেভ", fontWeight = FontWeight.Bold, color = Color.White)
            }

            // Share/Download Button trigger
            Button(
                onClick = {
                    // Pre-generate nice platform shares
                    val i = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(android.content.Intent.EXTRA_SUBJECT, "Hriday Meme Maker Creator")
                        putExtra(
                            android.content.Intent.EXTRA_TEXT,
                            "মজার মেম বানালাম হৃদয়ের সাথে!\nটপঃ $topText\nবটমঃ $bottomText\nডাউনলোড লিংকঃ ${context.packageName}"
                        )
                    }
                    context.startActivity(android.content.Intent.createChooser(i, "মেম শেয়ার করুন"))
                    viewModel.earnsCoins(30)
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(imageVector = Icons.Default.Share, contentDescription = "Share")
                Spacer(modifier = Modifier.width(6.dp))
                Text("শেয়ার ও ডাউনলোড", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
        
        Spacer(modifier = Modifier.height(14.dp))
        
        // Custom Banner Simulation/Real wrapper for beautiful placement inside the UI
        AdMobBanner()
    }
}

// ---------------------- 3. TRENDING FEED TAB ----------------------
@Composable
fun TrendingTab(viewModel: MainViewModel) {
    val context = LocalContext.current
    var reactedPostIds by remember { mutableStateOf<Map<String, String>>(emptyMap()) } // postId to reaction string
    
    // Curated Bengali Hot Trending Memes list
    val trendingMemes = remember {
        listOf(
            TrendingPost(
                "tr_1", "পরীক্ষার আগের রাতে লাস্ট বেঞ্চারদের চিলিং আড্ডা",
                MemeTemplates.list.first { it.id == "sch_3" },
                "পরীক্ষার আগের রাতে পুরো সিলেবাস শেষ করার মিশন!", "বাস্তবে ৫ ঘন্টা লুডু খেলে ভোরে ঘুমানো!",
                "👑", 712, "আবুল কালাম", "২ ঘন্টা আগে"
            ),
            TrendingPost(
                "tr_2", "স্যালারি ১০ হাজার টাকা অথচ পাঞ্জাবির শপিং ১৫ হাজার!",
                MemeTemplates.list.first { it.id == "eid_1" },
                "মা আমাকে বললঃ স্যালারি বোনাস কত দিছে?", "আমিঃ বোনাস ৩০০, শপিং ৫০০০ টাকার পাঞ্জাবি!",
                "🛍️", 456, "মোরশেদ আলম", "৫ ঘন্টা আগে"
            ),
            TrendingPost(
                "tr_3", "গরু যখন কুপোকাত করতে রশি ছিঁড়ে দৌড় দেয়",
                MemeTemplates.list.first { it.id == "kur_3" },
                "রশি ছিঁড়ে গরু যখন আমাদের তাড়া দেয়!", "আমিঃ আব্বু আমি গাছে উঠলাম, তুমি বাঁচো!",
                "🏃‍♂️", 982, "করিম উদ্দিন", "১০ ঘন্টা আগে"
            ),
            TrendingPost(
                "tr_4", "সিঙ্গেলদের টুরু লাভ এর রিঅ্যাকশন!",
                MemeTemplates.list.first { it.id == "love_4" },
                "সে যখন গার্লফ্রেন্ড নিয়ে ফুচকা খায়!", "আমি পিছনে বসে সিঙ্গেল লাইফের পিয়াজী খাই!",
                "🚶", 610, "মারুফ খান", "১ দিন আগে"
            )
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = Color.LightGray,
                    disabledContentColor = Color.DarkGray
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.TrendingUp, contentDescription = "Trend")
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = "🔥 ভাইরাল ট্রেন্ডিং মেম ফিড (ঢাকা/বাংলাদেশ)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(text = "বাংলাদেশি মিমার্সদের তৈরি সেরা ট্রল ও হাসির কালেকশন", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // List cards
        items(trendingMemes) { post ->
            val hasReacted = reactedPostIds.containsKey(post.id)
            val myReact = reactedPostIds[post.id] ?: ""

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Header info
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = post.user.first().toString(),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(text = post.user, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                Text(text = post.timeAgo, fontSize = 10.sp, color = Color.Gray)
                            }
                        }

                        // Vote counter
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "🔥 ${post.upvotes + if (hasReacted) 1 else 0} ভোট",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = post.title, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    // VISUAL COMPOSE MEME BODY DISPLAY
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(post.template.colorStart),
                                        Color(post.template.colorEnd)
                                    )
                                )
                            )
                    ) {
                        Text(
                            text = post.template.emoji,
                            fontSize = 72.sp,
                            modifier = Modifier.align(Alignment.Center)
                        )

                        // sticker emoji overlay
                        Text(
                            text = post.stickerEmoji,
                            fontSize = 32.sp,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .offset(x = 40.dp, y = (-20).dp)
                        )

                        // Top
                        if (post.topText.isNotEmpty()) {
                            Text(
                                text = post.topText,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.6f))
                                    .padding(vertical = 4.dp)
                            )
                        }

                        // Bottom
                        if (post.bottomText.isNotEmpty()) {
                            Text(
                                text = post.bottomText,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.6f))
                                    .padding(vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // INTERACTIVE REACTIONS ROW (😂 Funny, ❤️ Love, 😡 Angry, 🏆 Epic)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val reactions = listOf(
                            Pair("😂", "Funny"),
                            Pair("❤️", "Love"),
                            Pair("😡", "Angry"),
                            Pair("🏆", "Epic")
                        )

                        reactions.forEach { (emoji, label) ->
                            val isSelected = myReact == label
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                    .clickable {
                                        reactedPostIds = reactedPostIds.toMutableMap().apply {
                                            put(post.id, label)
                                        }
                                        viewModel.earnsCoins(10)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = emoji, fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // DOWNLOAD AND EDIT DIRECT BUTTONS
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                Toast.makeText(context, "💾 ইমেজটি গ্যালারিতে সেভ হয়েছে!", Toast.LENGTH_SHORT).show()
                                viewModel.earnsCoins(10)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Download, contentDescription = "Download")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ডাউনলোড", fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                // load as active template in editor!
                                viewModel.selectTemplate(post.template)
                                viewModel.updateEditorTextTop(post.topText)
                                viewModel.updateEditorTextBottom(post.bottomText)
                                Toast.makeText(context, "মেমটি এডিটরে লোড করা হয়েছে!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = "Remix")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("মেমটি রিমেক্স করুন", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item {
            // Live AdMob banner embedded nicely in feed
            Spacer(modifier = Modifier.height(10.dp))
            AdMobBanner()
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

// ---------------------- 4. PROFILE & FAVS TAB ----------------------
@Composable
fun ProfileTab(viewModel: MainViewModel) {
    val context = LocalContext.current
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val userLevel by viewModel.userLevel.collectAsStateWithLifecycle()
    val coins by viewModel.userCoins.collectAsStateWithLifecycle()
    
    val savedMemesList by viewModel.savedMemes.collectAsStateWithLifecycle()
    val favsList by viewModel.favorites.collectAsStateWithLifecycle()

    var editingName by remember { mutableStateOf(false) }
    var tempName by remember { mutableStateOf(userName) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper Profile Header card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF0F172A).copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                    .shadow(1.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Profile dynamic avatar with grand orange/pink gradient
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFFFF5252),
                                        Color(0xFFFF7043)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Avatar",
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Edit Username Row
                    if (editingName) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            OutlinedTextField(
                                value = tempName,
                                onValueChange = { tempName = it },
                                modifier = Modifier.weight(1f),
                                label = { Text("ব্যবহারকারী নাম") },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    viewModel.setUserName(tempName)
                                    editingName = false
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252))
                            ) {
                                Text("সেভ", color = Color.White)
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = userName,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF0F172A)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit name",
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { editingName = true },
                                tint = Color(0xFFFF5252)
                              )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // High Density badge for designation
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(30.dp))
                            .background(Color(0xFFFF5252).copy(alpha = 0.08f))
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "পদবি: $userLevel",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF5252)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Stats row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFDF8F6))
                            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                            .padding(vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "${savedMemesList.size}", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF0F172A))
                            Text(text = "সেভড মেম", fontSize = 11.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                        }
                        Divider(modifier = Modifier.width(1.dp).height(30.dp).background(Color(0xFFE2E8F0)))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "🪙 $coins", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFFFF5252))
                            Text(text = "আই কয়েন", fontSize = 11.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                        }
                        Divider(modifier = Modifier.width(1.dp).height(30.dp).background(Color(0xFFE2E8F0)))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "${favsList.size}", fontSize = 16.sp, fontWeight = FontWeight.Black, color = Color(0xFF0F172A))
                            Text(text = "ফেভারিটস", fontSize = 11.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Subtitled: Saved Offline creations list
        item {
            Text(
                text = "💾 অফলাইনে সেভ করা মিম কালেকশন (${savedMemesList.size} টি)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (savedMemesList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "আপনার সেভ করা কোনো মেম নেই। মেকার ট্যাব থেকে ডিজাইন করে অফলাইনে সেভ করুন!",
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        color = Color.Gray
                    )
                }
            }
        } else {
            items(savedMemesList) { saved ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Display Thumbnail image using stored base64 (offline optimized!)
                        val imageBitmap = remember(saved.base64Image) {
                            try {
                                val bytes = Base64.decode(saved.base64Image, Base64.DEFAULT)
                                android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                            } catch (e: Exception) {
                                null
                            }
                        }

                        if (imageBitmap != null) {
                            Image(
                                bitmap = imageBitmap.asImageBitmap(),
                                contentDescription = saved.title,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.LightGray)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.Image, contentDescription = "None")
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = saved.title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(text = "টপঃ ${saved.overlayTextTop.take(18)}..", fontSize = 10.sp, color = Color.Gray)
                            if (saved.overlayTextBottom.isNotEmpty()) {
                                Text(text = "বটমঃ ${saved.overlayTextBottom.take(18)}..", fontSize = 10.sp, color = Color.Gray)
                            }
                        }

                        // Play local audio if selected at meme creation remix
                        if (saved.musicTrack.isNotEmpty()) {
                            IconButton(onClick = {
                                SoundManager.playTrack(saved.musicTrack)
                                Toast.makeText(context, "রিমিক্স বাজানো হচ্ছে... 🎶", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(
                                    imageVector = Icons.Default.VolumeUp,
                                    contentDescription = "Hear Remix",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Delete Saved Button
                        IconButton(onClick = {
                            viewModel.deleteMeme(saved.id)
                            Toast.makeText(context, "মেমটি সাকসেসফুলি ডিলিট হয়েছে!", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Local",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        // Subtitled: Favorited Meme Templates list quick edit access
        item {
            Text(
                text = "❤️ পছন্দ তালিকাভুক্ত মজার টেমপ্লেট (${favsList.size} টি)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (favsList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "পছন্দের কোনো টেমপ্লেট নেই। টেমপ্লেট কার্ডে হার্ট রিঅ্যাক্ট দিন!",
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        color = Color.Gray
                    )
                }
            }
        } else {
            val favTemplates = MemeTemplates.list.filter { t -> favsList.any { it.templateId == t.id } }
            items(favTemplates) { t ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable {
                            viewModel.selectTemplate(t)
                            Toast.makeText(context, "${t.title} এডিটরে খোলা হয়েছে!", Toast.LENGTH_SHORT).show()
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = t.emoji, fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = t.title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(text = t.category, fontSize = 9.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    
                    Icon(
                        imageVector = Icons.Default.ArrowForwardIos,
                        contentDescription = "Edit",
                        tint = Color.Gray,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

// Custom Banner supporting actual AdMob lifecycle wrapped in friendly Compose UI
@Composable
fun AdMobBanner(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.DarkGray.copy(alpha = 0.08f)),
        contentAlignment = Alignment.Center
    ) {
        // Embed Google Mobile Ads View inside AndroidView container block safely
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            factory = { context ->
                AdView(context).apply {
                    setAdSize(AdSize.BANNER)
                    adUnitId = AdMobManager.BANNER_AD_UNIT_ID
                    loadAd(AdRequest.Builder().build())
                }
            },
            update = { adView ->
                // AdView loaded
            }
        )
    }
}
