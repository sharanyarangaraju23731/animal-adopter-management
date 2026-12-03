
package adoption.service;

import adoption.model.Animal;
import adoption.model.AnimalStatus;
import adoption.model.Adopter;
import adoption.model.Size;
import adoption.model.Temperament;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class MatchingService {

    public int calculateScore(Animal animal, Adopter adopter) {
        int score = 0;

        // Animal type: 25 points
        if (adopter.getPreferredType() == null
                || adopter.getPreferredType() == animal.getType()) {
            score += 25;
        }

        // Animal size: 20 points
        if (adopter.getPreferredSize() == null
                || adopter.getPreferredSize() == animal.getSize()) {
            score += 20;
        } else {
            int difference = Math.abs(
                    adopter.getPreferredSize().ordinal()
                    - animal.getSize().ordinal()
            );

            if (difference == 1) {
                score += 10;
            }
        }

        // Activity level: 20 points
        if (adopter.getPreferredActivity() == null
                || adopter.getPreferredActivity()
                        == animal.getActivityLevel()) {
            score += 20;
        } else {
            int difference = Math.abs(
                    adopter.getPreferredActivity().ordinal()
                    - animal.getActivityLevel().ordinal()
            );

            if (difference == 1) {
                score += 10;
            }
        }

        // Living environment: 15 points
        if (adopter.getLivingEnvironment() != null) {
            switch (adopter.getLivingEnvironment()) {
                case APARTMENT:
                    score += animal.getSize() == Size.SMALL ? 15
                            : animal.getSize() == Size.MEDIUM ? 10 : 5;
                    break;

                case HOUSE:
                    score += 15;
                    break;

                case HOUSE_WITH_YARD:
                    score += animal.getSize() == Size.SMALL ? 10 : 15;
                    break;
            }
        }

        // Available care time: 10 points
        int availableHours = adopter.getAvailableHoursPerDay();
        int requiredHours = animal.getDailyCareHours();

        if (availableHours >= requiredHours) {
            score += 10;
        } else if (availableHours >= requiredHours / 2.0) {
            score += 5;
        }

        // Compatibility with children: 5 points
        if (!adopter.hasChildren() || animal.isGoodWithKids()) {
            score += 5;
        }

        // Experience: 5 points
        if (animal.getTemperament() != Temperament.AGGRESSIVE
                || adopter.hasExperience()) {
            score += 5;
        }

        return score;
    }

    public List<Animal> findBestMatches(
            Adopter adopter,
            List<Animal> animals,
            int limit) {

        if (adopter == null || animals == null || limit <= 0) {
            return List.of();
        }

        return animals.stream()
                .filter(animal -> animal != null)
                .filter(animal ->
                        animal.getStatus() == AnimalStatus.AVAILABLE)
                .sorted(
                        Comparator.comparingInt(
                                (Animal animal) ->
                                        calculateScore(animal, adopter)
                        ).reversed()
                )
                .limit(limit)
                .collect(Collectors.toList());
    }
}
