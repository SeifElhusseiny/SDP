package shelter.patterns.iterator;

import java.util.NoSuchElementException;

import shelter.model.Animal;

// ITERATOR pattern - concrete iterator that wraps another iterator and
// only returns the animals accepted by a filter. It looks one animal ahead
// so hasNext() can answer honestly.
public class FilteredAnimalIterator implements AnimalIterator {
    private final AnimalIterator source;
    private final AnimalFilter filter;
    private Animal nextMatch;

    public FilteredAnimalIterator(AnimalIterator source, AnimalFilter filter) {
        this.source = source;
        this.filter = filter;
        advance();
    }

    @Override
    public boolean hasNext() {
        return nextMatch != null;
    }

    @Override
    public Animal next() {
        if (nextMatch == null) {
            throw new NoSuchElementException("No more matching animals.");
        }
        Animal current = nextMatch;
        advance();
        return current;
    }

    private void advance() {
        nextMatch = null;
        while (source.hasNext()) {
            Animal candidate = source.next();
            if (filter.accepts(candidate)) {
                nextMatch = candidate;
                return;
            }
        }
    }
}
