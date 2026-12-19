package shelter.patterns.iterator;

// ITERATOR pattern - the aggregate interface: anything holding animals
// hands out iterators instead of exposing its internal list.
public interface AnimalCollection {

    // Walks over every animal.
    AnimalIterator createIterator();

    // Walks over only the animals that pass the filter.
    AnimalIterator createIterator(AnimalFilter filter);

    int size();
}
