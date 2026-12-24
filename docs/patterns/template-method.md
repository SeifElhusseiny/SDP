# Template Method Pattern (`shelter.patterns.template`)

## Problem
Every animal in the shelter follows the same four-step daily care workflow:
1. Examine the animal
2. Provide treatment
3. Provide food
4. Update health status

However, the treatment, portioning, and follow-up care vary by species (dogs require canine vaccinations and larger food portions, cats require parasite treatment, and other species follow general care). Duplicating the workflow sequence for each species would risk skipping or reordering steps.

## Solution (Template Method)
`AnimalCareTemplate` locks the four-step skeleton in a single `public final` method (`careForAnimal(Animal)`), while deferring species-specific steps to subclasses. The four step methods are `protected`: subclasses can override them, but outside classes cannot call a single step and skip the fixed order.

| Role | Class | Responsibility |
|---|---|---|
| `«AbstractClass»` | `shelter.patterns.template.AnimalCareTemplate` | Defines `public final List<CareRecord> careForAnimal(Animal)` running `examine` → `provideTreatment` (abstract) → `provideFood` → `updateHealthStatus` (abstract). Records every step's `CareRecord` on the `Animal` and returns the added records. |
| `«ConcreteClass»` | `shelter.patterns.template.DogCare` | Provides dog-specific vaccination (`Dog vaccination`), 2× `Food`, and updates health status (`Sick`/`Injured` → `Recovering`, otherwise `Healthy`) with `Grooming`. |
| `«ConcreteClass»` | `shelter.patterns.template.CatCare` | Provides cat-specific parasite treatment (`Cat parasite treatment`), default `Food`, and updates health status with `Grooming`. |
| `«ConcreteClass»` | `shelter.patterns.template.GeneralCare` | Provides general preventive `Medicine`, default `Food`, and updates health status with a follow-up `Vet check-up`. |
| Client | `shelter.service.AnimalService` | `runCareRoutine(int id)` selects `DogCare`, `CatCare`, or `GeneralCare` by species, invokes `careForAnimal(animal)`, and persists the updated animal to `JsonDatabase`. |

## Endpoint & Persistence
- `POST /api/animals/{id}/care-routine` (Admin or Volunteer) runs the Template Method routine for the animal, saves all newly added `CareRecord` entries and the updated `healthStatus` to `data/animals.json`, and returns the updated animal along with `addedCareRecords`.
- All step methods are `public` (no `protected` members), each concrete class lives in its own file, and the old demo file `shelter/model/AnimalTemplates.java` has been removed.
