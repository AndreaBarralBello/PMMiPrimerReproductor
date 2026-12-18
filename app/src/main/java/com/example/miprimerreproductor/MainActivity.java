package com.example.miprimerreproductor;

import android.annotation.SuppressLint;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewTreeLifecycleOwner;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements View.OnClickListener, AdaptadorCanciones.OnCancionClickListener {

    //Ruta del archivo
    private static final Uri RUTA_MUSICA= Uri.parse("https://colexio-karbo.com/canciones");
    MediaPlayer mediaPlayer;

    List<Cancion> listaCanciones = new ArrayList<>();

    //Guarda la posición donde se está reproduciendo
    int playPosicion=0;
    Button btnPlay;
    Button btnContinuar;
    Button btnPausa;
    Button btnParar;

    SeekBar barra;
    RecyclerView rvCanciones;
    static TextView txtCancionActual;
    SeekBar sbBarrita;

    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable actualizarProgreso = new Runnable() {
        @Override
        public void run() {
            if (mediaPlayer != null && mediaPlayer.isPlaying()) {
                // Obtiene el milisegundo actual y actualiza el SeekBar
                int posicionActual = mediaPlayer.getCurrentPosition();
                sbBarrita.setProgress(posicionActual);
            }
            // Vuelve a ejecutar este bloque en 500 milisegundos
            handler.postDelayed(this, 500);
        }
    };




    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;



        });


        btnPlay = findViewById(R.id.btnPlay);
        btnContinuar = findViewById(R.id.btnContinuar);
        btnParar = findViewById(R.id.btnParar);
        btnPausa = findViewById(R.id.btnPausa);
        barra = findViewById(R.id.sbBarrita);
        rvCanciones = findViewById(R.id.rvCanciones);
        txtCancionActual = findViewById(R.id.txtCancionActual);
        sbBarrita = findViewById(R.id.sbBarrita);

        sbBarrita.setEnabled(false);



        btnPlay.setOnClickListener((View.OnClickListener) this);
        btnContinuar.setOnClickListener((View.OnClickListener) this);
        btnParar.setOnClickListener((View.OnClickListener) this);
        btnPausa.setOnClickListener((View.OnClickListener) this);

   rvCanciones.setLayoutManager(new LinearLayoutManager(this));
   rvCanciones.setAdapter(new AdaptadorCanciones(listaCanciones, this));

 sbBarrita.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
     @Override
     public void onProgressChanged(SeekBar seekBar, int progress, boolean b) {



     }

     @Override
     public void onStartTrackingTouch(SeekBar seekBar) {

     }

     @Override
     public void onStopTrackingTouch(SeekBar seekBar) {

     }

 });




        cargarCanciones();
    }


    @Override
    public void onClick(View view) {
        if(btnPlay==view){
            try{
                ponMusica();
            }catch (Exception e){
                e.printStackTrace();
            }
        }
        if(btnContinuar==view){
            try{
                continuarMusica();
            }catch (Exception e){
                e.printStackTrace();
            }
        }
        if(btnParar==view){
            try{
                paraMusica(true);
            }catch (Exception e){
                e.printStackTrace();
            }
        }
        if(btnPausa==view){
            try{
                pausaMusica();
            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }

    private void ponMusica() {

        if (!txtCancionActual.getText().equals("Ninguna canción seleccionada")) {
            //si esta sonando se para
            mediaPlayer = null;
            Uri rutaCancion = Uri.parse("http://dam2.colexio-karbo.com:7000/canciones/"+txtCancionActual.getText());
            mediaPlayer = MediaPlayer.create(this, rutaCancion);
            sbBarrita.setMax(mediaPlayer.getDuration());
            sbBarrita.setEnabled(true);

            mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    try{
                        paraMusica(true);
                    }catch(Exception e){
                        e.printStackTrace();
                    }
                }
            });
            mediaPlayer.start();
            Log.d("Andrea", ""+mediaPlayer.getDuration());

            handler.post(actualizarProgreso);
           btnPlay.setEnabled(false);
        }
    }

    private void continuarMusica() {

        if((mediaPlayer != null) && (mediaPlayer.isPlaying())){
            mediaPlayer.start();
            mediaPlayer.seekTo(playPosicion);
        }
    }

    private void pausaMusica() {
        //mira la posición donde está y la guarda
        if(mediaPlayer != null){
            playPosicion = mediaPlayer.getCurrentPosition();
            mediaPlayer.pause();

        }
    }

    private void paraMusica(boolean termina) {
        if(termina){
            playPosicion = 0;
            mediaPlayer.pause();
            btnPlay.setEnabled(true);
            btnPlay.setEnabled(true);
            btnContinuar.setEnabled(false);
            btnPausa.setEnabled(false);

        }

    }

    //ciclo de vida: cuando termina
    @Override
    protected void onDestroy() {
        super.onDestroy();
        terminaMediaPlayer();
    }

    private void terminaMediaPlayer() {
        if(mediaPlayer!=null){
            try {
                mediaPlayer.release();
            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }


    private void cargarCanciones() {
        Log.e("Andrea", "== cargarCanciones() INICIO ==");

        RequestQueue queue = Volley.newRequestQueue(this);

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                "http://dam2.colexio-karbo.com:7000/2025-27/moncho/canciones.php",
                null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray respuesta) {
                        Log.e("Andrea", "onResponse OK, canciones: " + respuesta.length());
                        try {
                            for (int i = 0; i < respuesta.length(); i++) {
                                JSONObject cancionJson = respuesta.getJSONObject(i);
                                Log.e("Andrea", "JSON item " + i + ": " + cancionJson.toString());
                                listaCanciones.add(new Cancion(cancionJson.getString("nombre")));
                            }
                        } catch (JSONException ex) {
                            Log.e("Andrea", "Error JSON", ex);
                        }
                        Log.e("Andrea", "listaCanciones.size = " + listaCanciones.size());
                        if (rvCanciones.getAdapter() != null) {
                            rvCanciones.getAdapter().notifyDataSetChanged();
                            Log.e("Andrea", "notifyDataSetChanged llamado");
                        } else {
                            Log.e("Andrea", "ADAPTADOR ES NULL");
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Andrea", "Error Volley", error);
                    }
                });

        queue.add(request);
        Log.e("Andrea", "queue.add(request) llamado");
    }

    @Override
    public void onCancionClick(Cancion cancion, int position) {
        txtCancionActual.setText(cancion.getNombre());
        playPosicion = 0;
        ponMusica();
    }
}