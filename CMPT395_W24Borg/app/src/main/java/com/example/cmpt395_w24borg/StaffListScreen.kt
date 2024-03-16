package com.example.cmpt395_w24borg

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material.IconButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.cmpt395_w24borg.objects.StaffMember

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffListScreen(
    navController: NavController,
    staffList:List<StaffMember>
) {

    // the scaffolding aligns the top banner with the rest of the content that'll be on the screen
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                title = {
                    Text(
                        text = "Staff",
                        fontSize = 30.sp,
                        modifier = Modifier.padding(8.dp)
                    )
                },
                actions = {
                    IconButton(
                        onClick = { navController.navigate(Screen.StaffEditScreen.route, null) },
                        modifier = Modifier
                            .padding(end = 25.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PersonAdd,
                            contentDescription = "Add Staff",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            )
        },
        bottomBar = {
            BottomAppBar(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .height(55.dp)
            ) {
                BottomNavigation(
                    backgroundColor = Color.Transparent,
                    elevation = 0.dp
                ) {
                    BottomNavigationItem(
                        icon = {
                            Icon(
                                Icons.Filled.Groups,
                                contentDescription = "Staff",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        },
                        label = {
                            Text(
                                text = "Staff",
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        },
                        selected = true,
                        enabled = false,
                        onClick = {
                            navController.navigate(Screen.StaffListScreen.route) {
                                popUpTo(navController.graph.startDestinationRoute!!)
                                launchSingleTop = true
                            }
                        },
                        selectedContentColor = Color.Black
                    )
                    BottomNavigationItem(
                        icon = {
                            Icon(
                                Icons.Outlined.CalendarMonth,
                                contentDescription = "Calendar",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        },
                        label = {
                            Text(
                                text = "Schedule",
                                color = MaterialTheme.colorScheme.secondary
                            )
                        },
                        selected = navController.currentDestination?.route == Screen.CalendarScreen.route,
                        onClick = {
                            navController.navigate(Screen.CalendarScreen.route) {
                                popUpTo(navController.graph.startDestinationRoute!!)
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        // main content goes here
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(5.dp)
        ) {
            // iterates through the names in staffList
            itemsIndexed(staffList) { index, item ->
                StaffCard(
                    staffMemberToShow = staffList[index],
                    staffId = staffList[index].id,
                    navController = navController
                )
            }
        }
    }
}

private fun ResizeCard(text: String): Int
{
    var cardHeight = 75

    if (text.length > 30 && text.length < 50) {
        cardHeight = 100
    } else if (text.length > 50 && text.length < 70) {
        cardHeight = 110
    } else if (text.length > 70 && text.length < 90) {
        cardHeight = 150
    } else if (text.length > 90 && text.length < 110) {
        cardHeight = 170
    } else if (text.length > 110 && text.length < 150) {
        cardHeight = 200
    } else if (text.length > 150 && text.length <= 200) {
        cardHeight = 230
    }
    else {
        cardHeight = cardHeight
    }

    return cardHeight
}

@Composable
// displays a staff member
private fun StaffCard(
    staffMemberToShow: StaffMember,
    staffId: Int,
    navController: NavController
) {
    // Card will be grey if staff is inactive
    val containerColorToUse: Color = when (staffMemberToShow.status) {
        "inactive" -> MaterialTheme.colorScheme.outlineVariant
        else -> MaterialTheme.colorScheme.tertiaryContainer
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = containerColorToUse
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(ResizeCard("${staffMemberToShow.fName} \"${staffMemberToShow.pName}\" ${staffMemberToShow.lName}").dp)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        shape = RectangleShape
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)
                //.wrapContentWidth()
        ) {
            Text(
                text = "${staffMemberToShow.fName} \"${staffMemberToShow.pName}\" ${staffMemberToShow.lName}",
                fontSize = 21.sp,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Start,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
            // when this button is clicked, it leads to the edit screen for that employee
            Button(
                onClick = { navController.navigate("${Screen.StaffEditScreen.route}/$staffId") },
                colors = ButtonDefaults.buttonColors(containerColorToUse)
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit",
                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }
}