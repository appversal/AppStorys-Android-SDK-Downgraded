@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.carousal

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.carousal.deeplink.DeepLinkRouter
import com.example.carousal.deeplink.LoginScreen
import com.example.carousal.deeplink.OffersScreen
import com.example.carousal.deeplink.PayTab
import com.example.carousal.deeplink.ProductScreen
import com.example.carousal.deeplink.ProfileScreen
import com.example.carousal.deeplink.Routes
import com.example.carousal.deeplink.TestGuideScreen
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.appversal.appstorys.utils.appstorys
import com.example.carousal.ui.theme.CarousalTheme
import kotlinx.coroutines.launch
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.AnnotatedString
import android.widget.Toast
import androidx.compose.foundation.layout.width
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import com.appversal.appstorys.ui.scratchcard.CardScratch
import kotlinx.coroutines.delay
// import android.Manifest   // NOTIFICATIONS DISABLED
// import android.content.pm.PackageManager   // NOTIFICATIONS DISABLED
import android.os.Build
// import androidx.activity.compose.rememberLauncherForActivityResult   // NOTIFICATIONS DISABLED
// import androidx.activity.result.contract.ActivityResultContracts   // NOTIFICATIONS DISABLED
// import androidx.core.content.ContextCompat   // NOTIFICATIONS DISABLED


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Only a fresh launch carries a new link. After rotation or process death the
        // NavHost restores its own back stack, and re-handling would open the link twice.
        if (savedInstanceState == null) handleIntent(intent)
        setContent {
            CarousalTheme {
                Box {
                    MyApp()
                }
            }
        }
    }

    // launchMode="singleTask": a link that arrives while the app is open lands here,
    // not in onCreate of a second MainActivity.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_VIEW) return
        // Reopening from Recents replays the intent that first started the task.
        if (intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0) return
        val link = intent.dataString ?: return
        (application as App).openLink(link, source = "intent")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyApp() {
    val context = LocalContext.current
    val app = LocalContext.current.applicationContext as App
    val navController = rememberNavController()

    // RequestNotificationPermission()   // NOTIFICATIONS DISABLED

    var isPresented by remember { mutableStateOf(false) }

    // The single consumer of every link: CTAs from the SDK, adb, the browser, other apps.
    LaunchedEffect(navController) {
        app.pendingLinks.collect { request ->
            DeepLinkRouter.open(navController, context, request, app.isLoggedIn.value)
        }
    }

    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val selectedTab = if (currentRoute == Routes.PAY) 1 else 0

    var edgeToEdgePadding by remember { mutableStateOf(PaddingValues()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color(0xFFFAF8F9),

            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.topbar),
                                contentDescription = "App Logo",
                                modifier = Modifier
                                    .height(56.dp),
                                contentScale = ContentScale.Fit
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF0752ad),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                )
            },


            bottomBar = {
                BottomNavigationBar(selectedTab) { newIndex ->
                    navController.navigate(if (newIndex == 0) Routes.HOME else "pay?tab=cashbook") {
                        popUpTo(Routes.HOME)
                        launchSingleTop = true
                    }
                }
            }
        ) { innerPadding ->
            edgeToEdgePadding = innerPadding
            NavHost(navController = navController, startDestination = Routes.HOME) {
                composable(Routes.HOME) {
                    HomeScreen(
                        innerPadding,
                        isPresented = isPresented,
                        onIsPresentedChange = { isPresented = it },
                        onOpenGuide = { navController.navigate(Routes.GUIDE) { launchSingleTop = true } }
                    )
                }
                composable(Routes.GUIDE) { TestGuideScreen(innerPadding) }
                composable(
                    Routes.PAY,
                    arguments = listOf(navArgument("tab") { defaultValue = PayTab.CASHBOOK.slug })
                ) { entry ->
                    val tab = PayTab.fromSlug(entry.arguments?.getString("tab")) ?: PayTab.CASHBOOK
                    PayScreen(innerPadding, initialPage = tab.page)
                }
                composable(Routes.PRODUCT) { entry ->
                    ProductScreen(innerPadding, entry.arguments?.getString("productId").orEmpty())
                }
                composable(
                    Routes.OFFERS,
                    arguments = listOf(navArgument("code") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    })
                ) { entry ->
                    OffersScreen(innerPadding, entry.arguments?.getString("code"))
                }
                composable(Routes.PROFILE) {
                    ProfileScreen(innerPadding, onLogout = {
                        app.isLoggedIn.value = false
                        navController.popBackStack()
                    })
                }
                composable(
                    Routes.LOGIN,
                    arguments = listOf(navArgument("next") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    })
                ) { entry ->
                    val next = entry.arguments?.getString("next")
                    LoginScreen(innerPadding, next) {
                        app.isLoggedIn.value = true
                        // Swap login for the screen the link asked for, so Back skips login.
                        navController.navigate(next ?: Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                }
            }
        }

        App.appStorys.overlayElements(
            topPadding = 70.dp,
            bottomPadding = 70.dp,
            activity = LocalContext.current as Activity
        )
    }
}

