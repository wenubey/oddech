package com.wenubey.oddech.core.network

// Trimmed real responses from https://api.gios.gov.pl/pjp-api/v1 (December 2026).

internal const val STATIONS_JSON = """{
 "@context": {
  "Lista stacji pomiarów": {
   "@id": "https://api.gios.gov.pl/pjp-api/v1/rest/station/findAll"
  },
  "links": "https://schema.org/relatedLink",
  "totalPages": "https://schema.org/numberOfPages"
 },
 "Lista stacji pomiarowych": [
  {
   "Identyfikator stacji": 11,
   "Kod stacji": "DsCzerStraza",
   "Nazwa stacji": "Czerniawa",
   "WGS84 φ N": "50.912475",
   "WGS84 λ E": "15.312190",
   "Identyfikator miasta": 142,
   "Nazwa miasta": "Czerniawa",
   "Gmina": "Świeradów-Zdrój",
   "Powiat": "lubański",
   "Województwo": "DOLNOŚLĄSKIE",
   "Ulica": "ul. Strażacka 7"
  },
  {
   "Identyfikator stacji": 16,
   "Kod stacji": "DsDziePilsud",
   "Nazwa stacji": "Dzierżoniów, ul. Piłsudskiego",
   "WGS84 φ N": "50.732817",
   "WGS84 λ E": "16.648050",
   "Identyfikator miasta": 198,
   "Nazwa miasta": "Dzierżoniów",
   "Gmina": "Dzierżoniów",
   "Powiat": "dzierżoniowski",
   "Województwo": "DOLNOŚLĄSKIE",
   "Ulica": "ul. Piłsudskiego 26"
  }
 ],
 "meta": {
  "dc:description": "Usługa sieciowa udostępniająca listę funkcjonujących stacji pomiarowych",
  "sy:updateFrequency": "1",
  "dc:language": "pol (ISO 639-2 / ISO 639-3)",
  "schema:contentType": "application/ld+json",
  "schema:provider": {
   "@context": "https://schema.org",
   "@type": "Organization",
   "address": {
    "@type": "PostalAddress",
    "addressLocality": "Warszawa",
    "postalCode": "02-362",
    "streetAddress": "Bitwy Warszawskiej 1920 3"
   },
   "email": "api@gios.gov.pl",
   "name": "Główny Inspektorat Ochrony Środowiska"
  },
  "schema:dateModified": "do uzupełnienia po publikacji (ISO 8601)",
  "dc:title": "Lista stacji pomiarowych",
  "schema:datePublished": "10.04.2017",
  "schema:keywords": "powietrze, jakość powietrza, zanieczyszczenie powietrza, stacje pomiarowe, stanowiska pomiarowe, monitoring powietrza, Państwowy Monitoring Środowiska, środowisko, stan środowiska",
  "sy:updatePeriod": "year",
  "schema:isPartOf": "Państwowy Monitoring Środowiska, Jakość powietrza"
 },
 "links": {
  "next": "https://api.gios.gov.pl/pjp-api/v1/rest/station/findAll?size=500&page=1&size=500",
  "last": "https://api.gios.gov.pl/pjp-api/v1/rest/station/findAll?size=500&page=0&size=500",
  "prev": "https://api.gios.gov.pl/pjp-api/v1/rest/station/findAll?size=500&page=0&size=500",
  "self": "https://api.gios.gov.pl/pjp-api/v1/rest/station/findAll?size=500&page=0&size=500",
  "first": "https://api.gios.gov.pl/pjp-api/v1/rest/station/findAll?size=500&page=0&size=500"
 },
 "totalPages": 1
}"""

