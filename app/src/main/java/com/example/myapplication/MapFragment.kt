package com.example.myapplication

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.room.Room
import com.example.myapplication.local.AppDatabase
import com.example.myapplication.local.FavoriteLocationEntity
import com.example.myapplication.location.LocationTracker
import com.example.myapplication.sensors.PhoneOrientationTracker
import com.example.myapplication.ui.MarkerIconFactory
import com.example.myapplication.ws.MemberPresencePayload
import com.example.myapplication.ws.PresencePayloadFactory
import com.example.myapplication.ws.RemoteMemberState
import com.example.myapplication.ws.UpdatePresencePayload
import com.example.myapplication.ws.WebSocketManager
//import dbExecutor
//import favoriteDao
//import favoriteLocations
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import java.util.concurrent.Executors
import kotlin.collections.addAll
import kotlin.text.clear
import kotlin.text.insert

class MapFragment: Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return ComposeView(requireContext()).apply {
            setContent {
                MaterialTheme {
                    FamilyMapScreen()
                }
            }
        }
    }
}

private data class UserInfoCardState(
    val remoteUserId: Int? = null,
    val name: String,
    val email: String,
    val latitude: Double,
    val longitude: Double,
    val batteryLevel: Int,
    val internetStatus: String,
    val isCharging: Boolean,
    val isCurrentUser: Boolean = false
)

@Composable
private fun FamilyMapScreen(){
    val context = LocalContext.current
    var hasPermission by remember{
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted -> hasPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    if (!hasPermission){
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("Izin lokasi diperlukan untuk menampilkan lokasi pengguna")
            Button(
                onClick = {permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)},
                modifier = Modifier.padding(top=12.dp)
            ) {
                Text("Berikan Izin")
            }
        }
    } else{
        OSMapWithLocationPin()
    }
}

