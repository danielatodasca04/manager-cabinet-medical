package proiectp3;

public class Pacient {
    private int id;
    private String nume;
    private IstoricMedical istoricMedical;
    public Pacient(int id, String nume, IstoricMedical istoricMedical) {
        this.id = id;
        this.nume = nume;
        this.istoricMedical = istoricMedical;
    }
    public int getId() {
        return id;
    }
    public String getNume() {
        return nume;
    }
    public void setNume(String nume) {
        this.nume = nume;
    }
    public IstoricMedical getIstoricMedical() {
        return istoricMedical;
    }
}
