# Adapter pattern

The shelter can publish an animal using its own `AnimalListingPublisher` interface,
without requiring clients to know the outside site's API.

| Role | Class |
|---|---|
| Target | `AnimalListingPublisher` |
| Adapter | `PetPortalAdapter` |
| Adaptee | `PetPortalApi` |
| Client | `CommunicationService` |

`PetPortalAdapter` receives a `PetPortalApi` and converts an `Animal` into the
title, description and tags accepted by `uploadListing`. The title uses the
animal's name; the description contains its age, breed, species, health and
needs; and the tags contain its species, breed and status.

`PetPortalApi` is a local stand-in for an outside library: it prints a
`[PetPortal]` listing and does not send anything over the network. The adapter
does not implement or use a Strategy interface. Integration into the outreach
button is through `CommunicationService`, which receives the publisher interface.
For each available animal it publishes a listing and retains the existing
social-media post and subscriber notifications. The web server supplies
`new PetPortalAdapter(new PetPortalApi())` at startup.

To run the focused test after compiling the backend:

```powershell
javac -cp out -d out tests\PetPortalAdapterTest.java tests\CommunicationListingTest.java
java -cp out PetPortalAdapterTest
$classes = (Resolve-Path .\out).Path
$testDir = New-Item -ItemType Directory -Path (Join-Path $env:TEMP ([guid]::NewGuid().ToString()))
Push-Location $testDir.FullName
try { java -cp $classes CommunicationListingTest } finally { Pop-Location }
```

The second test runs in an empty temporary directory so its database files do
not affect application data.
