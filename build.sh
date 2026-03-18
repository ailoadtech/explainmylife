#!/bin/bash

# Build script for Explain My Life Android app
# Usage: ./build.sh [clean] [debug|release]

set -e  # Exit on error

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Default task
TASK=${1:-debug}

echo -e "${GREEN}====================${NC}"
echo -e "${GREEN}Explain My Life Build${NC}"
echo -e "${GREEN}====================${NC}"

# Ensure gradlew is executable
if [ ! -x "./gradlew" ]; then
    echo -e "${YELLOW}Making gradlew executable...${NC}"
    chmod +x gradlew
fi

# Clean if requested or always for fresh builds
if [ "$TASK" = "clean" ] || [ "$TASK" = "debug" ]; then
    echo -e "${YELLOW}Cleaning previous builds...${NC}"
    ./gradlew clean
fi

# Build based on task
case $TASK in
    debug)
        echo -e "${YELLOW}Building debug APK...${NC}"
        ./gradlew assembleDebug
        APK_PATH="app/build/outputs/apk/debug/app-debug.apk"
        ;;
    release)
        echo -e "${YELLOW}Building release APK...${NC}"
        echo -e "${RED}WARNING: Release build requires keystore configuration in build.gradle.kts${NC}"
        read -p "Continue? (y/N): " -n 1 -r
        echo
        if [[ $REPLY =~ ^[Yy]$ ]]; then
            ./gradlew assembleRelease
            APK_PATH="app/build/outputs/apk/release/app-release-unsigned.apk"
        else
            echo "Build cancelled."
            exit 1
        fi
        ;;
    *)
        echo "Unknown task: $TASK"
        echo "Usage: $0 [clean] [debug|release]"
        echo "  debug (default) - Build debug APK"
        echo "  release         - Build release APK (unsigned)"
        echo "  clean           - Clean build directories"
        exit 1
        ;;
esac

# Check if build succeeded
if [ -f "$APK_PATH" ]; then
    echo -e "${GREEN}✓ Build successful!${NC}"
    echo ""
    echo "APK location:"
    echo "  $(pwd)/$APK_PATH"
    echo ""
    echo "Size:"
    du -h "$APK_PATH" | cut -f1
    echo ""
    echo "To install on connected device:"
    echo "  ./gradlew installDebug"
    echo ""
    echo "Or manually install:"
    echo "  adb install $APK_PATH"
else
    echo -e "${RED}✗ Build failed!${NC}"
    echo "Check logs above for errors."
    exit 1
fi
