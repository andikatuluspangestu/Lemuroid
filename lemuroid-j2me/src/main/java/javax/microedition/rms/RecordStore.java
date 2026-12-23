package javax.microedition.rms;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** A record store kept in one file, rewritten after every change so nothing is lost when the game ends. */
public class RecordStore {
    public static final int AUTHMODE_PRIVATE = 0;
    public static final int AUTHMODE_ANY = 1;

    private static final int MAGIC = 0x524D5331;
    private static final String SUFFIX = ".rms";
    private static final Map<String, RecordStore> OPEN = new HashMap<String, RecordStore>();
    private static File directory;

    private final String name;
    private final File file;
    private final TreeMap<Integer, byte[]> records = new TreeMap<Integer, byte[]>();
    private final List<RecordListener> listeners = new ArrayList<RecordListener>();
    private int nextId = 1;
    private int version;
    private long lastModified = System.currentTimeMillis();
    private int openCount;

    private RecordStore(String name, File file) {
        this.name = name;
        this.file = file;
    }

    /** Runtime hook: where the stores of the running game live. */
    public static synchronized void internalSetDirectory(File dir) {
        directory = dir;
        OPEN.clear();
    }

    public static synchronized RecordStore openRecordStore(String recordStoreName, boolean createIfNecessary)
            throws RecordStoreException {
        if (recordStoreName == null || recordStoreName.length() == 0 || recordStoreName.length() > 32) {
            throw new IllegalArgumentException("Record store names have 1 to 32 characters");
        }
        RecordStore store = OPEN.get(recordStoreName);
        if (store == null) {
            File file = fileOf(recordStoreName);
            store = new RecordStore(recordStoreName, file);
            if (file.exists()) {
                store.read();
            } else if (createIfNecessary) {
                store.write();
            } else {
                throw new RecordStoreNotFoundException(recordStoreName);
            }
            OPEN.put(recordStoreName, store);
        }
        store.openCount++;
        return store;
    }

    public static RecordStore openRecordStore(String recordStoreName, boolean createIfNecessary, int authmode,
            boolean writable) throws RecordStoreException {
        return openRecordStore(recordStoreName, createIfNecessary);
    }

    public static RecordStore openRecordStore(String recordStoreName, String vendorName, String suiteName)
            throws RecordStoreException {
        return openRecordStore(recordStoreName, false);
    }

    public static synchronized void deleteRecordStore(String recordStoreName) throws RecordStoreException {
        if (OPEN.containsKey(recordStoreName)) {
            throw new RecordStoreException("The record store is open");
        }
        if (!fileOf(recordStoreName).delete()) {
            throw new RecordStoreNotFoundException(recordStoreName);
        }
    }

    public static synchronized String[] listRecordStores() {
        File[] files = directory == null ? null : directory.listFiles();
        List<String> names = new ArrayList<String>();
        if (files != null) {
            for (File f : files) {
                if (f.getName().endsWith(SUFFIX)) {
                    names.add(decode(f.getName().substring(0, f.getName().length() - SUFFIX.length())));
                }
            }
        }
        return names.isEmpty() ? null : names.toArray(new String[0]);
    }

    public synchronized void closeRecordStore() throws RecordStoreException {
        checkOpen();
        if (--openCount == 0) {
            listeners.clear();
            synchronized (RecordStore.class) {
                OPEN.remove(name);
            }
        }
    }

    public synchronized String getName() throws RecordStoreNotOpenException {
        checkOpen();
        return name;
    }

    public synchronized int getVersion() throws RecordStoreNotOpenException {
        checkOpen();
        return version;
    }

    public synchronized long getLastModified() throws RecordStoreNotOpenException {
        checkOpen();
        return lastModified;
    }

    public synchronized int getNumRecords() throws RecordStoreNotOpenException {
        checkOpen();
        return records.size();
    }

    public synchronized int getNextRecordID() throws RecordStoreException {
        checkOpen();
        return nextId;
    }

    public synchronized int getSize() throws RecordStoreNotOpenException {
        checkOpen();
        int size = 0;
        for (byte[] record : records.values()) {
            size += record.length;
        }
        return size;
    }

