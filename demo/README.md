# AstroUPHF mission console

From the `demo` directory, start the application with:

```text
mvn exec:java -Dexec.mainClass=fr.uphf.TPJAVA.Main
```

The console can plan sample missions, launch the next scheduled mission or all
missions that fit the three-thread limit, inspect their status, and list saved
reports. Simulations run in the background; reports are saved automatically
when each simulation ends.

Reports are stored in the H2 database at `data/astro`, relative to the directory
from which Maven is run. The mission manager shuts down its executor when the
console exits.
