package com.example.miprimerreproductor;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

//El ViewHolder está dentro del adaptador (AdaptadorCanciones)

public class AdaptadorCanciones extends RecyclerView.Adapter<AdaptadorCanciones.ViewHolder> {

    //Interfaz para que la implemente main, para que se entere cuando se selecciona
    //una canción
    public interface  OnCancionClickListener{
        void onCancionClick (Cancion cancion, int position);
    }

    //Atributos la lista de canciones
    List<Cancion> listaCanciones;
    OnCancionClickListener listener;

    public AdaptadorCanciones(List<Cancion> listaCanciones, OnCancionClickListener listener) {
        this.listaCanciones = listaCanciones;
        this.listener = listener;
    }



    @NonNull
    @Override
    public AdaptadorCanciones.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        //infla las canciones
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cancion, parent,false);

        //devuelve el molde con las vistas infladas
        return new ViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull AdaptadorCanciones.ViewHolder holder, int position) {

        Cancion item = listaCanciones.get(position);

        holder.txtTituloCancion.setText(item.getNombre());

        holder.imCancion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(listener != null){
                    listener.onCancionClick(item, position);
                }
            }
        });


    }

    @Override
    public int getItemCount() {
        return listaCanciones.size();
    }


    //VIEWHOLDER
    public static class ViewHolder extends RecyclerView.ViewHolder{

        //Atributos
        TextView txtTituloCancion;
        ImageView imCancion;


        //Constructor


        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            this.txtTituloCancion = txtTituloCancion;
            this.imCancion = imCancion;
        }
    }
}
