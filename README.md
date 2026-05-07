# Memory Allocation Simulator (Segmentation)

A **JavaFX** desktop application that simulates memory allocation using **segmentation** with **First‑Fit** and **Best‑Fit** strategies.  
It visualizes memory layout, manages holes, and allows allocating / deallocating processes composed of multiple segments.

## ✨ Features

- 🔹 **Segmentation** – each process can have several named segments (e.g., Code, Data, Stack).
- 🔹 **Two allocation algorithms** – First‑Fit and Best‑Fit.
- 🔹 **Graphical memory bar** – shows system areas, free holes, and allocated segments with colors.
- 🔹 **Dynamic hole management** – automatic merging of adjacent holes on deallocation.
- 🔹 **Three interactive tables** – allocated partitions, free holes, segment tables.
- 🔹 **Step‑by‑step UI** – guides the user through initialisation, allocation, and deallocation.

## 🖥️ How to Run

### Option 1 – Using the provided `.jar` file
Make sure you have **Java 17+** installed. Run:
```bash
java -jar MemoryAllocationSimulator.jar
