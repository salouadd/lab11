package projet.fst.ma.lab11_gps;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.preference.PreferenceManager;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

public class MainActivity extends AppCompatActivity {

    private MapView map = null;
    private Marker currentMarker;
    private LocationManager locationManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Configuration d'osmdroid (indispensable avant setContentView)
        Context ctx = getApplicationContext();
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));
        Configuration.getInstance().setUserAgentValue(getPackageName());

        setContentView(R.layout.activity_main);

        map = findViewById(R.id.map);
        map.setMultiTouchControls(true); // Activer le zoom tactile

        IMapController mapController = map.getController();
        mapController.setZoom(15.0);
        
        // Position par défaut (Sydney)
        GeoPoint startPoint = new GeoPoint(-34.0, 151.0);
        mapController.setCenter(startPoint);

        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        checkPermissionsAndStartUpdates();
    }

    private void checkPermissionsAndStartUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 200);
        } else {
            startLocationUpdates();
        }
    }

    private void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) return;

        locationManager.requestLocationUpdates(
                LocationManager.NETWORK_PROVIDER,
                1000,   // Mise à jour toutes les 1000ms (1s)
                0,      // Distance minimale 0m
                new LocationListener() {
                    @Override
                    public void onLocationChanged(@NonNull Location location) {
                        GeoPoint newPoint = new GeoPoint(location.getLatitude(), location.getLongitude());

                        // Gestion du marqueur
                        if (currentMarker == null) {
                            currentMarker = new Marker(map);
                            currentMarker.setTitle("Ma Position");
                            map.getOverlays().add(currentMarker);
                        }
                        
                        currentMarker.setPosition(newPoint);
                        currentMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                        
                        // Centrer la carte sur la nouvelle position avec animation
                        map.getController().animateTo(newPoint);
                        
                        Toast.makeText(MainActivity.this, 
                                "Lat: " + location.getLatitude() + " Lng: " + location.getLongitude(), 
                                Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onProviderDisabled(@NonNull String provider) {
                        buildAlertMessageNoGps();
                    }

                    @Override
                    public void onProviderEnabled(@NonNull String provider) {}

                    @Override
                    public void onStatusChanged(String provider, int status, Bundle extras) {}
                }
        );
    }

    private void buildAlertMessageNoGps() {
        final AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setMessage("Votre GPS semble désactivé, voulez-vous l'activer ?")
                .setCancelable(false)
                .setPositiveButton("Oui", (dialog, id) -> 
                        startActivity(new Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS)))
                .setNegativeButton("Non", (dialog, id) -> dialog.cancel());
        builder.create().show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 200 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startLocationUpdates();
        } else {
            Toast.makeText(this, "Permission de localisation refusée", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Indispensable pour osmdroid pour reprendre le rendu et les capteurs
        if (map != null) map.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        // Indispensable pour osmdroid pour économiser la batterie et les ressources
        if (map != null) map.onPause();
    }
}
