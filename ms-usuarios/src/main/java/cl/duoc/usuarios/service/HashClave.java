package cl.duoc.usuarios.service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import org.springframework.stereotype.Component;

// Convierte una clave en un hash con PBKDF2 (viene incluido en Java, no necesita librerías).
// Se guarda "sal:hash" en Base64. La sal es aleatoria, así dos usuarios con la misma clave
// tienen hashes distintos. No se puede volver del hash a la clave: para comprobarla se calcula de nuevo.
@Component
public class HashClave {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final int ITERACIONES = 65536;
    private static final int LARGO_BITS = 256;
    private final SecureRandom aleatorio = new SecureRandom();

    public String generar(String clave) {
        byte[] sal = new byte[16];
        aleatorio.nextBytes(sal);
        byte[] hash = calcular(clave, sal);
        Base64.Encoder b64 = Base64.getEncoder();
        return b64.encodeToString(sal) + ":" + b64.encodeToString(hash);
    }

    public boolean coincide(String clave, String guardado) {
        String[] partes = guardado.split(":");
        if (partes.length != 2) {
            return false;
        }
        Base64.Decoder b64 = Base64.getDecoder();
        byte[] sal = b64.decode(partes[0]);
        byte[] esperado = b64.decode(partes[1]);
        // Comparación en tiempo constante (no revela cuántos bytes coinciden)
        return MessageDigest.isEqual(esperado, calcular(clave, sal));
    }

    private byte[] calcular(String clave, byte[] sal) {
        try {
            PBEKeySpec spec = new PBEKeySpec(clave.toCharArray(), sal, ITERACIONES, LARGO_BITS);
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            // No debería pasar: PBKDF2 viene en todas las versiones de Java
            throw new IllegalStateException("No se pudo calcular el hash", e);
        }
    }
}
