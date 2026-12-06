package dno;

import dno.DNOExceptions.EncodingException;
import java.util.Random;

/**
 * Contrat commun pour les algorithmes d'encodage.
 * Toute classe implémentant cette interface doit fournir un code à partir d'un nom.
 */
public interface Encoder {

    /**
     * Transforme un nom en code.
     * @param name Le nom de l'objet (ex: "lieu").
     * @return Le code généré (ex: "937403").
     * @throws EncodingException Si le nom est invalide (vide ou null).
     */
    String getCodeFromName(String name) throws EncodingException;

    /**
     * Tente de retrouver le nom à partir du code.
     * (Non utilisé dans le flux réel car les codes sont non réversibles).
     * @param code Le code.
     * @return Une chaîne représentant le nom (ou une valeur fictive).
     * @throws EncodingException Si le code est invalide.
     */
    String getNameFromCode(String code) throws EncodingException;

    /**
     * @return Le nom de l'algorithme (ex: "RANDOM").
     */
    String getAlgorithmName();

    /**
     * Algorithme 1 : Génère 6 chiffres totalement aléatoires.
     */
    class RandomNumericEncoder implements Encoder {
        private static final Random random = new Random();

        @Override
        public String getCodeFromName(String name) throws EncodingException {
            if (name == null || name.isEmpty())
                throw new EncodingException("Nom vide pour RandomNumericEncoder");
            int num = random.nextInt(1000000);
            return String.format("%06d", num);
        }

        @Override
        public String getNameFromCode(String code) throws EncodingException {
            return "NomInconnu_" + code;
        }

        @Override public String getAlgorithmName() { return "RANDOM_NUMERIC"; }
    }

    /**
     * Algorithme 2 : Génère 6 chiffres basés sur une somme mathématique (Hash).
     * Le même nom donnera toujours le même code.
     */
    class HashNumericEncoder implements Encoder {

        @Override
        public String getCodeFromName(String name) throws EncodingException {
            if (name == null || name.isEmpty())
                throw new EncodingException("Nom vide pour HashNumericEncoder");

            long somme = 0;
            for (char c : name.toCharArray()) {
                somme += (int) c;
            }

            long hashValue = somme * 31;
            hashValue += name.length() * 17;
            long code = hashValue % 1000000;

            return String.format("%06d", code);
        }

        @Override
        public String getNameFromCode(String code) throws EncodingException {
            return "NomInconnu2_" + code;
        }

        @Override public String getAlgorithmName() { return "HASH_NUMERIC"; }
    }
}