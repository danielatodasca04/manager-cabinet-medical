package proiectp3;

public class IstoricMedical {
    private int id;
    private String pacientUsername;
    private int medicId;
    private String specializare;
    private String detaliiConsultatie;
    private String detaliiTratament;

    public IstoricMedical(int id, String pacientUsername, int medicId, String specializare, String detaliiConsultatie, String detaliiTratament) {
        this.id = id;
        this.pacientUsername = pacientUsername;
        this.medicId = medicId;
        this.specializare = specializare;
        this.detaliiConsultatie = detaliiConsultatie;
        this.detaliiTratament = detaliiTratament;
    }

    // Getters și Setters pentru fiecare câmp
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPacientUsername() {
        return pacientUsername;
    }

    public void setPacientUsername(String pacientUsername) {
        this.pacientUsername = pacientUsername;
    }

    public int getMedicId() {
        return medicId;
    }

    public void setMedicId(int medicId) {
        this.medicId = medicId;
    }

    public String getSpecializare() {
        return specializare;
    }

    public void setSpecializare(String specializare) {
        this.specializare = specializare;
    }

    public String getDetaliiConsultatie() {
        return detaliiConsultatie;
    }

    public void setDetaliiConsultatie(String detaliiConsultatie) {
        this.detaliiConsultatie = detaliiConsultatie;
    }

    public String getDetaliiTratament() {
        return detaliiTratament;
    }

    public void setDetaliiTratament(String detaliiTratament) {
        this.detaliiTratament = detaliiTratament;
    }
}

