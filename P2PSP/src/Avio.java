import java.util.ArrayList;
import java.util.List;

class Avio implements Runnable {
    private String id;
    private EstatAvio estat;
    private EstatAvio estatInicial;
    private TorreControl torre;
    private boolean haAterrat = false;
    private boolean haEnlairat = false;
    private List<String> historial = new ArrayList<>();

    public Avio(String id, TorreControl torre) {
        this.id = id;
        this.torre = torre;

        if (Math.random() < 0.5) {
            this.estat = EstatAvio.EN_VOL;
            this.estatInicial = EstatAvio.EN_VOL;
            this.haAterrat = false;
            this.haEnlairat = false;
        } else {
            this.estat = EstatAvio.EN_TERMINAL;
            this.estatInicial = EstatAvio.EN_TERMINAL;
            this.haAterrat = true;
            this.haEnlairat = false;
        }
    }

    public synchronized EstatAvio getEstat() {
        return estat;
    }

    public List<String> getHistorial() {
        return historial;
    }

    public String getId() {
        return id;
    }

    public EstatAvio getEstatInicial() {
        return estatInicial;
    }

    public synchronized void canviarEstat(EstatAvio nouEstat) {
        this.estat = nouEstat;
        //System.out.println("[" + id + "] passa a " + nouEstat);
        historial.add("[" + System.currentTimeMillis() + "] -> " + nouEstat);
    }

    @Override
    public void run() {

        try {
            if (estatInicial == EstatAvio.EN_VOL) {
                // --- CICLE: vol -> aterrar -> terminal -> enlairar -> vol ---
                while (!haAterrat || !haEnlairat) {

                    // PRIMER: si encara no ha aterrat, ha d’entrar en aterratge
                    if (!haAterrat) {
                        Thread.sleep(3000 + (long) (Math.random() * 14000));
                        torre.solicitarAterrament(this);
                        canviarEstat(EstatAvio.ATERRANT);
                        Thread.sleep(2000); // temps d’aterratge
                        torre.notificarAlliberamentPista(this);
                        haAterrat = true;
                        canviarEstat(EstatAvio.EN_TERMINAL);
                        Thread.sleep(4000); // temps al terminal
                    }

                    // DESPRÉS: si ja ha aterrat però encara no s’ha enlairat
                    else if (!haEnlairat) {
                        Thread.sleep((long) (Math.random() * 3000));
                        torre.solicitarEnlairament(this);
                        canviarEstat(EstatAvio.ENLAIRANT_SE);
                        Thread.sleep(2000); // temps d’enlairament
                        haEnlairat = true;
                        canviarEstat(EstatAvio.EN_VOL);
                        torre.notificarAlliberamentPista(this);
                    }
                    // petita pausa abans de tornar a decidir
                    Thread.sleep(500 + (long) (Math.random() * 1000));
                }
            }
            else {
                // --- CICLE: terminal -> enlairar -> vol -> aterrar -> terminal ---
                canviarEstat(EstatAvio.EN_TERMINAL);
                Thread.sleep(4000); // temps en terminal
                torre.solicitarEnlairament(this);
                canviarEstat(EstatAvio.ENLAIRANT_SE);
                Thread.sleep(2000); //temps d'enlairament
                canviarEstat(EstatAvio.EN_VOL);
                torre.notificarAlliberamentPista(this);
                haEnlairat = true;

                // aterrar
                Thread.sleep((long) (Math.random() * 3000));
                torre.solicitarAterrament(this);
                canviarEstat(EstatAvio.ATERRANT);
                Thread.sleep(2000); //temps d'aterrament
                torre.notificarAlliberamentPista(this);
                haAterrat = true;
                canviarEstat(EstatAvio.EN_TERMINAL);
            }

        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

}