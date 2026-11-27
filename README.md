# 🚗 AutoLoc API

**Car-rental management backend** built with Spring Boot — developed as part of my software engineering studies at **ESPRIT** (Tunis).

## 🚀 What it does

Manages the full rental workflow: agencies, vehicles, clients, employees, reservations, contracts, payments, equipment and maintenance — modeled as a normalized relational domain of **10 JPA entities** with complete associations, cascade and fetch strategies.

Current state: complete JPA layer, a service layer applying **SOLID** and **GoF** patterns, and a documented REST API for vehicles (CRUD + dynamic pricing). The remaining entities are persistence-only for now.

## 🧩 Domain model

```mermaid
erDiagram
    AGENCE ||--o{ VEHICULE : "possède"
    AGENCE ||--o{ EMPLOYE : "emploie"
    VEHICULE ||--o{ MAINTENANCE : "subit"
    VEHICULE }o--o{ EQUIPEMENT : "équipé de"
    CLIENT ||--o{ RESERVATION : "effectue"
    VEHICULE ||--o{ RESERVATION : "concerne"
    RESERVATION ||--|| CONTRAT : "génère"
    CONTRAT ||--o{ PAIEMENT : "regroupe"
```

### Entities

| Entity | Key fields | Notable mapping |
|---|---|---|
| `Agence` | nom, ville, adresse, telephone | `@OneToMany` vehicules / employes (LAZY, inverse) |
| `Vehicule` | immatriculation (unique), marque, modele, `CategorieVehicule`, `tarifJournalier`, `StatutVehicule` | `@ManyToOne` Agence, `@ManyToMany` Equipement |
| `Equipement` | libelle | `@ManyToMany(mappedBy = "equipements")` |
| `Employe` | nom, prenom, `RoleEmploye` | `@ManyToOne` Agence (owning side) |
| `Client` | nom, prenom, email (unique), numPermis (unique), telephone, dateInscription | `@OneToMany` reservations (PERSIST) |
| `Reservation` | dateDebut, dateFin, `StatutReservation` | `@ManyToOne` Client / Vehicule, `@OneToOne` Contrat (FK here, unique) |
| `Contrat` | dateSignature, montantTotal, valide | `@OneToOne(mappedBy)` Reservation, `@OneToMany` paiements (ALL + orphanRemoval) |
| `Paiement` | montant, datePaiement, `ModePaiement` | `@ManyToOne` Contrat |
| `Maintenance` | dateDebut, dateFin, description | `@ManyToOne` Vehicule (PERSIST, LAZY) |

| Relation | Mapping | Cascade / Fetch |
|---|---|---|
| Agence → Vehicule / Employe | `@OneToMany` (inverse of `@ManyToOne`) | no cascade, LAZY |
| Vehicule ↔ Equipement | `@ManyToMany` + join table `vehicule_equipement` | LAZY |
| Vehicule → Maintenance | `@ManyToOne` | PERSIST, LAZY |
| Client → Reservation | `@OneToMany` (inverse) | PERSIST |
| Reservation → Client / Vehicule | `@ManyToOne` | LAZY |
| Reservation → Contrat | `@OneToOne` (FK on reservation, unique) | LAZY |
| Contrat → Paiement | `@OneToMany` | cascade ALL + orphanRemoval |

### Association scenarios

The owning side always carries the foreign key; the inverse side (`mappedBy`) is a read-only view. Both sides are kept in sync by the service layer inside a single transaction.

| Scenario | Method | Effect |
|---|---|---|
| HR transfers an agent to another agency | `IEmployeService.desaffecterEmploye(id)` then `affecterEmploye(id, idAgence)` | `employe.id_agence` set to `NULL`, then to the new agency. An employe belongs to **one** agency, so a direct transfer is rejected (400) until désaffectation |
| A new vehicle arrives at an agency | `IVehiculeService.affecterVehicule(id, idAgence)` | `vehicule.id_agence` re-pointed to the target agency; a transfer also removes it from the previous agency's collection |
| Agent installs a baby seat | `IVehiculeService.affecterEquipement(id, idEquipement)` | Row inserted in `vehicule_equipement` |
| Equipment returns with the car | `IVehiculeService.desaffecterEquipement(id, idEquipement)` | Row deleted from `vehicule_equipement` (equipment catalogue untouched) |

All of these throw `RessourceIntrouvableException` (→ 404) for unknown ids and `IllegalArgumentException` (→ 400) for business-rule violations.

## 🏗️ Architecture

```
controller/   VehiculeRestController, GlobalExceptionHandler
service/      IVehiculeService, VehiculeServiceImpl, VehiculeValidator,
              IEmployeService, EmployeServiceImpl, JournalisationService
service/tarification/  StrategieTarification + 4 policies, TarificationService
repository/   Spring Data repositories (Vehicule, Agence, Equipement, Employe)
mapper/       MapStruct mappers, one per entity (generated at build time)
dto/          *Dto (responses) and *Request (validated payloads) per entity
domain/       10 entities + 5 enums
exception/    RessourceIntrouvableException
```

