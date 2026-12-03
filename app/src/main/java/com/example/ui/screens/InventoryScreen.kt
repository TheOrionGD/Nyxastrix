package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.InventoryItem
import com.example.domain.model.ItemCategory
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun InventoryScreen(
    items: List<InventoryItem>,
    credits: Int,
    onToggleEquip: (itemId: String, equip: Boolean) -> Unit,
    onUpgradeItem: (itemId: String) -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<ItemCategory?>(null) }
    var itemToUpgrade by remember { mutableStateOf<InventoryItem?>(null) }
    val glass = LocalGlassColors.current

    val filteredItems = if (selectedCategory == null) items else items.filter { it.category == selectedCategory }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        NyxTopBar(
            title = "TACTICAL INVENTORY",
            credits = credits,
            onBackClick = onBack
        )

        // FILTER CHIPS (ALL, EQUIPMENT, CHIPS, TOOLS, KEYS)
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                val isAllSelected = selectedCategory == null
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isAllSelected) glass.primaryAccent else glass.surface)
                        .border(1.dp, if (isAllSelected) glass.borderHighlight else glass.border, RoundedCornerShape(8.dp))
                        .clickable { selectedCategory = null }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "ALL ITEMS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (isAllSelected) glass.buttonText else glass.textSecondary
                        )
                    )
                }
            }
            items(ItemCategory.values()) { cat ->
                val isSelected = cat == selectedCategory
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) glass.primaryAccent else glass.surface)
                        .border(1.dp, if (isSelected) glass.borderHighlight else glass.border, RoundedCornerShape(8.dp))
                        .clickable { selectedCategory = cat }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = cat.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) glass.buttonText else glass.textSecondary
                        )
                    )
                }
            }
        }

        // ITEMS LIST
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            items(filteredItems) { item ->
                InventoryItemCard(
                    item = item,
                    canUpgrade = credits >= item.upgradeCost,
                    onToggleEquip = { onToggleEquip(item.id, !item.isEquipped) },
                    onUpgradeClick = { itemToUpgrade = item }
                )
            }
        }

        // UPGRADE MODAL
        itemToUpgrade?.let { item ->
            AlertDialog(
                onDismissRequest = { itemToUpgrade = null },
                containerColor = glass.surface,
                titleContentColor = glass.primaryAccent,
                textContentColor = glass.textSecondary,
                title = { Text("UPGRADE ${item.name.uppercase()}", fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, color = glass.primaryAccent) },
                text = {
                    Column {
                        Text(item.description, fontFamily = ShareTechMonoFontFamily, color = glass.textSecondary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Next Tier: Level ${item.upgradeLevel + 1}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, fontWeight = FontWeight.Bold, color = glass.secondaryAccent)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Cost: ${item.upgradeCost} Credits (Current: $credits)",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, color = glass.primaryAccent)
                        )
                    }
                },
                confirmButton = {
                    NyxButton(
                        text = "CONFIRM OVERCLOCK",
                        onClick = {
                            onUpgradeItem(item.id)
                            itemToUpgrade = null
                        },
                        variant = NyxButtonVariant.SUCCESS,
                        enabled = credits >= item.upgradeCost
                    )
                },
                dismissButton = {
                    NyxButton(
                        text = "CANCEL",
                        onClick = { itemToUpgrade = null },
                        variant = NyxButtonVariant.GHOST
                    )
                }
            )
        }
    }
}

@Composable
fun InventoryItemCard(
    item: InventoryItem,
    canUpgrade: Boolean,
    onToggleEquip: () -> Unit,
    onUpgradeClick: () -> Unit
) {
    val glass = LocalGlassColors.current
    val borderColor = if (item.isEquipped) glass.primaryAccent.copy(alpha = 0.6f) else glass.border

    NyxElevatedCard(borderColor = borderColor) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(end = 8.dp)
            ) {
                Text(
                    text = item.name.uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = glass.textPrimary
                    ),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                if (item.upgradeLevel > 1) {
                    Spacer(modifier = Modifier.width(6.dp))
                    NyxBadge(text = "+${item.upgradeLevel}", color = glass.primaryAccent)
                }
            }
            RarityBadge(rarity = item.rarity)
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = item.description,
            style = MaterialTheme.typography.bodyMedium.copy(color = glass.textSecondary)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "BOOST: ${item.effectDescription}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = glass.secondaryAccent
                )
            )
            Text(
                text = "+${item.statBoostValue} ${item.statBoostType.name}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = glass.primaryAccent
                )
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            NyxButton(
                text = if (item.isEquipped) "UNEQUIP" else "EQUIP DECK",
                onClick = onToggleEquip,
                variant = if (item.isEquipped) NyxButtonVariant.GHOST else NyxButtonVariant.PRIMARY,
                modifier = Modifier.weight(1f)
            )
            NyxButton(
                text = "OVERCLOCK (${item.upgradeCost} CR)",
                onClick = onUpgradeClick,
                variant = NyxButtonVariant.WARNING,
                enabled = canUpgrade,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
