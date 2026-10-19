package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.SportsBaseball
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.SportsCricket
import androidx.compose.material.icons.filled.SportsHockey
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material.icons.filled.SportsMotorsports
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.SportsTennis
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SportType
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.LiveRed
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.StatusFilter

@Composable
fun CategoryPillStrip(
    selectedSport: SportType,
    onSportSelected: (SportType) -> Unit,
    selectedStatus: StatusFilter,
    onStatusSelected: (StatusFilter) -> Unit,
    countsByStatus: Map<StatusFilter, Int>,
    countsBySport: Map<SportType, Int>
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        // Top Horizontal Sports Icons Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SportItemBadge(
                title = "All",
                icon = Icons.Default.GridView,
                count = countsBySport[SportType.ALL] ?: 46,
                isSelected = selectedSport == SportType.ALL,
                onClick = { onSportSelected(SportType.ALL) }
            )
            SportItemBadge(
                title = "Cricket",
                icon = Icons.Default.SportsCricket,
                count = countsBySport[SportType.CRICKET] ?: 6,
                isSelected = selectedSport == SportType.CRICKET,
                onClick = { onSportSelected(SportType.CRICKET) }
            )
            SportItemBadge(
                title = "Football",
                icon = Icons.Default.SportsSoccer,
                count = countsBySport[SportType.FOOTBALL] ?: 23,
                isSelected = selectedSport == SportType.FOOTBALL,
                onClick = { onSportSelected(SportType.FOOTBALL) }
            )
            SportItemBadge(
                title = "Combat",
                icon = Icons.Default.SportsMma,
                count = countsBySport[SportType.COMBAT] ?: 5,
                isSelected = selectedSport == SportType.COMBAT,
                onClick = { onSportSelected(SportType.COMBAT) }
            )
            SportItemBadge(
                title = "Basketball",
                icon = Icons.Default.SportsBasketball,
                count = countsBySport[SportType.BASKETBALL] ?: 1,
                isSelected = selectedSport == SportType.BASKETBALL,
                onClick = { onSportSelected(SportType.BASKETBALL) }
            )
            SportItemBadge(
                title = "Motorsport",
                icon = Icons.Default.SportsMotorsports,
                count = countsBySport[SportType.MOTORSPORT] ?: 2,
                isSelected = selectedSport == SportType.MOTORSPORT,
                onClick = { onSportSelected(SportType.MOTORSPORT) }
            )
            SportItemBadge(
                title = "Hockey",
                icon = Icons.Default.SportsHockey,
                count = countsBySport[SportType.HOCKEY] ?: 3,
                isSelected = selectedSport == SportType.HOCKEY,
                onClick = { onSportSelected(SportType.HOCKEY) }
            )
            SportItemBadge(
                title = "Baseball",
                icon = Icons.Default.SportsBaseball,
                count = countsBySport[SportType.BASEBALL] ?: 3,
                isSelected = selectedSport == SportType.BASEBALL,
                onClick = { onSportSelected(SportType.BASEBALL) }
            )
            SportItemBadge(
                title = "Tennis",
                icon = Icons.Default.SportsTennis,
                count = countsBySport[SportType.TENNIS] ?: 3,
                isSelected = selectedSport == SportType.TENNIS,
                onClick = { onSportSelected(SportType.TENNIS) }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Secondary Status Filter Pills (All (46), Live (1), Upcoming (43), Finished (2))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatusPill(
                label = "All (${countsByStatus[StatusFilter.ALL] ?: 46})",
                isSelected = selectedStatus == StatusFilter.ALL,
                showCheck = true,
                onClick = { onStatusSelected(StatusFilter.ALL) }
            )
            StatusPill(
                label = "Live (${countsByStatus[StatusFilter.LIVE] ?: 1})",
                isSelected = selectedStatus == StatusFilter.LIVE,
                showCheck = false,
                isLivePill = true,
                onClick = { onStatusSelected(StatusFilter.LIVE) }
            )
            StatusPill(
                label = "Upcoming (${countsByStatus[StatusFilter.UPCOMING] ?: 43})",
                isSelected = selectedStatus == StatusFilter.UPCOMING,
                showCheck = false,
                onClick = { onStatusSelected(StatusFilter.UPCOMING) }
            )
            StatusPill(
                label = "Finished (${countsByStatus[StatusFilter.FINISHED] ?: 2})",
                isSelected = selectedStatus == StatusFilter.FINISHED,
                showCheck = false,
                onClick = { onStatusSelected(StatusFilter.FINISHED) }
            )
        }
    }
}

@Composable
fun SportItemBadge(
    title: String,
    icon: ImageVector,
    count: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag("sport_item_$title")
    ) {
        Card(
            modifier = Modifier.size(width = 64.dp, height = 56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected) Color(0xFF0F2B3E) else NavySurfaceVariant
            ),
            border = BorderStroke(
                1.5.dp,
                if (isSelected) CyanAccent else NavyBorder
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isSelected) CyanAccent else TextSecondary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) CyanAccent else TextSecondary
                    )
                )
            }
        }

        // Circular red count badge at top left / top right matching screenshot
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-4).dp, y = (-4).dp)
                .clip(CircleShape)
                .background(LiveRed)
                .padding(horizontal = 5.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = count.toString(),
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    isSelected: Boolean,
    showCheck: Boolean = false,
    isLivePill: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag("status_pill_$label"),
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) Color(0xFF0F2B3E) else NavySurface,
        border = BorderStroke(
            1.5.dp,
            if (isSelected) CyanAccent else NavyBorder
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showCheck && isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = CyanAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp,
                    color = if (isSelected) CyanAccent else TextSecondary
                )
            )
        }
    }
}
