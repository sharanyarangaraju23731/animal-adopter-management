package adoption.model;

import java.time.LocalDate;

public abstract class Animal {

    private int id;
    private String name;
    private AnimalType type;
    private String breed;
    private int age;
    private Size size;
    private Temperament temperament;
    private ActivityLevel activityLevel;
    private int dailyCareHours;
    private boolean goodWithKids;
    private boolean houseTrained;
    private boolean indoorOnly;
    private AnimalStatus status;
    private LocalDate dateRescued;

    public Animal(String name, AnimalType type, String breed, int age,
                  Size size, Temperament temperament,
                  ActivityLevel activityLevel, int dailyCareHours,
                  boolean goodWithKids, boolean houseTrained,
                  boolean indoorOnly, AnimalStatus status,
                  LocalDate dateRescued) {

        this.name = name;
        this.type = type;
        this.breed = breed;
        this.age = age;
        this.size = size;
        this.temperament = temperament;
        this.activityLevel = activityLevel;
        this.dailyCareHours = dailyCareHours;
        this.goodWithKids = goodWithKids;
        this.houseTrained = houseTrained;
        this.indoorOnly = indoorOnly;
        this.status = status;
        this.dateRescued = dateRescued;
    }

    public Animal(int id, String name, AnimalType type, String breed,
                  int age, Size size, Temperament temperament,
                  ActivityLevel activityLevel, int dailyCareHours,
                  boolean goodWithKids, boolean houseTrained,
                  boolean indoorOnly, AnimalStatus status,
                  LocalDate dateRescued) {

        this(name, type, breed, age, size, temperament,
             activityLevel, dailyCareHours, goodWithKids,
             houseTrained, indoorOnly, status, dateRescued);

        this.id = id;
    }

    public abstract String getCareNote();

    public boolean isAvailable() {
        return status == AnimalStatus.AVAILABLE;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AnimalType getType() {
        return type;
    }

    public void setType(AnimalType type) {
        this.type = type;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public Size getSize() {
        return size;
    }

    public void setSize(Size size) {
        this.size = size;
    }

    public Temperament getTemperament() {
        return temperament;
    }

    public void setTemperament(Temperament temperament) {
        this.temperament = temperament;
    }

    public ActivityLevel getActivityLevel() {
        return activityLevel;
    }

    public void setActivityLevel(ActivityLevel activityLevel) {
        this.activityLevel = activityLevel;
    }

    public int getDailyCareHours() {
        return dailyCareHours;
    }

    public void setDailyCareHours(int dailyCareHours) {
        this.dailyCareHours = dailyCareHours;
    }

    public boolean isGoodWithKids() {
        return goodWithKids;
    }

    public void setGoodWithKids(boolean goodWithKids) {
        this.goodWithKids = goodWithKids;
    }

    public boolean isHouseTrained() {
        return houseTrained;
    }

    public void setHouseTrained(boolean houseTrained) {
        this.houseTrained = houseTrained;
    }

    public boolean isIndoorOnly() {
        return indoorOnly;
    }

    public void setIndoorOnly(boolean indoorOnly) {
        this.indoorOnly = indoorOnly;
    }

    public AnimalStatus getStatus() {
        return status;
    }

    public void setStatus(AnimalStatus status) {
        this.status = status;
    }

    public LocalDate getDateRescued() {
        return dateRescued;
    }

    public void setDateRescued(LocalDate dateRescued) {
        this.dateRescued = dateRescued;
    }

    @Override
    public String toString() {
        return name + " (" + type + ", " + breed + ")";
    }
}