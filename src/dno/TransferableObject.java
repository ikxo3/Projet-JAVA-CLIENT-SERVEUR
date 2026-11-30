package dno;

import java.io.Serializable;

/**
 * Interface commune aux objets transférables dans un DNO.
 */
public interface TransferableObject extends Serializable {

    void display();
    Object getObject();
    void setObject(Object o);
    String getFrom();
    void setFrom(String from);
    String getDets();
    void setDets(String dest);
    String getTypeName();

    /** Objet textuel (message). */
    class StringObject implements TransferableObject {
        private static final long serialVersionUID = 1L;
        private String content;
        private String from;
        private String dets;

        public StringObject(String content) { this.content = content; }

        @Override public void display() { System.out.println("[StringObject] " + content); }
        @Override public Object getObject() { return content; }
        @Override public void setObject(Object o) {
            if (!(o instanceof String))
                throw new IllegalArgumentException("StringObject attend un String");
            this.content = (String) o;
        }
        @Override public String getFrom() { return from; }
        @Override public void setFrom(String from) { this.from = from; }
        @Override public String getDets() { return dets; }
        @Override public void setDets(String dest) { this.dets = dest; }
        @Override public String getTypeName() { return "STRING"; }
    }

    /** Objet fichier. */
    class FileObject implements TransferableObject {
        private static final long serialVersionUID = 1L;
        private String fileName;
        private byte[] data;
        private String from;
        private String dets;

        public FileObject(String fileName, byte[] data) {
            this.fileName = fileName; this.data = data;
        }
        public String getFileName() { return fileName; }
        public byte[] getData()     { return data; }

        @Override public void display() {
            System.out.println("[FileObject] " + fileName + " (" + (data == null ? 0 : data.length) + " octets)");
        }
        @Override public Object getObject() { return data; }
        @Override public void setObject(Object o) {
            if (!(o instanceof byte[]))
                throw new IllegalArgumentException("FileObject attend byte[]");
            this.data = (byte[]) o;
        }
        @Override public String getFrom() { return from; }
        @Override public void setFrom(String from) { this.from = from; }
        @Override public String getDets() { return dets; }
        @Override public void setDets(String dest) { this.dets = dest; }
        @Override public String getTypeName() { return "FILE:" + fileName; }
    }
}