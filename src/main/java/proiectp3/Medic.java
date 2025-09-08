package proiectp3;

public class Medic {
    private int id;
    private String nume;
    private String specializare;
    private String email;

    public Medic(int id, String nume, String specializare, String email) {
        this.id = id;
        this.nume = nume;
        this.specializare = specializare;
        this.email = email;
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getNume() {
        return nume;
    }
    public void setNume(String nume) {
        this.nume = nume;
    }
    public String getSpecializare() {
        return specializare;
    }
    public void setSpecializare(String specializare) {
        this.specializare = specializare;
    }
    public String getEmail() {
        return email;
    }
}
