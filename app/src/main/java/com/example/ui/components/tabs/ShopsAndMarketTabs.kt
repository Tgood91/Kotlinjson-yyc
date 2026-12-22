package com.example.ui.components.tabs

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.ShopWeaponCatalog
import com.example.data.model.MarketCommodity
import com.example.ui.GameUiState
import com.example.ui.theme.AsphaltBlack
import com.example.ui.theme.AsphaltBorder
import com.example.ui.theme.AsphaltElevated
import com.example.ui.theme.AsphaltPanel
import com.example.ui.theme.BowCyan
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.ChinookGold
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PrairieEmerald
import com.example.ui.theme.StampedeRed
import com.example.ui.theme.SteelGrey
import java.util.Locale

@Composable
fun ShopsTabContent(
    ui: GameUiState,
    onBuyItem: (String) -> Unit,
    onSetGps: (Float, Float, String) -> Unit,
) {
    var selectedShopId by remember { mutableStateOf("tanaz_tummy") }
    val activeShop = ShopWeaponCatalog.shops.firstOrNull { it.id == selectedShopId } ?: ShopWeaponCatalog.shops.first()
    val items = ui.shopItems.filter { it.shopId == selectedShopId }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Standalone Shops SDK selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            for (shop in ShopWeaponCatalog.shops) {
                val active = shop.id == selectedShopId
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (active) shop.accent else AsphaltElevated)
                        .border(1.dp, if (active) ChalkWhite else AsphaltBorder, RoundedCornerShape(4.dp))
                        .clickable { selectedShopId = shop.id }
                        .padding(horizontal = 9.dp, vertical = 6.dp)
                        .testTag("shop_${shop.id}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${shop.emoji} ${shop.name}",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = if (active && (shop.accent == ChinookGold || shop.accent == PrairieEmerald)) AsphaltBlack else ChalkWhite,
                    )
                }
            }
        }

        // Shop header + 80% Restock Rule banner + GPS pin
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(AsphaltBlack, RoundedCornerShape(6.dp))
                .border(1.dp, activeShop.accent, RoundedCornerShape(6.dp))
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${activeShop.emoji} ${activeShop.name}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = activeShop.accent)
                Text("${activeShop.subtitle} • ⏱️ ${ui.epoch.shortLabel} (${ui.epoch.countdownText})", fontFamily = MonoFontFamily, fontSize = 8.sp, color = SteelGrey)
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(4.dp))
                    .background(AsphaltElevated)
                    .clickable { onSetGps(activeShop.worldX, activeShop.worldY, activeShop.name) }
                    .padding(horizontal = 8.dp, vertical = 5.dp),
            ) {
                Text("GPS ▶", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = BowCyan)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth().height(235.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(items, key = { it.id }) { item ->
                val stockPct = item.currentStock.toFloat() / item.maxStock.coerceAtLeast(1)
                val pegUsdc = String.format(Locale.US, "%.2f", item.priceSilver * ShopWeaponCatalog.SILVER_USDC_PEG)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AsphaltPanel, RoundedCornerShape(6.dp))
                        .border(1.dp, AsphaltBorder, RoundedCornerShape(6.dp))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("${item.emoji} ${item.name}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = ChalkWhite)
                        Text(item.description, fontFamily = MonoFontFamily, fontSize = 9.sp, color = SteelGrey)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            LinearProgressIndicator(
                                progress = { stockPct },
                                color = if (stockPct <= 0.35f) StampedeRed else PrairieEmerald,
                                trackColor = AsphaltElevated,
                                modifier = Modifier.width(68.dp).height(5.dp).clip(RoundedCornerShape(2.dp)),
                            )
                            Text(
                                text = "Stock ${item.currentStock}/${item.maxStock} (80% auto-restock)",
                                fontFamily = MonoFontFamily,
                                fontSize = 8.sp,
                                color = ChinookGold,
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (item.paymentMode == "BANK") BowCyan else PrairieEmerald)
                                .clickable { onBuyItem(item.id) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("buy_item_${item.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("\$${item.priceSilver} ${item.paymentMode.take(4)}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = AsphaltBlack)
                        }
                        Text("≈ \$$pegUsdc ref", fontFamily = MonoFontFamily, fontSize = 8.sp, color = SteelGrey)
                    }
                }
            }
        }
    }
}

