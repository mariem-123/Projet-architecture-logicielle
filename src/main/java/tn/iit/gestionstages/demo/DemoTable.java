package tn.iit.gestionstages.demo;

import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

/** TEMPORAIRE : une « table » en mémoire, avec identifiants automatiques. */
class DemoTable<T> {

    private final Map<Long, T> lignes = new ConcurrentSkipListMap<>();
    private final AtomicLong sequence = new AtomicLong();

    Long ajouter(T ligne) {
        Long id = sequence.incrementAndGet();
        lignes.put(id, ligne);
        return id;
    }

    void remplacer(Long id, T ligne) {
        lignes.put(id, ligne);
    }

    void supprimer(Long id) {
        lignes.remove(id);
    }

    T get(Long id) {
        return id == null ? null : lignes.get(id);
    }

    boolean contient(Long id) {
        return get(id) != null;
    }

    Stream<Map.Entry<Long, T>> flux() {
        return lignes.entrySet().stream();
    }
}
