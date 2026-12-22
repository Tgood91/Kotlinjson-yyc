package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CoverageTruth
import com.example.ui.theme.AsphaltBlack
import com.example.ui.theme.AsphaltBorder
import com.example.ui.theme.AsphaltElevated
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.ChinookGold
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.HudBackdrop
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.StampedeRed
import com.example.ui.theme.SteelGrey

@Composable
fun TitleScreen(
    coverage: CoverageTruth,
    onStart: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AsphaltBlack)
            .clickable { onStart() }
            .testTag("title_tap_to_start"),
    ) {
        // Bold Grand Theft Calgary cover art
        Image(
            painter = painterResource(id = R.drawable.img_title_cover_1797910986235),
            contentDescription = "Grand Theft Calgary cover art",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        // Flat top badge strip (no gradients!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopStart)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .background(StampedeRed, RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "403 / YYC EDITION",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = ChalkWhite,
                    )
                }
                Box(
                    modifier = Modifier
                        .background(HudBackdrop, RoundedCornerShape(4.dp))
                        .border(1.dp, ChinookGold, RoundedCornerShape(4.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "🗺️ ${coverage.totalDriven}/${coverage.totalSegments} (${coverage.pctText})",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = ChinookGold,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .background(HudBackdrop, RoundedCornerShape(6.dp))
                    .border(2.dp, StampedeRed, RoundedCornerShape(6.dp))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Column {
                    Text(
                        text = "GRAND THEFT",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        letterSpacing = 3.sp,
                        color = ChinookGold,
                    )
                    Text(
                        text = "CALGARY",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 52.sp,
                        lineHeight = 48.sp,
                        letterSpacing = 2.sp,
                        color = ChalkWhite,
                    )
                }
            }
        }

        // Bottom flat asphalt call-to-action panel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(HudBackdrop, RoundedCornerShape(6.dp))
                    .border(1.dp, AsphaltBorder, RoundedCornerShape(6.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("🚗 57 Vehicles • JDM R34/280SX", style = MaterialTheme.typography.labelSmall, color = ChalkWhite)
                Text("🌲 Mill \$145/log", style = MaterialTheme.typography.labelSmall, color = ChinookGold)
                Text("🎯 Custom Gear", style = MaterialTheme.typography.labelSmall, color = SteelGrey)
            }

            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(
                    containerColor = StampedeRed,
                    contentColor = ChalkWhite,
                ),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(2.dp, ChalkWhite, RoundedCornerShape(6.dp))
                    .testTag("start_game_button"),
            ) {
                Text(
                    text = "TAP TO START • HUNTINGTON HILLS NW",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    letterSpacing = 1.2.sp,
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(AsphaltElevated)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "1 Silver = \$1 = \$0.005 eq. • Off-chain play • Zero fees",
                    fontFamily = MonoFontFamily,
                    fontSize = 10.sp,
                    color = SteelGrey,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}
