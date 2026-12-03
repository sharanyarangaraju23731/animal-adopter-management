package adoption.model;

import java.time.LocalDate;

public class Bird extends Animal {

    public Bird(String name, String breed, int age, Size size,
                Temperament temperament, ActivityLevel activityLevel,
                int dailyCareHours, boolean goodWithKids, boolean indoorOnly,
                AnimalStatus status, LocalDate dateRescued) {

        super(name, AnimalType.BIRD, breed, age, size, temperament,
              activityLevel, dailyCareHours, goodWithKids,
              false, indoorOnly, status, dateRescued);
    }

    public Bird(int id, String name, String breed, int age, Size size,
                Temperament temperament, ActivityLevel activityLevel,
                int dailyCareHours, boolean goodWithKids, boolean indoorOnly,
                AnimalStatus status, LocalDate dateRescued) {

        super(id, name, AnimalType.BIRD, breed, age, size, temperament,
              activityLevel, dailyCareHours, goodWithKids,
              false, indoorOnly, status, dateRescued);
    }

    @Override
    public String getCareNote() {
        String housing = isIndoorOnly() ? "Indoor only. " : "";
        return housing + "Needs a spacious cage, a clean environment and daily social interaction.";
    }
}