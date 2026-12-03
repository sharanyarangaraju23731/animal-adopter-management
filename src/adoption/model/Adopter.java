package adoption.model;

import java.time.LocalDate;

public class Adopter {

    private int id;
    private String name;
    private String phone;
    private String email;
    private AnimalType preferredType;
    private Size preferredSize;
    private ActivityLevel preferredActivity;
    private LivingEnvironment livingEnvironment;
    private int availableHoursPerDay;
    private boolean hasExperience;
    private boolean hasChildren;
    private LocalDate registeredOn;

    public Adopter(String name, String phone, String email,
                   AnimalType preferredType, Size preferredSize,
                   ActivityLevel preferredActivity,
                   LivingEnvironment livingEnvironment,
                   int availableHoursPerDay, boolean hasExperience,
                   boolean hasChildren, LocalDate registeredOn) {

        this.name = name;
        this.phone = phone;
        this.email = email;
        this.preferredType = preferredType;
        this.preferredSize = preferredSize;
        this.preferredActivity = preferredActivity;
        this.livingEnvironment = livingEnvironment;
        this.availableHoursPerDay = availableHoursPerDay;
        this.hasExperience = hasExperience;
        this.hasChildren = hasChildren;
        this.registeredOn = registeredOn;
    }

    public Adopter(int id, String name, String phone, String email,
                   AnimalType preferredType, Size preferredSize,
                   ActivityLevel preferredActivity,
                   LivingEnvironment livingEnvironment,
                   int availableHoursPerDay, boolean hasExperience,
                   boolean hasChildren, LocalDate registeredOn) {

        this(name, phone, email, preferredType, preferredSize,
             preferredActivity, livingEnvironment, availableHoursPerDay,
             hasExperience, hasChildren, registeredOn);

        this.id = id;
    }

    public boolean acceptsAnyType() {
        return preferredType == null;
    }

    public boolean acceptsAnySize() {
        return preferredSize == null;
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public AnimalType getPreferredType() {
        return preferredType;
    }

    public void setPreferredType(AnimalType preferredType) {
        this.preferredType = preferredType;
    }

    public Size getPreferredSize() {
        return preferredSize;
    }

    public void setPreferredSize(Size preferredSize) {
        this.preferredSize = preferredSize;
    }

    public ActivityLevel getPreferredActivity() {
        return preferredActivity;
    }

    public void setPreferredActivity(ActivityLevel preferredActivity) {
        this.preferredActivity = preferredActivity;
    }

    public LivingEnvironment getLivingEnvironment() {
        return livingEnvironment;
    }

    public void setLivingEnvironment(LivingEnvironment livingEnvironment) {
        this.livingEnvironment = livingEnvironment;
    }

    public int getAvailableHoursPerDay() {
        return availableHoursPerDay;
    }

    public void setAvailableHoursPerDay(int availableHoursPerDay) {
        this.availableHoursPerDay = availableHoursPerDay;
    }

    public boolean hasExperience() {
        return hasExperience;
    }

    public void setHasExperience(boolean hasExperience) {
        this.hasExperience = hasExperience;
    }

    public boolean hasChildren() {
        return hasChildren;
    }

    public void setHasChildren(boolean hasChildren) {
        this.hasChildren = hasChildren;
    }

    public LocalDate getRegisteredOn() {
        return registeredOn;
    }

    public void setRegisteredOn(LocalDate registeredOn) {
        this.registeredOn = registeredOn;
    }

    @Override
    public String toString() {
        return name + " (" + email + ")";
    }
}