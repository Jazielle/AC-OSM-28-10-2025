package com.example.marcadoresconopenstreetmap;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;
import android.view.View;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.events.MapEventsReceiver;
import org.osmdroid.views.overlay.MapEventsOverlay;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private MapView map;
    private EditText etTitulo, etDescripcion;
    private Button btnGuardar;
    private GeoPoint ultimoClick;
    private ArrayList<Marker> marcadores = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().setUserAgentValue(getPackageName());
        setContentView(R.layout.activity_main);

        map = findViewById(R.id.map);
        etTitulo = findViewById(R.id.etTitulo);
        etDescripcion = findViewById(R.id.etDescripcion);
        btnGuardar = findViewById(R.id.btnGuardar);

        map.setTileSource(TileSourceFactory.MAPNIK);
        map.getController().setZoom(15.0);
        map.getController().setCenter(new GeoPoint(-17.7833, -63.1821)); // SCZ ejemplo

        // Detectar clic en mapa
        MapEventsReceiver mReceiver = new MapEventsReceiver() {
            @Override
            public boolean singleTapConfirmedHelper(GeoPoint p) {
                ultimoClick = p;
                Toast.makeText(MainActivity.this, "Ubicación seleccionada", Toast.LENGTH_SHORT).show();
                return true;
            }
            @Override
            public boolean longPressHelper(GeoPoint p) { return false; }
        };
        map.getOverlays().add(new MapEventsOverlay(mReceiver));

        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ultimoClick == null) {
                    Toast.makeText(MainActivity.this, "Primero toca el mapa", Toast.LENGTH_SHORT).show();
                    return;
                }
                String titulo = etTitulo.getText().toString();
                String desc = etDescripcion.getText().toString();

                Marker marcador = new Marker(map);
                marcador.setPosition(ultimoClick);
                marcador.setTitle(titulo);
                marcador.setSubDescription(desc);
                marcador.setOnMarkerClickListener((marker, mapView) -> {
                    marker.showInfoWindow();
                    return true;
                });
                map.getOverlays().add(marcador);
                marcadores.add(marcador);
                map.invalidate();

                etTitulo.setText("");
                etDescripcion.setText("");
                Toast.makeText(MainActivity.this, "Marcador guardado", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        map.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        map.onPause();
    }
}