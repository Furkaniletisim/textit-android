package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AccessoryStyle
import com.example.model.AvatarConfig
import com.example.model.AvatarMood
import com.example.model.BrowStyle
import com.example.model.EyeStyle
import com.example.model.FaceShape
import com.example.model.HairStyle
import com.example.model.MouthStyle
import com.example.model.UserProfile
import com.example.ui.components.AvatarArtwork
import com.example.ui.components.AvatarMoodSticker
import com.example.ui.components.parseHexColor
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberBlueContainer
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElevatedCard
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.MatteBlack
import com.example.ui.theme.SubtleBorder

private enum class AvatarTab(val label: String) {
    SKIN("Skin"),
    FACE("Face"),
    HAIR("Hair"),
    EYES("Eyes"),
    MOUTH("Mouth"),
    EXTRAS("Extras"),
    OUTFIT("Outfit"),
    BACKDROP("Backdrop")
}

private val SkinSwatches = listOf("#F4D6C1", "#F0C9A9", "#E0B18F", "#D9A47F", "#C98E67", "#B97D56", "#A96F49", "#8A5638", "#653B24")
private val HairColors = listOf("#141418", "#2B1E1A", "#5A3825", "#A46B39", "#E1B866", "#3B62FF", "#00D4FF", "#A855F7", "#FF4F79")
private val EyeColors = listOf("#00D4FF", "#65E8FF", "#6AD98B", "#FFB454", "#B56BFF", "#FF7CA3", "#4B3621", "#22242E")
private val OutfitColors = listOf("#00B8DE", "#A855F7", "#FF6B35", "#22C58B", "#FF4F79", "#3B62FF", "#1F212B", "#EAB308")
private val Backdrops = listOf(
    "#0A3647" to "#151520",
    "#2D1842" to "#12131B",
    "#3B1D14" to "#14141A",
    "#0D352B" to "#12131A",
    "#1E2240" to "#111218",
    "#3A1826" to "#121319",
    "#1A1C24" to "#0B0B0D",
    "#004C66" to "#1D0E30"
)

