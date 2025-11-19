import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.locks.*;

public class TorreControl {

    private int pistesOriginals;
    private int totalPistes;
    private int pistesOcupades = 0;

    private Lock lock = new ReentrantLock();
    private Condition pistaDisponible = lock.newCondition();

    private Queue<Avio> cuaAterrament = new LinkedList<>();
    private Queue<Avio> cuaEnlairament = new LinkedList<>();

    public TorreControl(int totalPistes) {
        this.pistesOriginals = totalPistes;
        this.totalPistes = totalPistes;
    }

    // --- AJUST METEOROLOGIA ---
    public void actualitzarCapacitatPerClima(int reduccio) {
        lock.lock();
        try {
            int novaCapacitat = Math.max(1, pistesOriginals - reduccio);
            totalPistes = novaCapacitat;
            System.out.println("➡️  Capacitat de pistes ara és: " + totalPistes);
            // avisar avions bloquejats
            pistaDisponible.signalAll();

        } finally {
            lock.unlock();
        }
    }

    // --- PETICIO ATERRAR ---
    public void solicitarAterrament(Avio avio) {
        lock.lock();
        try {
            cuaAterrament.add(avio);
            while (pistesOcupades >= totalPistes || cuaAterrament.peek() != avio) {
                avio.canviarEstat(EstatAvio.ESPERANT);
                pistaDisponible.await();
            }
            cuaAterrament.poll();
            pistesOcupades++;

        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            lock.unlock();
        }
    }

    // --- PETICIO ENLAIRAMENT ---
    public void solicitarEnlairament(Avio avio) {
        lock.lock();
        try {
            cuaEnlairament.add(avio);
            while (pistesOcupades >= totalPistes ||
                    !cuaAterrament.isEmpty() ||
                    cuaEnlairament.peek() != avio) {
                avio.canviarEstat(EstatAvio.ESPERANT);
                pistaDisponible.await();
            }
            cuaEnlairament.poll();
            pistesOcupades++;

        } catch (InterruptedException e) {
            e.printStackTrace();
        } finally {
            lock.unlock();
        }
    }

    // --- ALLIBERAR PISTA ---
    public void notificarAlliberamentPista(Avio avio) {
        lock.lock();
        try {
            pistesOcupades--;
            pistaDisponible.signalAll();
        } finally {
            lock.unlock();
        }
    }

    public int getPistesOcupades() {
        lock.lock();
        try {
            return pistesOcupades;
        } finally {
            lock.unlock();
        }
    }

    public int getTotalPistesActuals() {
        lock.lock();
        try {
            return totalPistes;
        } finally {
            lock.unlock();
        }
    }
}