internal const val SENSORS_JSON = """{
 "@context": {
  "Lista stanowisk pomiarowych dla podanej stacji": {
   "@id": "https://api.gios.gov.pl/pjp-api/v1/rest/station/sensors"
  },
  "links": "https://schema.org/relatedLink",
  "totalPages": "https://schema.org/numberOfPages"
 },
 "Lista stanowisk pomiarowych dla podanej stacji": [
  {
   "Identyfikator stanowiska": 49,
   "Identyfikator stacji": 11,
   "Wskaźnik": "tlenek azotu",
   "Wskaźnik - wzór": "NO",
   "Wskaźnik - kod": "NO",
   "Id wskaźnika": 16
  },
  {
   "Identyfikator stanowiska": 50,
   "Identyfikator stacji": 11,
   "Wskaźnik": "dwutlenek azotu",
   "Wskaźnik - wzór": "NO2",
   "Wskaźnik - kod": "NO2",
   "Id wskaźnika": 6
  },
  {
   "Identyfikator stanowiska": 51,
   "Identyfikator stacji": 11,
   "Wskaźnik": "tlenki azotu",
   "Wskaźnik - wzór": "NOx",
   "Wskaźnik - kod": "NOx",
   "Id wskaźnika": 7
  }
 ],
 "meta": {
  "dc:description": "Usługa sieciowa udostępniająca listę funkcjonujących stanowisk pomiarowych",
  "sy:updateFrequency": "1",
  "dc:language": "pol (ISO 639-2 / ISO 639-3)",
  "schema:contentType": "application/ld+json",
  "schema:provider": {
   "@context": "https://schema.org",
   "@type": "Organization",
   "address": {
    "@type": "PostalAddress",
    "addressLocality": "Warszawa",
    "postalCode": "02-362",
    "streetAddress": "Bitwy Warszawskiej 1920 3"
   },
   "email": "api@gios.gov.pl",
   "name": "Główny Inspektorat Ochrony Środowiska"
  },
  "schema:dateModified": "03.11.2022",
  "dc:title": "Lista stanowisk pomiarowych na stacji",
  "schema:datePublished": "10.04.2017",
  "schema:keywords": "powietrze, jakość powietrza, zanieczyszczenie powietrza, stacje pomiarowe, stanowiska pomiarowe, monitoring powietrza, Państwowy Monitoring Środowiska, środowisko, stan środowiska",
  "sy:updatePeriod": "year",
  "schema:isPartOf": "Państwowy Monitoring Środowiska, Jakość powietrza"
 },
 "links": {
  "next": "https://api.gios.gov.pl/pjp-api/v1/rest/station/sensors/11?page=1&size=20",
  "last": "https://api.gios.gov.pl/pjp-api/v1/rest/station/sensors/11?page=0&size=20",
  "prev": "https://api.gios.gov.pl/pjp-api/v1/rest/station/sensors/11?page=0&size=20",
  "self": "https://api.gios.gov.pl/pjp-api/v1/rest/station/sensors/11?page=0&size=20",
  "first": "https://api.gios.gov.pl/pjp-api/v1/rest/station/sensors/11?page=0&size=20"
 },
 "totalPages": 1
}"""

internal const val MEASUREMENTS_JSON = """{
 "@context": {
  "Lista danych pomiarowych": {
   "@id": "https://api.gios.gov.pl/pjp-api/v1/rest/data/getData"
  },
  "links": "https://schema.org/relatedLink",
  "totalPages": "https://schema.org/numberOfPages"
 },
 "Lista danych pomiarowych": [
  {
   "Kod stanowiska": "DsCzerStraza-NO-1g",
   "Data": "2026-12-05 18:00:00",
   "Wartość": 1.0
  },
  {
   "Kod stanowiska": "DsCzerStraza-NO-1g",
   "Data": "2026-12-05 17:00:00",
   "Wartość": null
  },
  {
   "Kod stanowiska": "DsCzerStraza-NO-1g",
   "Data": "2026-12-05 16:00:00",
   "Wartość": 2.9
  }
 ],
 "meta": {
  "dc:description": "Usługa sieciowa udostępniająca wyniki jednogodzinnych pomiarów dwutlenku siarki (SO2), dwutlenku azotu (NO2), pyłu PM10, pyłu PM2,5, tlenku węgla (CO), benzenu (C6H6), ozonu (O3), od ostatniego dostępnego wyniku do trzeciej doby wstecz, na podstawie identyfikatora stanowiska pomiarowego. Dane udostępniane są w czasie lokalnym w jednostce μg/m3",
  "sy:updateFrequency": "1",
  "dc:language": "pol (ISO 639-2 / ISO 639-3)",
  "schema:contentType": "application/ld+json",
  "schema:provider": {
   "@context": "https://schema.org",
   "@type": "Organization",
   "address": {
    "@type": "PostalAddress",
    "addressLocality": "Warszawa",
    "postalCode": "02-362",
    "streetAddress": "Bitwy Warszawskiej 1920 3"
   },
   "email": "api@gios.gov.pl",
   "name": "Główny Inspektorat Ochrony Środowiska"
  },
  "schema:dateModified": "03.11.2022",
  "dc:title": "Bieżące dane pomiarowe z wybranego stanowiska",
  "schema:datePublished": "10.04.2017",
  "schema:keywords": "dane pomiarowe, wyniki pomiarów, powietrze, jakość powietrza, zanieczyszczenie powietrza, stacje pomiarowe, stanowiska pomiarowe, monitoring powietrza, Państwowy Monitoring Środowiska, środowisko, stan środowiska",
  "sy:updatePeriod": "hourly",
  "schema:isPartOf": "Państwowy Monitoring Środowiska, Jakość powietrza"
 },
 "links": {
  "next": "https://api.gios.gov.pl/pjp-api/v1/rest/data/getData/49?size=30&page=1&size=30",
  "last": "https://api.gios.gov.pl/pjp-api/v1/rest/data/getData/49?size=30&page=2&size=30",
  "prev": "https://api.gios.gov.pl/pjp-api/v1/rest/data/getData/49?size=30&page=0&size=30",
  "self": "https://api.gios.gov.pl/pjp-api/v1/rest/data/getData/49?size=30&page=0&size=30",
  "first": "https://api.gios.gov.pl/pjp-api/v1/rest/data/getData/49?size=30&page=0&size=30"
 },
 "totalPages": 3
}"""

