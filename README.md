
# Java Low-Memory & GC Behavior Documentation
**Author:** Hasan Almunawar  
**Package:** `hasanalmunawar.my.id`  

This project demonstrates how Java behaves under extreme memory pressure, how the Garbage Collector reacts, and how memory leaks lead to `OutOfMemoryError`.  
It uses VisualVM to analyze heap usage, GC activity, and retained objects.

---

## Required Tools
- **Java 17+ (HotSpot VM)**
- **[VisualVM 2.x (for real-time heap/GC monitoring)](https://visualvm.github.io/download.html)**
- Any terminal (PowerShell, CMD, Bash)

---

## Main Source Code

```java
package hasanalmunawar.my.id;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        garbageCollection();
    }

    private static void outOfMemory() {
        List<int[]> list = new ArrayList<>();
        while (true) {
            list.add(new int[1000000]); // ~4MB each loop
        }
    }

    private static void garbageCollection() {
        List<byte[]> list = new ArrayList<>();
        while (true) {
            list.add(new byte[2_000_000]); // ~2MB
            try { Thread.sleep(50); } catch (Exception e) {}
        }
    }
}
```

---

# 1. `outOfMemory()` — Rapid Heap Exhaustion

### 🔍 What Happens
- Allocates a **4MB int[]** repeatedly without delay.
- Loop runs extremely fast (no sleep).
- All objects are stored in the list → GC cannot free memory.
- Eden fills → Minor GC → Survivor → Old Gen → Full GC.
- Full GC cannot reclaim memory (objects still referenced).

### 💥 Result
```
java.lang.OutOfMemoryError: Java heap space
```

### 🧠 Why It Happens
The List keeps references forever:

```java
list.add(new int[1000000]);
```

Nothing becomes eligible for garbage collection.

### ✔ Real Fixes
- Avoid unbounded lists/maps
- Clear or limit collection size
- Stream results instead of loading all data
- Use pagination for DB queries

---

# 2. `garbageCollection()` — Slow Leak & GC Pressure

### 🔍 What Happens
- Creates a **2MB byte[] every 50ms**.
- Heap grows gradually.
- GC attempts:
  - Minor GC
  - Mixed GC
  - Major / Full GC
- CPU usage increases due to GC pressure.
- Eventually heap fills → OOM.

### 💥 Result
```
java.lang.OutOfMemoryError: Java heap space
```

### 🧠 Why It Happens
Objects remain reachable because the list holds references:

```java
list.add(new byte[2_000_000]);
```

### ✔ Real Fixes
- Limit memory usage (bounded caches)
- Clear the list periodically
- Stream large data
- Avoid accumulating objects in memory

---

# Running With GC Logs

```
java -Xms64m -Xmx64m -XX:+UseG1GC -Xlog:gc* Main
```

---

# Using VisualVM

VisualVM allows:

- Real-time heap monitoring
- GC event inspection
- CPU sampling
- Heap dump analysis
- Identifying memory leaks

### Steps
1. Install **VisualVM 2.x**
2. Run the Java program from terminal
3. Open VisualVM → Local → select Java process
4. Watch **Heap**, **GC**, **Threads**, **Sampler**
5. Capture a **Heap Dump** to inspect:
   - Largest objects
   - Dominator tree
   - GC roots

<img src="img/img.png">

---

# Summary

| Function | Behavior | Cause | GC Reaction | Result |
|---------|----------|--------|--------------|---------|
| `outOfMemory()` | Allocates 4MB repeatedly | List retains all objects | Minor → Major → Full GC | Instant OOM |
| `garbageCollection()` | Allocates 2MB every 50ms | Slow accumulation | Repeated GC cycles | Eventual OOM |

These examples teach:

- How heap grows under allocation pressure  
- How GC behaves when memory becomes tight  
- How leaks look in VisualVM  
- How to diagnose memory issues using heap dumps  

---

# End of Documentation
