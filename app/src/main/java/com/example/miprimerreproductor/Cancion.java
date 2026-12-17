package com.example.miprimerreproductor;

public class Cancion {

    String nombre;
    String url;

    public Cancion(String nombre, String url) {
        this.nombre = nombre;
        this.url = url;
    }

    public Cancion(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
