package adoption.model;

import java.time.LocalDate;

public class Dog extends Animal {

    public Dog(String name, String breed, int age, Size size,
               Temperament temperament, ActivityLevel activityLevel,
               int dailyCareHours, boolean goodWithKids, boolean houseTrained,
               AnimalStatus status, LocalDate dateRescued) {

        super(name, AnimalType.DOG, breed, age, size, temperament,
              activityLevel, dailyCareHours, goodWithKids,
              houseTrained, false, status, dateRescued);
    }

    public Dog(int id, String name, String breed, int age, Size size,
               Temperament temperament, ActivityLevel activityLevel,
               int dailyCareHours, boolean goodWithKids, boolean houseTrained,
               AnimalStatus status, LocalDate dateRescued) {

        super(id, name, AnimalType.DOG, breed, age, size, temperament,
              activityLevel, dailyCareHours, goodWithKids,
              houseTrained, false, status, dateRescued);
    }

    @Override
    public String getCareNote() {
        if (isHouseTrained()) {
            return "House trained. Needs daily walks and playtime.";
        }
        return "Not house trained yet. Needs training, daily walks and playtime.";
    }
}