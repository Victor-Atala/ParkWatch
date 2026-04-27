package com.parkwatch.app.ui.map

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Point
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import com.parkwatch.app.R
import com.parkwatch.app.databinding.FragmentMapBinding
import com.parkwatch.app.domain.model.Report
import com.parkwatch.app.domain.model.ReportStatus
import com.parkwatch.app.hardware.HardwareManager
import com.parkwatch.app.ui.base.BaseFragment
import com.parkwatch.app.utils.showSnackbar
import com.parkwatch.app.viewmodel.ReportViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * MapFragment — Pantalla principal del mapa (usando OSMDroid).
 *
 * Cambios Clean Architecture:
 * - Hereda de BaseFragment (collectFlow con repeatOnLifecycle)
 * - `reports` ahora es StateFlow<List<Report>> (modelos de dominio, no entidades Room)
 * - HardwareManager inyectado por Hilt (@Inject)
 * - Navegación a sub-pantallas usando action IDs del nav_graph
 */
@AndroidEntryPoint
class MapFragment : BaseFragment() {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReportViewModel by viewModels()

    @Inject lateinit var hardwareManager: HardwareManager

    private val markerMap = mutableMapOf<String, Marker>()
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var locationOverlay: MyLocationNewOverlay? = null

    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { perms ->
            if (perms[Manifest.permission.ACCESS_FINE_LOCATION] == true) enableMyLocation()
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        // Inicializar configuración de OSMDroid requerida antes de inflar el layout
        Configuration.getInstance().load(
            requireContext(),
            requireContext().getSharedPreferences("osmdroid", Context.MODE_PRIVATE)
        )
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        
        setupMap()
        requestLocationPermission()
    }
    
    override fun onResume() {
        super.onResume()
        binding.map.onResume()
        locationOverlay?.enableMyLocation()
    }

    override fun onPause() {
        super.onPause()
        binding.map.onPause()
        locationOverlay?.disableMyLocation()
    }

    private fun setupMap() {
        binding.map.setTileSource(TileSourceFactory.MAPNIK)
        binding.map.setMultiTouchControls(true)
        binding.map.controller.setZoom(15.0)
        // Posición por defecto (ej. centro de una ciudad)
        binding.map.controller.setCenter(GeoPoint(19.4326, -99.1332))
    }

    // ── BaseFragment: observadores ─────────────────────────────────────

    override fun setupObservers() {
        // Reportes como dominio (StateFlow) — se actualiza desde Room vía UseCase
        collectFlow(viewModel.reports) { reports ->
            updateMarkers(reports)
        }

        // Hardware 3: acelerómetro — shake para crear reporte rápido
        if (hardwareManager.hasAccelerometer()) {
            collectFlow(hardwareManager.shakeEvents) {
                binding.root.showSnackbar("📱 Agitaste el dispositivo — creando reporte")
                findNavController().navigate(R.id.action_map_to_create_edit)
            }
        }
    }

    // ── BaseFragment: listeners ────────────────────────────────────────

    override fun setupListeners() {
        binding.fabAddReport.setOnClickListener {
            findNavController().navigate(R.id.action_map_to_create_edit)
        }
        binding.fabCamera.setOnClickListener {
            findNavController().navigate(R.id.action_map_to_camera)
        }
        binding.btnProfile.setOnClickListener {
            findNavController().navigate(R.id.action_map_to_profile)
        }
        binding.btnList.setOnClickListener {
            findNavController().navigate(R.id.action_map_to_report_list)
        }
    }

    // ── Marcadores OSMDroid ───────────────────────────────────────────

    private fun updateMarkers(reports: List<Report>) {
        android.util.Log.d("MapFragment", "Actualizando marcadores: ${reports.size} reportes recibidos")
        
        // Forma segura de limpiar y actualizar:
        // En lugar de intentar actualizar objetos existentes, vamos a limpiar y re-dibujar
        // Esto es más lento pero elimina errores de estado y de texto "title"
        binding.map.overlays.removeAll { it is Marker }
        markerMap.clear()

        reports.forEach { report ->
            val pos = GeoPoint(report.latitude, report.longitude)
            val marker = Marker(binding.map)
            
            marker.position = pos
            // Aseguramos que el título no sea "title" ni esté vacío
            val cleanTitle = if (report.title.isNullOrBlank() || report.title.lowercase() == "title") {
                "Reporte de ${report.category}"
            } else {
                report.title
            }
            
            marker.title = if (report.isPendingSync) "⏳ $cleanTitle (Pendiente)" else cleanTitle
            marker.subDescription = report.category
            
            // Usar el InfoWindow por defecto (no asignar marker.infoWindow)
            // OSMDroid usará el layout estándar que siempre funciona.

            marker.setOnMarkerClickListener { m, _ ->
                if (!m.isInfoWindowShown) {
                    m.showInfoWindow()
                } else {
                    // Si ya está abierto, navegamos al detalle
                    val action = MapFragmentDirections.actionMapToDetail(report.id)
                    findNavController().navigate(action)
                }
                true
            }

            binding.map.overlays.add(marker)
            markerMap[report.id] = marker
        }
        
        binding.map.invalidate()
    }

    // ── Hardware 1: GPS ────────────────────────────────────────────────

    private fun requestLocationPermission() {
        if (hasLocationPermission()) enableMyLocation()
        else locationPermissionLauncher.launch(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        )
    }

    private fun hasLocationPermission() =
        ContextCompat.checkSelfPermission(
            requireContext(), Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    private fun enableMyLocation() {
        if (locationOverlay == null) {
            locationOverlay = object : MyLocationNewOverlay(
                GpsMyLocationProvider(requireContext()),
                binding.map
            ) {
                // Al tocar el mapa, verificamos si se tocó cerca de tu ubicación
                override fun onSingleTapConfirmed(event: android.view.MotionEvent, mapView: MapView): Boolean {
                    val location = myLocation
                    if (location != null) {
                        val projection = mapView.projection
                        val screenPoint = android.graphics.Point()
                        projection.toPixels(location, screenPoint)
                        
                        // Si el toque está a menos de 50 píxeles del punto azul
                        val dx = event.x - screenPoint.x
                        val dy = event.y - screenPoint.y
                        if (dx * dx + dy * dy < 2500) {
                            showCopyCoordinatesDialog(location.latitude, location.longitude)
                            return true
                        }
                    }
                    return super.onSingleTapConfirmed(event, mapView)
                }
            }.apply {
                enableMyLocation()
                enableFollowLocation()
                
                runOnFirstFix {
                    requireActivity().runOnUiThread {
                        val location = myLocation
                        if (location != null) {
                            binding.map.controller.animateTo(location)
                            binding.map.controller.setZoom(17.0)
                        }
                    }
                }
            }
            binding.map.overlays.add(locationOverlay)
        }
        
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            location?.let {
                val geoPoint = GeoPoint(it.latitude, it.longitude)
                binding.map.controller.animateTo(geoPoint)
                binding.root.showSnackbar("Ubicación activa: toca el punto azul para copiar coordenadas")
            }
        }
    }

    private fun showCopyCoordinatesDialog(lat: Double, lng: Double) {
        val coords = "$lat, $lng"
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Tus Coordenadas")
            .setMessage(coords)
            .setPositiveButton("Copiar") { _, _ ->
                val clipboard = requireContext().getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                val clip = android.content.ClipData.newPlainText("Coords", coords)
                clipboard.setPrimaryClip(clip)
                binding.root.showSnackbar("Copiado: $coords")
            }
            .setNegativeButton("Cerrar", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        locationOverlay?.disableMyLocation()
        locationOverlay = null
        _binding = null
    }
}
