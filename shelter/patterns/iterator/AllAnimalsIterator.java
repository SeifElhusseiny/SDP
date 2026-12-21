package shelter.patterns.iterator;

import java.util.NoSuchElementException;

import shelter.model.Animal;

public class AllAnimalsIterator implements AnimalIterator {
    private final Animal[] animals;
    private int position = 0;

    public AllAnimalsIterator(Animal[] animals) {
        this.animals = animals;
    }

    @Override
    public boolean hasNext() {
        return position < animals.length;
    }

    @Override
    public Animal next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more animals.");
        }
        return animals[position++];
    }
}