@Composable
fun AvatarBuilderScreen(
    currentUser: UserProfile,
    onRandomize: () -> AvatarConfig,
    onSave: (AvatarConfig) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.activity.compose.BackHandler(onBack = onBack)
    var draft by remember(currentUser.avatar) { mutableStateOf(currentUser.avatar) }
    var activeTab by remember { mutableStateOf(AvatarTab.HAIR) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(DeepObsidian),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 14.dp, bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material3.IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("avatar_back_button")
                ) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to profile",
                        tint = InkPrimary
                    )
                }
                Spacer(Modifier.width(4.dp))
                Column {
                    Text("Edit Avatar", style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                    Text("${currentUser.username} • Shown on your profile & stickers", style = MaterialTheme.typography.bodySmall, color = InkSecondary)
                }
            }

            Spacer(Modifier.height(16.dp))

            // Hero Preview Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(CharcoalSurface)
                    .border(1.dp, SubtleBorder, RoundedCornerShape(26.dp))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AvatarArtwork(
                        config = draft,
                        circular = false,
                        modifier = Modifier
                            .size(196.dp)
                            .border(2.dp, CyberBlue.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { draft = onRandomize() },
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier.testTag("avatar_randomize_button")
                        ) {
                            Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = InkPrimary, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Randomize", color = InkPrimary)
                        }
                        Button(
                            onClick = { onSave(draft) },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = MatteBlack),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("avatar_save_button")
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Save Avatar", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Category Tabs
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(AvatarTab.entries) { tab ->
                    val selected = activeTab == tab
                    Box(
                        modifier = Modifier
                            .testTag("avatar_tab_${tab.name.lowercase()}")
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (selected) CyberBlue else CharcoalSurface)
                            .border(1.dp, if (selected) CyberBlue else SubtleBorder, RoundedCornerShape(999.dp))
                            .clickable { activeTab = tab }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MatteBlack else InkSecondary
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Options Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(CharcoalSurface)
                    .border(1.dp, SubtleBorder, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (activeTab) {
                    AvatarTab.SKIN -> {
                        OptionLabel("SKIN TONE")
                        SwatchGrid(SkinSwatches, draft.skinTone) { draft = draft.copy(skinTone = it) }
                    }
                    AvatarTab.FACE -> {
                        OptionLabel("FACE SHAPE")
                        ChipOptions(FaceShape.entries, draft.faceShape, { it.label }) { draft = draft.copy(faceShape = it) }
                    }
                    AvatarTab.HAIR -> {
                        OptionLabel("HAIRSTYLE")
                        ChipOptions(HairStyle.entries, draft.hairStyle, { it.label }) { draft = draft.copy(hairStyle = it) }
                        OptionLabel("HAIR COLOR")
                        SwatchGrid(HairColors, draft.hairColor) { draft = draft.copy(hairColor = it) }
                    }
                    AvatarTab.EYES -> {
                        OptionLabel("EYE STYLE")
                        ChipOptions(EyeStyle.entries, draft.eyeStyle, { it.label }) { draft = draft.copy(eyeStyle = it) }
                        OptionLabel("EYEBROWS")
                        ChipOptions(BrowStyle.entries, draft.browStyle, { it.label }) { draft = draft.copy(browStyle = it) }
                        OptionLabel("EYE COLOR")
                        SwatchGrid(EyeColors, draft.eyeColor) { draft = draft.copy(eyeColor = it) }
                    }
                    AvatarTab.MOUTH -> {
                        OptionLabel("EXPRESSION")
                        ChipOptions(MouthStyle.entries, draft.mouthStyle, { it.label }) { draft = draft.copy(mouthStyle = it) }
                    }
                    AvatarTab.EXTRAS -> {
                        OptionLabel("GLASSES & ACCESSORIES")
                        ChipOptions(AccessoryStyle.entries, draft.accessory, { it.label }) { draft = draft.copy(accessory = it) }
                    }
                    AvatarTab.OUTFIT -> {
                        OptionLabel("HOODIE COLOR")
                        SwatchGrid(OutfitColors, draft.outfitColor) { draft = draft.copy(outfitColor = it) }
                    }
                    AvatarTab.BACKDROP -> {
                        OptionLabel("BACKGROUND GRADIENT")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Backdrops.take(4).forEach { (s, e) ->
                                BackdropTile(s, e, draft.backgroundStart == s) {
                                    draft = draft.copy(backgroundStart = s, backgroundEnd = e)
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Backdrops.drop(4).forEach { (s, e) ->
                                BackdropTile(s, e, draft.backgroundStart == s) {
                                    draft = draft.copy(backgroundStart = s, backgroundEnd = e)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Auto-Generated Mood Stickers preview strip
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "AUTO-GENERATED MOOD STICKERS",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = InkTertiary
                )
            }
            Spacer(Modifier.height(10.dp))
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(AvatarMood.entries) { mood ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AvatarMoodSticker(config = draft, mood = mood, size = 78.dp)
                        Spacer(Modifier.height(4.dp))
                        Text(mood.label, style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
        color = CyberBlue
    )
}

@Composable
private fun SwatchGrid(
    colors: List<String>,
    selectedHex: String,
    onPick: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(colors) { hex ->
            val selected = hex.equals(selectedHex, ignoreCase = true)
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(parseHexColor(hex))
                    .border(
                        width = if (selected) 3.dp else 1.dp,
                        color = if (selected) CyberBlue else Color.White.copy(alpha = 0.2f),
                        shape = CircleShape
                    )
                    .clickable { onPick(hex) },
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun <T> ChipOptions(
    items: List<T>,
    selected: T,
    label: (T) -> String,
    onPick: (T) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items) { item ->
            val isSelected = item == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) CyberBlueContainer else ElevatedCard)
                    .border(1.5.dp, if (isSelected) CyberBlue else SubtleBorder, RoundedCornerShape(12.dp))
                    .clickable { onPick(item) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    label(item),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) CyberBlue else InkPrimary
                )
            }
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.BackdropTile(
    startHex: String,
    endHex: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(parseHexColor(startHex), parseHexColor(endHex))))
            .border(if (selected) 2.5.dp else 1.dp, if (selected) CyberBlue else SubtleBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    )
}
