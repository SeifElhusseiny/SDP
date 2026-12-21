package shelter.patterns.iterator;

import shelter.model.Animal;

public interface AnimalIterator {
    boolean hasNext();

    Animal next();
}