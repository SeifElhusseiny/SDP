package shelter.patterns.iterator;

public interface AnimalAggregate {
    AnimalIterator createIterator();
}