package com.example.labweek09

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.labweek09.ui.theme.LAB_WEEK_09Theme
import com.example.labweek09.ui.theme.OnBackgroundTitleText
import com.example.labweek09.ui.theme.OnBackgroundItemText
import com.example.labweek09.ui.theme.PrimaryTextButton
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.net.URLEncoder
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LAB_WEEK_09Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    App(navController = navController)
                }
            }
        }
    }
}

// Declare a data class called Student
data class Student(
    var name: String
)

// Here, we create a composable function called App
// This will be the root composable of the app
@Composable
fun App(navController: NavHostController) {
    // Here, we use NavHost to create a navigation graph
    // We pass the navController as a parameter
    // We also set the startDestination to "home"
    // This means that the app will start with the Home composable
    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        // Here, we create a route called "home"
        // We pass the Home composable as a parameter
        // This means that when the app navigates to "home",
        // the Home composable will be displayed
        composable("home") {
            // Here, we pass a lambda function that navigates to "resultContent"
            // and pass the listData as JSON parameter
            Home { jsonData ->
                // Encode JSON to make it URL safe
                val encodedJson = URLEncoder.encode(jsonData, StandardCharsets.UTF_8.toString())
                navController.navigate("resultContent/?listData=$encodedJson")
            }
        }

        // Here, we create a route called "resultContent"
        // We pass the ResultContent composable as a parameter
        // This means that when the app navigates to "resultContent",
        // the ResultContent composable will be displayed
        // You can also define arguments for the route
        // Here, we define a String argument called "listData"
        // We use navArgument to define the argument
        // We use NavType.StringType to define the type of the argument
        composable(
            "resultContent/?listData={listData}",
            arguments = listOf(navArgument("listData") {
                type = NavType.StringType
            })
        ) {
            // Here, we get the JSON string and decode it
            val encodedJson = it.arguments?.getString("listData").orEmpty()
            val jsonData = URLDecoder.decode(encodedJson, StandardCharsets.UTF_8.toString())

            // Here, we pass the JSON to the ResultContent composable
            ResultContent(jsonData)
        }
    }
}

@Composable
fun Home(
    navigateFromHomeToResult: (String) -> Unit
) {
    // Here, we create a mutable state list of Student
    // We use remember to make the list remember its value
    // This is so that the list won't be recreated when the composable recomposes
    // We use mutableStateListOf to make the list mutable
    // This is so that we can add or remove items from the list
    val listData = remember {
        mutableStateListOf(
            Student("Tanu"),
            Student("Tina"),
            Student("Tono")
        )
    }

    // Here, we create a mutable state of Student
    // This is so that we can get the value of the input field
    var inputField = remember { mutableStateOf(Student("")) }

    // We call the HomeContent composable
    // Here, we pass:
    // listData to show the list of items inside HomeContent
    // inputField to show the input field value inside HomeContent
    // A lambda function to update the value of the inputField
    // A lambda function to add the inputField to the listData
    // A lambda function to navigate to ResultContent with JSON
    HomeContent(
        listData,
        inputField.value,
        { input -> inputField.value = inputField.value.copy(name = input) },
        {
            if (inputField.value.name.isNotBlank()) {
                listData.add(inputField.value)
                inputField.value = Student("")
            }
        },
        {
            // Convert list to JSON using Moshi
            val moshi = Moshi.Builder()
                .add(KotlinJsonAdapterFactory())
                .build()

            val listType = Types.newParameterizedType(List::class.java, Student::class.java)
            val adapter = moshi.adapter<List<Student>>(listType)
            val json = adapter.toJson(listData.toList())

            navigateFromHomeToResult(json)
        }
    )
}

// Here, we create a composable function called HomeContent
// HomeContent is used to display the content of the Home composable
@Composable
fun HomeContent(
    listData: SnapshotStateList<Student>,
    inputField: Student,
    onInputValueChange: (String) -> Unit,
    onButtonClick: () -> Unit,
    navigateFromHomeToResult: () -> Unit
) {
    // Here, we use LazyColumn to display a list of items lazily
    LazyColumn {
        // Here, we use item to display an item inside the LazyColumn
        item {
            Column(
                // Modifier.padding(16.dp) is used to add padding to the Column
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxSize(),
                // Alignment.CenterHorizontally is used to align the Column horizontally
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Here, we call the OnBackgroundTitleText UI Element
                OnBackgroundTitleText(
                    text = stringResource(id = R.string.enter_item)
                )

                // Here, we use TextField to display a text input field
                TextField(
                    // Set the value of the input field
                    value = inputField.name,
                    // Set the keyboard type of the input field
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text
                    ),
                    // Set what happens when the value of the input field changes
                    onValueChange = {
                        // Here, we call the onInputValueChange lambda function
                        // and pass the value of the input field as a parameter
                        // This is so that we can update the value of the inputField
                        onInputValueChange(it)
                    }
                )

                // Here, we use Row to display buttons horizontally
                Row {
                    // Here, we call the PrimaryTextButton UI Element for Submit
                    PrimaryTextButton(
                        text = stringResource(id = R.string.button_click)
                    ) {
                        onButtonClick()
                    }

                    // Here, we call the PrimaryTextButton UI Element for Finish/Navigate
                    PrimaryTextButton(
                        text = stringResource(id = R.string.button_navigate)
                    ) {
                        navigateFromHomeToResult()
                    }
                }
            }
        }

        // Here, we use items to display a list of items inside the LazyColumn
        // This is the RecyclerView replacement
        // We pass the listData as a parameter
        items(listData) { item ->
            Column(
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Here, we call the OnBackgroundItemText UI Element
                OnBackgroundItemText(text = item.name)
            }
        }
    }
}

@Composable
@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
fun PreviewHome() {
    LAB_WEEK_09Theme {
        HomeContent(
            listData = remember { mutableStateListOf(Student("Tanu"), Student("Tina"), Student("Tono")) },
            inputField = Student(""),
            onInputValueChange = {},
            onButtonClick = {},
            navigateFromHomeToResult = {}
        )
    }
}

// Here, we create a composable function called ResultContent
// ResultContent accepts a JSON String parameter from the Home composable
// Parse the JSON and display it using LazyColumn
@Composable
fun ResultContent(jsonData: String) {
    // Parse JSON to List<Student> using Moshi
    val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    val listType = Types.newParameterizedType(List::class.java, Student::class.java)
    val adapter = moshi.adapter<List<Student>>(listType)

    // Parse JSON, if failed return empty list
    val studentList = try {
        adapter.fromJson(jsonData) ?: emptyList()
    } catch (e: Exception) {
        emptyList()
    }

    // Display using LazyColumn
    LazyColumn(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Title
        item {
            OnBackgroundTitleText(text = "Result List")
        }

        // Display each student
        items(studentList) { student ->
            Column(
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OnBackgroundItemText(text = student.name)
            }
        }

        // Show total count
        item {
            Column(
                modifier = Modifier.padding(top = 16.dp)
            ) {
                OnBackgroundItemText(text = "Total: ${studentList.size} students")
            }
        }
    }
}