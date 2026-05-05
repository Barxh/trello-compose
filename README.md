# Trello Compose

Trello Compose je projekat razvijem u sklopu diplomskog rada. Aplikacija treba da podseća na aplikaciju Trello, 
popularan alat za organizaciju poslova i upravljanje projektima i timovima. Aplikacija predstavlja klijentsku stranu 
programa i za njen rad je neophodno prvo pokrenuti serversku aplikaciju čiji kod se može naći u okviru ovog Github profila.

## Uputstvo za pokretanje aplikacije

Za pokretanje Android aplikacije potrebno je imati instaliran Android Studio i odgovarajuće razvojno okruženje.

###  Preduslovi

* Instaliran **Android Studio**
* Instaliran **Android SDK**
* Emulator

---

###  Koraci za pokretanje

1. Klonirati repozitorijum:

```
git clone <repo-url>
```

2. Otvoriti projekat u Android Studio-u:

* File → Open → izabrati folder projekta

3. Sačekati da se izvrši **Gradle sync**
   (ovaj korak preuzima sve potrebne zavisnosti)

4. Pokrenuti aplikaciju:

* Klik na dugme Run ️
* Izabrati emulator ili povezani uređaj

---

###  Napomene

* Prilikom prvog pokretanja može biti potrebno više vremena zbog preuzimanja zavisnosti
* Proveriti da li je emulator pokrenut ili je uređaj pravilno povezan
* Backend servis mora biti pokrenut kako bi aplikacija mogla da komunicira sa API-jem

---

###  Pokretanje bez Android Studio-a (opciono)

Aplikaciju je moguće buildovati i putem terminala:

```
./gradlew assembleDebug
```

APK fajl će biti generisan u:

```
app/build/outputs/apk/debug/
```

## Uputstvo za upotrebu aplikacije

Jednom pokrenuta, aplikacija prvo pokazuje intro ekran na kom se nalaze dva dugmeta: Sign In i Sign Up. Dugme Sign In služi za preusmeravanje do forme za prijavljivanje na već postojeći nalog, dok dugme Sign Up služi za preusmeravanje do forme za registraciju naloga.

![Slika Intro ekrana](images/IntroScreen.png)


Recimo da je korisnik odabrao dugme Sign Up i on biva preusmeren na formu za registraciju.

![Slika forme za registraciju](images/RegisterScreen.png)

Forma za registraciju se sastoji od 4 polja za: ime, telefonski broj, e-mail i korisničku šifru. Kako bi korisnik mogao da se uspešno registruje podaci moraju ispunjavati sledeće uslove:
- Ime mora biti barem jedan karakter dugačko
- Telefon broj mora biti barem jedan karakter dugačak
- E-mail mora ispunjavati pravilan format adrese za elektronsku poštu odnosno mora biti sastavljen po sledećem šablonu Email_Prefiks@Naziv_Domena.Naziv_Domena_Višeg_Nivoa
- E-mail ne sme biti korišćen za registraciju nekog drugog naloga
- Šifra mora da se sastji od najmanje 8 karaktera

Kada korisnik popuni formu sa svojim podacima i klikne na dugme Register sistem će proveriti ispravnost unetih podataka i u slučaju validnosti korisničkih podataka registrovaće korisnika i preusmeriće ga na glavni ekran.

U koliko korisnik ipak ima nalog on može da uloguje uz formu za prijavljivanje. Kako bi se preusmerio na formu za prijavljivanje korisnik može kliknuti na podvuceni tekst ispod forme za registaciju ili se vratiti na intro ekran dugmetog za vraćanje koje se nalazi u gornjem levom uglu.

Kada se preuspešno preusmeri na ekran za prijavljivanje korisnik će videti sledeću formu:

![Forma za prijavljivanje](images/LoginScreen.png)

U okviru forme za prijavljivanje nalaze se polja za e-mail i sifru. Nakon pravilno unetih podataka korisnik će biti preusmeren na glavni ekran.

![Glavni Ekran](images/MainScreen.png)

Na glavnom ekranu nalazi se lista svih tabli kojih je korisnik član, dugme za preusmeravanje ka formi za krairanje nove table, dugme za pretragu tabli i dugme za "burger" meni u okviru kog se nalaze dugmad za preusmeravanje na profil korisnika i dugme Sign out za odjavljivanje sa profila.

Pritiskom na dugme za pretragu tabli, u okviru trake sa alatima će se pojaviti polje u koje je moguće uneti parametar pretrage.

Recimo da je korisnik odabrao da se preusmeri na ekran sa njegovim profilnim podacima. Korisnik bi video sledeci ekran:

![Profilni Ekran](images/ProfileScreen.png)

