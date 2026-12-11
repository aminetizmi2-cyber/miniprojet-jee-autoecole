package ma.estk.autoecole.securite;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class MotsDePasse {
    private static final String ALGORITHME = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 600_000;
    private static final int TAILLE_SEL = 16;
    private static final int TAILLE_EMPREINTE = 32;

    private MotsDePasse() {
    }

    public static boolean verifier(char[] motDePasse, String empreinteStockee) {
        if (motDePasse == null || empreinteStockee == null) {
            return false;
        }

        String[] parties = empreinteStockee.split("\\$", -1);
        if (parties.length != 4
                || !ALGORITHME.equals(parties[0])
                || !Integer.toString(ITERATIONS).equals(parties[1])) {
            return false;
        }

        byte[] sel;
        byte[] empreinteAttendue;
        try {
            Base64.Decoder decodeur = Base64.getDecoder();
            sel = decodeur.decode(parties[2]);
            empreinteAttendue = decodeur.decode(parties[3]);
        } catch (IllegalArgumentException erreur) {
            return false;
        }

        if (sel.length != TAILLE_SEL || empreinteAttendue.length != TAILLE_EMPREINTE) {
            return false;
        }

        PBEKeySpec parametres = new PBEKeySpec(
                motDePasse, sel, ITERATIONS, TAILLE_EMPREINTE * Byte.SIZE);
        try {
            byte[] empreinteCalculee = SecretKeyFactory.getInstance(ALGORITHME)
                    .generateSecret(parametres)
                    .getEncoded();
            return MessageDigest.isEqual(empreinteAttendue, empreinteCalculee);
        } catch (GeneralSecurityException erreur) {
            throw new IllegalStateException("Impossible de verifier le mot de passe.", erreur);
        } finally {
            parametres.clearPassword();
        }
    }
}