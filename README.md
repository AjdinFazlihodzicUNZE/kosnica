# Košnica

Web aplikacija za sigurno čuvanje fajlova sa modelom pretplate s naplatom po potrošnji (**0,02 EUR / MB**) i **14 dana besplatnog probnog perioda**, realizovana koristeći **Stripe Billing** (sandbox okruženje).

Projekat je izrađen u okviru predmeta **Elektronsko poslovanje** na Univerzitetu u Zenici.

---

## Funkcionalnosti

- **Registracija i prijava korisnika** (Spring Security, BCrypt kriptiranje lozinki). Pri registraciji se automatski kreira Stripe Customer profil.
- **Kontrolni centar (`/dashboard`)** — brzi pregled broja sačuvanih fajlova, statusa pretplate i ukupne potrošnje.
- **Upravljanje fajlovima (`/files`)** — upload fajlova do 10 MB, preuzimanje i brisanje. Svaki korisnik vidi i uređuje isključivo svoje fajlove.
- **Probni period i pretplata (`/billing`)** — aktivacija 14 dana besplatnog probnog perioda putem Stripe Checkout-a, pregled statusa pretplate (`trialing`, `active`, `past_due`, `canceled`) i pristup Stripe Customer Portalu.
- **Praćenje potrošnje (`/usage`)** — svaki upload se zaokružuje naviše na cijeli MB (minimum 1 MB) i šalje na Stripe putem **Meters / Meter Events** (`mb_uploaded`), uz informativni izračun troška.
- **Korisnički profil (`/profile`)** — pregled podataka računa, izmjena imena i promjena lozinke.

---

## Tehnologije

- **Java 21**
- **Spring Boot 4.1.2** (Web, Security, Data JPA, Validation, Thymeleaf)
- **MySQL**
- **Stripe Java SDK 34.0.0**
- **Maven** (uključen `mvnw` / `mvnw.cmd` wrapper)

---

## Lokalno pokretanje

### 1. Preduslovi
- JDK 21
- MySQL Server
- Stripe sandbox račun (test okruženje)

### 2. Kreiranje baze podataka
U MySQL-u kreirajte bazu:
```sql
CREATE DATABASE kosnica CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```
Tabele se kreiraju automatski pri pokretanju aplikacije (`spring.jpa.hibernate.ddl-auto=update`).

### 3. Konfiguracija (`application-local.properties`)
U folderu `src/main/resources/` napravite fajl `application-local.properties` po uzoru na `application-local.properties.example`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/kosnica?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=<vasa_mysql_lozinka>

stripe.secret-key=<sk_test_...>
stripe.price-id=<price_...>
stripe.webhook-secret=<whsec_...>
```

*(Napomena: `application-local.properties` je u `.gitignore` i nikada se ne šalje u Git.)*

### 4. Pokretanje aplikacije
Iz korijena projekta pokrenite:
```powershell
.\mvnw.cmd spring-boot:run
```
Aplikacija je dostupna na: `http://localhost:8080`

### 5. Stripe Webhookovi lokalno (opcionalno)
Ako želite testirati asinhrono ažuriranje statusa pretplate putem webhookova lokalno, pokrenite Stripe CLI u drugom terminalu:
```powershell
stripe listen --events customer.subscription.created,customer.subscription.updated,customer.subscription.deleted --forward-to localhost:8080/stripe/webhook
```
Dobijeni `whsec_...` upišite u `stripe.webhook-secret` u `application-local.properties` i restartujte aplikaciju.
