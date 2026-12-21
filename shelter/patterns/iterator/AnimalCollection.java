package shelter.patterns.iterator;

import java.util.List;

import shelter.model.Animal;

// ITERATOR - ConcreteAggregate: keeps the animals in a private array.
public class AnimalCollection implements AnimalAggregate {
    private final Animal[] animals;

    public AnimalCollection(List<Animal> animals) {
        this.animals = animals.toArray(new Animal[0]);
    }

    @Override
    public AnimalIterator createIterator() {
        return new AllAnimalsIterator(animals);
    }

    public AnimalIterator createAvailableIterator() {
        return new AvailableAnimalsIterator(animals);
    }
}