Na profilnom ekranu se nalazi forma koja je popunjena sa korisnikovim podacima. Bilo kakvom izmenom podataka dugme update ce biti omogućeno kliknuti. Polje e-mail nije moguće menjati. Takodje na ovom ekranu korisnik može da doda svoju profilnu sliku. Nakon promene ili provere podataka sa profila korisnik može da se vrati na glavni ekran pritiskom dugmeta za navigaciju na prethodni ekran u gornjem levom uglu.

Ako korisnik odluči da želi da doda novu tablu, pojaviće mu se sledeća forma:

![Forma za dodavanje nove table](images/AddBoardScreen.png)


Forma za dodavanje nove table se sastoji od dva polja i jednog bloka za dodavanjem slike. Polje za ime table je obavezno, sve ostale stavke forme su opcione. Klikom na blok za dodavanje slike, korisniku ce se otvoriti modal koji mu omogucava da doda sliku iz galerije telefona. U gornjem levom uglu ovog ekrana nalazi se dugme za usmeravanje ka prethodnom ekranu odnosno glavnom ekranu.

Pod uslovom da je korisnik na glavnom ekranu i klikne na element table iz liste tabli, on biva preusmeren ka stranici sa zadacima i karticama u okviru odabrane table.

![Ekran tablinog sadržaja](images/BoardDetailsScreen.png)

Ispred korisnika sada se nalazi ekran sa sadržajem table, odnosno listom svih zadataka u okviru table kao i karticama zadataka. 

Korisnik može dodati zadatak klikom na oblast Add Task koja se nalazi na kraju liste zadataka. Za dodavanje zadatka neophodno je uneti ime novog zadatka. Ako korisnik želi da doda karticu u okviru zadatka, samo treba da klikne na sekciju Add Card u dnu zadatka u kom želi da doda karticu. Korisniku će sa tada pojaviti polje za unos imena kartice koje je obavezno i dugmad za potvrdu dodavanja i prekidanje dodavanja kartica na vrhu ekrana u okviru trake sa alatkama. 

Klikom na dugme sa tri tačke u okviru svakog zadatka, otvara se padajuci meni u kom korisnik može da odabere da obriše zadatak ili da ga preimenuje. Dužim pritiskom na sam zadatak, korisnik može menjati raspored zadataka jednostavnim privlačenjem zadatka na poziciju u listi na koje želi premesti zadatak.  

U koliko korisnik klikne na bilo koju karticu biće preusmeren ka ekranu sa detaljima te kartice.

U okviru trake sa alatima nalazi se dugme za navigaciju ka prethodnom ekranu, dugme za sinhronizaciju podataka table i dugme sa tri tacke cijim pritiskom se otvara padajuci meni sa dugmadima za preusmeravanje ka ekranu sa informacijama o tabli i ka ekranu sa listom članova ekrana.

Recimo da je korisnik kliknuo na dugme za usmeravanje ka ekranu sa informacijama table, on bi video sledeci ekran:

![Ekran sa informacijama o tabli](images/BoardInfoScreen.png)

Korisnik vidi podatke o tabli kao što su slika, ime table, ime korisnika koji je krairao tablu i opis table. U koliko je korisnik taj koji je kreirao tablu u gornjem desnom uglu ekrana pojaviće mu se još dva dugmeta. Prvo dugme služi za izmenu informacija o tabli dok drugo služi za njeno kompletno brisanje.

Ako je korisnik iz ekrana sa sadržajem table odabrao da se preusmeri ka ekranu sa članovima table, video bi sledeći ekran.

![Ekran sa članovima table](images/BoardMembersScreen.png)

U koliko je korisnik vlasnik table, on će videti ekran u ovakvom stanju. Ispred njega se nalazi lista članova table sa njihovim imenom, slikom i e-mail adresom. 

Ako korisnik želi da ukloni nekog člana iz liste članova samo treba da klikne na dugme sa minusom koje se nalazi u okviru korisnikovog elementa iz liste.

Ako vlasnik table želi da doda nove članove u sklopu table, treba da klikne na dugme sa plusom koje se nalazi u gornjem desnom uglu. Nakon toga, pojaviće se dialog sa poljem za unos e-mail adrese koje treba popuniti e-mail adresom korisnika kog vlasnik table želi da doda u tablu.

Ako je korisnik iz ekrana sa sadržajem table odlučio da se preusmeri ka ekranu sa detaljima odredjene kartice, video bi sledeći ekran.


![Ekran sa detaljima kartice](images/CardDetailsScreen.png)

U okviru ovog ekrana nalaze se polja i sekcije sa podacima o samoj kartici. Tako, ovaj ekran se sastoji od polja za izmenu imena kartice, polja za unos/izmenu opisa kartice, sekcije za odabir labele kartice, sekcije za zaduživanje dužnosti za karticu i sekciju za odabir do kog datuma kartičin posao treba da se završi. Izmenom bilo koje vrednosti u ovoj formi pojaviće se dugme za potvrdu izmene kartice i dugme za otkazivanje izmene kartice u okviru trake sa alatima.

