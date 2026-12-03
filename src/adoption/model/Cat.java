package adoption.model;

import java.time.LocalDate;

public class Cat extends Animal {

    public Cat(String name, String breed, int age, Size size,
               Temperament temperament, ActivityLevel activityLevel,
               int dailyCareHours, boolean goodWithKids, boolean indoorOnly,
               AnimalStatus status, LocalDate dateRescued) {

        super(name, AnimalType.CAT, breed, age, size, temperament,
              activityLevel, dailyCareHours, goodWithKids,
              false, indoorOnly, status, dateRescued);
    }

    public Cat(int id, String name, String breed, int age, Size size,
               Temperament temperament, ActivityLevel activityLevel,
               int dailyCareHours, boolean goodWithKids, boolean indoorOnly,
               AnimalStatus status, LocalDate dateRescued) {

        super(id, name, AnimalType.CAT, breed, age, size, temperament,
              activityLevel, dailyCareHours, goodWithKids,
              false, indoorOnly, status, dateRescued);
    }

    @Override
    public String getCareNote() {
        if (isIndoorOnly()) {
            return "Indoor only. Needs a litter box and a scratching post.";
        }
        return "Can go outdoors. Needs a litter box and a safe outdoor space.";
    }
}