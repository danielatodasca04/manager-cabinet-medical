package proiectp3;

import java.util.Date;

public class Programare {
    private Date data;
    private int ora;
    private Pacient pacient;
    private Medic medic;

    public Programare(int ora, Pacient pacient, Medic medic, Date data) {
        this.ora = ora;
        this.pacient = pacient;
        this.medic = medic;
        this.data = data;
    }
    public Date getData() {
        return data;
    }

    public Pacient getPacient() {
        return pacient;
    }

    public int getOra() {
        return ora;
    }

    public Medic getMedic() {
        return medic;
    }

}
