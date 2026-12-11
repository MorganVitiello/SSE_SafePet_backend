# 🐾 SafePet_backend - Versione SSE

## 📚 Indice
- [Panoramica](#panoramica)
- [Tools di Sostenibilità](#tools-di-sostenibilità)
  - [Creedengo (plugin SonarQube)](#creedengo-plugin-sonarqube)
  - [EnergiBridge](#energibridge)
  - [JMeter](#jmeter)
  - [JMH](#jmh)
- [FOSSA (License Compliance & Open-Source Governance)](#fossa-license-compliance--open-source-governance)
- [GUIDO (Community Smell Detection Tool)](#guido-community-smell-detection-tool)
- [Avvio del backend](#avvio-del-backend)
- [Crediti](#crediti)
---

## Panoramica
Questa repository contiene il **backend del progetto SafePet**, una piattaforma web progettata per la gestione digitale e centralizzata delle cartelle cliniche degli animali da compagnia, pensata per consentire a proprietari e veterinari di condividere rapidamente i dati sanitari, specialmente in situazioni di emergenza medica.

Abbiamo effettuato la fork del progetto originale sviluppato nell'ambito di Ingegneria del Software presso l'Università degli Studi di Salerno ([https://github.com/Progetto-SafePet/SafePet_backend](https://github.com/Progetto-SafePet/SafePet_backend)), esteso nell'ambito del corso di **Sustainable Software Engineering (SSE)**.

L'obiettivo di questo lavoro è valutare e migliorare la sostenibilità ambientale, tecnica, economica e sociale del backend del progetto, utilizzando le metodologie e gli strumenti introdotti durante il corso.

La repository include tre branch principali utilizzati lungo tutto il flusso sperimentale:

```text
├─ baseline/            # versione originale prima del refactoring di sostenibilità
├─ sse-improvements/    # versione con gli interventi di miglioramento energetico, prestazionale e di compliance
└─ main                 # backend finale integrato
```

I log degli esperimenti e gli output grezzi e sono archiviati in:
```
sse-reports/
   ├─ baseline/
   └─ sse-improvements/
```

Ciascuna directory contiene:
* Risultati grezzi dei tools
* File .csv contenenti informazioni sul consumo energetico 
* Report dei test JMeter e relativi metadati
* Screenshot dei risultati dell'analisi dei tools (SonarQube, FOSSA, GUIDO)

---

## Tools di Sostenibilità
Nell'ambito del corso SSE, il backend è stato valutato su diverse dimensioni della sostenibilità, mediante strumenti di analisi statica, dinamica e socio-tecnica.

---

### **Creedengo (plugin SonarQube)**
Creedengo è un plugin di analisi statica per SonarQube progettato per rilevare pattern di codice Java inefficienti dal punto di vista energetico, tra cui:
* Problemi di mutabilità delle variabili (variabili dichiarabili come final)
* Costrutti iterativi subottimali e invocazioni ripetute di metodi all'interno dei cicli
* Chiamate ripetute ai repository Spring Data all'interno di cicli
Creedengo viene eseguito su un'istanza locale di SonarQube basata su Docker utilizzando un Quality Profile dedicato per individuare e analizzare gli hotspot energetici nel codice.

---

### **EnergiBridge**
EnergiBridge è uno strumento per la misurazione energetica utilizzato per campionare a runtime la potenza e il consumo di risorse direttamente dai sensori della CPU, consentendo di valutare:
* Il consumo energetico del package CPU e dei core (PP0) in Joule
* L'assorbimento di potenza medio e di picco in Watt
* L'utilizzo della CPU e l'impronta di memoria RAM sotto carichi di lavoro controllati
EnergiBridge viene orchestrato tramite script uno Bash dedicato su scenari di esecuzione riproducibili (idle_os, idle_app e load).

---

### **JMeter**
Apache JMeter viene utilizzato per eseguire la valutazione delle prestazioni e del carico di lavoro dei principali endpoint REST su un database MySQL popolato in modo realistico, il tutto in locale. Esso ci consente di valutare: 
* Tempi di risposta medi e latenza di coda
* Throughput del sistema e banda di rete
* Stabilità, saturazione delle risorse e tasso di errore sotto carico

JMeter viene eseguito da riga di comando su diversi profili di test:
* **Performance Testing**: definisce le metriche di riferimento di latenza e throughput sui principali endpoint GET per individuare eventuali regressioni.
* **Load Testing**: applica un traffico nominale sostenuto per valutare il comportamento a regime e l'efficienza energetica a runtime.
* **Stress Testing**: spinge le richieste concorrenti oltre i limiti dei thread del server per valutare le soglie di saturazione e la capacità massima di throughput.
* **Spike Testing**: introduce picchi improvvisi di traffico per esaminare la resilienza del sistema e i tempi di recupero.
* **Soak Testing**: mantiene un carico moderato prolungato nel tempo per verificare la stabilità del connection pool ed escludere memory leak.
  
---

### **JMH**
JMH (Java Microbenchmark Harness) viene utilizzato per analizzare le prestazioni di esecuzione a livello micro di componenti isolati del backend CPU-bound e memory-bound.
Esso è stato configurato in un profilo Maven dedicato (jmh) per non appesantire l'artefatto di produzione, esegue il benchmarking di:
* Generazione, validazione ed estrazione dei dati dai token JWT, eseguite ad ogni richiesta verso gli endpoint protetti
* Generazione dei codici di collegamento tra proprietario e veterinario
* Verifica degli orari di apertura e calcolo della distanza geografica per trovare le cliniche più vicine
* classificazione e conversione in DTO dei diversi record medici della cartella clinica di un animale
* composizione in memoria del codice HTML delle tabelle del libretto sanitario, al crescere del numero di voci cliniche
  
---

## 🔐 **FOSSA (License Compliance & Open-Source Governance)**
FOSSA è uno strumento automatizzato di governance eseguito tramite **fossa-cli** per garantire la conformità delle licenze, ricostruire il Software Bill of Materials (SBOM) del progetto e verificare la compatibilità con la licenza MIT.
Analizza in maniera statica sia le dipendenze Maven dirette, sia quelle transitive, presenti nel pom.xml, e supporta:
* La generazione di un inventario completo delle dipendenze e delle licenze (THIRD_PARTY.md)
* L'individuazione e la risoluzione di licenze copyleft Denied o Flagged
* L'isolamento delle dipendenze di solo sviluppo (come JMH) in profili Maven non attivi di default

---

## GUIDO (Community Smell Detection Tool)
GUIDO è un chatbot accademico sviluppato presso l'Università degli Studi di Salerno per individuare i community smells, ovvero pattern socio-tecnici di collaborazione o comunicazione subottimali che possono generare debito sociale.
L'analisi di GUIDO è stata eseguita sulla repository originale di SafePet ([https://github.com/Progetto-SafePet/SafePet_backend](https://github.com/Progetto-SafePet/SafePet_backend)), con l'obiettivo di:
* Analizzare la cronologia della repository e le dinamiche di collaborazione del team di sviluppo
* Rilevare potenziali community smells
* Suggerire strategie mirate di mitigazione per favorire un coordinamento più sano del team

---

## Avvio del backend

Per eseguire il backend è necessario seguire i seguenti passaggi:
1.  **Avviare Intellij** e clonare la repository del progetto:
    * `https://github.com/Progetto-SafePet/SafePet_backend.git`
2.  **Aprire Docker**.
3.  Tramite il terminale di Intellij digitare:
    * `docker compose up -d`
4.  Eseguire `clean` e `install` di Maven.
5.  Runnare `BackendApplication.java`.

---

## Crediti
Autori Originali del Backend: https://github.com/Progetto-SafePet/SafePet_backend

Autori dell'Analisi e del Refactoring SSE: Cimmino Simone, Memoli Chiara, Vitiello Morgan

---
