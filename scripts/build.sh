#!/usr/bin/env bash
# Build script for Student Management System (Linux/macOS)
set -e

echo "=============================================="
echo "Building Student Management System"
echo "=============================================="

mvn clean test
echo "[SUCCESS] Build and tests completed successfully."
