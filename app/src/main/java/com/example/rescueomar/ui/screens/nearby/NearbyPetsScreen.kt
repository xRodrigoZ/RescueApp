package com.example.rescueomar.ui.screens.nearby

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.LocationDisabled
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.rescueomar.model.LocationPoint
import com.example.rescueomar.model.LocationUiState
import com.example.rescueomar.ui.components.EmptyOrErrorState
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyPetsScreen(
    viewModel: NearbyPetsViewModel,
    onBack: () -> Unit,
    onPetDetailClick: (String) -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val fineGranted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (fineGranted || coarseGranted) {
            viewModel.onPermissionGranted()
        } else {
            viewModel.onPermissionDenied()
        }
    }

    fun checkAndRequestLocation() {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED) {
            viewModel.onPermissionGranted()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(Unit) {
        checkAndRequestLocation()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mascotas cercanas") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    IconButton(onClick = { checkAndRequestLocation() }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Actualizar GPS")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (val locState = state.locationState) {
                is LocationUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Obteniendo ubicación GPS en tiempo real...")
                        }
                    }
                }

                is LocationUiState.PermissionDenied -> {
                    EmptyOrErrorState(
                        icon = Icons.Rounded.LocationDisabled,
                        title = "Permiso de ubicación requerido",
                        description = "Necesitamos acceso a tu ubicación GPS para mostrar tu posición y las mascotas cercanas.",
                        actionLabel = "Conceder permiso",
                        onActionClick = { checkAndRequestLocation() },
                        isError = true,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                is LocationUiState.Error -> {
                    EmptyOrErrorState(
                        icon = Icons.Rounded.GpsOff,
                        title = "Error de GPS",
                        description = locState.message,
                        actionLabel = "Reintentar GPS",
                        onActionClick = { checkAndRequestLocation() },
                        isError = true,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                is LocationUiState.Active -> {
                    GpsStatusCard(point = locState.currentLocation, statusText = locState.statusText)

                    InteractiveRadarMap(
                        userLocation = locState.currentLocation,
                        items = state.nearbyPets,
                        selectedItem = state.selectedPetItem,
                        onSelectItem = viewModel::selectPetPin,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                    )

                    state.selectedPetItem?.let { selected ->
                        SelectedPetInfoCard(
                            item = selected,
                            onViewDetail = { onPetDetailClick(selected.pet.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GpsStatusCard(point: LocationPoint, statusText: String) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Estado: $statusText",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = String.format(
                    Locale.US,
                    "Latitud: %.6f  |  Longitud: %.6f",
                    point.latitude,
                    point.longitude
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Text(
                text = String.format(Locale.US, "Precisión aproximada: ±%.1f m", point.accuracyMeters),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun InteractiveRadarMap(
    userLocation: LocationPoint,
    items: List<NearbyPetItem>,
    selectedItem: NearbyPetItem?,
    onSelectItem: (NearbyPetItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    val ringColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF3F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val widthPx = constraints.maxWidth.toFloat()
            val heightPx = constraints.maxHeight.toFloat()
            val centerX = widthPx / 2f
            val centerY = heightPx / 2f

            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 56.dp.toPx()
                var x = 0f
                while (x <= size.width) {
                    drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.5f)
                    x += step
                }
                var y = 0f
                while (y <= size.height) {
                    drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.5f)
                    y += step
                }

                drawCircle(
                    color = ringColor,
                    radius = size.minDimension * 0.22f,
                    center = Offset(centerX, centerY),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                )
                drawCircle(
                    color = ringColor,
                    radius = size.minDimension * 0.42f,
                    center = Offset(centerX, centerY),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                )
            }

            // Puntero del usuario en el centro
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondary,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (centerX - 18.dp.toPx()).roundToInt(),
                            (centerY - 18.dp.toPx()).roundToInt()
                        )
                    }
                    .size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = "Tu ubicación",
                    tint = Color.White,
                    modifier = Modifier.padding(8.dp)
                )
            }

            // Punteros de mascotas cercanas (radio de escala ~0.03 grados)
            val span = 0.03
            items.forEach { item ->
                val dLat = item.pet.latitude - userLocation.latitude
                val dLon = item.pet.longitude - userLocation.longitude
                val normX = (dLon / span).coerceIn(-0.85, 0.85)
                val normY = (-dLat / span).coerceIn(-0.85, 0.85)

                val pinX = centerX + (normX * (widthPx * 0.45f)).toFloat()
                val pinY = centerY + (normY * (heightPx * 0.45f)).toFloat()
                val isSelected = selectedItem?.pet?.id == item.pet.id

                Surface(
                    shape = CircleShape,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,
                    shadowElevation = if (isSelected) 8.dp else 3.dp,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (pinX - 20.dp.toPx()).roundToInt(),
                                (pinY - 20.dp.toPx()).roundToInt()
                            )
                        }
                        .size(40.dp)
                        .clickable { onSelectItem(item) }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pets,
                        contentDescription = item.pet.name,
                        tint = if (isSelected) Color.White else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(9.dp)
                    )
                }
            }

            Text(
                text = "Toca un puntero de mascota para ver detalles",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF23322E),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            )
        }
    }
}

@Composable
private fun SelectedPetInfoCard(
    item: NearbyPetItem,
    onViewDetail: () -> Unit
) {
    val distanceText = if (item.distanceMeters >= 1000) {
        String.format(Locale.US, "%.2f km", item.distanceMeters / 1000.0)
    } else {
        String.format(Locale.US, "%.0f m", item.distanceMeters)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.pet.imageUrl,
                contentDescription = item.pet.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${item.pet.name} • $distanceText",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${item.pet.species} • ${item.pet.breed} • ${item.pet.size}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onViewDetail,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Ver ficha")
                }
            }
        }
    }
}