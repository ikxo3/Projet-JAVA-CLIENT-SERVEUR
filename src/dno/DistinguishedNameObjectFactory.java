package dno;

import dno.DNOExceptions.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Factory Singleton responsable de la création des objets DN et DNO.
 * Les classes internes sont privées pour garantir l'encapsulation.
 */
public final class DistinguishedNameObjectFactory {

    private static DistinguishedNameObjectFactory INSTANCE;
    private Encoder encoder;

    private DistinguishedNameObjectFactory() {}

    /**
     * Retourne l'instance unique de la factory.
     * @return L'instance unique.
     */
    public static synchronized DistinguishedNameObjectFactory getInstance() {
        if (INSTANCE == null) INSTANCE = new DistinguishedNameObjectFactory();
        return INSTANCE;
    }

    /**
     * Définit l'algorithme d'encodage à utiliser.
     * @param e L'encoder choisi.
     */
    public void setEncoder(Encoder e) { this.encoder = e; }

    /**
     * @return L'encoder actuellement configuré.
     */
    public Encoder getEncoder()       { return encoder; }

    /**
     * Représente un nom distingué (Name + Code).
     */
    private static final class DistinguishedName implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String name;
        private final String code;

        DistinguishedName(String name, String code) throws InvalidCodeException {
            if (name == null || name.isEmpty())
                throw new InvalidCodeException("Nom DN invalide");
            if (code == null || code.isEmpty())
                throw new InvalidCodeException("Code DN invalide");
            this.name = name; this.code = code;
        }
        String getName() { return name; }
        String getCode() { return code; }
    }

    /**
     * Représente un objet complet (DN + Contenu + Propriétaire).
     */
    private static final class DistinguishedNameObject implements Serializable {
        private static final long serialVersionUID = 1L;
        private final DistinguishedName dn;
        private TransferableObject object;
        private final String owner;

        DistinguishedNameObject(DistinguishedName dn, TransferableObject obj, String owner) {
            this.dn = dn;
            this.object = obj;
            this.owner = owner;
            if (obj != null) obj.setFrom(owner);
        }
        String getCode()  { return dn.getCode(); }
        String getName()  { return dn.getName(); }
        String getOwner() { return owner; }
        TransferableObject getTransferableObject() { return object; }

        PublicView toPublicView() {
            return new PublicView(getName(), getCode(), getOwner(),
                    object == null ? null : object.getTypeName(),
                    object == null ? null : object.getObject());
        }
    }

    /**
     * Version publique et sérialisable d'un DNO (sans les détails internes).
     */
    public static final class PublicView implements Serializable {
        private static final long serialVersionUID = 1L;
        public final String name;
        public final String code;
        public final String owner;
        public final String type;
        public final Object content;

        PublicView(String name, String code, String owner, String type, Object content) {
            this.name = name; this.code = code; this.owner = owner;
            this.type = type; this.content = content;
        }
        @Override public String toString() {
            return name + " [" + code + "] owner=" + owner + " type=" + type;
        }
    }

    /**
     * Liste des DNO d'un client (hérite de ArrayList).
     */
    public static final class DistinguishedNameObjectList
            extends ArrayList<DistinguishedNameObject> {

        private static final long serialVersionUID = 1L;

        /**
         * Convertit la liste interne en liste de PublicView.
         * @return La liste des vues publiques.
         */
        public List<PublicView> toPublicViews() {
            List<PublicView> out = new ArrayList<>();
            for (DistinguishedNameObject d : this) out.add(d.toPublicView());
            return out;
        }
    }

    /**
     * Crée une nouvelle liste vide.
     * @return La liste vide.
     */
    public DistinguishedNameObjectList newList() {
        return new DistinguishedNameObjectList();
    }

    /**
     * Ajoute un objet de type String à la liste.
     */
    public void addStringObject(DistinguishedNameObjectList list,
                                String name, String content, String owner)
            throws DNOException {
        ensureEncoder();
        try {
            DistinguishedName dn = new DistinguishedName(name, encoder.getCodeFromName(name));
            list.add(new DistinguishedNameObject(dn,
                    new TransferableObject.StringObject(content), owner));
        } catch (EncodingException e) {
            throw new DNOException("Encodage impossible", e);
        }
    }

    /**
     * Ajoute un objet de type Fichier à la liste.
     */
    public void addFileObject(DistinguishedNameObjectList list,
                              String name, String fileName, byte[] data, String owner)
            throws DNOException {
        ensureEncoder();
        try {
            DistinguishedName dn = new DistinguishedName(name, encoder.getCodeFromName(name));
            list.add(new DistinguishedNameObject(dn,
                    new TransferableObject.FileObject(fileName, data), owner));
        } catch (EncodingException e) {
            throw new DNOException("Encodage impossible", e);
        }
    }

    /**
     * Tente de décoder un nom à partir d'un code.
     */
    public String decodeName(String code) throws DNOException {
        ensureEncoder();
        try { return encoder.getNameFromCode(code); }
        catch (EncodingException e) { throw new DNOException("Décodage impossible", e); }
    }

    private void ensureEncoder() throws DNOException {
        if (encoder == null) throw new DNOException("Aucun encoder configuré");
    }
}