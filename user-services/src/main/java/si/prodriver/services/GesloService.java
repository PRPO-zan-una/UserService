package si.prodriver.services;

import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class GesloService {

    private static final int ITERATIONS = 310_000;
    private static final int MAX_ITERATIONS = 1_000_000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private final SecureRandom random = new SecureRandom();

    // Zgoščevanje gesla
    public String hashirajGeslo(String geslo) {

        if (geslo == null) {
            throw new IllegalArgumentException(
                "Geslo je obvezno."
            );
        }

        PBEKeySpec spec = null;

        try {
            // Ustvarimo naključno sol
            byte[] salt = new byte[SALT_LENGTH];
            random.nextBytes(salt);

            // Pripravimo podatke za zgoščevanje
            spec = new PBEKeySpec(
                    geslo.toCharArray(),
                    salt,
                    ITERATIONS,
                    KEY_LENGTH
            );

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] hash = factory.generateSecret(spec).getEncoded();

            // Shranimo algoritem, število ponovitev, sol in hash
            return "pbkdf2$" + ITERATIONS + "$"
                    + Base64.getEncoder().encodeToString(salt) + "$"
                    + Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            throw new IllegalStateException(
                "Napaka pri zgoščevanju gesla.", e
            );

        } finally {
            if (spec != null) {
                spec.clearPassword();
            }
        }
    }

    // Preverjanje vnesenega gesla
    public boolean preveriGeslo(String geslo, String shranjenHash) {

        if (geslo == null || shranjenHash == null) {
            return false;
        }

        PBEKeySpec spec = null;

        try {
            // Razdelimo shranjeno vrednost
            String[] deli = shranjenHash.split("\\$");

            if (deli.length != 4 || !deli[0].equals("pbkdf2")) {
                return false;
            }

            // Preberemo število ponovitev
            int iterations = Integer.parseInt(deli[1]);

            if (iterations < 1 || iterations > MAX_ITERATIONS) {
                return false;
            }

            // Pridobimo sol in pričakovani hash
            byte[] salt = Base64.getDecoder().decode(deli[2]);
            byte[] pricakovanHash = Base64.getDecoder().decode(deli[3]);

            if (salt.length != SALT_LENGTH || pricakovanHash.length != KEY_LENGTH / 8) {
                return false;
            }

            // Ponovno izračunamo hash vnesenega gesla
            spec = new PBEKeySpec(
                    geslo.toCharArray(),
                    salt,
                    iterations,
                    pricakovanHash.length * 8
            );

            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            byte[] izracunanHash = factory.generateSecret(spec).getEncoded();

            // Primerjamo oba hasha
            return MessageDigest.isEqual(
                    pricakovanHash,
                    izracunanHash
            );

        } catch (Exception e) {
            return false;

        } finally {
            if (spec != null) {
                spec.clearPassword();
            }
        }
    }
}
