
package adoption.service;

import adoption.dao.AnimalDAO;
import adoption.dao.AdopterDAO;
import adoption.dao.ApplicationDAO;
import adoption.exception.DatabaseException;
import adoption.model.Animal;
import adoption.model.AnimalStatus;
import adoption.model.Adopter;
import adoption.model.AdoptionApplication;

import java.util.List;
import java.util.Optional;

public class AdoptionService {

    private final AnimalDAO animalDAO;
    private final AdopterDAO adopterDAO;
    private final ApplicationDAO applicationDAO;

    public AdoptionService() {
        this.animalDAO = new AnimalDAO();
        this.adopterDAO = new AdopterDAO();
        this.applicationDAO = new ApplicationDAO();
    }

    public void submitApplication(
            AdoptionApplication application)
            throws DatabaseException {

        if (application == null) {
            throw new IllegalArgumentException(
                    "Application cannot be null."
            );
        }

        Optional<Animal> animalResult =
                animalDAO.findById(application.getAnimalId());

        if (animalResult.isEmpty()) {
            throw new DatabaseException(
                    "Animal not found."
            );
        }

        Optional<Adopter> adopterResult =
                adopterDAO.findById(application.getAdopterId());

        if (adopterResult.isEmpty()) {
            throw new DatabaseException(
                    "Adopter not found."
            );
        }

        Animal animal = animalResult.get();

        if (animal.getStatus() != AnimalStatus.AVAILABLE) {
            throw new DatabaseException(
                    "This animal is not available for adoption."
            );
        }

        // Save the application first.
        applicationDAO.add(application);

        // Mark the animal as pending.
        animal.setStatus(AnimalStatus.PENDING);
        animalDAO.update(animal);
    }

    public List<Animal> getAvailableAnimals()
            throws DatabaseException {
        return animalDAO.findAvailable();
    }

    public List<Adopter> getAllAdopters()
            throws DatabaseException {
        return adopterDAO.findAll();
    }

    public List<AdoptionApplication> getAllApplications()
            throws DatabaseException {
        return applicationDAO.findAll();
    }
}
