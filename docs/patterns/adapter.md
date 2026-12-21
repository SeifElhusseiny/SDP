# Adapter pattern

The shelter can publish an animal using its own `AnimalListingPublisher` interface,
without requiring clients to know the outside site's API.

| Role | Class |
|---|---|
| Target | `AnimalListingPublisher` |
| Adapter | `PetPortalAdapter` |
| Adaptee | `PetPortalApi` |

`PetPortalAdapter` receives a `PetPortalApi` and converts an `Animal` into the
title, description and tags accepted by `uploadListing`. The title uses the
animal's name; the description contains its age, breed, species, health and
needs; and the tags contain its species, breed and status.

`PetPortalApi` is a local stand-in for an outside library: it prints a
`[PetPortal]` listing and does not send anything over the network. The adapter
does not implement or use a Strategy interface. Integration into the outreach
button is handled separately by P2-PAT-02.

To run the focused test after compiling the backend:

```powershell
javac -cp out -d out tests\PetPortalAdapterTest.java
java -cp out PetPortalAdapterTest
```
