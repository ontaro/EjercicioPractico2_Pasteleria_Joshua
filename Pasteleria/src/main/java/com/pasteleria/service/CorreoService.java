package com.pasteleria.service;

public interface CorreoService {

    void enviarCorreoActivacion(
            String destinatario,
            String nombre,
            String token);
}