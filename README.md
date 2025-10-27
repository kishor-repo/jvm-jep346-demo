# 🧪 JVM Memory Management Demo: See JEP 346 in Action

A hands-on demonstration comparing how **Java 11** vs **Java 17** manage memory. Watch in real-time as Java 17 returns unused memory to the OS while Java 11 keeps it reserved.

## ⚡ What You'll Discover

This demo shows the difference [JEP 346](https://openjdk.org/jeps/346) makes:

- **Java 11**: After freeing memory, it still holds onto ~1GB "just in case"
- **Java 17**: Returns most of that memory back to the OS, improving resource efficiency

### Run this demo and you'll see:

Two identical Java applications running the same workload, but with different memory footprints visible in real-time using Grafana dashboards.

---

## 🚀 Quick Start (5 Minutes)

### Step 1: Prerequisites

You need one of:
- Docker + Docker Compose, or
- Podman + Podman Compose

### Step 2: Clone and Setup

```bash
git clone https://github.com/yourusername/java-mem.git
cd java-mem
chmod +x setup.sh
./setup.sh
```

### Step 3: Start Everything

```bash
docker-compose up --build
```

> Or if using Podman: `podman-compose up --build`

### Step 4: Open the Dashboard

After ~30 seconds, open your browser:

- **Grafana**: http://localhost:3000
  - Login: `admin` / `admin`
  - Go to: **Dashboards → JVM Heap Memory Comparison**

- **Prometheus** (optional): http://localhost:9090

---

## 👀 What to Look For

Once the dashboard loads, you'll see two side-by-side graphs:

### Java 11 (Left Panel)
- **Committed memory**: Stays high (~1.2 GB) even when not in use
- **Used memory**: Drops after garbage collection
- **Gap between them**: Shows "wasted" reserved memory

### Java 17 (Right Panel)
- **Committed memory**: Drops significantly after GC
- **Used memory**: Same drop as Java 11
- **Gap**: Much smaller - memory is returned to OS!

**Watch over a few minutes**: Java 17 will keep reducing committed memory during idle phases.

---

## 📊 Understanding the Metrics

The dashboard shows three lines for each Java version:

- 🟢 **Used Memory** (Green): Active heap usage by your application
- 🔵 **Committed Memory** (Blue): Memory "reserved" by the JVM from OS
- 🔴 **Max Memory** (Red): Upper limit (2GB in this demo)

**The gap between blue and green = wasted memory**
- Java 11: Large gap (holds onto it)
- Java 17: Small gap (returns it efficiently)

---

## 🔬 What's Running

### The Test Application

A simple program that:
1. Allocates ~800 MB in chunks
2. Holds it for 2 minutes
3. Releases it all
4. Waits 1 minute (idle phase)
5. Repeats forever

Both apps run **identical workloads** in separate containers.

### The Monitoring Stack

- **JMX Exporter**: Exposes JVM memory metrics
- **Prometheus**: Collects metrics every 5 seconds
- **Grafana**: Visualizes the data in real-time

---

## 🎓 Why This Matters

### Production Impact

- **Container Efficiency**: Java 17 apps can run with tighter memory limits
- **Resource Sharing**: Memory returned to OS can be used by other containers
- **Cloud Cost**: More efficient memory use = better infrastructure utilization
- **Kubernetes**: Less memory pressure means fewer evictions

### Real-World Scenario

If you have:
- 10 Java 11 containers each holding 1 GB of reserved memory
- Total: 10 GB reserved (even if only 2 GB actually used)

With Java 17:
- Same 10 containers only reserve what they need
- Total: ~2 GB reserved
- Savings: 8 GB freed up!

---

## 🛠️ Customization

Want to experiment? Edit `app/App.java`:

```java
private static final int ALLOCATION_SIZE_MB = 80;      // Size per chunk
private static final int ALLOCATION_COUNT = 10;        // Number of chunks
private static final long ALLOCATION_PHASE_MS = 120000; // Hold duration (2 min)
private static final long IDLE_PHASE_MS = 60000;       // Idle time (1 min)
```

Then rebuild: `docker-compose up --build`

---

## 🛑 Stopping

Press `Ctrl+C` in the terminal, then:

```bash
docker-compose down
```

To clean up everything:

```bash
docker-compose down -v
```

---

## 📂 Project Structure

```
java-mem/
├── docker-compose.yml          # Orchestrates all services
├── setup.sh                    # Downloads JMX agent
├── app/
│   ├── App.java               # Memory test application
│   ├── Dockerfile.old         # Java 11 container
│   ├── Dockerfile.new         # Java 17 container
│   └── jmx-config.yml        # Metrics configuration
├── prometheus/
│   └── prometheus.yml        # Scraping config
└── grafana/
    └── provisioning/         # Auto-configuration
        ├── datasources/      # Prometheus connection
        └── dashboards/      # Pre-built dashboard
```

---

## 💡 Tips for Blog Readers

1. **First time?** Just follow the Quick Start - everything is automated
2. **Want details?** Check the metrics in Prometheus (port 9090)
3. **Experiment**: Adjust `App.java` and rebuild to see different patterns
4. **Share results**: Take screenshots of the dashboard and compare

---

## 🔗 Learn More

- **JEP 346**: https://openjdk.org/jeps/346
- **Amazon Corretto**: https://aws.amazon.com/corretto/
- **G1 Garbage Collector**: https://docs.oracle.com/javase/9/gctuning/garbage-first-garbage-collector.htm
- **Prometheus JMX Exporter**: https://github.com/prometheus/jmx_exporter

---

## 🤝 Feedback

Try it out and share your findings! Open an issue or PR if you have improvements.

---

**Tags**: `demo` `java` `jvm` `memory` `jep346` `prometheus` `grafana` `docker` `g1gc` `performance` `monitoring`
