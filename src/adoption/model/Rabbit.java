package adoption.model;

import java.time.LocalDate;

public class Rabbit extends Animal {

    public Rabbit(String name, String breed, int age, Size size,
                  Temperament temperament, ActivityLevel activityLevel,
                  int dailyCareHours, boolean goodWithKids, boolean indoorOnly,
                  AnimalStatus status, LocalDate dateRescued) {

        super(name, AnimalType.RABBIT, breed, age, size, temperament,
              activityLevel, dailyCareHours, goodWithKids,
              false, indoorOnly, status, dateRescued);
    }

    public Rabbit(int id, String name, String breed, int age, Size size,
                  Temperament temperament, ActivityLevel activityLevel,
                  int dailyCareHours, boolean goodWithKids, boolean indoorOnly,
                  AnimalStatus status, LocalDate dateRescued) {

        super(id, name, AnimalType.RABBIT, breed, age, size, temperament,
              activityLevel, dailyCareHours, goodWithKids,
              false, indoorOnly, status, dateRescued);
    }

    @Override
    public String getCareNote() {
        String housing = isIndoorOnly() ? "Indoor only. " : "";
        return housing + "Needs hay, a spacious enclosure and daily exercise outside the cage.";
    }
}