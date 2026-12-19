package shelter.patterns.iterator;

import shelter.model.Animal;

// ITERATOR pattern - the iterator interface.
// Code that walks over animals only uses hasNext()/next(), so it never
// needs to know how the shelter stores them or how they are filtered.
public interface AnimalIterator {

    boolean hasNext();

    Animal next();
}
