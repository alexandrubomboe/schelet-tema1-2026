# Tema 1 POO 2026 – Platformă de date pentru piața de energie

## Pe scurt

Programul citește o listă de comenzi (`startImport`, `stopImport`, `import`, `patch`, `get`),
le execută în ordine pe o platformă care ține datele în memorie și scrie răspunsurile
într-un fișier JSON. Datele sunt de 6 tipuri (prețuri PZU, predicții de preț, consum,
predicții de consum, prețuri și volume de dezechilibru), fiecare împărțit pe zile
în câte 96 de intervale de 15 minute.

## Structura pachetelor

```
main/         Main – citește comenzile și le dă platformei, una câte una
fileio/       clasele din schelet pentru citirea JSON-ului (nemodificate)
model/        DataType, DailyDocument, TemplateLoader, IntervalUtils
model/point/  MarketPoint + câte o subclasă pentru fiecare tip de date, PointFactory
repository/   MarketDataRepository – depozitul de documente zilnice
simulation/   SimulationClock (ceasul), MarketPlatform (repository + ceas)
command/      Command + câte o subclasă pentru fiecare comandă, CommandFactory
output/       ResponseBuilder – formatul tuturor răspunsurilor JSON
```

Drumul unei comenzi: `Main` → `CommandFactory` creează obiectul comenzii →
`MarketPlatform.run()` mută ceasul la ora comenzii și apelează `execute()` →
comanda lucrează cu `MarketDataRepository` → dacă are ceva de spus, folosește
`ResponseBuilder` și adaugă răspunsul în output.

## Decizii de design și conceptele OOP folosite

### 1. Ierarhia de puncte (moștenire, clase abstracte, polimorfism)

`MarketPoint` este o clasă abstractă cu ce au în comun toate datele: ziua și indexul
intervalului. Fiecare tip de date are propria subclasă (`DamPricePoint`,
`GridLoadPoint` etc.), cu propriile câmpuri.

Am ales asta pentru că cele 6 tipuri diferă exact în două lucruri, iar fiecare
a devenit o metodă abstractă:

- `validate(...)` – fiecare tip își verifică singur regulile și întoarce mesajul de
  avertisment (sau `null` dacă e valid);
- `writeFields(...)` – fiecare tip își scrie singur câmpurile în răspunsul la `get`.

Astfel, restul programului (repository, comenzi, output) lucrează doar cu
`MarketPoint` și nu are niciun `if` după tipul de date. Pentru un tip nou ar trebui
scrisă doar o subclasă nouă și un rând în `PointFactory`.

Câmpurile punctelor sunt `private final`: un punct nu se mai schimbă după ce a fost
creat. O corectare prin `patch` înlocuiește punctul vechi cu unul nou.

### 2. Factory pentru puncte și pentru comenzi

`PointFactory` și `CommandFactory` sunt singurele locuri care fac `switch` după
textul din fișierul de intrare (`"DAM_PRICE"`, `"import"` etc.). Restul codului
primește direct obiectul potrivit. Așa, legătura dintre textul din JSON și clasele
noastre e într-un singur loc.

### 3. Comenzile (pattern-ul Command)

`Command` este o clasă abstractă cu numele, timestamp-ul și metoda abstractă
`execute(platform, output)`. `Main` nu știe ce face fiecare comandă: doar o rulează.

`ImportCommand` și `PatchCommand` au mult cod comun (parcurg punctele, le salvează,
scriu câte un `WARNING` pentru fiecare punct respins). De aceea au o clasă părinte
comună, `DataCommand`, care conține bucla. Ce diferă între ele este metoda abstractă
`store(...)`:

- `ImportCommand` folosește `repository.insert(...)` și salvează doar dacă importul
  e pornit;
- `PatchCommand` folosește `repository.update(...)` și salvează mereu.

### 4. Repository

`MarketDataRepository` ascunde felul în care sunt ținute datele (o listă de
`DailyDocument`, fiecare cu 96 de sloturi). Comenzile folosesc doar operațiile
din enunț:

- `insert` – folosit de `import`;
- `update` – folosit de `patch`;
- `getPoint` / `findLatestPoint` – folosite de `get` (SELECT).

Documentul unei zile se creează din fișierul de template (`TemplateLoader`) prima
dată când este nevoie de el.

Am folosit o listă simplă în loc de un `Map`, pentru că numărul de documente e mic
și codul e mai ușor de citit. Dacă ar fi nevoie de viteză, s-ar schimba doar
interiorul clasei, nu și comenzile care o folosesc.

### 5. Ceasul simulării

`SimulationClock` ține ora curentă, numărul de tick-uri (minute) trecute și dacă
importul este pornit. `MarketPlatform` mută ceasul înainte de fiecare comandă, așa
că nicio comandă nu trebuie să se ocupe de timp.

### 6. Enum, constante și clase utilitare

- `DataType` este un `enum` care știe pentru fiecare tip numele fișierului de template
  și dacă e doar pentru abonații PREMIUM.
- Limitele pieței (-500, 4000, 15000, 10000) sunt constante `static final` în
  `MarketLimits`.
- `IntervalUtils`, `TemplateLoader`, `ResponseBuilder` și cele două factory-uri sunt
  clase `final` cu constructor privat, pentru că au doar metode statice.

### 7. Formatul output-ului într-un singur loc

`ResponseBuilder` construiește toate obiectele JSON scrise în fișierul de ieșire
(avertismentele de validare și răspunsurile SUCCESS / WARNING / ERROR la `get`).
Dacă se schimbă formatul unui răspuns, se modifică doar această clasă.

## Ce am schimbat pe parcurs

La început, `import` și `patch` foloseau aceeași metodă `save()` din repository:
validează punctul și îl salvează dacă e valid. Testul 15 a arătat că cele două
comenzi se comportă diferit atunci când datele sunt invalide:

- un `import` invalid **golește** intervalul, chiar dacă avea deja o valoare bună
  (noua publicare o înlocuiește pe cea veche);
- un `patch` invalid **nu atinge** valoarea existentă (corectura este doar ignorată).

Dacă aș fi adăugat un `if (este import)` în `save()`, repository-ul ar fi trebuit
să știe ce comandă l-a apelat. Am preferat să împart metoda în `insert` și `update`
(operațiile din enunț) și să las fiecare comandă să o aleagă pe a ei prin metoda
`store()` din `DataCommand`.

O altă variantă la care m-am gândit a fost o clasă separată de validare pentru fiecare
tip de date. Am renunțat, pentru că ar fi dublat numărul de clase fără să aducă
nimic: regulile țin de datele punctului, deci e firesc să fie în clasa lui.

Folosire AI: formatare si diacritice README
