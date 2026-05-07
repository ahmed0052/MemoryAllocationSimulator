# 🧠 Memory Allocation Simulator

> A desktop application that simulates **memory allocation using segmentation** with support for both **First‑Fit** and **Best‑Fit** allocation algorithms.  
> Built with **Java** and **JavaFX** – visualizes memory layout in real time.

---

## ✨ Features

- ✅ Segmentation‑based memory management  
- ✅ **First‑Fit** allocation algorithm  
- ✅ **Best‑Fit** allocation algorithm  
- ✅ Dynamic process allocation and deallocation  
- ✅ Automatic **hole merging** after deallocation  
- ✅ Real‑time **memory layout visualization**  
- ✅ Allocated partitions table  
- ✅ Free holes table  
- ✅ Segment tables for each process  

---

## 🛠️ Technologies Used

- **Java** (core logic)  
- **JavaFX** (GUI, canvas, tables)  
- **Object‑Oriented Programming (OOP)**  

---

## 🧠 How the Application Works

The simulator mimics how operating systems manage memory using **segmentation**.  
Each process consists of multiple segments, for example:

- `Code`  
- `Data`  
- `Stack`  
- `Heap`  

Each segment has:

- A **name**  
- A **size** (in KB)  

The simulator allocates each segment into available memory **holes** according to the selected allocation algorithm.

---

## 📊 Allocation Algorithms Explained

### 🔹 First‑Fit Algorithm

Allocates a segment in the **first** hole that is large enough to fit it.

**Steps:**
1. Search memory holes from the beginning.  
2. Find the first hole with enough space.  
3. Allocate the segment inside this hole.  
4. Reduce the remaining hole size (or remove it if fully used).

**Advantages**  
⚡ Fast allocation  
📦 Simple implementation  

**Disadvantages**  
🐜 May create many small holes near the beginning of memory (external fragmentation)

---

### 🔹 Best‑Fit Algorithm

Allocates a segment in the **smallest** hole that can fit it.

**Steps:**
1. Search **all** available holes.  
2. Choose the smallest suitable hole.  
3. Allocate the segment.  
4. Update the remaining free space.

**Advantages**  
🎯 Reduces wasted memory space  

**Disadvantages**  
🐢 Slower than First‑Fit because it searches all holes  

---

## 🧪 Application Workflow (Step‑by‑Step)

### Step 1 — Select Allocation Algorithm
At the **top‑right** of the window, choose:
- `First‑Fit`  
- `Best‑Fit`

---

### Step 2 — Initialize Memory
**User actions:**
- Enter total memory size (k)
- Enter hole starting address (K)  
- Enter hole size (K)  
- Click **`+ Add Hole`** – repeat for all initial holes  
- Click **`Initialize Memory`**

**After initialization:**
- The memory layout (graphical bar) appears  
- The **Free Holes** table is filled

---

### Step 3 — Add Process Segments
To create a process:
- Enter **Process Name** (e.g., `P1`)  
- Enter **Segment Name** (e.g., `Code`)  
- Enter **Segment Size (K)** (e.g., `50`)  
- Click **`+ Add Segment`** – repeat for all segments of that process  

**Example:**
Process: P1
Code → 50 KB
Data → 200 KB
Stack → 100 KB

---

### Step 4 — Allocate Process
After adding all segments, click **`Allocate Process`**.  
The selected algorithm attempts to place every segment.

#### ✅ Successful Allocation
- Memory layout updates  
- Allocated partitions table updates  
- Segment table updates  

#### ❌ Failed Allocation
If **one or more segments cannot fit** into any hole:
- The allocation is rejected entirely.  
- An error message appears: *“Process does not fit”*.

---

### Step 5 — Deallocate Process
To remove a process:
- Select the process from the deallocation dropdown list.  
- Click **`Deallocate & Free Memory`**.

**What happens automatically:**
- All segments of the process are removed.  
- Their memory becomes free holes.  
- **Neighbouring holes are merged** into larger holes.  
- Memory visualization and all tables refresh.

---

## 🖥️ Memory Visualization (Left Panel)

The left panel shows a **coloured memory bar**:

| Color       | Meaning                 |
|-------------|-------------------------|
| 🟦 Blue etc. | Allocated segments      |
| ⬜ Grey      | Free holes              |
| ⚫ Dark grey | System reserved blocks  |

The visualization updates **after every** allocation or deallocation.

---

## 📋 Tables Included

### 1. Allocated Partitions Table
Displays:
- Process name  
- Segment name  
- Base address (K)  
- Segment size (K)  
- End address (K)  

### 2. Free Holes Table
Displays each hole’s:
- Start address (K)  
- Size (K)  

### 3. Segment Tables (per process)
Shows segment information for every allocated process.

---

## 🧪 Example Scenario

1. Select **First‑Fit** algorithm.  
2. Add initial holes: e.g., `Start 0, Size 200`.  
3. Click `Initialize Memory`.  
4. Create process `P1` with segments:  
   - `Code`  → 50 KB  
   - `Data`  → 120 KB  
   - `Stack` → 80 KB  
5. Click `Allocate Process`.  
6. Observe memory layout update.  
7. Select `P1` and click `Deallocate`.  
8. Observe **hole merging** in the free holes table.

---

## 🖥️ How to Run the Application

> ⚠️ **System Requirement for the `.jar` file:**  
> You must have **Java Runtime Environment (JRE) version 17 or higher** installed on your machine.  
> The `.exe` file includes its own Java runtime and does **not** require a separate JRE.

### Option 1 – Run the provided `.jar` file
**Requires JRE 17+** (check with `java -version` in your terminal).

```bash
java -jar MemoryAllocationSimulator.jar
