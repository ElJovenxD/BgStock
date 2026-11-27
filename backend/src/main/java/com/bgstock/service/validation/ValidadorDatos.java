package com.bgstock.service.validation;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

import com.bgstock.service.exception.OperacionInvalidaException;

public final class ValidadorDatos {

    private static final Pattern CORREO = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private ValidadorDatos() {
    }

    public static String textoRequerido(String valor, String campo, int longitudMaxima) {
        if (valor == null || valor.isBlank()) {
            throw new OperacionInvalidaException(campo + " es obligatorio");
        }
        String limpio = valor.trim();
        if (limpio.length() > longitudMaxima) {
            throw new OperacionInvalidaException(campo + " no puede superar " + longitudMaxima + " caracteres");
        }
        return limpio;
    }

    public static String textoOpcional(String valor, String campo, int longitudMaxima) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        if (limpio.isEmpty()) {
            return null;
        }
        if (limpio.length() > longitudMaxima) {
            throw new OperacionInvalidaException(campo + " no puede superar " + longitudMaxima + " caracteres");
        }
        return limpio;
    }

    public static String correoOpcional(String valor) {
        String limpio = textoOpcional(valor, "correo", 150);
        if (limpio != null && !CORREO.matcher(limpio).matches()) {
            throw new OperacionInvalidaException("correo no tiene un formato valido");
        }
        return limpio;
    }

    public static String correoRequerido(String valor) {
        String limpio = textoRequerido(valor, "correo", 150);
        if (!CORREO.matcher(limpio).matches()) {
            throw new OperacionInvalidaException("correo no tiene un formato valido");
        }
        return limpio.toLowerCase(Locale.ROOT);
    }

    public static void requerido(Object valor, String campo) {
        if (valor == null) {
            throw new OperacionInvalidaException(campo + " es obligatorio");
        }
    }

    public static BigDecimal decimalNoNegativo(BigDecimal valor, String campo) {
        requerido(valor, campo);
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new OperacionInvalidaException(campo + " no puede ser negativo");
        }
        return valor;
    }

    public static BigDecimal decimalPositivo(BigDecimal valor, String campo) {
        requerido(valor, campo);
        if (valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new OperacionInvalidaException(campo + " debe ser mayor que cero");
        }
        return valor;
    }

    public static BigDecimal decimalEscalaMaxima(BigDecimal valor, String campo, int escala) {
        requerido(valor, campo);
        if (valor.stripTrailingZeros().scale() > escala) {
            throw new OperacionInvalidaException(campo + " admite como maximo " + escala + " decimales");
        }
        return valor;
    }

    public static String normalizarNombre(String valor) {
        String limpio = textoRequerido(valor, "nombre", 100);
        String sinAcentos = Normalizer.normalize(limpio, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinAcentos.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    }
}
