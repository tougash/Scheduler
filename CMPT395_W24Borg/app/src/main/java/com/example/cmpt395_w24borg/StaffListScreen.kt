package com.example.cmpt395_w24borg

import android.content.Context
import android.graphics.drawable.Icon
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.cmpt395_w24borg.objects.StaffMember

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffListScreen(navController: NavController, context: Context) {
    lateinit var staffList: List<StaffMember>
    staffList = ArrayList<StaffMember>()
    val dbHelper: DatabaseHelper = DatabaseHelper(context)
    staffList = dbHelper.readStaffTable()!!

    // the scaffolding aligns the top banner with the rest of the content that'll be on the screen
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = {
                    Text(
                        text = "Staff",
                        fontSize = 30.sp
                    )
                }
            )
        },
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
                EmployeeCard(staffName = staffList[index].name, staffId = staffList[index].id, navController = navController)
            }
        }
    }
}

@Composable
// displays an employee
private fun EmployeeCard(
    staffName: String,
    staffId: Int,
    navController: NavController
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        shape = RectangleShape,
        border = BorderStroke(1.dp, Color.Gray)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        )

        {
            Text(
                text = staffName,
                fontSize = 25.sp,
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(16.dp),
                textAlign = TextAlign.Start
            )
            // when this button is clicked, it leads to the edit screen for that employee
            Button(
                onClick = { navController.navigate("${Screen.EmployeeEditScreen.route}/$staffId") },
                modifier = Modifier
                    .padding(end = 16.dp)
            ) {
                Icon(
                    Icons.Rounded.Edit,
                    contentDescription = "Edit")
            }
        }
    }
}