// NOTIFICATIONS DISABLED: uncomment to re-enable push notifications.
// @Composable
// fun RequestNotificationPermission() {
//     val context = LocalContext.current

//     val launcher = rememberLauncherForActivityResult(
//         contract = ActivityResultContracts.RequestPermission()
//     ) { granted ->
//         Log.d("NotifPerm", if (granted) "granted" else "denied")
//     }

//     LaunchedEffect(Unit) {
//         // Below Android 13 the permission is granted automatically — nothing to do.
//         if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//             val alreadyGranted = ContextCompat.checkSelfPermission(
//                 context,
//                 Manifest.permission.POST_NOTIFICATIONS
//             ) == PackageManager.PERMISSION_GRANTED

//             if (!alreadyGranted) {
//                 launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
//             }
//         }
//     }
// }

@Composable
fun CopyUserIdText() {
    val campaignManager = App.appStorys
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val userId = campaignManager.getUserId()

    Text(
        text = userId,
        modifier = androidx.compose.ui.Modifier.clickable {
            clipboardManager.setText(AnnotatedString(userId))
            Toast.makeText(context, "User ID copied to clipboard", Toast.LENGTH_SHORT).show()
        }
    )
}

@Composable
fun HomeScreen(
    padding: PaddingValues,
    isPresented: Boolean,
    onIsPresentedChange: (Boolean) -> Unit,
    onOpenGuide: () -> Unit = {}
) {
    val context = LocalContext.current
    val campaignManager = App.appStorys

    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    // State variables for input fields
    var input1 by remember { mutableStateOf("") }
    var input2 by remember { mutableStateOf("") }

    var eventInput1 by remember { mutableStateOf("") }
    var eventInput2 by remember { mutableStateOf("") }
    var eventInput3 by remember { mutableStateOf("") }

    val homeScreenName = remember { context.qaScreenName() } // picked via ScreenNamePicker, applies on next launch

    LaunchedEffect(Unit) {
        val screenName = homeScreenName
        val positions = listOf("widget_one", "widget_two")
        campaignManager.getScreenCampaigns(
            screenName,
            positions,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFf1f2f4))
    ) {
        val coroutineScope = rememberCoroutineScope()
        // Scrollable Column using LazyColumn
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .appstorys("lazy_column")
                .padding(
                    top = padding.calculateTopPadding(),
                    bottom = padding.calculateBottomPadding()
                ), // Add this line,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Button(
                    onClick = onOpenGuide,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) { Text("Test Guide") }

                ScreenNamePicker()

                Image(
                    painter = painterResource(id = R.drawable.home_one),
                    contentDescription = "App Logo",
                    modifier = Modifier
                        .fillMaxWidth(),
//                        .clickable { showBottomSheet = true },
                    contentScale = ContentScale.Fit
                )

                campaignManager.Stories()

                CopyUserIdText()

                campaignManager.Milestone()

                campaignManager.Widget(
                    modifier = Modifier.appstorys("tooltip_home"),
//                    position = null
                )

                campaignManager.Widget(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .appstorys("tooltip_home_prem_test"),
                    placeholder = context.getDrawable(R.drawable.ic_launcher_foreground),
                    position = "widget_one",
                )

//                campaignManager.Streaks()

                // NEW: Scratch Card Button