@Composable
private fun OSMapWithLocationPin(){
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    val dbExecutor = remember { Executors.newSingleThreadExecutor() }
    val appDb = remember {
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "families.db"
        )
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()
    }

    val favoriteDao = remember { appDb.favoriteLocationDao() }
    val favoriteLocations = remember { mutableStateListOf<FavoriteLocationEntity>() }
    var pendingFavoritePoint by remember { mutableStateOf<GeoPoint?>(null) }
    var favoriteNameInput by remember { mutableStateOf("") }


    val locationTracker = remember { LocationTracker(context) }
    val orientationTracker = remember { PhoneOrientationTracker(context) }

    val remoteMembers = remember { mutableStateMapOf<Int, MemberPresencePayload>() }

    var currentLocation by remember { mutableStateOf<Location?>(null) }
    var phoneRotation by remember { mutableStateOf(0.0) }
    var currentPresence by remember { mutableStateOf<UpdatePresencePayload?>(null) }
    var selectedUserInfo by remember { mutableStateOf<UserInfoCardState?>(null) }
    var hasCenteredOnUser by remember { mutableStateOf(false) }

    val currentUserName = SharedDataManager.get().getString("fullname", "")?.takeIf { it.isNotBlank() } ?: "Saya"
    val currentUserEmail = SharedDataManager.get().getString("email", "")?.takeIf { it.isNotBlank() } ?: "-"
    val currentUserId = SharedDataManager.get().getString("userId", "")?.toIntOrNull() ?: 0

    LaunchedEffect(currentLocation, phoneRotation) {
        currentPresence = PresencePayloadFactory.build(
            context = context,
            location = currentLocation,
            phoneRotation = phoneRotation
        )
    }

    val webSocketManager = remember {
        WebSocketManager(
            tokenProvider = {
                SharedDataManager.get().getString("access_token", null)
            },
            ownPresenceProvider = {
                PresencePayloadFactory.build(context, currentLocation, phoneRotation)
            },
            onMemberUpdated = { member: MemberPresencePayload ->
                remoteMembers[member.userId] = member
            },
            onMemberOffline = { userId ->
                remoteMembers.remove(userId)
                if (selectedUserInfo?.remoteUserId == userId) {
                    selectedUserInfo = null
                }
            }
        )
    }
    val mapView = remember {
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(15.0)
            controller.setCenter(GeoPoint(-6.914744, 107.609810))
        }
    }

    DisposableEffect(mapView, lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_DESTROY -> mapView.onDetach()
                else -> Unit
            }
        }

        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    DisposableEffect(Unit) {
        locationTracker.start { loc ->
            currentLocation = loc
        }

        orientationTracker.start { rotation ->
            phoneRotation = rotation
        }

        webSocketManager.connect()


        onDispose {
            webSocketManager.release()
            locationTracker.stop()
            orientationTracker.stop()
            dbExecutor.shutdown()
        }
    }

    LaunchedEffect(currentLocation) {
        val loc = currentLocation ?: return@LaunchedEffect
        if (!hasCenteredOnUser) {
            hasCenteredOnUser = true
            mapView.controller.setZoom(17.0)
            mapView.controller.animateTo(GeoPoint(loc.latitude, loc.longitude))
        }
    }

    val reloadFavorites: () -> Unit = {
        dbExecutor.execute {
            val data = favoriteDao.getByOwner(currentUserId)
            (context as? Activity)?.runOnUiThread {
                favoriteLocations.clear()
                favoriteLocations.addAll(data)
                mapView.invalidate()
            }
        }
    }

    LaunchedEffect(currentUserId) {
        reloadFavorites()
    }

    Box(Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = {
                mapView.apply {
                    val myLocationOverlay =
                        MyLocationNewOverlay(GpsMyLocationProvider(context), this)
                    myLocationOverlay.enableMyLocation()
                    overlays.add(myLocationOverlay)

                    val eventsOverlay = MapEventsOverlay(object : org.osmdroid.events.MapEventsReceiver {
                        override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean = false

                        override fun longPressHelper(p: GeoPoint?): Boolean {
                            if (p == null) return false
                            pendingFavoritePoint = p
                            favoriteNameInput = ""
                            return true
                        }
                    })

                    overlays.add(eventsOverlay)
                }
            },
            update = { mv ->
                mv.overlays.removeAll { it is Marker && it.title != "Lokasi Saya" }

                favoriteLocations.forEach { favorite ->
                    val marker = Marker(mv).apply {
                        position = GeoPoint(favorite.latitude, favorite.longitude)
                        title = "favorite_${favorite.id}"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        icon = MarkerIconFactory.createFavoriteMarkerDrawable(context)
                        setOnMarkerClickListener { _, _ ->
                            Toast.makeText(
                                context,
                                "Favorite: ${favorite.name}",
                                Toast.LENGTH_SHORT
                            ).show()
                            true
                        }
                    }
                    mv.overlays.add(marker)
                }

                remoteMembers.values.forEach { member ->
                    val info = UserInfoCardState(
                        remoteUserId = member.userId,
                        name = member.fullName,
                        email = member.email,
                        latitude = member.latitude,
                        longitude = member.longitude,
                        batteryLevel = member.batteryLevel,
                        internetStatus = member.internetStatus,
                        isCharging = member.isCharging,
                        isCurrentUser = false
                    )

                    val marker = Marker(mv).apply {
                        position = GeoPoint(member.latitude, member.longitude)
                        title = member.fullName
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        icon = MarkerIconFactory.createMemberMarkerDrawable(
                            context = context,
                            initials = buildInitials(member.fullName),
                            colorInt = getColorByIndex(member.userId)
                        )
                        setOnMarkerClickListener { _, _ ->
                            selectedUserInfo = info
                            true
                        }

                    }
                    mv.overlays.add(marker)
                }

                val loc = currentLocation
                val presence = currentPresence


                if (loc != null && presence != null) {
                    val currentInfo = UserInfoCardState(
                        remoteUserId = null,
                        name = currentUserName,
                        email = currentUserEmail,
                        latitude = loc.latitude,
                        longitude = loc.longitude,
                        batteryLevel = presence.batteryLevel,
                        internetStatus = presence.internetStatus,
                        isCharging = presence.isCharging,
                        isCurrentUser = true
                    )

                    val currentMarker = Marker(mv).apply {
                        position = GeoPoint(loc.latitude, loc.longitude)
                        title = currentUserName
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        icon = MarkerIconFactory.createCurrentUserMarkerDrawable(
                            context = context,
                            initials = buildInitials(currentUserName),
                            colorInt = getColorByIndex(currentUserId)
                        )
                        rotation = phoneRotation.toFloat()
                        setOnMarkerClickListener { _, _ ->
                            selectedUserInfo = currentInfo
                            true
                        }
                    }
                    mv.overlays.add(currentMarker)
                }

                mv.invalidate()
            }
        )
        pendingFavoritePoint?.let { point ->
            AlertDialog(
                onDismissRequest = { pendingFavoritePoint = null },
                title = { Text("Simpan Favorite Location") },
                text = {
                    OutlinedTextField(
                        value = favoriteNameInput,
                        onValueChange = { favoriteNameInput = it },
                        singleLine = true,
                        label = { Text("Nama lokasi (contoh: Rumah)") }
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val finalName = favoriteNameInput.trim()
                            if (finalName.isEmpty()) {
                                Toast.makeText(context, "Nama lokasi tidak boleh kosong", Toast.LENGTH_SHORT).show()
                                return@TextButton
                            }

                            dbExecutor.execute {
                                favoriteDao.insert(
                                    FavoriteLocationEntity(
                                        ownerUserId = currentUserId,
                                        name = finalName,
                                        latitude = point.latitude,
                                        longitude = point.longitude
                                    )
                                )

                                val data = favoriteDao.getByOwner(currentUserId)
                                (context as? Activity)?.runOnUiThread {
                                    favoriteLocations.clear()
                                    favoriteLocations.addAll(data)
                                    pendingFavoritePoint = null
                                    mapView.invalidate()
                                }
                            }
                        }
                    ) {
                        Text("Simpan")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingFavoritePoint = null }) {
                        Text("Batal")
                    }
                }
            )
        }

        selectedUserInfo?.let { info ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.20f))
                    .clickable { selectedUserInfo = null }


            )

            UserInfoBottomCard(
                info = info,
                onClose = { selectedUserInfo = null },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            )
        }

    }
}

