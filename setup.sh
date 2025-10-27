#!/bin/bash

set -e

echo "🔧 Setting up JVM Memory Test Environment"
echo "=========================================="

# Create app directory if it doesn't exist
mkdir -p app

# Download JMX Prometheus Java Agent if not exists
if [ ! -f app/jmx_prometheus_javaagent.jar ]; then
    echo "📥 Downloading JMX Prometheus Java Agent..."
    curl -L -o app/jmx_prometheus_javaagent.jar \
        https://repo1.maven.org/maven2/io/prometheus/jmx/jmx_prometheus_javaagent/0.20.0/jmx_prometheus_javaagent-0.20.0.jar
    echo "✅ Download complete"
else
    echo "✅ JMX Prometheus Java Agent already exists"
fi

echo ""
echo "✅ Setup complete!"
echo ""
echo "To start the services, run:"
echo "  docker-compose up --build"
echo "  # or with Podman: podman-compose up --build"
echo ""
echo "Then access:"
echo "  - Prometheus: http://localhost:9090"
echo "  - Grafana: http://localhost:3000 (admin/admin)"
echo ""
