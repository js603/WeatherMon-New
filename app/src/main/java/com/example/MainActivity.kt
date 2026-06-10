package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.repository.RepositoryProvider
import com.example.ui.screen.CollectionScreen
import com.example.ui.screen.ExploreScreen
import com.example.ui.screen.LabScreen
import com.example.ui.screen.WorldScreen
import com.example.ui.theme.HardwareHeaderSurface
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.RetroGreen
import com.example.ui.theme.RetroSkyBlue
import com.example.ui.theme.RetroYellow
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalSurface
import com.example.viewmodel.CollectionViewModel
import com.example.viewmodel.ExploreViewModel
import com.example.viewmodel.LabViewModel
import com.example.viewmodel.WorldViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

class MainActivity : ComponentActivity() {

    private lateinit var worldViewModel: WorldViewModel
    private lateinit var exploreViewModel: ExploreViewModel
    private lateinit var collectionViewModel: CollectionViewModel
    private lateinit var labViewModel: LabViewModel

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            fetchLiveLocationAndLoad()
        } else {
            // Default load for Incheon coordinates if denied
            worldViewModel.loadWorldState(null, null)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize the central singleton services
        RepositoryProvider.initialize(this)

        // 2. Instantiate ViewModels with simple factories
        worldViewModel = ViewModelProvider(
            this,
            WorldViewModel.provideFactory(RepositoryProvider.weatherRepository)
        )[WorldViewModel::class.java]

        exploreViewModel = ViewModelProvider(
            this,
            ExploreViewModel.provideFactory(
                RepositoryProvider.pokemonRepository,
                RepositoryProvider.collectionRepository,
                RepositoryProvider.gameProgressRepository
            )
        )[ExploreViewModel::class.java]

        collectionViewModel = ViewModelProvider(
            this,
            CollectionViewModel.provideFactory(RepositoryProvider.collectionRepository, RepositoryProvider.gameProgressRepository)
        )[CollectionViewModel::class.java]

        labViewModel = ViewModelProvider(
            this,
            LabViewModel.provideFactory(RepositoryProvider.collectionRepository, RepositoryProvider.gameProgressRepository)
        )[LabViewModel::class.java]

        // Check and trigger location resolution
        checkLocationPermissionAndLoad()

        setContent {
            MyApplicationTheme {
                MainContainerApp()
            }
        }
    }

    private fun checkLocationPermissionAndLoad() {
        val hasFine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        when {
            hasFine || hasCoarse -> {
                fetchLiveLocationAndLoad()
            }
            else -> {
                requestPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    private fun fetchLiveLocationAndLoad() {
        try {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
            val cts = CancellationTokenSource()
            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cts.token
            ).addOnSuccessListener { location ->
                if (location != null) {
                    worldViewModel.loadWorldState(location.latitude, location.longitude)
                } else {
                    // Try lastLocation if getCurrentLocation is null
                    fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc ->
                        if (lastLoc != null) {
                            worldViewModel.loadWorldState(lastLoc.latitude, lastLoc.longitude)
                        } else {
                            worldViewModel.loadWorldState(null, null)
                        }
                    }.addOnFailureListener {
                        worldViewModel.loadWorldState(null, null)
                    }
                }
            }.addOnFailureListener {
                // Try lastLocation if getCurrentLocation fails
                fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc ->
                    if (lastLoc != null) {
                        worldViewModel.loadWorldState(lastLoc.latitude, lastLoc.longitude)
                    } else {
                        worldViewModel.loadWorldState(null, null)
                    }
                }.addOnFailureListener {
                    worldViewModel.loadWorldState(null, null)
                }
            }
        } catch (e: SecurityException) {
            e.printStackTrace()
            worldViewModel.loadWorldState(null, null)
        }
    }

    @Composable
    fun MainContainerApp() {
        var activeTab by remember { mutableStateOf(0) }
        val worldUiState by worldViewModel.uiState.collectAsStateWithLifecycle()

        // Extract climate data state dynamically
        val successWorldState = (worldUiState as? WorldViewModel.WorldUiState.Success)?.worldState
        val successRareTypes = (worldUiState as? WorldViewModel.WorldUiState.Success)?.rareTypes

        // Sync local metrics into Lab view context reactively
        LaunchedEffect(successWorldState) {
            successWorldState?.let {
                labViewModel.updateWorldContext(it)
            }
        }

        Scaffold(
            bottomBar = {
                NavigationBar(
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    containerColor = HardwareHeaderSurface,
                    tonalElevation = 8.dp
                ) {
                    val tabs = listOf(
                        Triple("오늘의 월드", Icons.Default.Public, 0),
                        Triple("탐색", Icons.Default.Explore, 1),
                        Triple("내 도감", Icons.Default.MenuBook, 2),
                        Triple("연구소", Icons.Default.Science, 3)
                    )

                    tabs.forEach { tab ->
                        val title = tab.first
                        val icon = tab.second
                        val idx = tab.third
                        val selected = activeTab == idx
                        NavigationBarItem(
                            selected = selected,
                            onClick = { activeTab = idx },
                            icon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = title,
                                    tint = if (selected) RetroGreen else Color.White.copy(alpha = 0.4f)
                                )
                            },
                            label = {
                                Text(
                                    text = title,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (selected) RetroGreen else Color.White.copy(alpha = 0.4f)
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = RetroGreen.copy(alpha = 0.15f)
                            )
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (activeTab) {
                    0 -> WorldScreen(worldViewModel)
                    1 -> ExploreScreen(
                        viewModel = exploreViewModel,
                        worldState = successWorldState,
                        rareTypes = successRareTypes
                    )
                    2 -> CollectionScreen(collectionViewModel, successWorldState)
                    3 -> LabScreen(
                        viewModel = labViewModel,
                        collectionViewModel = collectionViewModel
                    )
                }
            }
        }
    }
}