- **SRP** — `VehiculeValidator` holds business validation only, `JournalisationService` is the single logging entry point, the controller owns HTTP concerns (status codes).
- **DIP** — services depend on `IVehiculeService` / `IEmployeService` abstractions, injected via constructor (`@RequiredArgsConstructor`).
- **GoF Strategy (OCP)** — `TarificationService` receives `Map<String, StrategieTarification>` keyed by bean name; adding a policy (e.g. `ENTREPRISE`) requires no change to the context class.
- **DTO boundary (MapStruct)** — controllers exchange `*Dto` / `*Request` objects, entities stay inside the service layer. Associations are exposed as flat ids (`idAgence`, `idClient`…), so responses never cycle and no lazy collection leaks into JSON. Mappers are `@Mapper(componentModel = "spring")` interfaces, implemented at build time and injected like any bean.
- **Validation** — request DTOs carry `jakarta.validation` constraints, activated by `@Valid`; failures return 400 with a per-field `details` map.
- **Centralized errors** — `@RestControllerAdvice` maps exceptions to `{"error": "..."}` with 400 / 404.

## 🌐 REST API

Base URL: `http://localhost:8089/autoloc-api`

| Method | Path | Description |
|---|---|---|
| `GET` | `/vehicule/retrieve-all-vehicules` | List every vehicle |
| `GET` | `/vehicule/retrieve-vehicule/{id}` | Get one vehicle (404 if unknown) |
| `POST` | `/vehicule/add-vehicule` | Create a vehicle (201) |
| `PUT` | `/vehicule/modify-vehicule?id={id}` | Update a vehicle (validated body) |
| `DELETE` | `/vehicule/remove-vehicule/{id}` | Delete a vehicle (204) |
| `GET` | `/vehicule/{id}/prix?type=…&jours=…` | Compute a price with a pricing policy |

Pricing policies: `STANDARD` (no discount), `WEEKEND` (−10 %), `LONGUE_DUREE` (−20 %), `ENTREPRISE` (−15 %).
The `type` parameter is case- and separator-insensitive (`LONGUE_DUREE`, `longue_duree` and `Longue-Duree` are equivalent).

Example (vehicle 2 is the seeded Peugeot 208 at 60.00/day):

```bash
curl "http://localhost:8089/autoloc-api/vehicule/2/prix?type=longue_duree&jours=7"
# {"immatriculation":"TN-1234-AB","tarifJournalier":60.00,"type":"LONGUE_DUREE","jours":7,"prix":336.0}
```

Swagger UI: `http://localhost:8089/autoloc-api/swagger-ui/index.html` · Actuator: `/autoloc-api/actuator`

## 🛠️ Technologies

- **Java 17** · **Spring Boot 3.1.6** (Web MVC, Data JPA, Validation, Actuator)
- **MySQL 8** + Hibernate (auto schema generation)
- **Lombok** · **Maven** wrapper · **springdoc-openapi 2.2.0** (Swagger UI)

## 🧰 Getting started

```bash
# Prerequisites: JDK 17+, MySQL 8 running locally
# Default datasource: root / empty password — adjust src/main/resources/application.properties

./mvnw spring-boot:run
```

The app listens on port **8089** with context path **`/autoloc-api`**.

On first startup the app creates the `autoloc_db` database, generates the schema, and seeds a demo agency, 3 vehicles (Peugeot 208, VW Passat, Toyota RAV4) and equipment.

> Build note: the project targets Java 17, and Lombok 1.18.30 (pinned by Spring Boot 3.1.6) does not support JDK 23+. Use a JDK 17 toolchain, or bump `lombok.version` in `pom.xml` if you build on a newer JDK.

## ✅ Status & roadmap

- [x] Domain entities (10) + business enums
- [x] Associations: `@OneToMany`, `@ManyToOne`, `@OneToOne`, `@ManyToMany` with cascade/fetch strategies
- [x] Spring Data repositories (Vehicule, Agence, Equipement, Employe)
- [x] Seeded demo data via `CommandLineRunner`
- [x] Service layer for vehicles (CRUD + validation + logging)
- [x] Affectation / désaffectation services (`@ManyToOne`, `@ManyToMany`)
- [x] Pricing policies with the Strategy pattern
- [x] REST controller for vehicles + centralized exception handling
- [x] Swagger / OpenAPI documentation
- [x] DTOs for all entities + MapStruct mappers (generated, one per entity)
- [x] Bean validation on incoming payloads (`@Valid` + `jakarta.validation`)
- [ ] REST controllers + services for the remaining entities (client, reservation, contrat, paiement, maintenance — their DTOs and mappers are ready)
- [ ] Booking availability check (no date-overlap validation yet)
- [ ] Integration tests

---

Built by [hedi hassan](https://github.com/hadi7250) · ESPRIT
