package shelter.patterns.iterator;

import java.util.ArrayList;
import java.util.List;

import shelter.model.Animal;

// ITERATOR pattern - the concrete aggregate. Holds a snapshot of the
// shelter's animals and creates the right iterator for each request.
public class ShelterAnimalCollection implements AnimalCollection {
    private final List<Animal> animals;

    public ShelterAnimalCollection(List<Animal> animals) {
        this.animals = new ArrayList<>(animals);
    }

    @Override
    public AnimalIterator createIterator() {
        return new ShelterAnimalIterator(animals);
    }

    @Override
    public AnimalIterator createIterator(AnimalFilter filter) {
        return new FilteredAnimalIterator(createIterator(), filter);
    }

    @Override
    public int size() {
        return animals.size();
    }
}
