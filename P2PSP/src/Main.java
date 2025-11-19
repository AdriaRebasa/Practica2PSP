import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

void main() {

    Scanner sc = new Scanner(System.in);

    int numAvions;
    do {
        System.out.print("Nombre total d'avions (minim 10): ");
        numAvions = sc.nextInt();
    } while (numAvions < 10);

    int numPistes;
    do {
        System.out.print("Nombre de pistes disponibles (minim 2): ");
        numPistes = sc.nextInt();
    } while (numPistes < 2);

    TorreControl torre = new TorreControl(numPistes);
    List<Avio> avions = new ArrayList<>();
    List<Thread> fils = new ArrayList<>();

    // --- CREAR FIL METEOROLOGIA ---
    Meteorologia meteo = new Meteorologia(torre);
    Thread filMeteo = new Thread(meteo);
    filMeteo.start();


    // --- CREAR AVIONS ---
    for (int i = 1; i <= numAvions; i++) {
        Avio a = new Avio("AV" + i, torre);
        avions.add(a);
        Thread t = new Thread(a);
        fils.add(t);
        t.start();
    }

    long inici = System.currentTimeMillis();

    // --- MONITOR ---
    Thread monitor = new Thread(() -> {
        boolean algunFilViu = true;

        while (algunFilViu) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            System.out.println("\n--- ESTAT DELS AVIONS ---");
            mostrarAvions(avions);

            System.out.println("Pistes ocupades: "
                    + torre.getPistesOcupades()
                    + "/" + torre.getTotalPistesActuals());
            System.out.println("Clima actual: " + meteo.getNouClima());
            System.out.println("--------------------------");

            algunFilViu = fils.stream().anyMatch(Thread::isAlive);
        }
    });
    monitor.start();

    // --- ESPERAR FINAL ---
    for (Thread t : fils) {
        try {
            t.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    meteo.aturar(); // aturam meteorologia

    try {
        filMeteo.join();
    } catch (InterruptedException e) {
        e.printStackTrace();
    }

    try {
        monitor.join();
    } catch (InterruptedException e) {
        e.printStackTrace();
    }

    long fi = System.currentTimeMillis();

    System.out.println("\n--- SIMULACIO FINALITZADA ---");
    System.out.println("Temps total: " + (fi - inici) / 1000 + " segons");
    System.out.println("Nombre total d'operacions realitzades: " + (numAvions * 9));

    // --- GUARDAR HISTORIAL DE VOL EN FITXER ---
    try (PrintWriter pw = new PrintWriter(new FileWriter("P2PSP/src/log.txt"))) {

        pw.println("===== HISTORIAL DE LA SIMULACIO =====\n");

        for (Avio a : avions) {
            pw.println("Avió: " + a.getId());
            pw.println("Historial d'estats:");
            pw.println("Estat inicial: " + a.getEstatInicial());

            for (String entrada : a.getHistorial()) {
                pw.println("   " + entrada);
            }

            pw.println("--------------------------------------\n");
        }
        pw.println("Numero de pistes a la simulacio: " + torre.getTotalPistesActuals());

    } catch (IOException e) {
        e.printStackTrace();
    }

    System.out.println("\nS'ha generat el fitxer log.txt");
}

public void mostrarAvions(List<Avio> avions){
    for (Avio a : avions) {
        String estat = a.getEstat().toString();
        if(Objects.equals(estat, "ENLAIRANT_SE"))
            System.out.println("[" + a.getId() + "] " + estat + "\uD83D\uDEEB");
        else if (Objects.equals(estat,"ATERRANT")) {
            System.out.println("[" + a.getId() + "] " + estat + "\uD83D\uDEEC");
        } else if (Objects.equals(estat,"EN_TERMINAL")) {
            System.out.println("[" + a.getId() + "] " + estat + "\uD83D\uDCBA");
        } else if (Objects.equals(estat,"EN_VOL")) {
            System.out.println("[" + a.getId() + "] " + estat + "✈️");
        }else {
            System.out.println("[" + a.getId() + "] " + estat + "\uD83D\uDD30");
        }
    }
}