//                Box(
//                    modifier = Modifier.padding(top = 12.dp, start = 16.dp, end = 16.dp)
//                        .fillMaxWidth(),
////                        .padding(top = 12.dp, horizontal = 16.dp),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Button(
//                        onClick = {
//                            campaignManager.trackEvents(event =  "triggerScratchCard")
//                        },
//                        modifier = Modifier.fillMaxWidth(),
//                        colors = ButtonDefaults.buttonColors(
//                            containerColor = Color(0xFF6200EE)
//                        )
//                    ) {
//                        Icon(
//                            painter = painterResource(id = android.R.drawable.ic_dialog_info),
//                            contentDescription = "Scratch Card",
//                            modifier = Modifier.padding(end = 8.dp)
//                        )
//                        Text("Open Scratch Card")
//                    }
//                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 12.dp)
                        .appstorys("tooltip_one"),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Button(
                        onClick = {
                            showBottomSheet = true
//                            campaignManager.trackEvents(event = "SBS")
//                            campaignManager.handleBackPress {
//                                showBottomSheet = true
//                                campaignManager.trackEvents(
////                                event = "Login"
//                                    event = "dismissed"
//                                )
//                            }
//                            campaignManager.setUserId("nameisprem")
                        },
                        modifier = Modifier.appstorys("anirudtest")
                    ) {
                        Text("Open Bottom Sheet")
                    }
                }

                if (showBottomSheet) {
                    // The sheet is its own AppStorys screen; hand Home back its campaigns on close.
                    val closeSheet = {
                        showBottomSheet = false
                        campaignManager.getScreenCampaigns(homeScreenName, listOf("widget_one"))
                    }
                    LaunchedEffect(Unit) {
                        delay(1000) // let the sheet finish sliding up so tagged positions are final
                        campaignManager.getScreenCampaigns("Bottom Sheet Kotlin")
                    }
                    ModalBottomSheet(
                        onDismissRequest = closeSheet,
                        sheetState = sheetState,
                        containerColor = Color.White
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp)
                                .padding(bottom = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                modifier = Modifier.appstorys("bottom sheet text"),
                                text = "Bottom Sheet",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0752ad)
                            )
                            Text(
                                text = "This is a simple bottom sheet. You can put any content here.",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                            Button(
                                onClick = closeSheet,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .appstorys("closebutton"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF0752ad)
                                )
                            ) {
                                Text("Close")
                            }
                        }
                        // Tooltips only, drawn in the sheet's window so they sit above it.
                        campaignManager.overlayElements(insideBottomSheet = true)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = eventInput1,
                            onValueChange = { eventInput1 = it },
                            label = { Text("Event Input 1") },
                            placeholder = { Text("Enter value for name") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedLabelColor = Color.Black,
                                unfocusedLabelColor = Color.Gray
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = eventInput2,
                            onValueChange = { eventInput2 = it },
                            label = { Text("Event Input 2") },
                            placeholder = { Text("Enter value for age") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.Black,
                                unfocusedTextColor = Color.Black,
                                focusedLabelColor = Color.Black,
                                unfocusedLabelColor = Color.Gray
                            )
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            campaignManager.trackEvents(
                                event = "Login",
                                metadata = mapOf(
                                    "age" to 21
                                )
                            )
                        },
                        modifier = Modifier.appstorys("click_event")
                    ) {
                        Text("Click Event")
                    }
                }


                Button(
                    onClick = {
                        // campaignManager.subscribeNotifications()   // NOTIFICATIONS DISABLED
                    },
                    modifier = Modifier.appstorys("tooltip_two")
                ) {
                    Text("Added to cart Event")
                }

                Button(
                    onClick = {
                        // campaignManager.unsubscribeNotifications()   // NOTIFICATIONS DISABLED
                    },
                    modifier = Modifier
                ) {
                    Text("Purchased Event")
                }

                Button(
                    onClick = {
                        campaignManager.trackEvents(
                            event = "Logout",
                        )
                    },
                    modifier = Modifier
                ) {
                    Text("Logout Event")
                }

                Button(
                    onClick = {
                        campaignManager.trackEvents(
                            event = "AppStorys Success"
                        )
                    },
                    modifier = Modifier
                ) {
                    Text("AppStorys Success Event")
                }

                Spacer(
                    Modifier.height(30.dp)
                )

                campaignManager.Widget(
                    modifier = Modifier
                        .fillMaxWidth()
                        .appstorys("tooltip_home_prem_test"),
                    placeholder = context.getDrawable(R.drawable.ic_launcher_foreground),
                    position = "widget_two",
                )

                // First user property input and button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = input1,
                        onValueChange = { input1 = it },
                        label = { Text("Input 1") },
                        placeholder = { Text("Enter value for key_one") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedLabelColor = Color.Black,
                            unfocusedLabelColor = Color.Gray
                        )
                    )

                    Button(
                        onClick = {
                            campaignManager.setUserProperties(
                                mapOf("key_one" to input1)
                            )
                            Toast.makeText(
                                context,
                                "User property set: key_one = $input1",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier.appstorys("tooltip_three")
                    ) {
                        Text("Set Property 1")
                    }
                }

                // Second user property input and button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .appstorys("SP2"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = input2,
                        onValueChange = { input2 = it },
                        label = { Text("Input 2") },
                        placeholder = { Text("Enter value for key_two") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedLabelColor = Color.Black,
                            unfocusedLabelColor = Color.Gray
                        )
                    )

                    Button(
                        onClick = {
                            campaignManager.setUserProperties(
                                mapOf("key_two" to input2)
                            )
                            Toast.makeText(
                                context,
                                "User property set: key_two = $input2",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier
                    ) {
                        Text("Set Property 2")
                    }
                }



                campaignManager.Reels()

                Image(
                    painter = painterResource(id = R.drawable.home_two),
                    contentDescription = "App Logo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .appstorys("app_logo"),
                    contentScale = ContentScale.Fit
                )

            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PayScreen(padding: PaddingValues, initialPage: Int = 0) {
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { 3 })
    // A second link to another Pay tab reuses this screen (launchSingleTop), so move the pager.
    LaunchedEffect(initialPage) { pagerState.scrollToPage(initialPage) }
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding())
            .background(Color(0xFFf1f2f4)),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top navigation buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                NavigationButton(
                    text = "Cashbook",
                    isSelected = pagerState.currentPage == 0,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(0)
                        }
                    }
                )

                NavigationButton(
                    text = "Bills",
                    isSelected = pagerState.currentPage == 1,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(1)
                        }
                    }
                )

                NavigationButton(
                    text = "Items",
                    isSelected = pagerState.currentPage == 2,
                    onClick = {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(2)
                        }
                    }
                )
            }

            // Horizontal pager for screens
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                when (page) {
                    0 -> PayScreenPage(
                        topImages = listOf(
                            Triple(R.drawable.more_one, "cashbook", "Cashbook"),
                            Triple(R.drawable.more_two, "bills", "Bills"),
                            Triple(R.drawable.more_three, "items", "Items")
                        ),
                        bottomImage = R.drawable.more_bottom,
                        buttonText = "Cashbook Tab",
//                        campaignManager = campaignManager,
                        screenType = "cashbook"
                    )

                    1 -> PayScreenPage(
                        topImages = listOf(
                            Triple(R.drawable.more_one, "cashbook", "Cashbook"),
                            Triple(R.drawable.more_three, "items", "Items"),
                            Triple(R.drawable.more_two, "bills", "Bills")
                        ),
                        bottomImage = R.drawable.more_bottom,
                        buttonText = "Bills Tab",
//                        campaignManager = campaignManager,
                        screenType = "bills"
                    )

                    2 -> PayScreenPage(
                        topImages = listOf(
                            Triple(R.drawable.more_three, "items", "Items"),
                            Triple(R.drawable.more_one, "cashbook", "Cashbook"),
                            Triple(R.drawable.more_two, "bills", "Bills")
                        ),
                        bottomImage = R.drawable.more_bottom,
                        buttonText = "Items Tab",
                        screenType = "items"
                    )
                }
            }
        }
    }
}