internal const val INDEX_JSON = """{
 "@context": {
  "AqIndex": {
   "@id": "https://api.gios.gov.pl/pjp-api/v1/rest/aqindex/getIndex"
  },
  "links": "https://schema.org/relatedLink",
  "totalPages": "https://schema.org/numberOfPages"
 },
 "AqIndex": {
  "Identyfikator stacji pomiarowej": 11,
  "Data wykonania obliczeń indeksu": "2026-12-05 18:20:19",
  "Wartość indeksu": 1,
  "Nazwa kategorii indeksu": "Dobry",
  "Data danych źródłowych, z których policzono wartość indeksu dla wskaźnika st": "2026-12-05 18:00:00",
  "Data wykonania obliczeń indeksu dla wskaźnika SO2": "2026-12-05 18:20:19",
  "Wartość indeksu dla wskaźnika SO2": null,
  "Nazwa kategorii indeksu dla wskażnika SO2": null,
  "Data danych źródłowych, z których policzono wartość indeksu dla wskaźnika SO2": null,
  "Data wykonania obliczeń indeksu dla wskaźnika NO2": "2026-12-05 18:20:19",
  "Wartość indeksu dla wskaźnika NO2": 0,
  "Nazwa kategorii indeksu dla wskażnika NO2": "Bardzo dobry",
  "Data danych źródłowych, z których policzono wartość indeksu dla wskaźnika NO2": "2026-12-05 18:00:00",
  "Data wykonania obliczeń indeksu dla wskaźnika PM10": "2026-12-05 18:20:19",
  "Wartość indeksu dla wskaźnika PM10": 0,
  "Nazwa kategorii indeksu dla wskażnika PM10": "Bardzo dobry",
  "Data danych źródłowych, z których policzono wartość indeksu dla wskaźnika PM10": "2026-12-05 17:00:00",
  "Data wykonania obliczeń indeksu dla wskaźnika PM2.5": null,
  "Wartość indeksu dla wskaźnika PM2.5": null,
  "Nazwa kategorii indeksu dla wskażnika PM2.5": null,
  "Data danych źródłowych, z których policzono wartość indeksu dla wskaźnika PM2.5": null,
  "Data wykonania obliczeń indeksu dla wskaźnika O3": "2026-12-05 18:20:19",
  "Wartość indeksu dla wskaźnika O3": 1,
  "Nazwa kategorii indeksu dla wskażnika O3": "Dobry",
  "Data danych źródłowych, z których policzono wartość indeksu dla wskaźnika O3": "2026-12-05 18:00:00",
  "Status indeksu ogólnego dla stacji pomiarowej": true,
  "Kod zanieczyszczenia krytycznego": "PYL"
 },
 "meta": {
  "dc:description": "Usługa sieciowa udostępniająca bieżące wskazania Polskiego indeksu jakości powietrza oraz indeksów cząstkowych zanieczyszczeń: pyłu zawieszonego PM10 i PM2,5, dwutlenku siarki, dwutlenku azotu, ozonu, w podziale na 6 kategorii lub jako \"Brak indeksu\". Usługa zwraca dane na podstawie identyfikatora stacji pomiarowej w czasie lokalnym.",
  "sy:updateFrequency": "1",
  "dc:language": "pol (ISO 639-2 / ISO 639-3)",
  "schema:contentType": "application/ld+json",
  "schema:provider": {
   "@context": "https://schema.org",
   "@type": "Organization",
   "address": {
    "@type": "PostalAddress",
    "addressLocality": "Warszawa",
    "postalCode": "02-362",
    "streetAddress": "Bitwy Warszawskiej 1920 3"
   },
   "email": "api@gios.gov.pl",
   "name": "Główny Inspektorat Ochrony Środowiska"
  },
  "schema:dateModified": "03.11.2022",
  "dc:title": "Bieżące wskazania Polskiego indeksu jakości powietrza",
  "schema:datePublished": "10.04.2017",
  "schema:keywords": "indeks, indeks jakości powietrza, dobra jakość powietrza, zła jakość powietrza, dane pomiarowe, powietrze, jakość powietrza, zanieczyszczenie powietrza, stacje pomiarowe, stanowiska pomiarowe, monitoring powietrza, Państwowy Monitoring Środowiska, środowisko, stan środowiska",
  "sy:updatePeriod": "hourly",
  "schema:isPartOf": "Państwowy Monitoring Środowiska, Jakość powietrza"
 },
 "links": {
  "next": "https://api.gios.gov.pl/pjp-api/v1/rest/aqindex/getIndex/11?page=1&size=20",
  "last": "https://api.gios.gov.pl/pjp-api/v1/rest/aqindex/getIndex/11?page=0&size=20",
  "prev": "https://api.gios.gov.pl/pjp-api/v1/rest/aqindex/getIndex/11?page=0&size=20",
  "self": "https://api.gios.gov.pl/pjp-api/v1/rest/aqindex/getIndex/11?page=0&size=20",
  "first": "https://api.gios.gov.pl/pjp-api/v1/rest/aqindex/getIndex/11?page=0&size=20"
 },
 "totalPages": 1
}"""
