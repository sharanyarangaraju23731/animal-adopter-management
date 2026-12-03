package adoption.model;

import java.time.LocalDate;

public class AdoptionApplication {

    private int id;
    private int animalId;
    private int adopterId;
    private ApplicationStatus status;
    private int compatibilityScore;
    private LocalDate applicationDate;
    private String remarks;

    private String animalName;
    private String adopterName;

    public AdoptionApplication(int animalId, int adopterId, int compatibilityScore) {
        this.animalId = animalId;
        this.adopterId = adopterId;
        this.compatibilityScore = compatibilityScore;
        this.status = ApplicationStatus.SUBMITTED;
        this.applicationDate = LocalDate.now();
    }

    public AdoptionApplication(int id, int animalId, int adopterId,
                               ApplicationStatus status, int compatibilityScore,
                               LocalDate applicationDate, String remarks) {

        this.id = id;
        this.animalId = animalId;
        this.adopterId = adopterId;
        this.status = status;
        this.compatibilityScore = compatibilityScore;
        this.applicationDate = applicationDate;
        this.remarks = remarks;
    }

    public boolean isFinalDecision() {
        return status == ApplicationStatus.APPROVED
                || status == ApplicationStatus.REJECTED;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAnimalId() {
        return animalId;
    }

    public void setAnimalId(int animalId) {
        this.animalId = animalId;
    }

    public int getAdopterId() {
        return adopterId;
    }

    public void setAdopterId(int adopterId) {
        this.adopterId = adopterId;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public int getCompatibilityScore() {
        return compatibilityScore;
    }

    public void setCompatibilityScore(int compatibilityScore) {
        this.compatibilityScore = compatibilityScore;
    }

    public LocalDate getApplicationDate() {
        return applicationDate;
    }

    public void setApplicationDate(LocalDate applicationDate) {
        this.applicationDate = applicationDate;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getAnimalName() {
        return animalName;
    }

    public void setAnimalName(String animalName) {
        this.animalName = animalName;
    }

    public String getAdopterName() {
        return adopterName;
    }

    public void setAdopterName(String adopterName) {
        this.adopterName = adopterName;
    }

    @Override
    public String toString() {
        return "Application #" + id + " (animal " + animalId + ", adopter "
                + adopterId + ", " + status + ")";
    }
}