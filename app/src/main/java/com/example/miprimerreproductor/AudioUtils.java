package com.example.miprimerreproductor;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import java.io.IOException;


public class AudioUtils {


    public static Bitmap obtenerCaratulaMp3(Context context, Uri audioUri) {

        MediaMetadataRetriever retriever = new MediaMetadataRetriever();

        try {
            // Si tienes una ruta String en lugar de Uri, usa: retriever.setDataSource(rutaArchivo);
            retriever.setDataSource(context, audioUri);


            // Extrae los bytes de la etiqueta ID3 (APIC)
            byte[] artBytes = retriever.getEmbeddedPicture();


            if (artBytes != null) {
                return BitmapFactory.decodeByteArray(artBytes, 0, artBytes.length);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // Siempre libera el recurso para evitar fugas de memoria
            try {
                retriever.release();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }
}