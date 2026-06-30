#!/usr/bin/env bash
# ==============================================================================
# COMMUNITY HERO AI — SECURE PRODUCTION BUILD & FIREBASE DEPLOYMENT SCRIPT
# ==============================================================================
# This script automates compiling, signing, and deploying the Android application
# to Firebase App Distribution as a real Android app (not a web app).
# It uses the Firebase CLI to execute outside Gradle, ensuring complete compatibility.
# ==============================================================================

set -eo pipefail

# Colors for professional CLI output
RED='\033[0;31m'
GREEN='\033[0;32m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
YELLOW='\033[1;33m'
NC='\033[0;m' # No Color

echo -e "${CYAN}======================================================================${NC}"
echo -e "${CYAN}🚀  COMMUNITY HERO AI — SECURE PRODUCTION RELEASE BUILD & DEPLOYMENT${NC}"
echo -e "${CYAN}======================================================================${NC}"

# 1. Load Environment & Secrets
if [ -f .env ]; then
    echo -e "${GREEN}✓ Loading production secrets from .env file...${NC}"
    # Export all variables from .env
    export $(grep -v '^#' .env | xargs)
else
    echo -e "${YELLOW}⚠ .env file not found. Using default environment variables and fallbacks.${NC}"
fi

# Define defaults if not set in .env
PROJECT_ID=${FIREBASE_PROJECT_ID:-"ethereal-f2f28"}
FIREBASE_APP_ID=${FIREBASE_APP_ID:-"1:377981977393:android:46bf60320b86d770146610"}
TESTERS=${APP_TESTERS:-"sp7528701@gmail.com"}

# 2. Pre-Build Verification
echo -e "\n${BLUE}🔍 Step 1: Performing Pre-Build Code & Environment Verification...${NC}"
if ! command -v npx &> /dev/null; then
    echo -e "${RED}✗ Error: Node.js / npm / npx is not installed. Please install Node.js to use Firebase CLI.${NC}"
    exit 1
fi

# 3. Clean and Build Release Artifacts
echo -e "\n${BLUE}⚙ Step 2: Compiling Production-Grade Release Artifacts...${NC}"
echo -e "${CYAN}Building signed APK and Android App Bundle (.aab) with Gradle...${NC}"

./gradlew :app:assembleRelease :app:bundleRelease --no-daemon

APK_PATH="app/build/outputs/apk/release/app-release.apk"
AAB_PATH="app/build/outputs/bundle/release/app-release.aab"

if [ -f "$APK_PATH" ] && [ -f "$AAB_PATH" ]; then
    echo -e "${GREEN}✓ Production build succeeded!${NC}"
    echo -e "📦 Signed APK: ${YELLOW}$APK_PATH${NC} ($(du -sh "$APK_PATH" | cut -f1))"
    echo -e "📦 Signed App Bundle: ${YELLOW}$AAB_PATH${NC} ($(du -sh "$AAB_PATH" | cut -f1))"
else
    echo -e "${RED}✗ Error: Build succeeded but release files are missing!${NC}"
    exit 1
fi

# 4. Check Firebase App ID
if [ -z "$FIREBASE_APP_ID" ]; then
    echo -e "\n${YELLOW}⚠ Warning: FIREBASE_APP_ID is not configured in your environment.${NC}"
    echo -e "To distribute the app, you need to register the Android app in the Firebase Console:"
    echo -e "${CYAN}👉 https://console.firebase.google.com/project/$PROJECT_ID/overview${NC}"
    echo -e "Then define its App ID in your .env file: ${YELLOW}FIREBASE_APP_ID=\"1:92162647882:android:xxxx\"${NC}"
    echo -e "\nWould you like to provide the Firebase App ID now? (Press Enter to skip deployment)"
    read -p "Firebase Android App ID: " INPUT_APP_ID
    if [ -n "$INPUT_APP_ID" ]; then
        FIREBASE_APP_ID="$INPUT_APP_ID"
    else
        echo -e "${YELLOW}Skipping automatic deployment. You can upload the generated APK manually at:${NC}"
        echo -e "${GREEN}👉 https://console.firebase.google.com/project/$PROJECT_ID/appdistribution${NC}"
        exit 0
    fi
fi

# 5. Authenticate and Deploy to Firebase App Distribution
echo -e "\n${BLUE}🚀 Step 3: Initializing Firebase CLI App Distribution...${NC}"

# Check for credentials
if [ -n "$FIREBASE_TOKEN" ]; then
    echo -e "${GREEN}✓ Firebase CI Token detected! Deploying non-interactively...${NC}"
    export FIREBASE_TOKEN="$FIREBASE_TOKEN"
elif [ -f "service-account-key.json" ]; then
    echo -e "${GREEN}✓ Service account key detected! Deploying with GCP Service Account...${NC}"
    export GOOGLE_APPLICATION_CREDENTIALS="service-account-key.json"
else
    echo -e "${YELLOW}No automated credentials detected (FIREBASE_TOKEN or service-account-key.json).${NC}"
    echo -e "Attempting interactive login. If this is a CI pipeline, please configure FIREBASE_TOKEN.${NC}"
    npx firebase login
fi

echo -e "${CYAN}Uploading $APK_PATH to Firebase App Distribution under project '$PROJECT_ID'...${NC}"

npx firebase appdistribution:distribute "$APK_PATH" \
    --app "$FIREBASE_APP_ID" \
    --testers "$TESTERS" \
    --release-notes "Community Hero AI - Production Release Pilot build with SQLite/SQLCipher, WorkManager Sync, and Gemini AI enabled."

echo -e "\n${GREEN}======================================================================${NC}"
echo -e "${GREEN}🎉  SUCCESSFULLY DEPLOYED TO FIREBASE APP DISTRIBUTION!${NC}"
echo -e "${GREEN}======================================================================${NC}"
echo -e "📱  Android App ID: ${YELLOW}$FIREBASE_APP_ID${NC}"
echo -e "👥  Target Testers: ${YELLOW}$TESTERS${NC}"
echo -e "🔗  Direct Firebase App Distribution Console Link:${CYAN}"
echo -e "👉  https://console.firebase.google.com/project/$PROJECT_ID/appdistribution${NC}"
echo -e "======================================================================"
