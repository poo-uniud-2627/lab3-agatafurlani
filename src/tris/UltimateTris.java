// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
package tris;

import griglia.Griglia;   // vi servirà

/**
 * Una partita di Ultimate Tris: nove tris piccoli dentro un tris grande, 3 × 3.
 * Una casella si indica con quattro numeri da 0 a 2: rigaGrande e colonnaGrande dicono il tris
 * piccolo, riga e colonna la casella dentro il tris piccolo (dall'alto e da sinistra).
 *
 * Le regole:
 * 1. Comincia X; poi si gioca a turno. Si gioca in una casella vuota.
 * 2. La casella in cui si gioca manda l'altro nel tris piccolo nella stessa posizione: chi gioca
 *    nella casella (riga, colonna) di un tris piccolo manda l'avversario nel tris piccolo
 *    (riga, colonna) del tris grande. Alla prima mossa si gioca dove si vuole.
 * 3. Un tris piccolo lo vince chi ci fa tris per primo; da quel momento lì non si gioca più.
 *    Un tris piccolo pieno senza tris non lo vince nessuno.
 * 4. Se il tris piccolo dove si è mandati è già vinto o pieno, si gioca in qualunque tris piccolo
 *    non vinto e non pieno.
 * 5. Vince la partita chi vince tre tris piccoli in fila (riga, colonna o diagonale del tris grande):
 *    lì la partita finisce, e non si gioca più.
 *    Se non resta nessuna mossa possibile e nessuno ha vinto, la partita finisce pari.
 */
public class UltimateTris {
    private Griglia<Griglia<Segno>> grande;
    private boolean finita;
    private int riga;
    private int colonna;
    private boolean doveSiVuole;
    private Segno turno;
    private Segno vincitore;
    // scrivete qui i campi che vi servono: le caselle in una Griglia (un tris piccolo è una
    // Griglia<Segno>, il tris grande una Griglia<Griglia<Segno>>), di chi è il turno, dove si è mandati

    /** Una partita nuova: tutte le caselle vuote, tocca a X, si gioca dove si vuole. */
    public UltimateTris() {
        this.grande = new Griglia<>(3,3);
        int righe = grande.getRighe();
        int colonne = grande.getColonne();
        doveSiVuole = true;
        turno = Segno.X;
        vincitore = null;
        finita = false;

        for (int i = 0; i < righe; i++) {
            for (int j = 0; j < colonne; j++) {
                grande.metti(i, j, new Griglia<>(3, 3));
            }
        }
    }

    /** Chi deve giocare adesso: X o O. */
    public Segno getTurno() {
        return turno;
    }

    private boolean isFuori(int coordinata) {
        if (coordinata < 0 || coordinata > 2) {
            return true;
        } else {
            return false;
        }
    }

    private boolean isGiocabile(int rigaGrande, int colonnaGrande) {
        return (grande.get(rigaGrande, colonnaGrande).tris() == null
                && !grande.get(rigaGrande, colonnaGrande).isPiena());
    }

    private Segno lineaVinta(int r1, int c1, int r2, int c2, int r3, int c3) {
        Segno a = getVincitore(r1, c1);
        Segno b = getVincitore(r2, c2);
        Segno c = getVincitore(r3, c3);
        
        if (a == null) {
            return null;
        } else if (a == b) {
            if (a == c) {
                return a;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    private Segno trisGrande() {
        Segno vincitoreRiga;
        Segno vincitoreColonna;
        Segno vincitoreDiagonaleDX;
        Segno vincitoreDiagonaleSX;
        for (int i = 0; i < 3; i++) {
            vincitoreRiga = lineaVinta(i, 0, i, 1, i, 2);
            vincitoreColonna = lineaVinta(0, i, 1, i, 2, i);
            if (vincitoreRiga != null) {
                return vincitoreRiga;
            } else if (vincitoreColonna != null) {
                return vincitoreColonna;
            }
        }
        vincitoreDiagonaleDX = lineaVinta(0, 0, 1, 1, 2, 2);
        vincitoreDiagonaleSX = lineaVinta(0, 2, 1, 1, 2, 0);
        if (vincitoreDiagonaleDX != null) {
            return vincitoreDiagonaleDX;
        }
        if (vincitoreDiagonaleSX != null) {
            return vincitoreDiagonaleSX;
        }
        return null;
    }

    private boolean esisteTrisGiocabile() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (isGiocabile(i, j)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Il segno nella casella, o null se è vuota. Se uno dei numeri non è fra 0 e 2 lancia IllegalArgumentException. */
    public Segno get(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if (isFuori(riga) || isFuori(colonna) || isFuori(rigaGrande) || isFuori(colonnaGrande)) {
            throw new IllegalArgumentException("Gli input di righe e colonne non sono validi.");
        } else {
            return grande.get(rigaGrande, colonnaGrande).get(riga, colonna);
        }
    }

    /** Chi ha vinto il tris piccolo (rigaGrande, colonnaGrande), o null se non l'ha vinto nessuno. Se fuori, IllegalArgumentException. */
    public Segno getVincitore(int rigaGrande, int colonnaGrande) {
        if (isFuori(rigaGrande) || isFuori(colonnaGrande)) {
            throw new IllegalArgumentException("Gli input di righe e colonne non sono validi.");
        } else {
            return grande.get(rigaGrande, colonnaGrande).tris();
        }
    }

    /** Chi ha vinto la partita, o null se non l'ha vinta nessuno (ancora, o perché è finita pari). */
    public Segno getVincitore() {
        return vincitore;
    }

    /** Vero se la partita è finita: qualcuno l'ha vinta, o non resta nessuna mossa possibile. */
    public boolean isFinita() {
        return finita;
    }

    /**
     * Vero se chi ha il turno può giocare in quella casella, secondo le regole: i numeri fra 0 e 2,
     * la partita non finita, la casella vuota, il tris piccolo non vinto, e quello dove si è mandati
     * (o uno qualunque non vinto e non pieno, se quello dove si è mandati è vinto o pieno).
     */
    public boolean isValida(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if (isFuori(riga) || isFuori(colonna) || isFuori(rigaGrande) || isFuori(colonnaGrande)) {
            return false;
        }
        if (grande.get(rigaGrande, colonnaGrande).get(riga, colonna) != null) {
            return false;
        }
        if (!isFinita() && isGiocabile(rigaGrande, colonnaGrande) && (doveSiVuole || (rigaGrande == this.riga && colonnaGrande == this.colonna))) {
                return true;
            }
        return false;
    }

    /**
     * Mette il segno di chi ha il turno nella casella, e passa il turno all'altro.
     * Se la mossa non è valida (isValida è falso) lancia IllegalArgumentException, e la partita non cambia.
     */
    public void gioca(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if (!isValida(rigaGrande, colonnaGrande, riga, colonna)) {
            throw new IllegalArgumentException("La mossa non è valida.");
        }
        grande.get(rigaGrande, colonnaGrande).metti(riga, colonna, turno);
        if (isGiocabile(riga, colonna)) {
            doveSiVuole = false;
            this.riga = riga;
            this.colonna = colonna;
        } else {
            doveSiVuole = true;
        }
        Segno v = trisGrande();
        if (v != null) {
            vincitore = v;
            finita = true;
        }
        if (!finita && !esisteTrisGiocabile()) {
            finita = true;
        }
        if (turno == Segno.X) {
            turno = Segno.O;
        } else {
            turno = Segno.X;
        }
    }
}
