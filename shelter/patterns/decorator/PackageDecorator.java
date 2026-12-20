package shelter.patterns.decorator;

// DECORATOR pattern - the Decorator: it IS a package and it WRAPS a package.
// By default it passes the work to the wrapped package.
public abstract class PackageDecorator implements AdoptionPackage {
    private final AdoptionPackage wrapped;

    public PackageDecorator(AdoptionPackage wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public double getCost() {
        return wrapped.getCost();
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription();
    }
}