@Composable
fun MarketTabContent(
    ui: GameUiState,
    onBuyCommodity: (String) -> Unit,
    onSellCommodity: (String) -> Unit,
) {
    val portfolioVal = ui.marketCommodities.sumOf { it.currentPrice * it.ownedQty }
    val pegTotal = String.format(Locale.US, "%.2f", (ui.bankSilver + ui.cash + portfolioVal) * ShopWeaponCatalog.SILVER_USDC_PEG)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // .marketplace Economy Banner — exact peg, 0 hidden fees, 0 spread
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AsphaltBlack, RoundedCornerShape(6.dp))
                .border(1.dp, PrairieEmerald, RoundedCornerShape(6.dp))
                .padding(8.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("📈 .MARKETPLACE EXCHANGE", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = PrairieEmerald)
                Text("0 FEE • 0 SPREAD", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = ChinookGold)
            }
            Text(
                text = "1 Silver = \$1 = \$0.005 eq. • ⏱️ ${ui.epoch.shortLabel} (${ui.epoch.countdownText}) • Net ≈ \$$pegTotal",
                fontFamily = MonoFontFamily,
                fontSize = 8.sp,
                color = SteelGrey,
            )
            Text(
                text = "Portfolio Cargo Value: \$$portfolioVal Silver",
                fontFamily = MonoFontFamily,
                fontSize = 9.sp,
                color = ChalkWhite,
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth().height(245.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(ui.marketCommodities, key = { it.id }) { c ->
                CommodityRow(c, onBuy = { onBuyCommodity(c.id) }, onSell = { onSellCommodity(c.id) })
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AsphaltBlack, RoundedCornerShape(6.dp))
                        .border(1.dp, AsphaltBorder, RoundedCornerShape(6.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text("RECEIPT LEDGER (OFF-CHAIN TESTNET SIM)", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = ChinookGold)
                    for (entry in ui.ledger.take(5)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${entry.channel} • ${entry.label}", fontFamily = MonoFontFamily, fontSize = 8.sp, color = SteelGrey, maxLines = 1)
                            Text(
                                text = "${if (entry.deltaSilver >= 0) "+" else ""}\$${entry.deltaSilver}",
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 8.sp,
                                color = if (entry.deltaSilver >= 0) PrairieEmerald else StampedeRed,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommodityRow(
    c: MarketCommodity,
    onBuy: () -> Unit,
    onSell: () -> Unit,
) {
    val delta = c.currentPrice - c.previousPrice
    val trendColor = if (delta >= 0) PrairieEmerald else StampedeRed
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AsphaltPanel, RoundedCornerShape(6.dp))
            .border(1.dp, AsphaltBorder, RoundedCornerShape(6.dp))
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("${c.emoji} ${c.name}", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = ChalkWhite)
            Text("Owned: ${c.ownedQty} • Base \$${c.basePrice}", fontFamily = MonoFontFamily, fontSize = 8.sp, color = SteelGrey)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "\$${c.currentPrice} ${if (delta >= 0) "▲ +$delta" else "▼ $delta"}",
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = trendColor,
                )
                // Mini crisp flat sparkline
                SparklineCanvas(c.history, trendColor, Modifier.width(60.dp).height(16.dp))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(4.dp))
                    .background(BowCyan)
                    .clickable { onBuy() }
                    .padding(horizontal = 9.dp, vertical = 6.dp)
                    .testTag("mkt_buy_${c.id}"),
            ) {
                Text("BUY", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = AsphaltBlack)
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (c.ownedQty > 0) PrairieEmerald else AsphaltElevated)
                    .clickable(enabled = c.ownedQty > 0) { onSell() }
                    .padding(horizontal = 9.dp, vertical = 6.dp)
                    .testTag("mkt_sell_${c.id}"),
            ) {
                Text("SELL", fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = if (c.ownedQty > 0) AsphaltBlack else SteelGrey)
            }
        }
    }
}

@Composable
private fun SparklineCanvas(values: List<Int>, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        if (values.size < 2) return@Canvas
        val minV = values.minOrNull()?.toFloat() ?: 0f
        val maxV = (values.maxOrNull()?.toFloat() ?: 1f).coerceAtLeast(minV + 1f)
        val stepX = size.width / (values.size - 1).coerceAtLeast(1)
        for (i in 0 until values.size - 1) {
            val y1 = size.height - ((values[i] - minV) / (maxV - minV)) * size.height
            val y2 = size.height - ((values[i + 1] - minV) / (maxV - minV)) * size.height
            drawLine(color, Offset(i * stepX, y1), Offset((i + 1) * stepX, y2), strokeWidth = 2f)
        }
    }
}