    public synchronized int getSizeAvailable() throws RecordStoreNotOpenException {
        checkOpen();
        return 4 * 1024 * 1024 - getSize();
    }

    public void setMode(int authmode, boolean writable) throws RecordStoreException {
    }

    public synchronized void addRecordListener(RecordListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public synchronized void removeRecordListener(RecordListener listener) {
        listeners.remove(listener);
    }

    public synchronized int addRecord(byte[] data, int offset, int numBytes) throws RecordStoreException {
        checkOpen();
        int id = nextId++;
        records.put(id, copy(data, offset, numBytes));
        changed();
        for (RecordListener l : new ArrayList<RecordListener>(listeners)) {
            l.recordAdded(this, id);
        }
        return id;
    }

    public synchronized void setRecord(int recordId, byte[] newData, int offset, int numBytes)
            throws RecordStoreException {
        find(recordId);
        records.put(recordId, copy(newData, offset, numBytes));
        changed();
        for (RecordListener l : new ArrayList<RecordListener>(listeners)) {
            l.recordChanged(this, recordId);
        }
    }

    public synchronized void deleteRecord(int recordId) throws RecordStoreException {
        find(recordId);
        records.remove(recordId);
        changed();
        for (RecordListener l : new ArrayList<RecordListener>(listeners)) {
            l.recordDeleted(this, recordId);
        }
    }

    public synchronized int getRecordSize(int recordId) throws RecordStoreException {
        return find(recordId).length;
    }

    public synchronized byte[] getRecord(int recordId) throws RecordStoreException {
        byte[] record = find(recordId);
        return record.length == 0 ? null : record.clone();
    }

    public synchronized int getRecord(int recordId, byte[] buffer, int offset) throws RecordStoreException {
        byte[] record = find(recordId);
        System.arraycopy(record, 0, buffer, offset, record.length);
        return record.length;
    }

    public synchronized RecordEnumeration enumerateRecords(RecordFilter filter, RecordComparator comparator,
            boolean keepUpdated) throws RecordStoreNotOpenException {
        checkOpen();
        return new Enumeration(filter, comparator, keepUpdated);
    }

    private synchronized List<Integer> select(RecordFilter filter, final RecordComparator comparator) {
        List<Integer> ids = new ArrayList<Integer>();
        for (Map.Entry<Integer, byte[]> e : records.entrySet()) {
            if (filter == null || filter.matches(e.getValue().clone())) {
                ids.add(e.getKey());
            }
        }
        if (comparator != null) {
            Collections.sort(ids, new Comparator<Integer>() {
                @Override
                public int compare(Integer a, Integer b) {
                    return comparator.compare(records.get(a).clone(), records.get(b).clone());
                }
            });
        }
        return ids;
    }

    private void checkOpen() throws RecordStoreNotOpenException {
        if (openCount <= 0) {
            throw new RecordStoreNotOpenException(name);
        }
    }

    private byte[] find(int recordId) throws RecordStoreException {
        checkOpen();
        byte[] record = records.get(recordId);
        if (record == null) {
            throw new InvalidRecordIDException("No record " + recordId);
        }
        return record;
    }

    private static byte[] copy(byte[] data, int offset, int length) {
        byte[] out = new byte[length];
        if (length > 0) {
            System.arraycopy(data, offset, out, 0, length);
        }
        return out;
    }

    private void changed() throws RecordStoreException {
        version++;
        lastModified = System.currentTimeMillis();
        write();
    }

    private void read() throws RecordStoreException {
        try {
            DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(file)));
            try {
                if (in.readInt() != MAGIC) {
                    throw new RecordStoreException("Not a record store: " + name);
                }
                nextId = in.readInt();
                version = in.readInt();
                lastModified = in.readLong();
                int count = in.readInt();
                for (int i = 0; i < count; i++) {
                    int id = in.readInt();
                    byte[] record = new byte[in.readInt()];
                    in.readFully(record);
                    records.put(id, record);
                }
            } finally {
                in.close();
            }
        } catch (IOException e) {
            throw new RecordStoreException(e.toString());
        }
    }

    // Written to a second file first, so a game that is killed halfway keeps its previous save.
    private void write() throws RecordStoreException {
        File next = new File(file.getPath() + ".tmp");
        try {
            file.getParentFile().mkdirs();
            FileOutputStream stream = new FileOutputStream(next);
            DataOutputStream out = new DataOutputStream(new BufferedOutputStream(stream));
            try {
                out.writeInt(MAGIC);
                out.writeInt(nextId);
                out.writeInt(version);
                out.writeLong(lastModified);
                out.writeInt(records.size());
                for (Map.Entry<Integer, byte[]> e : records.entrySet()) {
                    out.writeInt(e.getKey());
                    out.writeInt(e.getValue().length);
                    out.write(e.getValue());
                }
                out.flush();
                stream.getFD().sync();
            } finally {
                out.close();
            }
        } catch (IOException e) {
            throw new RecordStoreException(e.toString());
        }
        // Android replaces the old file in one step. Windows needs it gone first.
        if (!next.renameTo(file) && !(file.delete() && next.renameTo(file))) {
            throw new RecordStoreException("Cannot save " + name);
        }
    }

    // Store names may hold any character, so file names are their UTF-8 bytes in hex.
    private static File fileOf(String name) {
        if (directory == null) {
            throw new IllegalStateException("No game is running");
        }
        try {
            StringBuilder hex = new StringBuilder();
            for (byte b : name.getBytes("UTF-8")) {
                hex.append(Character.forDigit((b >> 4) & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
            }
            return new File(directory, hex + SUFFIX);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String decode(String hex) {
        byte[] bytes = new byte[hex.length() / 2];
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
        }
        try {
            return new String(bytes, "UTF-8");
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private class Enumeration implements RecordEnumeration {
        private final RecordFilter filter;
        private final RecordComparator comparator;
        private boolean keptUpdated;
        private List<Integer> ids;
        private int seenVersion;
        /** The position between two records: nextRecord reads ids[cursor]. */
        private int cursor;
        private boolean started;

        Enumeration(RecordFilter filter, RecordComparator comparator, boolean keepUpdated) {
            this.filter = filter;
            this.comparator = comparator;
            this.keptUpdated = keepUpdated;
            rebuild();
        }

        private void refresh() {
            if (keptUpdated && seenVersion != version) {
                rebuild();
            }
        }

        @Override
        public int numRecords() {
            refresh();
            return ids.size();
        }

        @Override
        public byte[] nextRecord() throws RecordStoreException {
            return getRecord(nextRecordId());
        }

        @Override
        public int nextRecordId() throws InvalidRecordIDException {
            refresh();
            if (cursor >= ids.size()) {
                throw new InvalidRecordIDException("No more records");
            }
            started = true;
            return ids.get(cursor++);
        }

        @Override
        public byte[] previousRecord() throws RecordStoreException {
            return getRecord(previousRecordId());
        }

        @Override
        public int previousRecordId() throws InvalidRecordIDException {
            refresh();
            // Going back before anything was read starts from the end.
            if (!started) {
                cursor = ids.size();
                started = true;
            }
            if (cursor <= 0) {
                throw new InvalidRecordIDException("No more records");
            }
            return ids.get(--cursor);
        }

        @Override
        public boolean hasNextElement() {
            refresh();
            return cursor < ids.size();
        }

        @Override
        public boolean hasPreviousElement() {
            refresh();
            return started ? cursor > 0 : !ids.isEmpty();
        }

        @Override
        public void reset() {
            cursor = 0;
            started = false;
        }

        @Override
        public void rebuild() {
            ids = select(filter, comparator);
            seenVersion = version;
            reset();
        }

        @Override
        public void keepUpdated(boolean keepUpdated) {
            keptUpdated = keepUpdated;
            if (keepUpdated) {
                rebuild();
            }
        }

        @Override
        public boolean isKeptUpdated() {
            return keptUpdated;
        }

        @Override
        public void destroy() {
            ids = new ArrayList<Integer>();
            keptUpdated = false;
        }
    }
}
