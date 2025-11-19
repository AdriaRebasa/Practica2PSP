import java.util.Random;

public class Meteorologia implements Runnable {

    public enum Clima {
        BONTEMPS, BOIRA, VENT, TEMPESTA
    }

    private Clima nouClima = Clima.BONTEMPS;
    private TorreControl torre;
    private boolean activa = true;
    private Random random = new Random();

    public Meteorologia(TorreControl torre) {
        this.torre = torre;
    }

    public Clima getNouClima() {
        return nouClima;
    }

    private Clima getClimaProbabilistic() {

        int r = random.nextInt(100);  // 0-99

        if (r < 75) return Clima.BONTEMPS;    // 75%
        else if (r < 85) return Clima.VENT;   // 10%
        else if (r < 95) return Clima.BOIRA;  // 10%
        else return Clima.TEMPESTA;           // 5%
    }

    @Override
    public void run() {
        while (activa) {

            try {
                Thread.sleep(5000 + random.nextInt(3000)); // canvi cada 5-8 s
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            nouClima = getClimaProbabilistic();

            int reduccio = switch (nouClima) {
                case BONTEMPS -> 0;
                case BOIRA, VENT -> 1;
                case TEMPESTA -> 2;
            };

            mostrarCanvis(reduccio);
            torre.actualitzarCapacitatPerClima(reduccio);
        }
    }

    private void mostrarCanvis(int reduccio) {
        System.out.println("\n⚠️CANVI DE METEOROLOGIA⚠️");
        if (nouClima == Clima.BONTEMPS) {
            System.out.print("☀\uFE0F");
        } else if (nouClima == Clima.BOIRA) {
            System.out.print("\uD83D\uDEAC");
        } else if (nouClima == Clima.TEMPESTA) {
            System.out.print("\uD83C\uDF29\uFE0F");
        } else {
            System.out.print("\uD83C\uDF2C\uFE0F");
        }
        System.out.println(nouClima + " (-" + reduccio + " pistes)");
    }

    public void aturar() {
        activa = false;
    }
}
