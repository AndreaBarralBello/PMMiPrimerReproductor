package com.example.miprimerreproductor;

import android.annotation.SuppressLint;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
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
    RecyclerView recyclerView;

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
        barra = findViewById(R.id.barra);
        recyclerView = findViewById(R.id.recyclerView);



        btnPlay.setOnClickListener((View.OnClickListener) this);
        btnContinuar.setOnClickListener((View.OnClickListener) this);
        btnParar.setOnClickListener((View.OnClickListener) this);
        btnPausa.setOnClickListener((View.OnClickListener) this);

        adapter = new AdaptadorCanciones(listaCanciones, new AdaptadorCanciones()
                .OnCancionClickListener(){
            @Override
            public void onCancionclick(Cancion cancion){}
        });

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
                paraMusica();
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
        //si esta sonando se para
        mediaPlayer = null;
        mediaPlayer = MediaPlayer.create(this, RUTA_MUSICA);
        mediaPlayer.start();

        btnPlay.setEnabled(false);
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

    private void paraMusica() {
        if((mediaPlayer != null) && (mediaPlayer != null)){
            playPosicion = 0;
            mediaPlayer.pause();
            btnPlay.setEnabled(true);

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

  //Creo la cola
    RequestQueue queue = Volley.newRequestQueue(this);

    JsonArrayRequest request = new JsonArrayRequest(
            Request.Method.GET,
            RUTA_MUSICA,
            null,
            new Response.Listener<JSONArray>() {
                @Override
                public void onResponse(JSONArray respuesta) {
                    try {
                        for (int i = 0; i < respuesta.length(); i++) {

                            JSONObject cancionJson = respuesta.getJSONObject(i);
                            String nombre = cancionJson.getString("nombre");
                            String url = cancionJson.getString("url");

                            listaCanciones.add(new Cancion(nombre, url));

                        }

                    } catch (JSONException ex) {

                    }

                }
                adaptador.notifyDataChanged();
            },

            new Respose.ErrorListener(){
                @Override
                public void onErrorResponse(VolleyError error){}

            }


    );





}