private fun buildInitials(name: String): String {
    val parts = name.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }

    val initials = when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(1)
        else -> parts.take(2).joinToString("") { it.take(1) }
    }

    return initials.uppercase()
}

@Composable
private fun UserInfoBottomCard(
    info: UserInfoCardState,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val initials = buildInitials(info.name)
    val avatarColor = Color(getColorByIndex(info.remoteUserId ?: 0))
    val locationText = String.format("%.5f, %.5f", info.latitude, info.longitude)
    val networkText = info.internetStatus

    Card(
        modifier = modifier.navigationBarsPadding(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color(0xFFD1D1D6))
            )

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(avatarColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = info.name,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                color = Color(0xFF1C1C1E)
            )

            Text(
                text = info.email,
                fontSize = 12.sp,
                color = Color(0xFF8E8E93)
            )

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = Color(0xFFEAEAEA))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(
                    value = "${info.batteryLevel}%",
                    label = "Battery",
                    color = Color(0xFF2E7D32)
                )
                StatItem(
                    value = locationText,
                    label = "Location",
                    color = Color(0xFFD32F2F)
                )
                StatItem(
                    value = when(info.internetStatus.lowercase()) {
                        "wifi" -> "Wi-Fi"
                        "mobile" -> "Mobile Data"
                        else -> "Offline"
                    },
                    label = "Network",
                    color = Color(0xFF0288D1)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onClose,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Close")
            }
        }
    }
}

@Composable
private fun StatItem(
    value: String,
    label: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = Color(0xFF1C1C1E),
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
        Text(
            text = label,
            color = Color(0xFF8E8E93),
            fontSize = 12.sp
        )
    }
}