@Composable
fun NavigationButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier
            .padding(horizontal = 4.dp),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = if (isSelected) 8.dp else 2.dp
        )
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun PayScreenPage(
    topImages: List<Triple<Int, String, String>>, // resourceId, appstorys tag, contentDescription
    bottomImage: Int,
    buttonText: String,
    screenType: String
) {
    val campaignManager = App.appStorys
    val imageTags = topImages.map { it.second }

    LaunchedEffect(buttonText) {
        campaignManager.getScreenCampaigns(
            buttonText,
            listOf()
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Top row with three images
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                topImages.forEach { (imageRes, tag, description) ->
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = description,
                        modifier = Modifier
                            .weight(1f)
                            .appstorys(tag),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bottom image
            Image(
                painter = painterResource(id = bottomImage),
                contentDescription = "Bottom Image",
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Action button
            Button(
                onClick = {
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(buttonText)
            }

            Text(buttonText)
        }
    }

}

@Composable
fun BottomNavigationBar(selectedTab: Int, onTabSelected: (Int) -> Unit) {
    NavigationBar(
        containerColor = Color.White, // Add this line to set the background color to white
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .appstorys("bottom_navigation_bar")
    ) {
        val items = listOf("Parties", "More")
        val icons = listOf(Icons.Filled.Person, Icons.Filled.List)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround // Adjust spacing here
        ) {
            items.forEachIndexed { index, title ->
                NavigationBarItem(
//                    modifier = if (index == 0) Modifier.appstorys("tooltip_home") else Modifier,
                    selected = selectedTab == index,
                    onClick = { onTabSelected(index) },
                    icon = {
                        Icon(
                            modifier = Modifier
                                .size(24.dp)
                                .appstorys(if (index == 0) "tooltip_home" else "tooltip_more"), // Apply modifier from ToolTipWrapper
                            imageVector = icons[index],
                            contentDescription = title,
                            tint = if (selectedTab == index) Color(0xFF186fd9) else Color.Gray
                        )
//                        }
                    },
                    label = {
                        Text(
                            title,
                            color = if (selectedTab == index) Color(0xFF186fd9) else Color.Gray
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF01C198),
                        unselectedIconColor = Color.Gray,
                        indicatorColor = Color.Transparent // Remove default background
                    )
                )
            }
        }
    }
}
