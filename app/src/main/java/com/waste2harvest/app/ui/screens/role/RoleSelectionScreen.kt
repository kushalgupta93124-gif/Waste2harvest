package com.waste2harvest.app.ui.screens.role

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.waste2harvest.app.data.Waste2HarvestRepository
import com.waste2harvest.app.model.UserRole
import com.waste2harvest.app.ui.components.getRoleEmoji
import com.waste2harvest.app.ui.theme.*

data class RoleDetailItem(
    val role: UserRole,
    val highlights: List<String>,
    val tag: String
)

@Composable
fun RoleSelectionScreen(
    onRoleConfirmed: (UserRole) -> Unit,
    onBackClick: () -> Unit
) {
    var selectedRole by remember { mutableStateOf(Waste2HarvestRepository.currentRole.value) }

    val roleDetails = listOf(
        RoleDetailItem(
            role = UserRole.FARMER,
            highlights = listOf(
                "Buy 100% certified organic bio-fertilizers & compost",
                "Detailed N-P-K nutrient breakdown and crop suitability",
                "Doorstep farm delivery & live GPS order tracking"
            ),
            tag = "Crop Nutrition & High Yield"
        ),
        RoleDetailItem(
            role = UserRole.WASTE_PROVIDER,
            highlights = listOf(
                "Schedule pickups for kitchen scraps, crop residue & manure",
                "Earn redeemable Green Credits for every kg collected",
                "Live request tracking and instant collector assignment"
            ),
            tag = "Zero-Waste & Earn Credits"
        ),
        RoleDetailItem(
            role = UserRole.COLLECTOR,
            highlights = listOf(
                "View pending pickup requests with map routing & distance",
                "Weigh waste, record digital receipts & confirm pickup",
                "Deliver raw batches to authorized fertilizer processing units"
            ),
            tag = "Logistics & Route Hub"
        ),
        RoleDetailItem(
            role = UserRole.FERTILIZER_PRODUCER,
            highlights = listOf(
                "Track decomposition batches, moisture & heat levels",
                "Manage factory inventory and warehouse stock",
                "Publish new bio-fertilizer products directly to marketplace"
            ),
            tag = "Bio-Conversion & Factory Ops"
        ),
        RoleDetailItem(
            role = UserRole.ADMIN,
            highlights = listOf(
                "Command center KPIs: waste recycled, revenue & CO2 offset",
                "Audit waste requests, product inventory & farmer orders",
                "Full user management across all platform participants"
            ),
            tag = "Platform Command Center"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ForestGreen50)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = ForestGreen800
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Select Your Role",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = ForestGreen900
                )
                Text(
                    text = "Choose how you want to use Waste2Harvest",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 16.dp, top = 8.dp)
        ) {
            items(roleDetails) { item ->
                val isSelected = item.role == selectedRole

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { selectedRole = item.role }
                        .shadow(
                            elevation = if (isSelected) 6.dp else 1.dp,
                            shape = RoundedCornerShape(20.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) SoftCardBg else SoftCardBg.copy(alpha = 0.85f)
                    ),
                    border = if (isSelected) androidx.compose.foundation.BorderStroke(
                        2.dp,
                        ForestGreen600
                    ) else null,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) ForestGreen100 else ForestGreen50,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        Text(
                                            text = getRoleEmoji(item.role),
                                            fontSize = 22.sp
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = item.role.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) ForestGreen800 else TextPrimary
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isSelected) ForestGreen600.copy(alpha = 0.15f) else CreamBackground
                                    ) {
                                        Text(
                                            text = item.tag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) ForestGreen700 else TextSecondary,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedRole = item.role },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = ForestGreen600,
                                    unselectedColor = TextMuted
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Role Key Highlights
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) ForestGreen50.copy(alpha = 0.6f) else CreamBackground)
                                .padding(10.dp)
                        ) {
                            item.highlights.forEach { highlight ->
                                Row(
                                    modifier = Modifier.padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = if (isSelected) ForestGreen600 else ForestGreen400,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .padding(top = 2.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = highlight,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Proceed Button
        Surface(
            color = SoftCardBg,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Button(
                    onClick = {
                        Waste2HarvestRepository.switchRole(selectedRole)
                        onRoleConfirmed(selectedRole)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ForestGreen800,
                        contentColor = White
                    )
                ) {
                    Text(
                        text = "Enter Dashboard as ${selectedRole.displayName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
