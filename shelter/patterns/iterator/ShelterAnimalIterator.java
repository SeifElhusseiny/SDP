package shelter.patterns.iterator;

import java.util.List;
import java.util.NoSuchElementException;

import shelter.model.Animal;

// ITERATOR pattern - concrete iterator that walks the list one by one.
public class ShelterAnimalIterator implements AnimalIterator {
    private final List<Animal> animals;
    private int position = 0;

    public ShelterAnimalIterator(List<Animal> animals) {
        this.animals = animals;
    }

    @Override
    public boolean hasNext() {
        return position < animals.size();
    }

    @Override
    public Animal next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more animals.");
        }
        return animals.get(position++);
    }
}
