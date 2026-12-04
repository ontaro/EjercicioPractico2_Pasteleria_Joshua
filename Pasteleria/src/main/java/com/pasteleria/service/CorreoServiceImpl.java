package com.pasteleria.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CorreoServiceImpl implements CorreoService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String remitente;

    @Override
    public void enviarCorreoActivacion(
            String destinatario,
            String nombre,
            String token) {

        String enlace = "http://localhost:8087/registro/activar?token="
                + token;

        String contenido = """
                Hola %s,

                Gracias por registrarse en Dulce Antojo.

                Para activar su cuenta, ingrese al siguiente enlace:

                %s

                Una vez activada su cuenta, podrá iniciar sesión
                y realizar sus pedidos.

                Saludos,
                Equipo de Dulce Antojo.
                """.formatted(nombre, enlace);

        SimpleMailMessage mensaje = new SimpleMailMessage();

        mensaje.setFrom(remitente);
        mensaje.setTo(destinatario);
        mensaje.setSubject("Activación de cuenta - Dulce Antojo");
        mensaje.setText(contenido);

        mailSender.send(mensaje);
    }
}