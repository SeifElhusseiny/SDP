package shelter.patterns.iterator;

import java.util.NoSuchElementException;

import shelter.model.Animal;

public class AvailableAnimalsIterator implements AnimalIterator {
    private final Animal[] animals;
    private int position = 0;

    public AvailableAnimalsIterator(Animal[] animals) {
        this.animals = animals;
    }

    @Override
    public boolean hasNext() {
        // Skips ahead to the next available animal.
        while (position < animals.length && !"Available".equals(animals[position].getStatus())) {
            position++;
        }
        return position < animals.length;
    }

    @Override
    public Animal next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more available animals.");
        }
        return animals[position++];
    }
}