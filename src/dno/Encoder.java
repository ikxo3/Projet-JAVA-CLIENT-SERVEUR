package dno;

import dno.DNOExceptions.EncodingException;

import java.util.Random;

/**
 * Contrat commun des algorithmes d'encodage.
 */
public interface Encoder {

    String getCodeFromName(String name) throws EncodingException;
    String getNameFromCode(String code) throws EncodingException;
    String getAlgorithmName();

    /**
     * Algorithme 1 : Génère 6 chiffres aléatoires.
     */
    class RandomNumericEncoder implements Encoder {
        private static final Random random = new Random();

        @Override
        public String getCodeFromName(String name) throws EncodingException {
            if (name == null || name.isEmpty())
                throw new EncodingException("Nom vide pour RandomNumericEncoder");
            // Génère un nombre entre 000000 et 999999
            int num = random.nextInt(1000000);
            return String.format("%06d", num);
        }

        @Override
        public String getNameFromCode(String code) throws EncodingException {
            // Puisque les codes sont aléatoires, on ne peut pas retrouver le nom.
            // On retourne le code pour satisfaire la signature.
            return "NomInconnu_" + code;
        }

        @Override public String getAlgorithmName() { return "RANDOM_NUMERIC"; }
    }

    /**
     * Algorithme 2 : Génère 6 chiffres aléatoires aussi (mais différent).
     */
    class RandomNumericEncoder2 implements Encoder {
        private static final Random random = new Random();

        @Override
        public String getCodeFromName(String name) throws EncodingException {
            if (name == null || name.isEmpty())
                throw new EncodingException("Nom vide pour RandomNumericEncoder2");
            int num = random.nextInt(1000000);
            return String.format("%06d", num);
        }

        @Override
        public String getNameFromCode(String code) throws EncodingException {
            return "NomInconnu2_" + code;
        }

        @Override public String getAlgorithmName() { return "RANDOM_NUMERIC_2"; }
    }
}